package com.halhaplus.radar.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rules")
data class RuleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val isEnabled: Boolean = true,
    val targetWhatsApp: Boolean = true,
    val targetTelegram: Boolean = true,
    val positiveKeywords: String,
    val negativeKeywords: String = "",
    val includedGroups: String = "",
    val excludedGroups: String = "",
    val isAutoReplyEnabled: Boolean = false,
    val replyTemplate: String = ""
)
