package com.deepfocus.app.ui.screens.tabs

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.deepfocus.app.data.PreferencesManager
import com.deepfocus.app.receiver.BootReceiver
import com.deepfocus.app.ui.theme.Accent
import com.deepfocus.app.ui.theme.Background
import com.deepfocus.app.ui.theme.CardBackgroundSolid
import com.deepfocus.app.ui.theme.Success
import com.deepfocus.app.ui.theme.TextPrimary
import com.deepfocus.app.ui.theme.TextSecondary
import com.deepfocus.app.ui.theme.Warning
import com.deepfocus.app.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val viewModel: MainViewModel = viewModel()
    val scope = rememberCoroutineScope()
    val prefsManager = remember { PreferencesManager(context) }

    val appBlockingEnabled by viewModel.appBlockingEnabled.collectAsState()
    val simpleModeEnabled by viewModel.simpleModeEnabled.collectAsState()
    val blockedApps by viewModel.blockedApps.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val isPro by viewModel.isPro.collectAsState()

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Good Evening!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Ready to focus?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            IconButton(onClick = { /* TODO: Settings */ }) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Stats cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = "Today's Focus",
                value = "${tasks.count { !it.isCompleted }} tasks",
                icon = Icons.Default.Timer,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Streak",
                value = "7 Days",
                icon = Icons.Default.LocalFireDepartment,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Productivity",
                value = "78%",
                icon = Icons.Default.TrendingUp,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Quick Controls
        Text(
            text = "Quick Controls",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Block Apps toggle
        ControlCard(
            title = "Block Apps",
            subtitle = "${blockedApps.size} apps blocked",
            icon = Icons.Default.Block,
            checked = appBlockingEnabled,
            onCheckedChange = { enabled ->
                if (enabled && !Settings.canDrawOverlays(context)) {
                    // Show permission dialog
                }
                viewModel.setAppBlockingEnabled(enabled)
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Simple Phone Mode toggle
        ControlCard(
            title = "Simple Phone Mode",
            subtitle = "Only essential apps",
            icon = Icons.Default.Phone,
            checked = simpleModeEnabled,
            onCheckedChange = { enabled ->
                if (enabled && !Settings.canDrawOverlays(context)) {
                    // Show permission dialog
                }
                viewModel.setSimpleMode(enabled)
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Focus Sessions
        ControlCard(
            title = "Focus Sessions",
            subtitle = "Pomodoro timer",
            icon = Icons.Default.Timer,
            checked = false,
            onCheckedChange = { /* TODO */ }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Daily Reminder
        ControlCard(
            title = "Daily Reminder",
            subtitle = "Morning focus check",
            icon = Icons.Default.Notifications,
            checked = false,
            onCheckedChange = { /* TODO */ }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Permissions banner
        if (!Settings.canDrawOverlays(context)) {
            PermissionBanner(
                onFixNow = {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:${context.packageName}")
                    )
                    context.startActivity(intent)
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Ad Banner Space
        if (!isPro) {
            AdBannerSpace()
        }
    }
}

@Composable
fun StatCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(CardBackgroundSolid)
            .padding(16.dp)
    ) {
        Column {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Accent,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun ControlCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardBackgroundSolid)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Accent.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Accent,
                    checkedTrackColor = Accent.copy(alpha = 0.5f)
                )
            )
        }
    }
}

@Composable
fun PermissionBanner(onFixNow: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Warning.copy(alpha = 0.15f))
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
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = Warning
                )
                Column {
                    Text(
                        text = "Permissions Needed",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Enable permissions to block distractions",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            Button(
                onClick = onFixNow,
                colors = ButtonDefaults.buttonColors(containerColor = Warning),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Fix Now", color = Color.Black)
            }
        }
    }
}

@Composable
fun AdBannerSpace() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.05f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Ad Banner Space",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}