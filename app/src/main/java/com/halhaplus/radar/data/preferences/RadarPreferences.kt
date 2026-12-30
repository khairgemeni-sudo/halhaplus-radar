package com.halhaplus.radar.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.halhaplus.radar.util.TimeUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.radarDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "halhaplus_radar_settings"
)

data class RadarSettings(
    val isRadarEnabled: Boolean = false,
    val isMasterAutoReplyEnabled: Boolean = true,
    val minDelaySec: Int = 4,
    val maxDelaySec: Int = 10,
    val cooldownMinutes: Int = 30,
    val dailyLimit: Int = 20,
    val scannedTodayCount: Int = 0
)

class RadarPreferences(context: Context) {

    private val dataStore = context.applicationContext.radarDataStore

    private object Keys {
        val RADAR_ENABLED = booleanPreferencesKey("radar_enabled")
        val MASTER_AUTO_REPLY = booleanPreferencesKey("master_auto_reply")
        val MIN_DELAY_SEC = intPreferencesKey("min_delay_sec")
        val MAX_DELAY_SEC = intPreferencesKey("max_delay_sec")
        val COOLDOWN_MINUTES = intPreferencesKey("cooldown_minutes")
        val DAILY_LIMIT = intPreferencesKey("daily_limit")
        val SCANNED_TODAY_COUNT = intPreferencesKey("scanned_today_count")
        val SCANNED_DAY_KEY = longPreferencesKey("scanned_day_key")
    }

    val settingsFlow: Flow<RadarSettings> = dataStore.data.map { prefs ->
        val todayKey = TimeUtils.currentDayKey()
        val storedDayKey = prefs[Keys.SCANNED_DAY_KEY] ?: todayKey
        val scannedToday = if (storedDayKey == todayKey) {
            prefs[Keys.SCANNED_TODAY_COUNT] ?: 0
        } else {
            0
        }
        val minDelay = (prefs[Keys.MIN_DELAY_SEC] ?: 4).coerceAtLeast(1)
        val maxDelay = (prefs[Keys.MAX_DELAY_SEC] ?: 10).coerceAtLeast(minDelay)

        RadarSettings(
            isRadarEnabled = prefs[Keys.RADAR_ENABLED] ?: false,
            isMasterAutoReplyEnabled = prefs[Keys.MASTER_AUTO_REPLY] ?: true,
            minDelaySec = minDelay,
            maxDelaySec = maxDelay,
            cooldownMinutes = (prefs[Keys.COOLDOWN_MINUTES] ?: 30).coerceAtLeast(1),
            dailyLimit = (prefs[Keys.DAILY_LIMIT] ?: 20).coerceAtLeast(1),
            scannedTodayCount = scannedToday
        )
    }

    suspend fun getSettings(): RadarSettings = settingsFlow.first()

    suspend fun setRadarEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.RADAR_ENABLED] = enabled }
    }

    suspend fun setMasterAutoReplyEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.MASTER_AUTO_REPLY] = enabled }
    }

    suspend fun setDelayRange(minSec: Int, maxSec: Int) {
        val safeMin = minSec.coerceIn(1, 120)
        val safeMax = maxSec.coerceIn(safeMin, 180)
        dataStore.edit {
            it[Keys.MIN_DELAY_SEC] = safeMin
            it[Keys.MAX_DELAY_SEC] = safeMax
        }
    }

    suspend fun setCooldownMinutes(minutes: Int) {
        dataStore.edit { it[Keys.COOLDOWN_MINUTES] = minutes.coerceIn(1, 1440) }
    }

    suspend fun setDailyLimit(limit: Int) {
        dataStore.edit { it[Keys.DAILY_LIMIT] = limit.coerceIn(1, 500) }
    }

    suspend fun incrementScannedToday() {
        val todayKey = TimeUtils.currentDayKey()
        dataStore.edit { prefs ->
            val storedDay = prefs[Keys.SCANNED_DAY_KEY] ?: todayKey
            val current = if (storedDay == todayKey) {
                prefs[Keys.SCANNED_TODAY_COUNT] ?: 0
            } else {
                0
            }
            prefs[Keys.SCANNED_DAY_KEY] = todayKey
            prefs[Keys.SCANNED_TODAY_COUNT] = current + 1
        }
    }
}
