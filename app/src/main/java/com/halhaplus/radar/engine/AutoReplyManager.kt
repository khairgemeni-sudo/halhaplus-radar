package com.halhaplus.radar.engine

import android.app.Notification
import com.halhaplus.radar.data.local.entity.HuntLogEntity
import com.halhaplus.radar.data.local.entity.HuntStatus
import com.halhaplus.radar.data.preferences.RadarSettings
import com.halhaplus.radar.data.repository.RadarRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.random.Random

class AutoReplyManager(
    private val repository: RadarRepository,
    private val notificationStore: ActiveNotificationStore,
    private val actionExecutor: HuntActionExecutor,
    private val alertDispatcher: HuntAlertDispatcher
) {
    private val safetyMutex = Mutex()

    suspend fun handleMatch(
        message: IncomingMessage,
        match: FilterMatch,
        notification: Notification
    ) {
        val settings = repository.getSettings()
        val rule = match.rule
        val suggestedReply = parseTemplate(
            template = rule.replyTemplate.ifBlank {
                "أهلاً {الاسم}، متوفرين لخدمتك فوراً."
            },
            senderName = message.senderName,
            groupName = message.groupName
        )

        val shouldAutoReply = settings.isRadarEnabled &&
            settings.isMasterAutoReplyEnabled &&
            rule.isAutoReplyEnabled &&
            rule.replyTemplate.isNotBlank()

        if (!shouldAutoReply) {
            val huntId = logHuntAndCacheNotification(
                message = message,
                match = match,
                status = HuntStatus.ALERT_ONLY,
                replySent = null,
                notification = notification
            )
            dispatchInteractiveAlert(
                huntId = huntId,
                message = message,
                match = match,
                suggestedReply = suggestedReply,
                status = HuntStatus.ALERT_ONLY,
                settings = settings
            )
            return
        }

        val preCheckStatus = safetyMutex.withLock {
            checkSafetyConstraints(
                senderName = message.senderName,
                groupName = message.groupName,
                dailyLimit = settings.dailyLimit,
                cooldownMinutes = settings.cooldownMinutes
            )
        }

        if (preCheckStatus != null) {
            val huntId = logHuntAndCacheNotification(
                message = message,
                match = match,
                status = preCheckStatus,
                replySent = null,
                notification = notification
            )
            if (settings.showAlertOnAllHunts) {
                dispatchInteractiveAlert(
                    huntId = huntId,
                    message = message,
                    match = match,
                    suggestedReply = suggestedReply,
                    status = preCheckStatus,
                    settings = settings
                )
            }
            return
        }

        val minSec = settings.minDelaySec.coerceAtLeast(1)
        val maxSec = settings.maxDelaySec.coerceAtLeast(minSec)
        val delayMillis = if (minSec == maxSec) {
            minSec * 1000L
        } else {
            Random.nextLong(minSec * 1000L, maxSec * 1000L + 1L)
        }
        delay(delayMillis)

        safetyMutex.withLock {
            val latestSettings = repository.getSettings()
            if (!latestSettings.isRadarEnabled || !latestSettings.isMasterAutoReplyEnabled) {
                val huntId = logHuntAndCacheNotification(
                    message = message,
                    match = match,
                    status = HuntStatus.ALERT_ONLY,
                    replySent = null,
                    notification = notification
                )
                dispatchInteractiveAlert(
                    huntId = huntId,
                    message = message,
                    match = match,
                    suggestedReply = suggestedReply,
                    status = HuntStatus.ALERT_ONLY,
                    settings = latestSettings
                )
                return@withLock
            }

            val finalCheckStatus = checkSafetyConstraints(
                senderName = message.senderName,
                groupName = message.groupName,
                dailyLimit = latestSettings.dailyLimit,
                cooldownMinutes = latestSettings.cooldownMinutes
            )

            if (finalCheckStatus != null) {
                val huntId = logHuntAndCacheNotification(
                    message = message,
                    match = match,
                    status = finalCheckStatus,
                    replySent = null,
                    notification = notification
                )
                if (latestSettings.showAlertOnAllHunts) {
                    dispatchInteractiveAlert(
                        huntId = huntId,
                        message = message,
                        match = match,
                        suggestedReply = suggestedReply,
                        status = finalCheckStatus,
                        settings = latestSettings
                    )
                }
                return@withLock
            }

            val sentSuccessfully = actionExecutor.sendRemoteInputReply(notification, suggestedReply)
            val finalStatus = if (sentSuccessfully) HuntStatus.REPLIED else HuntStatus.FAILED
            val huntId = logHuntAndCacheNotification(
                message = message,
                match = match,
                status = finalStatus,
                replySent = if (sentSuccessfully) suggestedReply else null,
                notification = notification
            )

            if (latestSettings.showAlertOnAllHunts || !sentSuccessfully) {
                dispatchInteractiveAlert(
                    huntId = huntId,
                    message = message,
                    match = match,
                    suggestedReply = suggestedReply,
                    status = finalStatus,
                    settings = latestSettings
                )
            }
        }
    }

    private suspend fun checkSafetyConstraints(
        senderName: String,
        groupName: String,
        dailyLimit: Int,
        cooldownMinutes: Int
    ): String? {
        val repliedToday = repository.getTodayRepliedCount()
        if (repliedToday >= dailyLimit) {
            return HuntStatus.SKIPPED_LIMIT
        }

        val inCooldown = repository.isWithinCooldown(
            senderName = senderName,
            groupName = groupName,
            cooldownMinutes = cooldownMinutes
        )
        if (inCooldown) {
            return HuntStatus.SKIPPED_COOLDOWN
        }

        return null
    }

    fun parseTemplate(template: String, senderName: String, groupName: String): String {
        return template
            .replace("{الاسم}", senderName.ifBlank { "أهلاً" })
            .replace("{المجموعة}", groupName.ifBlank { "المحادثة" })
            .trim()
    }

    private suspend fun logHuntAndCacheNotification(
        message: IncomingMessage,
        match: FilterMatch,
        status: String,
        replySent: String?,
        notification: Notification
    ): Long {
        val huntId = repository.insertHuntLog(
            HuntLogEntity(
                appPackage = message.appPackage,
                groupName = message.groupName,
                senderName = message.senderName,
                messageText = message.messageText,
                matchedRuleName = match.rule.name,
                matchedKeyword = match.matchedKeyword,
                status = status,
                replySent = replySent,
                timestamp = System.currentTimeMillis()
            )
        )
        notificationStore.put(
            CachedNotificationRef(
                huntId = huntId,
                notification = notification,
                contentIntent = notification.contentIntent,
                appPackage = message.appPackage,
                senderName = message.senderName,
                groupName = message.groupName
            )
        )
        return huntId
    }

    private fun dispatchInteractiveAlert(
        huntId: Long,
        message: IncomingMessage,
        match: FilterMatch,
        suggestedReply: String,
        status: String,
        settings: RadarSettings
    ) {
        alertDispatcher.dispatchAlert(
            payload = HuntAlertPayload(
                huntId = huntId,
                appPackage = message.appPackage,
                groupName = message.groupName,
                senderName = message.senderName,
                messageText = message.messageText,
                matchedRuleName = match.rule.name,
                matchedKeyword = match.matchedKeyword,
                suggestedReply = suggestedReply,
                status = status
            ),
            settings = settings
        )
    }
}
