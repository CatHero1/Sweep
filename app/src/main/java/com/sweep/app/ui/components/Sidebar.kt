package com.sweep.app.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sweep.app.data.MediaType

enum class SideDest { RECENTLY_TOSSED, STATS, GOOGLE_PHOTOS, SETTINGS }

@Composable
fun Sidebar(
    activeMode: MediaType,
    counts: Map<MediaType, Int?>,
    onPickMode: (MediaType) -> Unit,
    onPickDest: (SideDest) -> Unit
) {
    ModalDrawerSheet {
        Text(
            "Sweep",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(20.dp)
        )
        Text(
            "Swipe through your files. Left to toss, right to keep.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(Modifier.height(16.dp))

        ModeItem("Photos", Icons.Filled.Photo, MediaType.PHOTO, activeMode, counts, onPickMode)
        ModeItem("Videos", Icons.Filled.Videocam, MediaType.VIDEO, activeMode, counts, onPickMode)
        ModeItem("Audio", Icons.Filled.Audiotrack, MediaType.AUDIO, activeMode, counts, onPickMode)

        HorizontalDivider(Modifier.padding(vertical = 12.dp))

        NavigationDrawerItem(
            label = { Text("Recently tossed") },
            icon = { Icon(Icons.Filled.RestoreFromTrash, null) },
            selected = false,
            onClick = { onPickDest(SideDest.RECENTLY_TOSSED) },
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        NavigationDrawerItem(
            label = { Text("Your stats") },
            icon = { Icon(Icons.Filled.BarChart, null) },
            selected = false,
            onClick = { onPickDest(SideDest.STATS) },
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        NavigationDrawerItem(
            label = { Text("Google Photos sync") },
            icon = { Icon(Icons.Filled.CloudSync, null) },
            selected = false,
            onClick = { onPickDest(SideDest.GOOGLE_PHOTOS) },
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        NavigationDrawerItem(
            label = { Text("Settings & setup") },
            icon = { Icon(Icons.Filled.Settings, null) },
            selected = false,
            onClick = { onPickDest(SideDest.SETTINGS) },
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ModeItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    type: MediaType,
    activeMode: MediaType,
    counts: Map<MediaType, Int?>,
    onPick: (MediaType) -> Unit
) {
    val count = counts[type]
    NavigationDrawerItem(
        label = { Text(if (count != null) "$label  \u00b7  $count" else label) },
        icon = { Icon(icon, null) },
        selected = activeMode == type,
        onClick = { onPick(type) },
        modifier = Modifier.padding(horizontal = 12.dp)
    )
}
