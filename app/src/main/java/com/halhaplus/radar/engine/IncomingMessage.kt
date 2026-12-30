package com.halhaplus.radar.engine

object TargetPackages {
    const val WHATSAPP = "com.whatsapp"
    const val WHATSAPP_BUSINESS = "com.whatsapp.w4b"
    const val TELEGRAM = "org.telegram.messenger"
    const val TELEGRAM_WEB = "org.telegram.messenger.web"

    val ALL = setOf(
        WHATSAPP,
        WHATSAPP_BUSINESS,
        TELEGRAM,
        TELEGRAM_WEB
    )

    fun isWhatsApp(packageName: String): Boolean =
        packageName == WHATSAPP || packageName == WHATSAPP_BUSINESS

    fun isTelegram(packageName: String): Boolean =
        packageName == TELEGRAM || packageName == TELEGRAM_WEB

    fun displayName(packageName: String): String = when (packageName) {
        WHATSAPP -> "واتساب"
        WHATSAPP_BUSINESS -> "واتساب أعمال"
        TELEGRAM, TELEGRAM_WEB -> "تليجرام"
        else -> packageName
    }
}

data class IncomingMessage(
    val appPackage: String,
    val groupName: String,
    val senderName: String,
    val messageText: String,
    val timestamp: Long
) {
    fun deduplicationKey(): String {
        val raw = "$appPackage|${groupName.trim()}|${senderName.trim()}|${messageText.trim()}"
        return raw.hashCode().toString() + "_" + raw.length
    }
}
