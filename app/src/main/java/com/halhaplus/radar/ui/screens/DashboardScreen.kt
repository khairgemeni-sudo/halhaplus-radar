package com.halhaplus.radar.ui.screens

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.halhaplus.radar.engine.HuntActionExecutor
import com.halhaplus.radar.ui.components.HuntLogCard
import com.halhaplus.radar.ui.theme.LocalRadarColors
import com.halhaplus.radar.ui.viewmodel.DashboardViewModel
import com.halhaplus.radar.util.PermissionUtils

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    actionExecutor: HuntActionExecutor,
    modifier: Modifier = Modifier
) {
    val colors = LocalRadarColors.current
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val postNotificationsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshPermissions(context)
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshPermissions(context)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            RadarToggleCard(
                isActive = uiState.isRadarEnabled,
                alertModeLabel = uiState.alertDisplayMode.label,
                onToggle = {
                    if (!uiState.isRadarEnabled && !uiState.permissions.hasNotificationListener) {
                        Toast.makeText(
                            context,
                            "يرجى تفعيل صلاحية الوصول للإشعارات أولاً",
                            Toast.LENGTH_SHORT
                        ).show()
                        PermissionUtils.openNotificationListenerSettings(context)
                    } else {
                        viewModel.toggleRadar(context)
                    }
                }
            )
        }

        if (!uiState.permissions.hasNotificationListener) {
            item {
                PermissionWarningCard(
                    icon = Icons.Rounded.Security,
                    title = "صلاحية الوصول للإشعارات مطلوبة",
                    description = "مطلوبة لقراءة إشعارات واتساب وتليجرام محلياً على جهازك.",
                    actionLabel = "تفعيل الآن",
                    onAction = { PermissionUtils.openNotificationListenerSettings(context) }
                )
            }
        }

        if (uiState.alertDisplayMode.requiresOverlayPermission && !uiState.permissions.hasOverlayPermission) {
            item {
                PermissionWarningCard(
                    icon = Icons.Rounded.Layers,
                    title = "صلاحية الظهور فوق التطبيقات مطلوبة",
                    description = "مطلوبة لإظهار النافذة العائمة الجانبية أو الإشعار المنبثق وسط الشاشة.",
                    actionLabel = "السماح بالظهور",
                    onAction = { PermissionUtils.openOverlayPermissionSettings(context) }
                )
            }
        }

        if (!uiState.permissions.hasPostNotifications && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            item {
                PermissionWarningCard(
                    icon = Icons.Rounded.NotificationsActive,
                    title = "صلاحية إرسال الإشعارات غير مفعّلة",
                    description = "مطلوبة لعرض إشعار الخدمة المستمرة وتنبيهات الصيد الفورية.",
                    actionLabel = "منح الصلاحية",
                    onAction = {
                        postNotificationsLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                )
            }
        }

        if (!uiState.permissions.isIgnoringBatteryOptimizations) {
            item {
                PermissionWarningCard(
                    icon = Icons.Rounded.BatteryAlert,
                    title = "تحسين البطارية قد يوقف الرادار",
                    description = "استثنِ التطبيق من تحسين البطارية لضمان استمرار العمل في الخلفية.",
                    actionLabel = "استثناء التطبيق",
                    onAction = { PermissionUtils.requestIgnoreBatteryOptimizations(context) }
                )
            }
        }

        item {
            Text(
                text = "إحصائيات اليوم",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCompactCard(
                    title = "الرسائل المفحوصة",
                    value = uiState.scannedToday.toString(),
                    accentColor = colors.accent,
                    modifier = Modifier.weight(1f)
                )
                StatCompactCard(
                    title = "الصيدات",
                    value = uiState.huntedToday.toString(),
                    accentColor = colors.warning,
                    modifier = Modifier.weight(1f)
                )
                StatCompactCard(
                    title = "الردود المرسلة",
                    value = uiState.repliedToday.toString(),
                    accentColor = colors.success,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Text(
                text = "أحدث الصيدات",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary
            )
        }

        if (uiState.recentHunts.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.surface),
                    border = BorderStroke(1.dp, colors.surfaceBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Radar,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "لا توجد صيدات مسجلة حتى الآن",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "أضف قواعد كلمات مفتاحية وفعّل الرادار لبدء الرصد الفوري.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(uiState.recentHunts, key = { it.id }) { log ->
                HuntLogCard(
                    log = log,
                    onCopyMessage = { text ->
                        clipboardManager.setText(AnnotatedString(text))
                        Toast.makeText(context, "تم نسخ الرسالة", Toast.LENGTH_SHORT).show()
                    },
                    onOpenDirect = {
                        actionExecutor.openMessageDirectly(log.id, log.appPackage)
                    }
                )
            }
        }
    }
}

@Composable
private fun RadarToggleCard(
    isActive: Boolean,
    alertModeLabel: String,
    onToggle: () -> Unit
) {
    val colors = LocalRadarColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "radarPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val statusAccent = if (isActive) colors.accent else colors.danger

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(
            width = 1.2.dp,
            color = if (isActive) colors.accent.copy(alpha = 0.55f) else colors.surfaceBorder
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(54.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isActive) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .scale(pulseScale)
                                .clip(CircleShape)
                                .background(colors.accent.copy(alpha = 0.22f))
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                if (isActive) {
                                    Brush.linearGradient(listOf(colors.accent, colors.accent2))
                                } else {
                                    Brush.linearGradient(
                                        listOf(colors.dangerSoft, colors.dangerSoft)
                                    )
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Radar,
                            contentDescription = null,
                            tint = if (isActive) colors.accentContrast else statusAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isActive) "الرادار نشط الآن" else "الرادار متوقف",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "نمط التنبيه: $alertModeLabel",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.accent
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onToggle,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isActive) colors.danger else colors.accent,
                    contentColor = if (isActive) Color.White else colors.accentContrast
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.PowerSettingsNew,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isActive) "إيقاف الرادار" else "تشغيل الرادار",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun PermissionWarningCard(
    icon: ImageVector,
    title: String,
    description: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    val colors = LocalRadarColors.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.warningSoft),
        border = BorderStroke(1.dp, colors.warning.copy(alpha = 0.48f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = colors.warning.copy(alpha = 0.18f),
                shape = CircleShape,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.warning,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onAction,
                    border = BorderStroke(1.dp, colors.warning),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = actionLabel,
                        color = colors.warning,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCompactCard(
    title: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = LocalRadarColors.current
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.surfaceBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                color = colors.surfaceElevated,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = title,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}
