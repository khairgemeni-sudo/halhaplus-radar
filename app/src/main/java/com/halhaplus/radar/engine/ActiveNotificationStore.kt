package com.halhaplus.radar.engine

import android.app.Notification
import android.app.PendingIntent
import java.util.LinkedHashMap

data class HuntAlertPayload(
    val huntId: Long,
    val appPackage: String,
    val groupName: String,
    val senderName: String,
    val messageText: String,
    val matchedRuleName: String,
    val matchedKeyword: String,
    val suggestedReply: String,
    val status: String,
    val isGroupChat: Boolean = groupName.isNotBlank() && groupName != senderName,
    val isPreview: Boolean = false
)

data class CachedNotificationRef(
    val huntId: Long,
    val notification: Notification,
    val contentIntent: PendingIntent?,
    val appPackage: String,
    val senderName: String,
    val groupName: String
)

class ActiveNotificationStore(
    private val maxEntries: Int = 50
) {
    private val store = object : LinkedHashMap<Long, CachedNotificationRef>(maxEntries, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Long, CachedNotificationRef>?): Boolean {
            return size > maxEntries
        }
    }

    @Synchronized
    fun put(ref: CachedNotificationRef) {
        store[ref.huntId] = ref
    }

    @Synchronized
    fun get(huntId: Long): CachedNotificationRef? = store[huntId]

    @Synchronized
    fun clear() {
        store.clear()
    }
}
