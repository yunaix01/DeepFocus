package com.deepfocus.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.deepfocus.app.viewmodel.MainViewModel

@Composable
fun SimpleModeScreen(viewModel: MainViewModel) {
    val simpleModeEnabled by viewModel.simpleModeEnabled.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(text = "Simple Mode", style = MaterialTheme.typography.headlineLarge)

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(text = "What is Simple Mode?", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "When enabled, only essential apps are allowed:\n\n" +
                            "• Phone & Dialer\n• Messages\n• Camera\n• Calculator\n• Clock/Alarm\n\n" +
                            "All other apps will be blocked to reduce distractions.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (simpleModeEnabled) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (simpleModeEnabled) "Active" else "Inactive",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(text = "Toggle Simple Mode", style = MaterialTheme.typography.bodyMedium)
                }
                Switch(checked = simpleModeEnabled, onCheckedChange = { viewModel.setSimpleMode(it) })
            }
        }

        if (simpleModeEnabled) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "✅ Simple Mode is active. Only essential apps will work.",
                    modifier = Modifier.padding(16.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}