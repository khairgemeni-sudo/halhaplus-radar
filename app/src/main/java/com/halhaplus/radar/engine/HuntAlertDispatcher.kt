package com.halhaplus.radar.engine

import com.halhaplus.radar.data.preferences.AlertDisplayMode
import com.halhaplus.radar.data.preferences.RadarSettings

class HuntAlertDispatcher(
    private val notificationHelper: RadarNotificationHelper,
    private val overlayManager: HuntOverlayManager
) {

    fun dispatchAlert(payload: HuntAlertPayload, settings: RadarSettings) {
        when (settings.alertDisplayMode) {
            AlertDisplayMode.TOP_BANNER -> {
                notificationHelper.showInteractiveHuntNotification(
                    payload = payload,
                    soundAndVibrate = settings.alertSoundAndVibrate
                )
            }

            AlertDisplayMode.SIDE_FLOATING -> {
                val shown = overlayManager.showOverlay(
                    payload = payload,
                    mode = AlertDisplayMode.SIDE_FLOATING,
                    floatingSide = settings.floatingSide,
                    autoDismissSec = settings.overlayAutoDismissSec,
                    themeStyle = settings.themeStyle
                )
                if (!shown) {
                    notificationHelper.showInteractiveHuntNotification(
                        payload = payload,
                        soundAndVibrate = settings.alertSoundAndVibrate
                    )
                }
            }

            AlertDisplayMode.CENTER_POPUP -> {
                val shown = overlayManager.showOverlay(
                    payload = payload,
                    mode = AlertDisplayMode.CENTER_POPUP,
                    floatingSide = settings.floatingSide,
                    autoDismissSec = 0,
                    themeStyle = settings.themeStyle
                )
                if (!shown) {
                    notificationHelper.showInteractiveHuntNotification(
                        payload = payload,
                        soundAndVibrate = settings.alertSoundAndVibrate
                    )
                }
            }

            AlertDisplayMode.BOTH_TOP_AND_SIDE -> {
                notificationHelper.showInteractiveHuntNotification(
                    payload = payload,
                    soundAndVibrate = settings.alertSoundAndVibrate
                )
                overlayManager.showOverlay(
                    payload = payload,
                    mode = AlertDisplayMode.SIDE_FLOATING,
                    floatingSide = settings.floatingSide,
                    autoDismissSec = settings.overlayAutoDismissSec,
                    themeStyle = settings.themeStyle
                )
            }
        }
    }

    fun showPreviewAlert(settings: RadarSettings) {
        val samplePayload = HuntAlertPayload(
            huntId = -1L,
            appPackage = TargetPackages.WHATSAPP,
            groupName = "سوق الخدمات والمشاريع",
            senderName = "أبو محمد (+967771234567)",
            messageText = "السلام عليكم، مطلوب مبرمج أندرويد محترف لتنفيذ تطبيق بشكل عاجل، من يتوفر يتواصل معي.",
            matchedRuleName = "قاعدة تجريبية",
            matchedKeyword = "مطلوب مبرمج",
            suggestedReply = "أهلاً أبو محمد، متوفرين لخدمتك فوراً، تواصل معنا على الخاص.",
            status = "ALERT_ONLY",
            isGroupChat = true,
            isPreview = true
        )
        dispatchAlert(samplePayload, settings)
    }
}
