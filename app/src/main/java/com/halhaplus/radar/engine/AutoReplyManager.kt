package com.halhaplus.radar.engine

import android.app.Notification
import android.app.RemoteInput
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.core.app.NotificationCompat
import com.halhaplus.radar.data.local.entity.HuntLogEntity
import com.halhaplus.radar.data.local.entity.HuntStatus
import com.halhaplus.radar.data.repository.RadarRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.random.Random

class AutoReplyManager(
    private val context: Context,
    private val repository: RadarRepository,
    private val notificationHelper: RadarNotificationHelper
) {
    private val safetyMutex = Mutex()

    suspend fun handleMatch(
        message: IncomingMessage,
        match: FilterMatch,
        notification: Notification
    ) {
        val settings = repository.getSettings()
        val rule = match.rule

        val shouldAutoReply = settings.isRadarEnabled &&
            settings.isMasterAutoReplyEnabled &&
            rule.isAutoReplyEnabled &&
            rule.replyTemplate.isNotBlank()

        if (!shouldAutoReply) {
            logHunt(
                message = message,
                match = match,
                status = HuntStatus.ALERT_ONLY,
                replySent = null
            )
            notificationHelper.showHuntAlertNotification(
                matchedKeyword = match.matchedKeyword,
                groupName = message.groupName,
                senderName = message.senderName,
                messageText = message.messageText,
                appPackage = message.appPackage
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
            logHunt(
                message = message,
                match = match,
                status = preCheckStatus,
                replySent = null
            )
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

        val parsedReply = parseTemplate(
            template = rule.replyTemplate,
            senderName = message.senderName,
            groupName = message.groupName
        )

        safetyMutex.withLock {
            val latestSettings = repository.getSettings()
            if (!latestSettings.isRadarEnabled || !latestSettings.isMasterAutoReplyEnabled) {
                logHunt(
                    message = message,
                    match = match,
                    status = HuntStatus.ALERT_ONLY,
                    replySent = null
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
                logHunt(
                    message = message,
                    match = match,
                    status = finalCheckStatus,
                    replySent = null
                )
                return@withLock
            }

            val sentSuccessfully = sendRemoteInputReply(notification, parsedReply)
            if (sentSuccessfully) {
                logHunt(
                    message = message,
                    match = match,
                    status = HuntStatus.REPLIED,
                    replySent = parsedReply
                )
            } else {
                logHunt(
                    message = message,
                    match = match,
                    status = HuntStatus.FAILED,
                    replySent = null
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

    private fun sendRemoteInputReply(notification: Notification, replyText: String): Boolean {
        val replyAction = findReplyAction(notification) ?: return false
        val remoteInputs = replyAction.remoteInputs ?: return false
        if (remoteInputs.isEmpty() || replyAction.actionIntent == null) return false

        return try {
            val replyIntent = Intent()
            val bundle = Bundle()
            for (remoteInput in remoteInputs) {
                bundle.putCharSequence(remoteInput.resultKey, replyText)
            }
            RemoteInput.addResultsToIntent(remoteInputs, replyIntent, bundle)
            replyAction.actionIntent.send(context, 0, replyIntent)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun findReplyAction(notification: Notification): Notification.Action? {
        val directActions = notification.actions
        if (directActions != null) {
            for (action in directActions) {
                val inputs = action.remoteInputs
                if (inputs != null && inputs.isNotEmpty() && action.actionIntent != null) {
                    return action
                }
            }
        }

        val wearableExtender = NotificationCompat.WearableExtender(notification)
        for (compatAction in wearableExtender.actions) {
            val compatInputs = compatAction.remoteInputs
            if (!compatInputs.isNullOrEmpty() && compatAction.actionIntent != null) {
                val frameworkInputs = compatInputs.map { ci ->
                    RemoteInput.Builder(ci.resultKey)
                        .setLabel(ci.label)
                        .build()
                }.toTypedArray()

                val builder = Notification.Action.Builder(
                    null,
                    compatAction.title,
                    compatAction.actionIntent
                )
                frameworkInputs.forEach { builder.addRemoteInput(it) }
                return builder.build()
            }
        }

        return null
    }

    private suspend fun logHunt(
        message: IncomingMessage,
        match: FilterMatch,
        status: String,
        replySent: String?
    ) {
        repository.insertHuntLog(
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
    }
}
