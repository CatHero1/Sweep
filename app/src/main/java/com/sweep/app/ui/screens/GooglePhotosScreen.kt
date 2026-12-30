package com.sweep.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun GooglePhotosScreen(onGoToPhotos: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)
    ) {
        Text("Google Photos", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("The short version", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Sweep only works with files stored on this phone. It can't reach into your Google Photos cloud, and no other outside app can either. So if most of your library lives in the cloud (only a few hundred photos are actually on the phone), you've got two options: pull the cloud photos down here to swipe through them, or clear them straight from the cloud in the Google Photos app.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("Download a batch to swipe here", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Steps(
            listOf(
                "Open the Google Photos app.",
                "Press and hold one photo, then tap the others you want (or a whole day's header to grab the lot).",
                "Tap the three-dot menu, top right.",
                "Tap \"Download\" (it may say \"Save to device\"). If you don't see it, the photos are already on this phone.",
                "Come back to Sweep, open Photos, and swipe through them."
            )
        )

        Spacer(Modifier.height(20.dp))
        Text("Pull your whole library down at once", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Text(
            "For everything in one go, use Google Takeout. Heads up: a full library can be many gigabytes, so do this on Wi-Fi with plenty of free space.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f)
        )
        Spacer(Modifier.height(8.dp))
        Steps(
            listOf(
                "In a browser, go to takeout.google.com and sign in.",
                "Tap \"Deselect all\", then scroll down and pick only \"Google Photos\".",
                "Choose your albums (or leave it as all), then tap \"Next step\".",
                "Pick a file type and size, then \"Create export\".",
                "Google emails you a download link when it's ready. Download it, unzip, and let the photos land in your gallery.",
                "Open Photos here and start swiping."
            )
        )

        Spacer(Modifier.height(20.dp))
        Text("Deleting from the cloud", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Text(
            "Tossing a photo in Sweep removes the copy on your phone. It does not remove the cloud copy, and if backup is on, the cloud version can even sync a fresh copy back down later. To actually free up Google storage:",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(8.dp))
        Steps(
            listOf(
                "Open the Google Photos app.",
                "Select the photos you want gone (press and hold, then tap more).",
                "Tap the trash icon to move them to the Google Photos bin.",
                "Open the bin (Library, then Trash) and tap \"Empty trash\" to delete for good.",
                "Cloud storage frees up once that bin is emptied."
            )
        )

        Spacer(Modifier.height(24.dp))
        OutlinedButton(onClick = onGoToPhotos, modifier = Modifier.fillMaxWidth()) {
            Text("Go to local photos")
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun Steps(steps: List<String>) {
    Column {
        steps.forEachIndexed { i, s ->
            Text("${i + 1}.  $s", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(vertical = 5.dp))
        }
    }
}
