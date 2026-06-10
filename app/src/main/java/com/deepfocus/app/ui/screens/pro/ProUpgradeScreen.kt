package com.deepfocus.app.ui.screens.pro

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.deepfocus.app.ui.theme.Accent
import com.deepfocus.app.ui.theme.Background
import com.deepfocus.app.ui.theme.CardBackgroundSolid
import com.deepfocus.app.ui.theme.Success
import com.deepfocus.app.ui.theme.TextPrimary
import com.deepfocus.app.ui.theme.TextSecondary

@Composable
fun ProUpgradeScreen(navController: NavController) {
    var isYearly by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Header
        Text(
            text = "Deep Focus Pro",
            style = MaterialTheme.typography.displayLarge,
            color = TextPrimary,
            fontSize = 28.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Unlock your best focus",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Monthly/Yearly toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CardBackgroundSolid)
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (!isYearly) Accent else Color.Transparent)
                    .clickable { isYearly = false }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Monthly",
                    color = if (!isYearly) Color.White else TextSecondary,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isYearly) Accent else Color.Transparent)
                    .clickable { isYearly = true }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Yearly (Save 40%)",
                    color = if (isYearly) Color.White else TextSecondary,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Feature comparison
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(CardBackgroundSolid)
                .padding(16.dp)
        ) {
            Column {
                // Header row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Features", style = MaterialTheme.typography.titleMedium, color = TextSecondary)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(32.dp)
                    ) {
                        Text("Free", style = MaterialTheme.typography.titleMedium, color = TextSecondary)
                        Text("Pro", style = MaterialTheme.typography.titleMedium, color = Accent)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = Color.White.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(8.dp))

                FeatureRow("Unlimited App Blocking", false, true)
                FeatureRow("Detailed Analytics", false, true)
                FeatureRow("Focus Reminders", true, true)
                FeatureRow("No Ads", false, true)
                FeatureRow("Priority Support", false, true)
                FeatureRow("Custom Themes", false, true)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Price
        Text(
            text = if (isYearly) "$29.99 / year" else "$3.99 / month",
            style = MaterialTheme.typography.displayMedium,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        if (isYearly) {
            Text(
                text = "Save 40% with yearly billing",
                style = MaterialTheme.typography.bodySmall,
                color = Success,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Get Pro button
        Button(
            onClick = {
                // TODO: Initiate billing flow
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Accent),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                "Get Pro Access",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Restore purchases
        TextButton(
            onClick = { /* TODO: Restore purchases */ },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "Restore Purchases",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun FeatureRow(feature: String, free: Boolean, pro: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = feature,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(48.dp)
        ) {
            Icon(
                imageVector = if (free) Icons.Default.Check else Icons.Default.Close,
                contentDescription = null,
                tint = if (free) Success else Color(0xFFEF4444),
                modifier = Modifier.size(20.dp)
            )
            Icon(
                imageVector = if (pro) Icons.Default.Check else Icons.Default.Close,
                contentDescription = null,
                tint = if (pro) Success else Color(0xFFEF4444),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}