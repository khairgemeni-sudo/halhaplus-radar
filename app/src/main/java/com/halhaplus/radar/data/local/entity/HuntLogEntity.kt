package com.halhaplus.radar.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

object HuntStatus {
    const val REPLIED = "REPLIED"
    const val ALERT_ONLY = "ALERT_ONLY"
    const val SKIPPED_COOLDOWN = "SKIPPED_COOLDOWN"
    const val SKIPPED_LIMIT = "SKIPPED_LIMIT"
    const val FAILED = "FAILED"
}

@Entity(tableName = "hunt_logs")
data class HuntLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val appPackage: String,
    val groupName: String,
    val senderName: String,
    val messageText: String,
    val matchedRuleName: String,
    val matchedKeyword: String,
    val status: String,
    val replySent: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
