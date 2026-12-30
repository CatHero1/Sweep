package com.sweep.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.sweep.app.SweepViewModel
import com.sweep.app.data.MediaEntry
import com.sweep.app.data.MediaType
import com.sweep.app.ui.formatBytes

@Composable
fun ReviewScreen(vm: SweepViewModel, onConfirm: () -> Unit) {
    var confirming by remember { mutableStateOf(false) }
    var preview by remember { mutableStateOf<MediaEntry?>(null) }
    val toBin = vm.trashSupported

    if (vm.queued.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
            Text("Nothing in the toss pile. Swipe some files left first.")
        }
        return
    }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(20.dp)) {
            Text("${vm.queued.size} files ready to go", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                if (toBin)
                    "That's about ${formatBytes(vm.queuedBytes)}. These move to Recently Tossed, where you can bring any back for around 30 days. Tap a photo to see it full screen first."
                else
                    "That's about ${formatBytes(vm.queuedBytes)}. This phone has no recycle bin, so they'll be removed for good. Tap a photo to see it full screen first.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
        }

        LazyColumn(Modifier.weight(1f).padding(horizontal = 16.dp)) {
            items(vm.queued, key = { "${it.type}-${it.id}" }) { entry ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(52.dp).clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = entry.type != MediaType.AUDIO) { preview = entry },
                            contentAlignment = Alignment.Center
                        ) {
                            if (entry.type == MediaType.AUDIO) {
                                Icon(Icons.Filled.Audiotrack, null)
                            } else {
                                AsyncImage(entry.uri, entry.name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                            }
                        }
                        Spacer(Modifier.size(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(entry.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                formatBytes(entry.sizeBytes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                        IconButton(onClick = { vm.removeFromQueue(entry) }) {
                            Icon(Icons.Filled.Close, contentDescription = "Keep this one")
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(90.dp)) }
        }

        Button(
            onClick = { confirming = true },
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
            Text(
                if (toBin) "Move these ${vm.queued.size} to the bin" else "Delete these ${vm.queued.size} for good",
                color = Color.White
            )
        }
    }

    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text(if (toBin) "Move to the bin?" else "Delete for real?") },
            text = {
                Text(
                    if (toBin)
                        "This sends ${vm.queued.size} files to Recently Tossed. Android will ask you to confirm once more. You can restore them from there later."
                    else
                        "This removes ${vm.queued.size} files from your phone for good. Android will ask you to confirm once more."
                )
            },
            confirmButton = {
                TextButton(onClick = { confirming = false; onConfirm() }) {
                    Text(if (toBin) "Yes, move them" else "Yes, delete")
                }
            },
            dismissButton = { TextButton(onClick = { confirming = false }) { Text("Not yet") } }
        )
    }

    val previewEntry = preview
    if (previewEntry != null) {
        Dialog(onDismissRequest = { preview = null }) {
            Box(
                Modifier.fillMaxSize().background(Color.Black).clickable { preview = null },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    previewEntry.uri,
                    previewEntry.name,
                    Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}
