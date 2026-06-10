package com.deepfocus.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "deepfocus_prefs")

class PreferencesManager(private val context: Context) {
    private val gson = Gson()

    companion object {
        // Onboarding
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
        val LAST_DISCOUNT_SHOW = longPreferencesKey("last_discount_show")

        // Auth
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_NAME = stringPreferencesKey("user_name")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")

        // Features
        val BLOCKED_APPS = stringPreferencesKey("blocked_apps")
        val TASKS = stringPreferencesKey("tasks")
        val SIMPLE_MODE = booleanPreferencesKey("simple_mode")
        val APP_BLOCKING_ENABLED = booleanPreferencesKey("app_blocking_enabled")
        val ALLOWED_SIMPLE_APPS = stringPreferencesKey("allowed_simple_apps")

        // Pro
        val IS_PRO = booleanPreferencesKey("is_pro")
        val THEME = stringPreferencesKey("theme")

        // Bypass
        val BYPASS_UNTIL = longPreferencesKey("bypass_until")

        // Limits
        val MAX_FREE_BLOCKS = 5
    }

    // Onboarding
    val hasCompletedOnboarding: Flow<Boolean> = context.dataStore.data.map { it[HAS_COMPLETED_ONBOARDING] ?: false }
    val shouldShowDiscount: Flow<Boolean> = context.dataStore.data.map { prefs ->
        if (prefs[HAS_COMPLETED_ONBOARDING] != true) return@map false
        val lastShow = prefs[LAST_DISCOUNT_SHOW] ?: 0L
        val hoursSince = TimeUnit.MILLISECONDS.toHours(System.currentTimeMillis() - lastShow)
        hoursSince >= 24
    }

    // Auth
    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { it[IS_LOGGED_IN] ?: false }
    val userEmail: Flow<String> = context.dataStore.data.map { it[USER_EMAIL] ?: "" }
    val userName: Flow<String> = context.dataStore.data.map { it[USER_NAME] ?: "" }

    // Features
    val blockedApps: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        val json = prefs[BLOCKED_APPS] ?: "[]"
        val type = object : TypeToken<Set<String>>() {}.type
        gson.fromJson(json, type) ?: emptySet()
    }

    val tasks: Flow<List<Task>> = context.dataStore.data.map { prefs ->
        val json = prefs[TASKS] ?: "[]"
        val type = object : TypeToken<List<Task>>() {}.type
        gson.fromJson(json, type) ?: emptyList()
    }

    val simpleModeEnabled: Flow<Boolean> = context.dataStore.data.map { it[SIMPLE_MODE] ?: false }
    val appBlockingEnabled: Flow<Boolean> = context.dataStore.data.map { it[APP_BLOCKING_ENABLED] ?: false }

    val allowedSimpleApps: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        val default = "[\"com.android.dialer\",\"com.google.android.dialer\",\"com.android.messaging\",\"com.google.android.apps.messaging\",\"com.android.camera\",\"com.google.android.camera\",\"com.android.calculator2\",\"com.google.android.calculator\",\"com.android.deskclock\",\"com.google.android.deskclock\",\"com.google.android.apps.nexuslauncher\",\"com.sec.android.app.launcher\",\"com.android.launcher\",\"com.android.systemui\",\"com.android.settings\",\"com.google.android.settings\",\"com.samsung.android.dialer\",\"com.samsung.android.messaging\",\"com.samsung.android.app.clockpackage\",\"com.huawei.android.launcher\",\"com.miui.home\",\"com.oppo.launcher\",\"com.vivo.launcher\",\"com.oneplus.launcher\",\"com.microsoft.launcher\",\"com.teslacoilsw.launcher\",\"com.actiondash.playstore\",\"com.google.android.apps.wellbeing\"]"
        val json = prefs[ALLOWED_SIMPLE_APPS] ?: default
        val type = object : TypeToken<Set<String>>() {}.type
        gson.fromJson(json, type) ?: emptySet()
    }

    // Pro
    val isPro: Flow<Boolean> = context.dataStore.data.map { it[IS_PRO] ?: false }
    val theme: Flow<String> = context.dataStore.data.map { it[THEME] ?: "dark" }

    // Bypass
    val bypassUntil: Flow<Long> = context.dataStore.data.map { it[BYPASS_UNTIL] ?: 0L }
    val isBypassActive: Flow<Boolean> = bypassUntil.map { it > System.currentTimeMillis() }

    suspend fun setOnboardingComplete() {
        context.dataStore.edit { it[HAS_COMPLETED_ONBOARDING] = true }
    }

    suspend fun setDiscountShown() {
        context.dataStore.edit { it[LAST_DISCOUNT_SHOW] = System.currentTimeMillis() }
    }

    suspend fun login(email: String, name: String) {
        context.dataStore.edit {
            it[USER_EMAIL] = email
            it[USER_NAME] = name
            it[IS_LOGGED_IN] = true
        }
    }

    suspend fun logout() {
        context.dataStore.edit {
            it[IS_LOGGED_IN] = false
            it[USER_EMAIL] = ""
            it[USER_NAME] = ""
        }
    }

    suspend fun setBlockedApps(apps: Set<String>) {
        context.dataStore.edit { it[BLOCKED_APPS] = gson.toJson(apps) }
    }

    suspend fun setTasks(tasks: List<Task>) {
        context.dataStore.edit { it[TASKS] = gson.toJson(tasks) }
    }

    suspend fun setSimpleMode(enabled: Boolean) {
        context.dataStore.edit { it[SIMPLE_MODE] = enabled }
    }

    suspend fun setAppBlockingEnabled(enabled: Boolean) {
        context.dataStore.edit { it[APP_BLOCKING_ENABLED] = enabled }
    }

    suspend fun setPro(isPro: Boolean) {
        context.dataStore.edit { it[IS_PRO] = isPro }
    }

    suspend fun setTheme(theme: String) {
        context.dataStore.edit { it[THEME] = theme }
    }

    suspend fun setBypass(minutes: Int) {
        context.dataStore.edit { it[BYPASS_UNTIL] = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(minutes.toLong()) }
    }

    suspend fun clearBypass() {
        context.dataStore.edit { it[BYPASS_UNTIL] = 0L }
    }
}

data class Task(
    val id: String,
    val title: String,
    val time: String,
    val isCompleted: Boolean = false
)