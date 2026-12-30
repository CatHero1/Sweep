package com.sweep.app.ui.screens

import android.content.Context
import android.content.Intent
import android.view.ViewGroup
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.Button
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.sweep.app.SweepViewModel
import com.sweep.app.data.MediaEntry
import com.sweep.app.data.MediaType
import com.sweep.app.ui.components.FilterDialog
import com.sweep.app.ui.components.MediaControlBar
import com.sweep.app.ui.components.SwipeCard
import com.sweep.app.ui.components.SwipeDir
import com.sweep.app.ui.formatBytes
import com.sweep.app.ui.formatDate
import kotlinx.coroutines.delay

private fun shareEntry(context: Context, entry: MediaEntry) {
    val mime = when (entry.type) {
        MediaType.PHOTO -> "image/*"
        MediaType.VIDEO -> "video/*"
        MediaType.AUDIO -> "audio/*"
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mime
        putExtra(Intent.EXTRA_STREAM, entry.uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Share"))
}

@Composable
fun SwipeScreen(
    vm: SweepViewModel,
    onRequestPermission: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenReview: () -> Unit
) {
    var showFilters by remember { mutableStateOf(false) }
    var gridMode by remember { mutableStateOf(false) }

    // Top toss pill
    var pillTick by remember { mutableIntStateOf(0) }
    var pillVisible by remember { mutableStateOf(false) }
    LaunchedEffect(pillTick) {
        if (pillVisible) {
            delay(2600)
            pillVisible = false
        }
    }

    Box(Modifier.fillMaxSize()) {
        when {
            !vm.hasPermission -> PermissionPrompt(onRequestPermission, onOpenGuide)
            vm.isLoading || !vm.listLoadedForMode -> CenteredMessage("Reading your files\u2026")
            else -> LoadedContent(
                vm = vm,
                gridMode = gridMode,
                onToggleGrid = { gridMode = !gridMode },
                onOpenFilters = { showFilters = true },
                onOpenReview = onOpenReview,
                onToss = { pillTick++; pillVisible = true }
            )
        }

        TossPill(
            visible = pillVisible,
            onUndo = { vm.undo(); pillVisible = false },
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp)
        )
    }

    if (showFilters) {
        FilterDialog(
            sortOrder = vm.sortOrder,
            dateFilter = vm.dateFilter,
            sizeFilter = vm.sizeFilter,
            onSort = { vm.setSort(it) },
            onDate = { vm.applyDateFilter(it) },
            onSize = { vm.applySizeFilter(it) },
            onDismiss = { showFilters = false }
        )
    }
}

@Composable
private fun TossPill(visible: Boolean, onUndo: () -> Unit, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { -it },
        exit = fadeOut() + slideOutVertically { -it },
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.inverseSurface,
            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier.padding(start = 18.dp, end = 6.dp, top = 2.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Moved to toss pile", style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = onUndo) {
                    Text("Undo", color = MaterialTheme.colorScheme.inversePrimary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun LoadedContent(
    vm: SweepViewModel,
    gridMode: Boolean,
    onToggleGrid: () -> Unit,
    onOpenFilters: () -> Unit,
    onOpenReview: () -> Unit,
    onToss: () -> Unit
) {
    val list = vm.currentList()

    if (list.isEmpty()) {
        EmptyState(
            text = if (vm.filtersActive)
                "No ${vm.mode.label.lowercase()} match your current filters."
            else
                "Nothing here yet. Either there are no ${vm.mode.label.lowercase()} on this phone, or access was only given to a few files.",
            filtersActive = vm.filtersActive,
            onOpenFilters = onOpenFilters
        )
        return
    }

    if (gridMode) {
        GridBody(vm, list, onOpenReview, onOpenFilters, onToggleGrid)
        return
    }

    val index = vm.currentIndex()
    if (index >= list.size) {
        AllCaughtUp(list.size, vm.queued.size, onOpenReview)
        return
    }

    SwipeBody(vm, list, index, onToggleGrid, onOpenFilters, onOpenReview, onToss)
}

@Composable
private fun SwipeBody(
    vm: SweepViewModel,
    list: List<MediaEntry>,
    index: Int,
    onToggleGrid: () -> Unit,
    onOpenFilters: () -> Unit,
    onOpenReview: () -> Unit,
    onToss: () -> Unit
) {
    val entry = list[index]
    val nextEntry = list.getOrNull(index + 1)
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    var command by remember(entry.id) { mutableStateOf<SwipeDir?>(null) }

    val toss: () -> Unit = {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        vm.queueDelete()
        onToss()
    }
    val keep: () -> Unit = {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        vm.keep()
    }

    val player = remember { ExoPlayer.Builder(context).build() }
    var isPlaying by remember { mutableStateOf(false) }
    var positionFraction by remember { mutableFloatStateOf(0f) }

    DisposableEffect(Unit) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) { isPlaying = playing }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener); player.release() }
    }

    LaunchedEffect(entry.id, vm.mode) {
        positionFraction = 0f
        when (vm.mode) {
            MediaType.PHOTO -> { player.stop(); player.clearMediaItems() }
            MediaType.VIDEO -> {
                player.setMediaItem(MediaItem.fromUri(entry.uri))
                player.repeatMode = Player.REPEAT_MODE_ONE
                player.prepare()
                player.playWhenReady = true
            }
            MediaType.AUDIO -> {
                player.setMediaItem(MediaItem.fromUri(entry.uri))
                player.repeatMode = Player.REPEAT_MODE_OFF
                player.prepare()
                player.playWhenReady = false
            }
        }
    }

    LaunchedEffect(entry.id, vm.mode) {
        if (vm.mode == MediaType.PHOTO) return@LaunchedEffect
        while (true) {
            val dur = player.duration
            positionFraction = if (dur > 0) player.currentPosition.toFloat() / dur else 0f
            delay(400)
        }
    }

    Column(Modifier.fillMaxSize()) {

        StatusStrip(
            position = index + 1,
            total = list.size,
            queuedCount = vm.queued.size,
            filtersActive = vm.filtersActive,
            gridActive = false,
            onToggleGrid = onToggleGrid,
            onOpenFilters = onOpenFilters,
            onOpenReview = onOpenReview
        )

        Box(
            modifier = Modifier.fillMaxWidth().weight(0.70f).padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            // Behind card: preload the next photo so the next swipe is instant.
            Surface(
                modifier = Modifier.fillMaxSize().padding(top = 14.dp).clip(RoundedCornerShape(20.dp)),
                color = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 1.dp
            ) {
                if (vm.mode == MediaType.PHOTO && nextEntry != null) {
                    AsyncImage(nextEntry.uri, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                }
            }

            SwipeCard(
                key = entry.id,
                onSwipedLeft = toss,
                onSwipedRight = keep,
                command = command,
                onCommandHandled = { command = null },
                modifier = Modifier.fillMaxSize()
            ) {
                CardFace(entry, vm.mode, player)
            }

            // Share the current item.
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.35f),
                contentColor = Color.White,
                modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
            ) {
                IconButton(onClick = { shareEntry(context, entry) }) {
                    Icon(Icons.Filled.Share, contentDescription = "Share")
                }
            }
        }

        if (vm.mode != MediaType.PHOTO) {
            MediaControlBar(
                isPlaying = isPlaying,
                progress = positionFraction,
                fileName = entry.name,
                onPlayPause = { if (player.isPlaying) player.pause() else player.play() },
                onRewind = { player.seekTo((player.currentPosition - 10_000).coerceAtLeast(0)) },
                onForward = {
                    val dur = player.duration
                    val target = player.currentPosition + 10_000
                    player.seekTo(if (dur > 0) target.coerceAtMost(dur) else target)
                }
            )
        }

        ActionButtons(
            canUndo = vm.canUndo,
            onToss = { command = SwipeDir.LEFT },
            onKeep = { command = SwipeDir.RIGHT },
            onUndo = { vm.undo() }
        )
    }
}

