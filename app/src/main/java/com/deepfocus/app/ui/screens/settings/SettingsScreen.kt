package com.deepfocus.app.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.deepfocus.app.data.PreferencesManager
import com.deepfocus.app.ui.theme.Accent
import com.deepfocus.app.ui.theme.Background
import com.deepfocus.app.ui.theme.CardBackgroundSolid
import com.deepfocus.app.ui.theme.Success
import com.deepfocus.app.ui.theme.TextPrimary
import com.deepfocus.app.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefsManager = remember { PreferencesManager(context) }

    val theme by prefsManager.theme.collectAsState(initial = "dark")
    val isPro by prefsManager.isPro.collectAsState(initial = false)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary
                )
            }
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.size(48.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Theme
        SettingsItem(
            icon = Icons.Default.Palette,
            title = "Theme",
            subtitle = theme.replaceFirstChar { it.uppercase() },
            onClick = { /* TODO: Theme picker dialog */ }
        )

        SettingsItem(
            icon = Icons.Default.Person,
            title = "Account",
            subtitle = "Manage your account",
            onClick = { }
        )

        SettingsItem(
            icon = Icons.Default.Tune,
            title = "Focus Preferences",
            subtitle = "Customize your focus sessions",
            onClick = { }
        )

        SettingsItem(
            icon = Icons.Default.Block,
            title = "Blocker Settings",
            subtitle = "Configure app blocking",
            onClick = { }
        )

        SettingsItem(
            icon = Icons.Default.Notifications,
            title = "Notifications",
            subtitle = "Reminder settings",
            onClick = { }
        )

        if (!isPro) {
            Spacer(modifier = Modifier.height(8.dp))
            // Upgrade banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Accent.copy(alpha = 0.2f))
                    .clickable { navController.navigate("pro_upgrade") }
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
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Accent
                        )
                        Column {
                            Text(
                                text = "Upgrade to Pro",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Unlock all features",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = TextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        SettingsItem(
            icon = Icons.Default.Help,
            title = "Help & Support",
            subtitle = "Get assistance",
            onClick = { }
        )

        SettingsItem(
            icon = Icons.Default.Info,
            title = "About Deep Focus",
            subtitle = "Version 1.0",
            onClick = { }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Logout
        Button(
            onClick = {
                scope.launch {
                    prefsManager.logout()
                    navController.navigate("sign_in") {
                        popUpTo("main") { inclusive = true }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFEF4444).copy(alpha = 0.2f)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                "Log Out",
                color = Color(0xFFEF4444)
            )
        }
    }
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardBackgroundSolid)
            .clickable(onClick = onClick)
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
            Icon(
                imageVector = Icons.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = TextSecondary
            )
        }
    }
    Spacer(modifier = Modifier.height(8.dp))
}