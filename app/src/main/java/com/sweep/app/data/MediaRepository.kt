package com.sweep.app.data

import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.content.IntentSender
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore

/**
 * Reads local media through MediaStore and builds trash / delete requests.
 * No cloud, no network. Everything here is files physically on the phone.
 */
class MediaRepository(private val context: Context) {

    private val resolver: ContentResolver get() = context.contentResolver

    private fun collectionFor(type: MediaType): Uri = when (type) {
        MediaType.PHOTO -> MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        MediaType.VIDEO -> MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        MediaType.AUDIO -> MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
    }

    private val projection = arrayOf(
        MediaStore.MediaColumns._ID,
        MediaStore.MediaColumns.DISPLAY_NAME,
        MediaStore.MediaColumns.SIZE,
        MediaStore.MediaColumns.DATE_ADDED
    )

    /** Base load, newest first. Sorting and filtering happen in the ViewModel. */
    fun load(type: MediaType): List<MediaEntry> {
        val collection = collectionFor(type)
        val out = ArrayList<MediaEntry>()
        resolver.query(
            collection, projection, null, null,
            "${MediaStore.MediaColumns.DATE_ADDED} DESC"
        )?.use { c ->
            val idIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
            val nameIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
            val sizeIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
            val dateIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_ADDED)
            while (c.moveToNext()) {
                val id = c.getLong(idIdx)
                val name = c.getString(nameIdx) ?: "Unnamed"
                val size = if (c.isNull(sizeIdx)) 0L else c.getLong(sizeIdx)
                val date = if (c.isNull(dateIdx)) 0L else c.getLong(dateIdx)
                out.add(MediaEntry(id, ContentUris.withAppendedId(collection, id), name, size, date, type))
            }
        }
        return out
    }

    /**
     * Move to (or out of) the system trash. Android shows one confirmation dialog
     * for the batch. Returns null below API 30 or when the list is empty.
     */
    fun buildTrashRequest(uris: List<Uri>, trash: Boolean): IntentSender? {
        if (uris.isEmpty()) return null
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        return MediaStore.createTrashRequest(resolver, uris, trash).intentSender
    }

    /** Permanent removal (empties the bin, and the pre-API-30 path). */
    fun buildDeleteRequest(uris: List<Uri>): IntentSender? {
        if (uris.isEmpty()) return null
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        return MediaStore.createDeleteRequest(resolver, uris).intentSender
    }

    /** Fallback for Android 10 and below: delete directly, best effort. */
    fun deleteDirect(uris: List<Uri>): List<Uri> {
        val removed = ArrayList<Uri>()
        for (u in uris) {
            try {
                if (resolver.delete(u, null, null) > 0) removed.add(u)
            } catch (_: SecurityException) {
            }
        }
        return removed
    }

    /**
     * Of the given entries, which still physically exist on the device (trashed
     * copies count as existing). Used to reconcile the bin after a delete, so
     * files that couldn't actually be removed don't get dropped from the list,
     * and files that were removed do. Returns a set of "TYPE:id" keys.
     */
    fun existingKeys(entries: List<MediaEntry>): Set<String> {
        val out = HashSet<String>()
        for ((type, list) in entries.groupBy { it.type }) {
            if (list.isEmpty()) continue
            val collection = collectionFor(type)
            val idList = list.joinToString(",") { it.id.toString() }
            val selection = "${MediaStore.MediaColumns._ID} IN ($idList)"
            val proj = arrayOf(MediaStore.MediaColumns._ID)
            val cursor = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val args = Bundle().apply {
                    putInt(MediaStore.QUERY_ARG_MATCH_TRASHED, MediaStore.MATCH_INCLUDE)
                    putString(ContentResolver.QUERY_ARG_SQL_SELECTION, selection)
                }
                resolver.query(collection, proj, args, null)
            } else {
                resolver.query(collection, proj, selection, null, null)
            }
            cursor?.use { c ->
                val idIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
                while (c.moveToNext()) out.add("${type.name}:${c.getLong(idIdx)}")
            }
        }
        return out
    }
}
