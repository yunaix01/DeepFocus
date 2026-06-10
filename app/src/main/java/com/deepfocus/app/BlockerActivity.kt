package com.deepfocus.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deepfocus.app.ui.theme.DeepFocusTheme
import kotlin.random.Random

class BlockerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val isSimpleMode = intent.getBooleanExtra("is_simple_mode", false)

        setContent {
            DeepFocusTheme {
                BlockerScreen(
                    isSimpleMode = isSimpleMode,
                    onGoHome = {
                        goHome()
                        finish()
                    },
                    onWatchAd = {
                        // TODO: Load and show reward ad
                        // After ad completion, set 15-min bypass
                        finish()
                    }
                )
            }
        }
    }

    private fun goHome() {
        startActivity(Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        })
    }

    @Deprecated("Deprecated in Java")
    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        goHome()
        finish()
    }
}

@Composable
fun BlockerScreen(
    isSimpleMode: Boolean,
    onGoHome: () -> Unit,
    onWatchAd: () -> Unit
) {
    val quotes = remember {
        listOf(
            "Discipline today leads to freedom tomorrow.",
            "Focus on being productive instead of busy.",
            "The successful warrior is the average man, with laser-like focus.",
            "Starve your distractions, feed your focus.",
            "What you stay focused on will grow.",
            "Your future is created by what you do today, not tomorrow.",
            "Don't watch the clock; do what it does. Keep going.",
            "Success is the sum of small efforts, repeated day in and day out."
        )
    }
    val randomQuote = remember { quotes[Random.nextInt(quotes.size)] }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E0E10))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(32.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Quote marks
            Text(
                text = "\"",
                style = MaterialTheme.typography.displayLarge,
                color = Color(0xFF1D5D8B),
                fontSize = 64.sp
            )

            Text(
                text = randomQuote,
                style = MaterialTheme.typography.headlineSmall,
                color = Color(0xFFF4F4F5),
                textAlign = TextAlign.Center,
                lineHeight = 28.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Status text
            Text(
                text = if (isSimpleMode) "Simple Phone Mode is active"
                else "This app is blocked to help you stay focused.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFA1A1AA),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Go Home button
            Button(
                onClick = onGoHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D5D8B)),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    "Go Home",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }

            // Reward ad button (only for blocked apps, not simple mode)
            if (!isSimpleMode) {
                OutlinedButton(
                    onClick = onWatchAd,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFA1A1AA)
                    ),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color(0xFFF59E0B)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Watch an ad to unlock for 15 min",
                        color = Color(0xFFF4F4F5)
                    )
                }
            }
        }
    }
}