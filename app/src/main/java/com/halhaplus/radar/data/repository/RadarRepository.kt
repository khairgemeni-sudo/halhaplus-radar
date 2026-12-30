package com.halhaplus.radar.data.repository

import com.halhaplus.radar.data.local.dao.HuntLogDao
import com.halhaplus.radar.data.local.dao.RuleDao
import com.halhaplus.radar.data.local.entity.HuntLogEntity
import com.halhaplus.radar.data.local.entity.RuleEntity
import com.halhaplus.radar.data.preferences.AlertDisplayMode
import com.halhaplus.radar.data.preferences.FloatingSide
import com.halhaplus.radar.data.preferences.RadarPreferences
import com.halhaplus.radar.data.preferences.RadarSettings
import com.halhaplus.radar.util.TimeUtils
import kotlinx.coroutines.flow.Flow

class RadarRepository(
    private val ruleDao: RuleDao,
    private val huntLogDao: HuntLogDao,
    private val preferences: RadarPreferences
) {
    val settingsFlow: Flow<RadarSettings> = preferences.settingsFlow
    val allRulesFlow: Flow<List<RuleEntity>> = ruleDao.observeAllRules()
    val allLogsFlow: Flow<List<HuntLogEntity>> = huntLogDao.observeAllLogs()

    fun observeRecentLogs(limit: Int = 5): Flow<List<HuntLogEntity>> =
        huntLogDao.observeRecentLogs(limit)

    fun observeTodayHuntsCount(): Flow<Int> =
        huntLogDao.observeTodayHuntsCount(TimeUtils.startOfTodayMillis())

    fun observeTodayRepliedCount(): Flow<Int> =
        huntLogDao.observeTodayRepliedCount(TimeUtils.startOfTodayMillis())

    suspend fun getSettings(): RadarSettings = preferences.getSettings()

    suspend fun getEnabledRules(): List<RuleEntity> = ruleDao.getEnabledRules()

    suspend fun saveRule(rule: RuleEntity): Long {
        return if (rule.id == 0L) {
            ruleDao.insertRule(rule)
        } else {
            ruleDao.updateRule(rule)
            rule.id
        }
    }

    suspend fun deleteRule(rule: RuleEntity) = ruleDao.deleteRule(rule)

    suspend fun setRuleEnabled(ruleId: Long, enabled: Boolean) =
        ruleDao.setRuleEnabled(ruleId, enabled)

    suspend fun insertHuntLog(log: HuntLogEntity): Long = huntLogDao.insertLog(log)

    suspend fun updateLogReplyStatus(huntId: Long, status: String, replySent: String?) =
        huntLogDao.updateLogReplyStatus(huntId, status, replySent)

    suspend fun clearAllLogs() = huntLogDao.clearAllLogs()

    suspend fun getTodayRepliedCount(): Int =
        huntLogDao.getTodayRepliedCount(TimeUtils.startOfTodayMillis())

    suspend fun isWithinCooldown(
        senderName: String,
        groupName: String,
        cooldownMinutes: Int
    ): Boolean {
        val since = System.currentTimeMillis() - cooldownMinutes * 60_000L
        return huntLogDao.countRecentRepliesForSenderOrGroup(
            senderName = senderName,
            groupName = groupName,
            sinceTimestamp = since
        ) > 0
    }

    suspend fun setRadarEnabled(enabled: Boolean) = preferences.setRadarEnabled(enabled)

    suspend fun setMasterAutoReplyEnabled(enabled: Boolean) =
        preferences.setMasterAutoReplyEnabled(enabled)

    suspend fun setDelayRange(minSec: Int, maxSec: Int) =
        preferences.setDelayRange(minSec, maxSec)

    suspend fun setCooldownMinutes(minutes: Int) = preferences.setCooldownMinutes(minutes)

    suspend fun setDailyLimit(limit: Int) = preferences.setDailyLimit(limit)

    suspend fun setAlertDisplayMode(mode: AlertDisplayMode) =
        preferences.setAlertDisplayMode(mode)

    suspend fun setFloatingSide(side: FloatingSide) =
        preferences.setFloatingSide(side)

    suspend fun setOverlayAutoDismissSec(seconds: Int) =
        preferences.setOverlayAutoDismissSec(seconds)

    suspend fun setShowAlertOnAllHunts(enabled: Boolean) =
        preferences.setShowAlertOnAllHunts(enabled)

    suspend fun setAlertSoundAndVibrate(enabled: Boolean) =
        preferences.setAlertSoundAndVibrate(enabled)

    suspend fun setThemeStyle(style: com.halhaplus.radar.ui.theme.AppThemeStyle) =
        preferences.setThemeStyle(style)

    suspend fun setOnboardingCompleted(completed: Boolean) =
        preferences.setOnboardingCompleted(completed)

    suspend fun incrementScannedToday() = preferences.incrementScannedToday()
}