@Composable
private fun GridBody(
    vm: SweepViewModel,
    list: List<MediaEntry>,
    onOpenReview: () -> Unit,
    onOpenFilters: () -> Unit,
    onToggleGrid: () -> Unit
) {
    val selected = remember(vm.mode) { mutableStateListOf<Long>() }

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (selected.isEmpty()) "${list.size} ${vm.mode.label.lowercase()}" else "${selected.size} selected",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                FilledTonalIconButton(onClick = onToggleGrid) {
                    Icon(Icons.Filled.GridView, contentDescription = "Back to card view")
                }
                IconButton(onClick = onOpenFilters) {
                    Icon(Icons.Filled.Tune, contentDescription = "Sort and filter")
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
        ) {
            items(list, key = { "${it.type}-${it.id}" }) { entry ->
                GridTile(
                    entry = entry,
                    selected = selected.contains(entry.id),
                    onTap = {
                        if (selected.contains(entry.id)) selected.remove(entry.id) else selected.add(entry.id)
                    }
                )
            }
        }

        if (selected.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextButton(onClick = { selected.clear() }, modifier = Modifier.weight(1f)) {
                    Text("Clear")
                }
                Button(
                    onClick = {
                        val picked = list.filter { selected.contains(it.id) }
                        vm.queueMany(picked)
                        selected.clear()
                        onOpenReview()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Toss selected")
                }
            }
        }
    }
}

