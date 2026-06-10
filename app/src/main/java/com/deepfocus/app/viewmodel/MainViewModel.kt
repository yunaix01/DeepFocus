package com.deepfocus.app.viewmodel

import android.app.Application
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.deepfocus.app.data.PreferencesManager
import com.deepfocus.app.data.Task
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val prefsManager = PreferencesManager(application)

    val blockedApps = prefsManager.blockedApps.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet()
    )
    val tasks = prefsManager.tasks.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val simpleModeEnabled = prefsManager.simpleModeEnabled.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), false
    )
    val appBlockingEnabled = prefsManager.appBlockingEnabled.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), false
    )
    val isPro = prefsManager.isPro.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), false
    )
    val installedApps = MutableStateFlow<List<AppInfo>>(emptyList())

    init {
        loadInstalledApps()
    }

    private fun loadInstalledApps() {
        val pm = getApplication<Application>().packageManager
        val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter {
                (it.flags and ApplicationInfo.FLAG_SYSTEM == 0) ||
                        (it.packageName.contains("launcher")) ||
                        (it.packageName.contains("dialer")) ||
                        (it.packageName.contains("messaging")) ||
                        (it.packageName.contains("clock"))
            }
            .map { AppInfo(it.packageName, pm.getApplicationLabel(it).toString()) }
            .sortedBy { it.appName }
            .distinctBy { it.packageName }
        installedApps.value = apps
    }

    fun toggleBlockedApp(packageName: String) {
        viewModelScope.launch {
            val current = blockedApps.value.toMutableSet()
            if (current.contains(packageName)) current.remove(packageName) else current.add(packageName)
            prefsManager.setBlockedApps(current)
        }
    }

    fun addTask(task: Task) {
        viewModelScope.launch {
            prefsManager.setTasks(tasks.value + task)
        }
    }

    fun removeTask(taskId: String) {
        viewModelScope.launch {
            prefsManager.setTasks(tasks.value.filter { it.id != taskId })
        }
    }

    fun toggleTaskCompletion(taskId: String) {
        viewModelScope.launch {
            prefsManager.setTasks(tasks.value.map {
                if (it.id == taskId) it.copy(isCompleted = !it.isCompleted) else it
            })
        }
    }

    fun setSimpleMode(enabled: Boolean) {
        viewModelScope.launch { prefsManager.setSimpleMode(enabled) }
    }

    fun setAppBlockingEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsManager.setAppBlockingEnabled(enabled) }
    }

    data class AppInfo(val packageName: String, val appName: String)
}