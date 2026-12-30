package com.halhaplus.radar.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.RemoteInput
import com.halhaplus.radar.HalhaPlusApplication
import com.halhaplus.radar.data.local.entity.HuntStatus
import com.halhaplus.radar.engine.TargetPackages
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class HuntAlertActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as? HalhaPlusApplication ?: return
        val container = app.container

        val huntId = intent.getLongExtra(EXTRA_HUNT_ID, -1L)
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1)
        val appPackage = intent.getStringExtra(EXTRA_APP_PACKAGE).orEmpty()
        val senderName = intent.getStringExtra(EXTRA_SENDER_NAME).orEmpty()
        val messageText = intent.getStringExtra(EXTRA_MESSAGE_TEXT).orEmpty()
        val isPreview = intent.getBooleanExtra(EXTRA_IS_PREVIEW, false)

        when (intent.action) {
            ACTION_OPEN_MESSAGE -> {
                cancelNotification(context, notificationId)
                if (isPreview) {
                    container.actionExecutor.showToast(
                        "معاينة: سيتم فتح المحادثة مباشرة في ${TargetPackages.displayName(appPackage)}"
                    )
                } else {
                    container.actionExecutor.openMessageDirectly(huntId, appPackage)
                }
            }

            ACTION_PRIVATE_CHAT -> {
                cancelNotification(context, notificationId)
                if (isPreview) {
                    container.actionExecutor.showToast("معاينة: سيتم فتح مراسلة خاص مع $senderName")
                } else {
                    container.actionExecutor.openPrivateChat(appPackage, senderName)
                }
            }

            ACTION_DIRECT_REPLY -> {
                val remoteInputBundle = RemoteInput.getResultsFromIntent(intent)
                val replyText = remoteInputBundle
                    ?.getCharSequence(KEY_DIRECT_REPLY_TEXT)
                    ?.toString()
                    ?.trim()
                    .orEmpty()

                if (replyText.isBlank()) return
                cancelNotification(context, notificationId)

                if (isPreview) {
                    container.actionExecutor.showToast("معاينة: تم إرسال الرد \"$replyText\"")
                    return
                }

                val pendingResult = goAsync()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    try {
                        val sent = container.actionExecutor.sendRemoteInputReplyByHuntId(
                            huntId = huntId,
                            replyText = replyText
                        )
                        if (sent) {
                            if (huntId > 0L) {
                                container.repository.updateLogReplyStatus(
                                    huntId = huntId,
                                    status = HuntStatus.REPLIED,
                                    replySent = replyText
                                )
                            }
                            container.actionExecutor.showToast("تم إرسال الرد بنجاح")
                        } else {
                            container.actionExecutor.showToast("تعذر الإرسال المباشر — افتح الرسالة للرد")
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            ACTION_COPY_MESSAGE -> {
                if (messageText.isNotBlank()) {
                    container.actionExecutor.copyToClipboard("رسالة الصيدة", messageText)
                    container.actionExecutor.showToast("تم نسخ الرسالة")
                }
            }
        }
    }

    private fun cancelNotification(context: Context, notificationId: Int) {
        if (notificationId > 0) {
            NotificationManagerCompat.from(context).cancel(notificationId)
        }
    }

    companion object {
        const val ACTION_OPEN_MESSAGE = "com.halhaplus.radar.action.OPEN_MESSAGE"
        const val ACTION_PRIVATE_CHAT = "com.halhaplus.radar.action.PRIVATE_CHAT"
        const val ACTION_DIRECT_REPLY = "com.halhaplus.radar.action.DIRECT_REPLY"
        const val ACTION_COPY_MESSAGE = "com.halhaplus.radar.action.COPY_MESSAGE"

        const val EXTRA_HUNT_ID = "extra_hunt_id"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
        const val EXTRA_APP_PACKAGE = "extra_app_package"
        const val EXTRA_SENDER_NAME = "extra_sender_name"
        const val EXTRA_MESSAGE_TEXT = "extra_message_text"
        const val EXTRA_IS_PREVIEW = "extra_is_preview"
        const val KEY_DIRECT_REPLY_TEXT = "key_direct_reply_text"
    }
}
