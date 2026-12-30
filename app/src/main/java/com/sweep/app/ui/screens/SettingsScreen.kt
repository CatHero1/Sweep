package com.sweep.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sweep.app.SweepViewModel

@Composable
fun SettingsScreen(
    vm: SweepViewModel,
    onOpenGuide: () -> Unit,
    onReplayOnboarding: () -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(20.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Dark mode", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Charcoal background, light text. Easier on the eyes at night.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
            Switch(checked = vm.isDark, onCheckedChange = { vm.toggleDark() })
        }

        HorizontalDivider(Modifier.padding(vertical = 12.dp))

        SettingRow(
            title = "Full file access guide",
            subtitle = "Step-by-step for Samsung and other Android phones.",
            onClick = onOpenGuide
        )
        SettingRow(
            title = "Show the intro again",
            subtitle = "Replay the quick how-it-works walkthrough.",
            onClick = onReplayOnboarding
        )

        HorizontalDivider(Modifier.padding(vertical = 12.dp))
        Text(
            "Sweep only touches files on this phone. It can't reach into cloud libraries.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )
    }
}

@Composable
private fun SettingRow(title: String, subtitle: String, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 12.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(
            subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )
    }
}
