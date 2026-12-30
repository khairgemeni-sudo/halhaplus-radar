package com.halhaplus.radar.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import com.halhaplus.radar.HalhaPlusApplication
import com.halhaplus.radar.engine.IncomingMessage
import com.halhaplus.radar.engine.TargetPackages
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class RadarNotificationListenerService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return

        val appPackage = sbn.packageName ?: return
        if (appPackage == packageName) return
        if (appPackage !in TargetPackages.ALL) return

        val notification = sbn.notification ?: return
        if ((notification.flags and Notification.FLAG_ONGOING_EVENT) != 0) return
        if ((notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return

        val incomingMessage = extractIncomingMessage(sbn, notification) ?: return
        if (incomingMessage.messageText.isBlank()) return

        val container = (application as HalhaPlusApplication).container

        if (container.deduplicationCache.isDuplicateAndRecord(incomingMessage.deduplicationKey())) {
            return
        }

        serviceScope.launch {
            val settings = container.repository.getSettings()
            if (!settings.isRadarEnabled) return@launch

            container.repository.incrementScannedToday()

            val enabledRules = container.repository.getEnabledRules()
            if (enabledRules.isEmpty()) return@launch

            val matches = container.filterEngine.findMatches(incomingMessage, enabledRules)
            for (match in matches) {
                container.autoReplyManager.handleMatch(
                    message = incomingMessage,
                    match = match,
                    notification = notification
                )
            }
        }
    }

    private fun extractIncomingMessage(
        sbn: StatusBarNotification,
        notification: Notification
    ): IncomingMessage? {
        val messagingStyle = NotificationCompat.MessagingStyle
            .extractMessagingStyleFromNotification(notification)

        if (messagingStyle != null && messagingStyle.messages.isNotEmpty()) {
            val lastMessage = messagingStyle.messages.last()
            val text = lastMessage.text?.toString()?.trim().orEmpty()
            val sender = lastMessage.person?.name?.toString()?.trim().orEmpty()
            val conversationTitle = messagingStyle.conversationTitle?.toString()?.trim().orEmpty()

            val groupName = conversationTitle.ifBlank { sender }
            val senderName = sender.ifBlank { groupName }

            if (text.isNotBlank()) {
                return IncomingMessage(
                    appPackage = sbn.packageName,
                    groupName = groupName,
                    senderName = senderName,
                    messageText = text,
                    timestamp = lastMessage.timestamp.takeIf { it > 0L } ?: sbn.postTime
                )
            }
        }

        val extras = notification.extras ?: return null
        val conversationTitle = extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)
            ?.toString()?.trim().orEmpty()
        val rawTitle = extras.getCharSequence(Notification.EXTRA_TITLE)
            ?.toString()?.trim().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?.toString()?.trim().orEmpty()
        val standardText = extras.getCharSequence(Notification.EXTRA_TEXT)
            ?.toString()?.trim().orEmpty()

        val messageText = bigText.ifBlank { standardText }
        if (messageText.isBlank()) return null

        val groupName: String
        val senderName: String

        if (conversationTitle.isNotBlank()) {
            groupName = conversationTitle
            senderName = rawTitle
                .removePrefix("$conversationTitle:")
                .removePrefix("$conversationTitle :")
                .trim()
                .ifBlank { conversationTitle }
        } else if (rawTitle.contains(":")) {
            val parts = rawTitle.split(":", limit = 2)
            groupName = parts[0].trim()
            senderName = parts[1].trim().ifBlank { groupName }
        } else {
            groupName = rawTitle
            senderName = rawTitle
        }

        return IncomingMessage(
            appPackage = sbn.packageName,
            groupName = groupName,
            senderName = senderName,
            messageText = messageText,
            timestamp = sbn.postTime.takeIf { it > 0L } ?: System.currentTimeMillis()
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