@Composable
private fun GridTile(entry: MediaEntry, selected: Boolean, onTap: () -> Unit) {
    Box(
        modifier = Modifier
            .padding(2.dp)
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onTap)
    ) {
        when (entry.type) {
            MediaType.AUDIO -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Audiotrack, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            MediaType.VIDEO -> {
                AsyncImage(entry.uri, entry.name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                Icon(
                    Icons.Filled.PlayCircle, null,
                    modifier = Modifier.align(Alignment.Center).size(30.dp),
                    tint = Color.White
                )
            }
            MediaType.PHOTO -> AsyncImage(entry.uri, entry.name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }

        if (selected) {
            Box(
                Modifier.fillMaxSize()
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.30f))
                    .border(3.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(22.dp)
            ) {
                Icon(Icons.Filled.Check, null, Modifier.padding(3.dp))
            }
        }
    }
}

@Composable
private fun ActionButtons(canUndo: Boolean, onToss: () -> Unit, onKeep: () -> Unit, onUndo: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilledIconButton(
            onClick = onToss,
            modifier = Modifier.size(60.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.error
            )
        ) {
            Icon(Icons.Filled.Close, contentDescription = "Toss", modifier = Modifier.size(28.dp))
        }
        FilledTonalIconButton(onClick = onUndo, enabled = canUndo, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Filled.Undo, contentDescription = "Undo last", modifier = Modifier.size(22.dp))
        }
        FilledIconButton(
            onClick = onKeep,
            modifier = Modifier.size(60.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(Icons.Filled.Favorite, contentDescription = "Keep", modifier = Modifier.size(28.dp))
        }
    }
}

@Composable
private fun CardFace(entry: MediaEntry, mode: MediaType, player: ExoPlayer) {
    Surface(
        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp)),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp
    ) {
        Box(Modifier.fillMaxSize()) {
            when (mode) {
                MediaType.PHOTO -> PhotoFace(entry)
                MediaType.VIDEO -> VideoFace(player)
                MediaType.AUDIO -> AudioFace(entry)
            }
            InfoChip(entry, Modifier.align(Alignment.BottomStart).padding(12.dp))
        }
    }
}

