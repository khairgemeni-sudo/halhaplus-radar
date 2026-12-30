package com.halhaplus.radar.engine

import android.app.ActivityOptions
import android.app.Notification
import android.app.PendingIntent
import android.app.RemoteInput
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.core.app.NotificationCompat

class HuntActionExecutor(
    private val context: Context,
    private val notificationStore: ActiveNotificationStore
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    fun openMessageDirectly(huntId: Long, appPackage: String): Boolean {
        val cached = notificationStore.get(huntId)
        val contentIntent = cached?.contentIntent
        if (contentIntent != null) {
            try {
                sendPendingIntentFromBackground(contentIntent)
                return true
            } catch (_: Exception) {
                // Fall through to launching app package
            }
        }
        return launchAppPackage(appPackage)
    }

    fun openPrivateChat(appPackage: String, senderName: String): Boolean {
        val isWhatsApp = TargetPackages.isWhatsApp(appPackage)
        val isTelegram = TargetPackages.isTelegram(appPackage)

        if (isWhatsApp) {
            val digits = extractPhoneDigits(senderName)
            if (digits != null) {
                val uri = Uri.parse("https://wa.me/$digits")
                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                    setPackage(appPackage)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                try {
                    context.startActivity(intent)
                    return true
                } catch (_: Exception) {
                    val genericIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    try {
                        context.startActivity(genericIntent)
                        return true
                    } catch (_: Exception) {
                        // Fall back to app launch
                    }
                }
            }
        } else if (isTelegram) {
            val username = extractTelegramUsername(senderName)
            if (username != null) {
                val uri = Uri.parse("tg://resolve?domain=$username")
                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                    setPackage(appPackage)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                try {
                    context.startActivity(intent)
                    return true
                } catch (_: Exception) {
                    // Fall back to app launch
                }
            }
        }

        if (senderName.isNotBlank()) {
            copyToClipboard("اسم المرسل", senderName)
            showToast("تم نسخ اسم المرسل ($senderName) وفتح ${TargetPackages.displayName(appPackage)}")
        }
        return launchAppPackage(appPackage)
    }

    fun sendRemoteInputReplyByHuntId(huntId: Long, replyText: String): Boolean {
        if (replyText.isBlank()) return false
        val cached = notificationStore.get(huntId) ?: return false
        return sendRemoteInputReply(cached.notification, replyText)
    }

    fun sendRemoteInputReply(notification: Notification, replyText: String): Boolean {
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

    fun copyToClipboard(label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun showToast(message: String) {
        mainHandler.post {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    private fun launchAppPackage(appPackage: String): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(appPackage)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                context.startActivity(launchIntent)
                return true
            } catch (_: Exception) {
                return false
            }
        }
        showToast("تعذر فتح ${TargetPackages.displayName(appPackage)}")
        return false
    }

    private fun sendPendingIntentFromBackground(pendingIntent: PendingIntent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val options = ActivityOptions.makeBasic()
                .setPendingIntentBackgroundActivityStartMode(
                    ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
                )
            pendingIntent.send(
                context,
                0,
                null,
                null,
                null,
                null,
                options.toBundle()
            )
        } else {
            pendingIntent.send()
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

    private fun extractPhoneDigits(raw: String): String? {
        val normalized = raw
            .replace("٠", "0").replace("١", "1").replace("٢", "2")
            .replace("٣", "3").replace("٤", "4").replace("٥", "5")
            .replace("٦", "6").replace("٧", "7").replace("٨", "8")
            .replace("٩", "9")
        val digits = normalized.filter { it.isDigit() }
        return if (digits.length in 8..15) digits else null
    }

    private fun extractTelegramUsername(raw: String): String? {
        val match = Regex("@([A-Za-z0-9_]{5,32})").find(raw)
        return match?.groupValues?.getOrNull(1)
    }
}
