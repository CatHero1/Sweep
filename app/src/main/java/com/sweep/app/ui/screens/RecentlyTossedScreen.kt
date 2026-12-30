package com.sweep.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.sweep.app.SweepViewModel
import com.sweep.app.data.MediaEntry
import com.sweep.app.data.MediaType
import com.sweep.app.ui.formatBytes

@Composable
fun RecentlyTossedScreen(
    vm: SweepViewModel,
    onRestore: (List<MediaEntry>) -> Unit,
    onDeleteForever: (List<MediaEntry>) -> Unit
) {
    LaunchedEffect(Unit) { vm.loadTrash() }
    var confirmDeleteAll by remember { mutableStateOf(false) }

    if (vm.trashed.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
            Text(
                if (vm.trashSupported)
                    "Nothing in here. Files you send off from the toss pile land here first, so you can bring them back before deleting for good."
                else
                    "This phone has no recycle bin (Android 10 or older), so tossed files are removed straight away.",
                textAlign = TextAlign.Center
            )
        }
        return
    }

    Column(Modifier.fillMaxSize()) {
        // Prominent "these are still on your phone" banner.
        Card(
            Modifier.fillMaxWidth().padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    "Still on your phone",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "${vm.trashed.size} files are in the bin, still taking up about ${formatBytes(vm.trashedBytes)}. They only free up space once you delete them for good.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { confirmDeleteAll = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete all ${vm.trashed.size} now", color = Color.White)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "If files keep landing back here after you delete them, they're backed up to Google Photos and can't be removed from the phone while backup is on. Delete those inside the Google Photos app, or turn off backup first.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        LazyColumn(Modifier.weight(1f).padding(horizontal = 16.dp)) {
            items(vm.trashed, key = { "${it.type}-${it.id}" }) { entry ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(52.dp).clip(RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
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
                        IconButton(onClick = { onRestore(listOf(entry)) }) {
                            Icon(Icons.Filled.Restore, contentDescription = "Restore")
                        }
                        IconButton(onClick = { onDeleteForever(listOf(entry)) }) {
                            Icon(Icons.Filled.DeleteForever, contentDescription = "Delete forever")
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(80.dp)) }
        }

        OutlinedButton(
            onClick = { onRestore(vm.trashed.toList()) },
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Text("Restore all")
        }
    }

    if (confirmDeleteAll) {
        AlertDialog(
            onDismissRequest = { confirmDeleteAll = false },
            title = { Text("Delete everything in the bin?") },
            text = { Text("This permanently removes all ${vm.trashed.size} files from your phone. Android will ask you to confirm once more. This can't be undone.") },
            confirmButton = {
                TextButton(onClick = { confirmDeleteAll = false; onDeleteForever(vm.trashed.toList()) }) {
                    Text("Delete all")
                }
            },
            dismissButton = { TextButton(onClick = { confirmDeleteAll = false }) { Text("Cancel") } }
        )
    }
}
