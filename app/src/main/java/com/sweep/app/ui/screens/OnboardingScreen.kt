package com.sweep.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun OnboardingScreen(
    onGrantAccess: () -> Unit,
    onOpenGuide: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Sweep", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "A quick way to clear out photos, videos, and audio you don't need.",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(24.dp))

        Bullet("Swipe left to toss a file, right to keep it.")
        Bullet("Nothing gets deleted right away. Tossed files sit in a pile you review first.")
        Bullet("When you're ready, delete the whole pile in one go.")
        Bullet("Everything stays on your phone. No accounts, no uploads.")

        Spacer(Modifier.height(32.dp))
        Button(onClick = onGrantAccess, modifier = Modifier.fillMaxWidth()) {
            Text("Give access and start")
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onOpenGuide, modifier = Modifier.fillMaxWidth()) {
            Text("Trouble with permissions? Open the setup guide")
        }
    }
}

@Composable
private fun Bullet(text: String) {
    Row(text)
}

@Composable
private fun Row(text: String) {
    androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text("\u2022  ", style = MaterialTheme.typography.bodyLarge)
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}
