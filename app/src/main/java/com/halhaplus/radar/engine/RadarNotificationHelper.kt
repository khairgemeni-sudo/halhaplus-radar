package com.halhaplus.radar.engine

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import com.halhaplus.radar.MainActivity
import com.halhaplus.radar.R
import com.halhaplus.radar.service.HuntAlertActionReceiver
import java.util.concurrent.atomic.AtomicInteger

class RadarNotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_FOREGROUND = "radar_foreground_channel"
        const val CHANNEL_ALERTS = "radar_hunt_alerts_v2_channel"
        const val CHANNEL_ALERTS_SILENT = "radar_hunt_alerts_silent_channel"
        const val FOREGROUND_NOTIFICATION_ID = 1001
        private val alertNotificationId = AtomicInteger(2000)
    }

    init {
        createChannels()
    }

    fun createChannels() {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val foregroundChannel = NotificationChannel(
            CHANNEL_FOREGROUND,
            "حالة رادار حلها بلس",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "إشعار مستمر لعرض حالة مراقبة واتساب وتليجرام"
            setShowBadge(false)
        }

        val alertsChannel = NotificationChannel(
            CHANNEL_ALERTS,
            "تنبيهات الصيد الفورية (صوت واهتزاز)",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "إشعارات واضحة من أعلى الشاشة مع أزرار الرد والفتح المباشر"
            enableVibration(true)
            enableLights(true)
            lightColor = Color.parseColor("#10B981")
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }

        val silentAlertsChannel = NotificationChannel(
            CHANNEL_ALERTS_SILENT,
            "تنبيهات الصيد الفورية (صامت)",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "إشعارات واضحة من أعلى الشاشة بدون صوت أو اهتزاز"
            setSound(null, null)
            enableVibration(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }

        manager.createNotificationChannel(foregroundChannel)
        manager.createNotificationChannel(alertsChannel)
        manager.createNotificationChannel(silentAlertsChannel)
    }

    fun buildForegroundNotification(): Notification {
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(context, CHANNEL_FOREGROUND)
            .setSmallIcon(R.drawable.ic_radar_notification)
            .setContentTitle("رادار حلها بلس")
            .setContentText("الرادار نشط - يراقب واتساب وتليجرام")
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)
            .build()
    }

    fun showInteractiveHuntNotification(
        payload: HuntAlertPayload,
        soundAndVibrate: Boolean
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val notifId = alertNotificationId.incrementAndGet()
        val channelId = if (soundAndVibrate) CHANNEL_ALERTS else CHANNEL_ALERTS_SILENT

        val openMessageIntent = buildActionIntent(
            action = HuntAlertActionReceiver.ACTION_OPEN_MESSAGE,
            payload = payload,
            notificationId = notifId
        )
        val openMessagePending = PendingIntent.getBroadcast(
            context,
            notifId * 10 + 1,
            openMessageIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val privateChatIntent = buildActionIntent(
            action = HuntAlertActionReceiver.ACTION_PRIVATE_CHAT,
            payload = payload,
            notificationId = notifId
        )
        val privateChatPending = PendingIntent.getBroadcast(
            context,
            notifId * 10 + 2,
            privateChatIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val directReplyIntent = buildActionIntent(
            action = HuntAlertActionReceiver.ACTION_DIRECT_REPLY,
            payload = payload,
            notificationId = notifId
        )
        val replyFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val directReplyPending = PendingIntent.getBroadcast(
            context,
            notifId * 10 + 3,
            directReplyIntent,
            replyFlags
        )

        val remoteInput = RemoteInput.Builder(HuntAlertActionReceiver.KEY_DIRECT_REPLY_TEXT)
            .setLabel("اكتب ردك السريع...")
            .build()

        val replyAction = NotificationCompat.Action.Builder(
            R.drawable.ic_radar_notification,
            "إرسال رد",
            directReplyPending
        )
            .addRemoteInput(remoteInput)
            .setAllowGeneratedReplies(true)
            .build()

        val appName = TargetPackages.displayName(payload.appPackage)
        val senderDisplay = payload.senderName.ifBlank { payload.groupName.ifBlank { "مرسل" } }
        val title = "صيدة [${payload.matchedKeyword}] • $appName"
        val subHeader = if (payload.isGroupChat) {
            "$senderDisplay  •  مجموعة: ${payload.groupName}"
        } else {
            senderDisplay
        }
        val snippet = payload.messageText.take(260)

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_radar_notification)
            .setColor(Color.parseColor("#10B981"))
            .setColorized(true)
            .setContentTitle(title)
            .setContentText("$subHeader: $snippet")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .setBigContentTitle(title)
                    .setSummaryText(subHeader)
                    .bigText("$subHeader\n\n$snippet")
            )
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setDefaults(if (soundAndVibrate) NotificationCompat.DEFAULT_ALL else 0)
            .setAutoCancel(true)
            .setContentIntent(openMessagePending)
            .addAction(replyAction)
            .addAction(
                R.drawable.ic_radar_notification,
                if (payload.isGroupChat) "فتح في الجروب" else "فتح الرسالة",
                openMessagePending
            )
            .addAction(
                R.drawable.ic_radar_notification,
                "مراسلة خاص",
                privateChatPending
            )
            .build()

        NotificationManagerCompat.from(context).notify(notifId, notification)
    }

    private fun buildActionIntent(
        action: String,
        payload: HuntAlertPayload,
        notificationId: Int
    ): Intent {
        return Intent(context, HuntAlertActionReceiver::class.java).apply {
            this.action = action
            putExtra(HuntAlertActionReceiver.EXTRA_HUNT_ID, payload.huntId)
            putExtra(HuntAlertActionReceiver.EXTRA_NOTIFICATION_ID, notificationId)
            putExtra(HuntAlertActionReceiver.EXTRA_APP_PACKAGE, payload.appPackage)
            putExtra(HuntAlertActionReceiver.EXTRA_SENDER_NAME, payload.senderName)
            putExtra(HuntAlertActionReceiver.EXTRA_MESSAGE_TEXT, payload.messageText)
            putExtra(HuntAlertActionReceiver.EXTRA_IS_PREVIEW, payload.isPreview)
        }
    }
}
