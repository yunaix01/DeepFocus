package com.deepfocus.app.ui.screens.tabs

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.deepfocus.app.data.PreferencesManager
import com.deepfocus.app.ui.theme.Accent
import com.deepfocus.app.ui.theme.Background
import com.deepfocus.app.ui.theme.CardBackgroundSolid
import com.deepfocus.app.ui.theme.Error
import com.deepfocus.app.ui.theme.Success
import com.deepfocus.app.ui.theme.TextPrimary
import com.deepfocus.app.ui.theme.TextSecondary
import com.deepfocus.app.ui.theme.Warning
import com.deepfocus.app.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun BlockAppsScreen() {
    val context = LocalContext.current
    val viewModel: MainViewModel = viewModel()
    val scope = rememberCoroutineScope()
    val prefsManager = remember { PreferencesManager(context) }

    val installedApps by viewModel.installedApps.collectAsState()
    val blockedApps by viewModel.blockedApps.collectAsState()
    val isPro by viewModel.isPro.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var showUpgradeDialog by remember { mutableStateOf(false) }

    val filteredApps = installedApps.filter {
        it.appName.contains(searchQuery, ignoreCase = true) ||
                it.packageName.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(16.dp)
    ) {
        // Header
        Text(
            text = "Block Apps",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search apps", color = TextSecondary) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = TextSecondary
                )
            },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Accent,
                unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedContainerColor = CardBackgroundSolid,
                unfocusedContainerColor = CardBackgroundSolid
            ),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Block All / Unblock All buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    if (!isPro && filteredApps.size > PreferencesManager.MAX_FREE_BLOCKS) {
                        showUpgradeDialog = true
                    } else {
                        scope.launch {
                            prefsManager.setBlockedApps(filteredApps.map { it.packageName }.toSet())
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Block All")
            }
            OutlinedButton(
                onClick = {
                    scope.launch {
                        prefsManager.setBlockedApps(emptySet())
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Unblock All")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Free limit indicator
        if (!isPro) {
            Text(
                text = "${blockedApps.size}/${PreferencesManager.MAX_FREE_BLOCKS} free blocks used",
                style = MaterialTheme.typography.bodySmall,
                color = if (blockedApps.size >= PreferencesManager.MAX_FREE_BLOCKS) Warning else TextSecondary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        // Apps list
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredApps) { app ->
                val isBlocked = blockedApps.contains(app.packageName)
                AppItem(
                    appName = app.appName,
                    packageName = app.packageName,
                    isBlocked = isBlocked,
                    onToggle = {
                        if (!isBlocked && !isPro && blockedApps.size >= PreferencesManager.MAX_FREE_BLOCKS) {
                            showUpgradeDialog = true
                        } else {
                            viewModel.toggleBlockedApp(app.packageName)
                        }
                    }
                )
            }
        }
    }

    if (showUpgradeDialog) {
        AlertDialog(
            onDismissRequest = { showUpgradeDialog = false },
            title = { Text("Upgrade to Pro", color = TextPrimary) },
            text = {
                Text(
                    "Free users can only block up to ${PreferencesManager.MAX_FREE_BLOCKS} apps. Upgrade to Pro for unlimited blocking.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showUpgradeDialog = false }) {
                    Text("Upgrade", color = Accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUpgradeDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = CardBackgroundSolid
        )
    }
}

@Composable
fun AppItem(
    appName: String,
    packageName: String,
    isBlocked: Boolean,
    onToggle: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isBlocked) Error.copy(alpha = 0.15f) else CardBackgroundSolid
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                // App icon placeholder
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isBlocked) Error.copy(alpha = 0.3f) else Accent.copy(alpha = 0.2f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = appName.first().toString(),
                        color = if (isBlocked) Error else Accent,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Column {
                    Text(
                        text = appName,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = packageName,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            IconButton(onClick = onToggle) {
                Icon(
                    imageVector = if (isBlocked) Icons.Default.Block else Icons.Default.CheckCircle,
                    contentDescription = if (isBlocked) "Blocked" else "Allowed",
                    tint = if (isBlocked) Error else Success
                )
            }
        }
    }
}