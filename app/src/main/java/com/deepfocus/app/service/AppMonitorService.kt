package com.deepfocus.app.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.deepfocus.app.BlockerActivity
import com.deepfocus.app.data.PreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AppMonitorService : AccessibilityService() {
    private lateinit var prefsManager: PreferencesManager
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var lastPackage = ""

    override fun onServiceConnected() {
        super.onServiceConnected()
        prefsManager = PreferencesManager(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString() ?: return
            if (packageName == lastPackage) return
            lastPackage = packageName

            serviceScope.launch {
                checkAndBlock(packageName)
            }
        }
    }

    private suspend fun checkAndBlock(packageName: String) {
        if (packageName == "com.deepfocus.app") return
        if (packageName == "com.android.systemui") return

        // Check bypass
        val bypassActive = prefsManager.isBypassActive.first()
        if (bypassActive) return

        val blockingEnabled = prefsManager.appBlockingEnabled.first()
        val simpleMode = prefsManager.simpleModeEnabled.first()
        val blockedApps = prefsManager.blockedApps.first()
        val allowedApps = prefsManager.allowedSimpleApps.first()

        when {
            simpleMode -> {
                if (packageName !in allowedApps) {
                    showBlocker(packageName, true)
                }
            }
            blockingEnabled -> {
                if (packageName in blockedApps) {
                    showBlocker(packageName, false)
                }
            }
        }
    }

    private fun showBlocker(packageName: String, isSimpleMode: Boolean) {
        val intent = Intent(this, BlockerActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("blocked_package", packageName)
            putExtra("is_simple_mode", isSimpleMode)
        }
        startActivity(intent)
    }

    override fun onInterrupt() {}
}