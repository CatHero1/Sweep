package com.sweep.app.ui

import android.app.Activity
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.sweep.app.SweepViewModel
import com.sweep.app.data.MediaEntry
import com.sweep.app.data.MediaType
import com.sweep.app.ui.components.SideDest
import com.sweep.app.ui.components.Sidebar
import com.sweep.app.ui.components.SweepTopBar
import com.sweep.app.ui.screens.GooglePhotosScreen
import com.sweep.app.ui.screens.OnboardingScreen
import com.sweep.app.ui.screens.PermissionsGuideScreen
import com.sweep.app.ui.screens.RecentlyTossedScreen
import com.sweep.app.ui.screens.ReviewScreen
import com.sweep.app.ui.screens.SettingsScreen
import com.sweep.app.ui.screens.StatsScreen
import com.sweep.app.ui.screens.SwipeScreen
import kotlinx.coroutines.launch

private enum class Screen { ONBOARDING, SWIPE, GOOGLE_PHOTOS, SETTINGS, PERMISSIONS, REVIEW, RECENTLY_TOSSED, STATS }
private enum class PendingAction { TRASH, UNTRASH, DELETE }

@Composable
fun SweepAppRoot(vm: SweepViewModel) {
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)

    var screen by remember { mutableStateOf(if (vm.onboardingDone) Screen.SWIPE else Screen.ONBOARDING) }
    var pendingUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var pendingEntries by remember { mutableStateOf<List<MediaEntry>>(emptyList()) }
    var pendingAction by remember { mutableStateOf<PendingAction?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { vm.refreshPermission() }

    val intentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            when (pendingAction) {
                PendingAction.TRASH -> {
                    vm.onRemovedFromLibrary(pendingUris)
                    vm.recordSwept(pendingEntries)
                    vm.addToTrash(pendingEntries)
                    screen = Screen.SWIPE
                }
                PendingAction.UNTRASH -> {
                    vm.onRestored()
                    vm.unrecordSwept(pendingEntries)
                    vm.removeFromTrash(pendingEntries)
                }
                PendingAction.DELETE -> vm.reconcileAfterDelete(pendingEntries)
                null -> {}
            }
        }
        pendingUris = emptyList()
        pendingEntries = emptyList()
        pendingAction = null
    }

    fun requestPermission() = permissionLauncher.launch(SweepViewModel.requiredPermissions())

    fun launch(sender: android.content.IntentSender?, uris: List<Uri>, entries: List<MediaEntry>, action: PendingAction) {
        if (sender == null) return
        pendingUris = uris
        pendingEntries = entries
        pendingAction = action
        intentLauncher.launch(IntentSenderRequest.Builder(sender).build())
    }

    fun tossQueued() {
        val entries = vm.queued.toList()
        val uris = entries.map { it.uri }
        if (uris.isEmpty()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            launch(vm.buildTrashRequest(uris, true), uris, entries, PendingAction.TRASH)
        } else {
            val removed = vm.deleteDirectFallback(uris)
            val removedEntries = entries.filter { it.uri in removed.toHashSet() }
            vm.onRemovedFromLibrary(removed)
            vm.recordSwept(removedEntries)
            screen = Screen.SWIPE
        }
    }

    fun restore(entries: List<MediaEntry>) {
        val uris = entries.map { it.uri }
        launch(vm.buildTrashRequest(uris, false), uris, entries, PendingAction.UNTRASH)
    }

    fun deleteForever(entries: List<MediaEntry>) {
        val uris = entries.map { it.uri }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            launch(vm.buildDeleteRequest(uris), uris, entries, PendingAction.DELETE)
        } else {
            vm.deleteDirectFallback(uris)
            vm.reconcileAfterDelete(entries)
        }
    }

    LaunchedEffect(Unit) { vm.refreshPermission() }

    if (screen == Screen.ONBOARDING) {
        OnboardingScreen(
            onGrantAccess = { vm.finishOnboarding(); requestPermission(); screen = Screen.SWIPE },
            onOpenGuide = { screen = Screen.PERMISSIONS }
        )
        return
    }

    BackHandler(enabled = screen != Screen.SWIPE) { screen = Screen.SWIPE }

    val title = when (screen) {
        Screen.SWIPE -> vm.mode.label
        Screen.GOOGLE_PHOTOS -> "Google Photos"
        Screen.SETTINGS -> "Settings"
        Screen.PERMISSIONS -> "Setup guide"
        Screen.REVIEW -> "Toss pile"
        Screen.RECENTLY_TOSSED -> "Recently tossed"
        Screen.STATS -> "Your stats"
        Screen.ONBOARDING -> "Sweep"
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            Sidebar(
                activeMode = vm.mode,
                counts = mapOf(
                    MediaType.PHOTO to vm.countFor(MediaType.PHOTO),
                    MediaType.VIDEO to vm.countFor(MediaType.VIDEO),
                    MediaType.AUDIO to vm.countFor(MediaType.AUDIO)
                ),
                onPickMode = { m -> vm.switchMode(m); screen = Screen.SWIPE; scope.launch { drawerState.close() } },
                onPickDest = { dest ->
                    screen = when (dest) {
                        SideDest.RECENTLY_TOSSED -> Screen.RECENTLY_TOSSED
                        SideDest.STATS -> Screen.STATS
                        SideDest.GOOGLE_PHOTOS -> Screen.GOOGLE_PHOTOS
                        SideDest.SETTINGS -> Screen.SETTINGS
                    }
                    scope.launch { drawerState.close() }
                }
            )
        }
    ) {
        Scaffold(
            topBar = {
                SweepTopBar(
                    title = title,
                    onMenu = { scope.launch { drawerState.open() } },
                    onSettings = { screen = Screen.SETTINGS }
                )
            },
        ) { padding ->
            Box(Modifier.padding(padding)) {
                when (screen) {
                    Screen.SWIPE -> SwipeScreen(
                        vm = vm,
                        onRequestPermission = { requestPermission() },
                        onOpenGuide = { screen = Screen.PERMISSIONS },
                        onOpenReview = { screen = Screen.REVIEW },
                    )
                    Screen.GOOGLE_PHOTOS -> GooglePhotosScreen(
                        onGoToPhotos = { vm.switchMode(MediaType.PHOTO); screen = Screen.SWIPE }
                    )
                    Screen.SETTINGS -> SettingsScreen(
                        vm = vm,
                        onOpenGuide = { screen = Screen.PERMISSIONS },
                        onReplayOnboarding = { screen = Screen.ONBOARDING }
                    )
                    Screen.PERMISSIONS -> PermissionsGuideScreen()
                    Screen.REVIEW -> ReviewScreen(vm = vm, onConfirm = { tossQueued() })
                    Screen.RECENTLY_TOSSED -> RecentlyTossedScreen(
                        vm = vm,
                        onRestore = { restore(it) },
                        onDeleteForever = { deleteForever(it) }
                    )
                    Screen.STATS -> StatsScreen(vm)
                    Screen.ONBOARDING -> {}
                }
            }
        }
    }
}
