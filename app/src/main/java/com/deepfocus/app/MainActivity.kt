package com.deepfocus.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.deepfocus.app.ui.screens.auth.SignInScreen
import com.deepfocus.app.ui.screens.auth.SignUpScreen
import com.deepfocus.app.ui.screens.auth.SocialSignInScreen
import com.deepfocus.app.ui.screens.main.MainScreen
import com.deepfocus.app.ui.screens.onboarding.DiscountScreen
import com.deepfocus.app.ui.screens.onboarding.SetupSuccessScreen
import com.deepfocus.app.ui.screens.onboarding.WelcomeScreen
import com.deepfocus.app.ui.screens.permissions.AccessibilitySetupScreen
import com.deepfocus.app.ui.screens.permissions.DisplayOverAppsScreen
import com.deepfocus.app.ui.screens.permissions.NotificationPermissionScreen
import com.deepfocus.app.ui.screens.pro.ProUpgradeScreen
import com.deepfocus.app.ui.screens.settings.SettingsScreen
import com.deepfocus.app.ui.theme.DeepFocusTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            DeepFocusTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavHost(navController = navController, startDestination = "sign_in") {
                        composable("sign_in") { SignInScreen(navController) }
                        composable("sign_up") { SignUpScreen(navController) }
                        composable("social_sign_in") { SocialSignInScreen(navController) }
                        composable("welcome") { WelcomeScreen(navController) }
                        composable("notification_permission") { NotificationPermissionScreen(navController) }
                        composable("discount") { DiscountScreen(navController) }
                        composable("main") { MainScreen() }
                        composable("settings") { SettingsScreen(navController) }
                        composable("pro_upgrade") { ProUpgradeScreen(navController) }
                        composable("display_over_apps") { DisplayOverAppsScreen(navController) }
                        composable("accessibility_setup") { AccessibilitySetupScreen(navController) }
                        composable("setup_success") { SetupSuccessScreen(navController) }
                    }
                }
            }
        }
    }
}