@Composable
private fun InfoChip(entry: MediaEntry, modifier: Modifier = Modifier) {
    val date = formatDate(entry.dateAddedSec)
    val label = if (date.isNotEmpty()) "${formatBytes(entry.sizeBytes)}  \u00b7  $date" else formatBytes(entry.sizeBytes)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black.copy(alpha = 0.45f))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(label, color = Color.White, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun PhotoFace(entry: MediaEntry) {
    var fullscreen by remember { mutableStateOf(false) }
    // Fit (not Crop) so wide photos show whole instead of being center-cropped.
    // Tap still opens a true full-screen view.
    AsyncImage(
        model = entry.uri,
        contentDescription = entry.name,
        contentScale = ContentScale.Fit,
        modifier = Modifier.fillMaxSize().clickable { fullscreen = true }
    )
    if (fullscreen) {
        Dialog(onDismissRequest = { fullscreen = false }) {
            Box(
                Modifier.fillMaxSize().background(Color.Black).clickable { fullscreen = false },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(entry.uri, entry.name, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
            }
        }
    }
}

@Composable
private fun VideoFace(player: ExoPlayer) {
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    this.player = player
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            update = { it.player = player }
        )
    }
}

@Composable
private fun AudioFace(entry: MediaEntry) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier.size(140.dp).clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Audiotrack, null, Modifier.size(72.dp), tint = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(20.dp))
        Text(entry.name, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, maxLines = 2)
        Spacer(Modifier.height(8.dp))
        Text(
            "Hit play below to give it a listen.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }
}

@Composable
private fun StatusStrip(
    position: Int,
    total: Int,
    queuedCount: Int,
    filtersActive: Boolean,
    gridActive: Boolean,
    onToggleGrid: () -> Unit,
    onOpenFilters: () -> Unit,
    onOpenReview: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "$position of $total",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (queuedCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.clickable(onClick = onOpenReview)
                    ) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.DeleteSweep, null, Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("$queuedCount to toss")
                        }
                    }
                    Spacer(Modifier.size(4.dp))
                }
                if (gridActive) {
                    FilledTonalIconButton(onClick = onToggleGrid) {
                        Icon(Icons.Filled.GridView, contentDescription = "Grid view")
                    }
                } else {
                    IconButton(onClick = onToggleGrid) {
                        Icon(Icons.Filled.GridView, contentDescription = "Grid view")
                    }
                }
                if (filtersActive) {
                    FilledTonalIconButton(onClick = onOpenFilters) {
                        Icon(Icons.Filled.Tune, contentDescription = "Sort and filter")
                    }
                } else {
                    IconButton(onClick = onOpenFilters) {
                        Icon(Icons.Filled.Tune, contentDescription = "Sort and filter")
                    }
                }
            }
        }
        LinearProgressIndicator(
            progress = { if (total > 0) position.toFloat() / total else 0f },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )
    }
}

@Composable
private fun AllCaughtUp(reviewed: Int, queued: Int, onOpenReview: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("That's the lot", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "You went through all $reviewed. " +
                if (queued > 0) "$queued are waiting in the toss pile." else "Nothing queued for deletion.",
            textAlign = TextAlign.Center
        )
        if (queued > 0) {
            Spacer(Modifier.height(20.dp))
            Button(onClick = onOpenReview) { Text("Review the toss pile") }
        }
    }
}

@Composable
private fun EmptyState(text: String, filtersActive: Boolean, onOpenFilters: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text, textAlign = TextAlign.Center)
        if (filtersActive) {
            Spacer(Modifier.height(16.dp))
            OutlinedButton(onClick = onOpenFilters) { Text("Adjust filters") }
        }
    }
}

@Composable
private fun PermissionPrompt(onRequestPermission: () -> Unit, onOpenGuide: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Sweep needs to see your files", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Text("It only reads what's stored on this phone so you can swipe through it. Nothing leaves the device.", textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onRequestPermission) { Text("Give access") }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onOpenGuide) { Text("It's not asking? Open the setup guide") }
    }
}

@Composable
private fun CenteredMessage(text: String) {
    Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(text, textAlign = TextAlign.Center)
    }
}
