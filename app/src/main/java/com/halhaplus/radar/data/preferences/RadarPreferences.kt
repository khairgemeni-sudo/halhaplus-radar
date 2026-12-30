package com.halhaplus.radar.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.halhaplus.radar.ui.theme.AppThemeStyle
import com.halhaplus.radar.util.TimeUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.radarDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "halhaplus_radar_settings"
)

enum class AlertDisplayMode(val key: String, val label: String, val description: String) {
    TOP_BANNER(
        key = "TOP_BANNER",
        label = "إشعار من الأعلى",
        description = "إشعار واضح من أعلى الشاشة مع أزرار الرد والمراسلة والفتح المباشر"
    ),
    SIDE_FLOATING(
        key = "SIDE_FLOATING",
        label = "نافذة عائمة من الجنب",
        description = "بطاقة عائمة أنيقة تطفو من جانب الشاشة وتعرض الرسالة واسم المرسل"
    ),
    CENTER_POPUP(
        key = "CENTER_POPUP",
        label = "إشعار منبثق وسط الشاشة",
        description = "نافذة منبثقة واضحة في المنتصف مع رد فوري ومراسلة خاص وفتح مباشر"
    ),
    BOTH_TOP_AND_SIDE(
        key = "BOTH_TOP_AND_SIDE",
        label = "إشعار أعلى + نافذة جانبية",
        description = "يجمع بين الإشعار العلوي والنافذة العائمة الجانبية معاً"
    );

    val requiresOverlayPermission: Boolean
        get() = this == SIDE_FLOATING || this == CENTER_POPUP || this == BOTH_TOP_AND_SIDE

    companion object {
        fun fromKey(key: String?): AlertDisplayMode =
            entries.firstOrNull { it.key == key } ?: TOP_BANNER
    }
}

enum class FloatingSide(val key: String, val label: String) {
    RIGHT("RIGHT", "يمين الشاشة"),
    LEFT("LEFT", "يسار الشاشة");

    companion object {
        fun fromKey(key: String?): FloatingSide =
            entries.firstOrNull { it.key == key } ?: RIGHT
    }
}

data class RadarSettings(
    val isRadarEnabled: Boolean = false,
    val isMasterAutoReplyEnabled: Boolean = true,
    val minDelaySec: Int = 4,
    val maxDelaySec: Int = 10,
    val cooldownMinutes: Int = 30,
    val dailyLimit: Int = 20,
    val scannedTodayCount: Int = 0,
    val alertDisplayMode: AlertDisplayMode = AlertDisplayMode.SIDE_FLOATING,
    val floatingSide: FloatingSide = FloatingSide.RIGHT,
    val overlayAutoDismissSec: Int = 15,
    val showAlertOnAllHunts: Boolean = true,
    val alertSoundAndVibrate: Boolean = true,
    val themeStyle: AppThemeStyle = AppThemeStyle.SILVER_VIOLET,
    val hasCompletedOnboarding: Boolean = false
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
        val ALERT_DISPLAY_MODE = stringPreferencesKey("alert_display_mode")
        val FLOATING_SIDE = stringPreferencesKey("floating_side")
        val OVERLAY_AUTO_DISMISS_SEC = intPreferencesKey("overlay_auto_dismiss_sec")
        val SHOW_ALERT_ON_ALL_HUNTS = booleanPreferencesKey("show_alert_on_all_hunts")
        val ALERT_SOUND_VIBRATE = booleanPreferencesKey("alert_sound_vibrate")
        val THEME_STYLE = stringPreferencesKey("theme_style")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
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
            scannedTodayCount = scannedToday,
            alertDisplayMode = AlertDisplayMode.fromKey(prefs[Keys.ALERT_DISPLAY_MODE]),
            floatingSide = FloatingSide.fromKey(prefs[Keys.FLOATING_SIDE]),
            overlayAutoDismissSec = (prefs[Keys.OVERLAY_AUTO_DISMISS_SEC] ?: 15).coerceIn(0, 120),
            showAlertOnAllHunts = prefs[Keys.SHOW_ALERT_ON_ALL_HUNTS] ?: true,
            alertSoundAndVibrate = prefs[Keys.ALERT_SOUND_VIBRATE] ?: true,
            themeStyle = AppThemeStyle.fromKey(prefs[Keys.THEME_STYLE]),
            hasCompletedOnboarding = prefs[Keys.ONBOARDING_COMPLETED] ?: false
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

    suspend fun setAlertDisplayMode(mode: AlertDisplayMode) {
        dataStore.edit { it[Keys.ALERT_DISPLAY_MODE] = mode.key }
    }

    suspend fun setFloatingSide(side: FloatingSide) {
        dataStore.edit { it[Keys.FLOATING_SIDE] = side.key }
    }

    suspend fun setOverlayAutoDismissSec(seconds: Int) {
        dataStore.edit { it[Keys.OVERLAY_AUTO_DISMISS_SEC] = seconds.coerceIn(0, 120) }
    }

    suspend fun setShowAlertOnAllHunts(enabled: Boolean) {
        dataStore.edit { it[Keys.SHOW_ALERT_ON_ALL_HUNTS] = enabled }
    }

    suspend fun setAlertSoundAndVibrate(enabled: Boolean) {
        dataStore.edit { it[Keys.ALERT_SOUND_VIBRATE] = enabled }
    }

    suspend fun setThemeStyle(style: AppThemeStyle) {
        dataStore.edit { it[Keys.THEME_STYLE] = style.key }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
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
