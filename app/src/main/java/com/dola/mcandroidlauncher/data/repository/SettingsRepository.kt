package com.dola.mcandroidlauncher.data.repository

import android.content.Context
import com.dola.mcandroidlauncher.data.model.LaunchSettings

class SettingsRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)

    fun load(): LaunchSettings = LaunchSettings(
        maxRamMb = prefs.getInt(KEY_MAX_RAM, 4096),
        minRamMb = prefs.getInt(KEY_MIN_RAM, 1024),
        javaPath = prefs.getString(KEY_JAVA_PATH, "auto").orEmpty(),
        gameDirectory = prefs.getString(KEY_GAME_DIR, "").orEmpty(),
        resolutionWidth = prefs.getInt(KEY_WIDTH, 854),
        resolutionHeight = prefs.getInt(KEY_HEIGHT, 480),
        fullscreen = prefs.getBoolean(KEY_FULLSCREEN, false),
        selectedAccountId = prefs.getString(KEY_ACCOUNT, null),
        selectedVersionId = prefs.getString(KEY_VERSION, null),
        selectedLoaderId = prefs.getString(KEY_LOADER, null)
    )

    fun save(settings: LaunchSettings) {
        prefs.edit()
            .putInt(KEY_MAX_RAM, settings.maxRamMb)
            .putInt(KEY_MIN_RAM, settings.minRamMb)
            .putString(KEY_JAVA_PATH, settings.javaPath)
            .putString(KEY_GAME_DIR, settings.gameDirectory)
            .putInt(KEY_WIDTH, settings.resolutionWidth)
            .putInt(KEY_HEIGHT, settings.resolutionHeight)
            .putBoolean(KEY_FULLSCREEN, settings.fullscreen)
            .putString(KEY_ACCOUNT, settings.selectedAccountId)
            .putString(KEY_VERSION, settings.selectedVersionId)
            .putString(KEY_LOADER, settings.selectedLoaderId)
            .apply()
    }

    companion object {
        private const val KEY_MAX_RAM = "max_ram_mb"
        private const val KEY_MIN_RAM = "min_ram_mb"
        private const val KEY_JAVA_PATH = "java_path"
        private const val KEY_GAME_DIR = "game_directory"
        private const val KEY_WIDTH = "resolution_width"
        private const val KEY_HEIGHT = "resolution_height"
        private const val KEY_FULLSCREEN = "fullscreen"
        private const val KEY_ACCOUNT = "selected_account"
        private const val KEY_VERSION = "selected_version"
        private const val KEY_LOADER = "selected_loader"
    }
}
