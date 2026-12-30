package com.halhaplus.radar.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.halhaplus.radar.data.local.entity.HuntLogEntity
import com.halhaplus.radar.data.local.entity.HuntStatus
import com.halhaplus.radar.engine.TargetPackages
import com.halhaplus.radar.ui.theme.RadarOutline
import com.halhaplus.radar.ui.theme.RadarPrimary
import com.halhaplus.radar.ui.theme.RadarSecondary
import com.halhaplus.radar.ui.theme.RadarSurface
import com.halhaplus.radar.ui.theme.RadarSurfaceVariant
import com.halhaplus.radar.ui.theme.RadarTextSecondary
import com.halhaplus.radar.ui.theme.StatusError
import com.halhaplus.radar.ui.theme.StatusWarning
import com.halhaplus.radar.ui.theme.TelegramBlue
import com.halhaplus.radar.ui.theme.WhatsAppGreen
import com.halhaplus.radar.util.TimeUtils

@Composable
fun HuntLogCard(
    log: HuntLogEntity,
    onCopyMessage: (String) -> Unit,
    onOpenDirect: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isWhatsApp = TargetPackages.isWhatsApp(log.appPackage)
    val appBadgeColor = if (isWhatsApp) WhatsAppGreen else TelegramBlue
    val appBadgeText = TargetPackages.displayName(log.appPackage)

    val (statusLabel, statusColor) = when (log.status) {
        HuntStatus.REPLIED -> "تم الرد" to RadarPrimary
        HuntStatus.ALERT_ONLY -> "تنبيه فقط" to RadarSecondary
        HuntStatus.SKIPPED_COOLDOWN -> "فترة التهدئة" to StatusWarning
        HuntStatus.SKIPPED_LIMIT -> "الحد اليومي" to StatusWarning
        HuntStatus.FAILED -> "فشل الرد" to StatusError
        else -> log.status to RadarTextSecondary
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = RadarSurface),
        border = BorderStroke(1.dp, RadarOutline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = appBadgeColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(appBadgeColor)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = appBadgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = appBadgeColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Surface(
                        color = statusColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = statusLabel,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onOpenDirect != null) {
                        IconButton(
                            onClick = onOpenDirect,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OpenInNew,
                                contentDescription = "فتح الرسالة مباشرة",
                                tint = RadarSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = { onCopyMessage(log.messageText) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "نسخ الرسالة",
                            tint = RadarTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val titleLine = if (log.groupName.isNotBlank() && log.groupName != log.senderName) {
                "${log.groupName} • ${log.senderName}"
            } else {
                log.senderName.ifBlank { log.groupName.ifBlank { "محادثة" } }
            }
            Text(
                text = titleLine,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = log.messageText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )

            if (!log.replySent.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = RadarSurfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "الرد المرسل: ${log.replySent}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = RadarPrimary,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = RadarPrimary.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = "# ${log.matchedKeyword}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = RadarPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Text(
                    text = TimeUtils.formatTimestamp(log.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF8B94A6)
                )
            }
        }
    }
}
