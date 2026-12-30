package com.sweep.app

import android.app.Application
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sweep.app.data.DateFilter
import com.sweep.app.data.MediaEntry
import com.sweep.app.data.MediaRepository
import com.sweep.app.data.MediaType
import com.sweep.app.data.SettingsStore
import com.sweep.app.data.SizeFilter
import com.sweep.app.data.SortOrder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class SwipeAction(
    val type: MediaType,
    val wasDelete: Boolean,
    val entry: MediaEntry
)

class SweepViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = MediaRepository(app)
    private val settings = SettingsStore(app)

    var mode by mutableStateOf(MediaType.PHOTO)
        private set
    var sortOrder by mutableStateOf(SortOrder.NEWEST)
        private set
    var dateFilter by mutableStateOf(DateFilter.ALL)
        private set
    var sizeFilter by mutableStateOf(SizeFilter.ANY)
        private set
    var isLoading by mutableStateOf(false)
        private set
    var hasPermission by mutableStateOf(false)
        private set
    var isDark by mutableStateOf(settings.darkMode)
        private set
    var onboardingDone by mutableStateOf(settings.onboardingDone)
        private set

    // Lifetime stats.
    var sweptCount by mutableStateOf(settings.sweptCount)
        private set
    var sweptBytes by mutableStateOf(settings.sweptBytes)
        private set

    // Raw = everything on the device. View = raw after filter + sort.
    private val rawLists = mutableStateMapOf<MediaType, List<MediaEntry>>()
    private val viewLists = mutableStateMapOf<MediaType, List<MediaEntry>>()
    private val indexes = mutableStateMapOf<MediaType, Int>()

    val queued = mutableStateListOf<MediaEntry>()
    val trashed = mutableStateListOf<MediaEntry>()

    private val undoStack = ArrayDeque<SwipeAction>()

    init {
        trashed.addAll(settings.loadTrashed())
    }

    // ---- Derived ----
    fun currentList(): List<MediaEntry> = viewLists[mode] ?: emptyList()
    fun currentIndex(): Int = indexes[mode] ?: 0
    fun currentEntry(): MediaEntry? = currentList().getOrNull(currentIndex())
    val listLoadedForMode: Boolean get() = rawLists.containsKey(mode)
    val filtersActive: Boolean get() = dateFilter != DateFilter.ALL || sizeFilter != SizeFilter.ANY

    fun countFor(type: MediaType): Int? = viewLists[type]?.size

    val canUndo: Boolean
        get() = undoStack.lastOrNull()?.type == mode && currentIndex() > 0

    val queuedBytes: Long get() = queued.sumOf { it.sizeBytes }
    val trashedBytes: Long get() = trashed.sumOf { it.sizeBytes }
    val trashSupported: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R

    // ---- Filter / sort ----
    private fun buildView(list: List<MediaEntry>): List<MediaEntry> {
        val now = System.currentTimeMillis() / 1000
        val week = 7L * 24 * 3600
        val month = 30L * 24 * 3600
        val year = 365L * 24 * 3600
        val filtered = list.filter { e ->
            val d = e.dateAddedSec
            val datePass = when (dateFilter) {
                DateFilter.ALL -> true
                DateFilter.WEEK -> d >= now - week
                DateFilter.MONTH -> d >= now - month
                DateFilter.YEAR -> d >= now - year
                DateFilter.OLDER -> d in 1 until (now - year)
            }
            datePass && e.sizeBytes >= sizeFilter.minBytes
        }
        return when (sortOrder) {
            SortOrder.NEWEST -> filtered.sortedByDescending { it.dateAddedSec }
            SortOrder.OLDEST -> filtered.sortedBy { it.dateAddedSec }
            SortOrder.LARGEST -> filtered.sortedByDescending { it.sizeBytes }
            SortOrder.SMALLEST -> filtered.sortedBy { it.sizeBytes }
        }
    }

    private fun recomputeViews() {
        for (t in rawLists.keys.toList()) {
            viewLists[t] = buildView(rawLists[t] ?: emptyList())
            indexes[t] = 0
        }
        undoStack.clear()
    }

    fun setSort(order: SortOrder) {
        if (order == sortOrder) return
        sortOrder = order
        recomputeViews()
    }

    fun applyDateFilter(filter: DateFilter) {
        if (filter == dateFilter) return
        dateFilter = filter
        recomputeViews()
    }

    fun applySizeFilter(filter: SizeFilter) {
        if (filter == sizeFilter) return
        sizeFilter = filter
        recomputeViews()
    }

    // ---- Permission ----
    fun refreshPermission() {
        val ctx = getApplication<Application>()
        hasPermission = requiredPermissions().any {
            ContextCompat.checkSelfPermission(ctx, it) == PackageManager.PERMISSION_GRANTED
        }
        if (hasPermission && !listLoadedForMode) load(mode)
    }

    // ---- Loading ----
    fun switchMode(newMode: MediaType) {
        mode = newMode
        if (hasPermission && !rawLists.containsKey(newMode)) load(newMode)
    }

    fun load(type: MediaType) {
        isLoading = true
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { repo.load(type) }
            rawLists[type] = result
            viewLists[type] = buildView(result)
            indexes[type] = 0
            isLoading = false
        }
    }

    fun loadTrash() {
        trashed.clear()
        trashed.addAll(settings.loadTrashed())
    }

    fun addToTrash(entries: List<MediaEntry>) {
        entries.forEach { e ->
            if (trashed.none { it.id == e.id && it.type == e.type }) trashed.add(e)
        }
        settings.saveTrashed(trashed)
    }

    fun removeFromTrash(entries: List<MediaEntry>) {
        val ids = entries.map { it.type to it.id }.toHashSet()
        trashed.removeAll { (it.type to it.id) in ids }
        settings.saveTrashed(trashed)
    }

    /**
     * After a delete attempt, drop from the bin only the items that are actually
     * gone from the device. Anything still present (e.g. blocked or re-synced by
     * Google Photos) stays, so the bin reflects reality instead of lying.
     * Returns how many were attempted but couldn't be removed.
     */
    fun reconcileAfterDelete(attempted: List<MediaEntry>): Int {
        val existing = repo.existingKeys(attempted)
        val attemptedKeys = attempted.map { "${it.type.name}:${it.id}" }.toHashSet()
        trashed.removeAll { e ->
            val key = "${e.type.name}:${e.id}"
            key in attemptedKeys && key !in existing
        }
        settings.saveTrashed(trashed)
        return attempted.count { "${it.type.name}:${it.id}" in existing }
    }

    // ---- Swiping ----
    fun keep() {
        val entry = currentEntry() ?: return
        undoStack.addLast(SwipeAction(mode, false, entry))
        indexes[mode] = currentIndex() + 1
    }

    fun queueDelete() {
        val entry = currentEntry() ?: return
        if (queued.none { it.id == entry.id && it.type == entry.type }) queued.add(entry)
        undoStack.addLast(SwipeAction(mode, true, entry))
        indexes[mode] = currentIndex() + 1
    }

    fun undo() {
        val last = undoStack.lastOrNull() ?: return
        if (last.type != mode) return
        undoStack.removeLast()
        if (last.wasDelete) queued.removeAll { it.id == last.entry.id && it.type == last.entry.type }
        indexes[mode] = (currentIndex() - 1).coerceAtLeast(0)
    }

    fun removeFromQueue(entry: MediaEntry) =
        queued.removeAll { it.id == entry.id && it.type == entry.type }

    fun queueMany(entries: List<MediaEntry>) {
        entries.forEach { e ->
            if (queued.none { it.id == e.id && it.type == e.type }) queued.add(e)
        }
    }

    // ---- Request builders ----
    fun queuedUris(): List<Uri> = queued.map { it.uri }
    fun buildTrashRequest(uris: List<Uri>, trash: Boolean) = repo.buildTrashRequest(uris, trash)
    fun buildDeleteRequest(uris: List<Uri>) = repo.buildDeleteRequest(uris)
    fun deleteDirectFallback(uris: List<Uri>): List<Uri> = repo.deleteDirect(uris)

    fun onRemovedFromLibrary(uris: Collection<Uri>) {
        val set = uris.toHashSet()
        for (t in MediaType.entries) {
            val raw = rawLists[t] ?: continue
            val prunedRaw = raw.filter { it.uri !in set }
            if (prunedRaw.size != raw.size) {
                rawLists[t] = prunedRaw
                viewLists[t] = buildView(prunedRaw)
                indexes[t] = (indexes[t] ?: 0).coerceAtMost(viewLists[t]?.size ?: 0)
            }
        }
        queued.removeAll { it.uri in set }
        undoStack.clear()
    }

    fun onRestored() {
        rawLists.clear()
        viewLists.clear()
        indexes.clear()
        undoStack.clear()
        if (hasPermission) load(mode)
    }

    // ---- Stats ----
    fun recordSwept(entries: List<MediaEntry>) {
        if (entries.isEmpty()) return
        sweptCount += entries.size
        sweptBytes += entries.sumOf { it.sizeBytes }
        settings.sweptCount = sweptCount
        settings.sweptBytes = sweptBytes
    }

    fun unrecordSwept(entries: List<MediaEntry>) {
        if (entries.isEmpty()) return
        sweptCount = (sweptCount - entries.size).coerceAtLeast(0)
        sweptBytes = (sweptBytes - entries.sumOf { it.sizeBytes }).coerceAtLeast(0)
        settings.sweptCount = sweptCount
        settings.sweptBytes = sweptBytes
    }

    fun resetStats() {
        sweptCount = 0
        sweptBytes = 0
        settings.sweptCount = 0
        settings.sweptBytes = 0
    }

    // ---- Settings ----
    fun toggleDark() {
        isDark = !isDark
        settings.darkMode = isDark
    }

    fun finishOnboarding() {
        onboardingDone = true
        settings.onboardingDone = true
    }

    companion object {
        fun requiredPermissions(): Array<String> =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                arrayOf(
                    android.Manifest.permission.READ_MEDIA_IMAGES,
                    android.Manifest.permission.READ_MEDIA_VIDEO,
                    android.Manifest.permission.READ_MEDIA_AUDIO
                )
            } else {
                arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE)
            }
    }
}
