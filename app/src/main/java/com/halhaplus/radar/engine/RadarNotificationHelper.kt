package com.halhaplus.radar.engine

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.halhaplus.radar.MainActivity
import com.halhaplus.radar.R
import java.util.concurrent.atomic.AtomicInteger

class RadarNotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_FOREGROUND = "radar_foreground_channel"
        const val CHANNEL_ALERTS = "radar_hunt_alerts_channel"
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
            "تنبيهات الصيد الفورية",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "تنبيهات عالية الأولوية عند التقاط رسالة مطابقة للقواعد"
            enableVibration(true)
        }

        manager.createNotificationChannel(foregroundChannel)
        manager.createNotificationChannel(alertsChannel)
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

    fun showHuntAlertNotification(
        matchedKeyword: String,
        groupName: String,
        senderName: String,
        messageText: String,
        appPackage: String
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            1,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val appName = TargetPackages.displayName(appPackage)
        val header = if (groupName.isNotBlank() && groupName != senderName) {
            "$groupName • $senderName"
        } else {
            senderName.ifBlank { groupName }
        }
        val snippet = messageText.take(180)

        val notification = NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setSmallIcon(R.drawable.ic_radar_notification)
            .setContentTitle("صيدة جديدة [$matchedKeyword] • $appName")
            .setContentText("$header: $snippet")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("$header\n$snippet")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context)
            .notify(alertNotificationId.incrementAndGet(), notification)
    }
}
