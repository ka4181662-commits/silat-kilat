package com.example.data

import android.content.Context
import com.example.game.AppSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GameRepository(
    context: Context,
    private val dao: MatchRecordDao
) {
    private val prefs = context.getSharedPreferences("silat_kala_prefs", Context.MODE_PRIVATE)

    val allRecords: Flow<List<MatchRecordEntity>> = dao.getAllRecords()
    val bestScore: Flow<Int?> = dao.getBestScore()
    val bestCombo: Flow<Int?> = dao.getBestCombo()
    val arcadeClears: Flow<Int> = dao.getArcadeClears()

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun loadSettings(): AppSettings = AppSettings(
        sfxEnabled = prefs.getBoolean("sfx_enabled", true),
        hapticsEnabled = prefs.getBoolean("haptics_enabled", true),
        largeButtons = prefs.getBoolean("large_buttons", false)
    )

    fun updateSettings(newSettings: AppSettings) {
        prefs.edit()
            .putBoolean("sfx_enabled", newSettings.sfxEnabled)
            .putBoolean("haptics_enabled", newSettings.hapticsEnabled)
            .putBoolean("large_buttons", newSettings.largeButtons)
            .apply()
        _settings.value = newSettings
    }

    suspend fun insertRecord(record: MatchRecordEntity) {
        dao.insertRecord(record)
    }

    suspend fun clearAllRecords() {
        dao.clearAll()
    }
}
