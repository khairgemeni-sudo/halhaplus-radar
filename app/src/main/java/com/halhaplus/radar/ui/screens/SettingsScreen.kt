package com.halhaplus.radar.ui.screens

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.halhaplus.radar.data.preferences.AlertDisplayMode
import com.halhaplus.radar.data.preferences.FloatingSide
import com.halhaplus.radar.ui.components.LiquidPillButton
import com.halhaplus.radar.ui.theme.AppThemeStyle
import com.halhaplus.radar.ui.theme.LocalRadarColors
import com.halhaplus.radar.ui.viewmodel.SettingsViewModel
import com.halhaplus.radar.util.PermissionUtils
import com.halhaplus.radar.util.RadarPermissionsState

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onReplayOnboarding: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalRadarColors.current
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    var minDelayText by remember { mutableStateOf(settings.minDelaySec.toString()) }
    var maxDelayText by remember { mutableStateOf(settings.maxDelaySec.toString()) }
    var cooldownText by remember { mutableStateOf(settings.cooldownMinutes.toString()) }
    var dailyLimitText by remember { mutableStateOf(settings.dailyLimit.toString()) }
    var permissionsState by remember { mutableStateOf(RadarPermissionsState()) }

    val postNotificationsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        permissionsState = PermissionUtils.checkPermissions(context)
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        permissionsState = PermissionUtils.checkPermissions(context)
    }

    LaunchedEffect(settings.minDelaySec, settings.maxDelaySec, settings.cooldownMinutes, settings.dailyLimit) {
        minDelayText = settings.minDelaySec.toString()
        maxDelayText = settings.maxDelaySec.toString()
        cooldownText = settings.cooldownMinutes.toString()
        dailyLimitText = settings.dailyLimit.toString()
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colors.accent,
        unfocusedBorderColor = colors.surfaceBorder,
        focusedLabelColor = colors.accent,
        unfocusedLabelColor = colors.textSecondary,
        focusedTextColor = colors.textPrimary,
        unfocusedTextColor = colors.textPrimary,
        cursorColor = colors.accent
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "الإعدادات والمظهر",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )
                Text(
                    text = "اختر ثيم التطبيق، خصّص الإشعارات العائمة، واضبط حدود الأمان",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
        }

        // 4-Theme Selector Studio Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = BorderStroke(1.dp, colors.surfaceBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "ثيم التطبيق (5 ثيمات فاخرة)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }

                    val themeRows = AppThemeStyle.entries.chunked(2)
                    themeRows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { theme ->
                                val selected = settings.themeStyle == theme
                                ThemeOptionCard(
                                    theme = theme,
                                    selected = selected,
                                    onClick = { viewModel.setThemeStyle(theme) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Alert Style Customization Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = BorderStroke(1.dp, colors.surfaceBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "نمط عرض تنبيه الصيدة",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "اختر الطريقة التي تفضلها لظهور الرسالة وأزرار الرد والفتح المباشر:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )

                    AlertDisplayMode.entries.forEach { mode ->
                        val selected = settings.alertDisplayMode == mode
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.setAlertDisplayMode(mode) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) colors.accentSoft else colors.surfaceElevated,
                            border = BorderStroke(
                                1.dp,
                                if (selected) colors.accent else colors.surfaceBorderSubtle
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selected,
                                    onClick = { viewModel.setAlertDisplayMode(mode) },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = colors.accent,
                                        unselectedColor = colors.textSecondary
                                    )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = mode.description,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                        }
                    }

                    if (settings.alertDisplayMode == AlertDisplayMode.SIDE_FLOATING ||
                        settings.alertDisplayMode == AlertDisplayMode.BOTH_TOP_AND_SIDE
                    ) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "جهة ظهور النافذة العائمة",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FloatingSide.entries.forEach { side ->
                                val selected = settings.floatingSide == side
                                FilterChip(
                                    selected = selected,
                                    onClick = { viewModel.setFloatingSide(side) },
                                    label = { Text(side.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = colors.surfaceElevated,
                                        labelColor = colors.textSecondary,
                                        selectedContainerColor = colors.accentSoft,
                                        selectedLabelColor = colors.accent
                                    )
                                )
                            }
                        }

                        Text(
                            text = "مدة بقاء النافذة الجانبية",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textSecondary
                        )
                        val durations = listOf(8 to "8 ثوانٍ", 15 to "15 ثانية", 30 to "30 ثانية", 0 to "حتى الإغلاق")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            durations.forEach { (sec, label) ->
                                val selected = settings.overlayAutoDismissSec == sec
                                FilterChip(
                                    selected = selected,
                                    onClick = { viewModel.setOverlayAutoDismissSec(sec) },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = colors.surfaceElevated,
                                        labelColor = colors.textSecondary,
                                        selectedContainerColor = colors.accentSoft,
                                        selectedLabelColor = colors.accent
                                    )
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "إظهار التنبيه لجميع الصيدات",
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "يعرض التنبيه التفاعلي حتى عند تفعيل الرد التلقائي.",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary
                            )
                        }
                        Switch(
                            checked = settings.showAlertOnAllHunts,
                            onCheckedChange = { viewModel.setShowAlertOnAllHunts(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.accentContrast,
                                checkedTrackColor = colors.accent,
                                uncheckedTrackColor = colors.surfaceElevated
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "الصوت والاهتزاز للتنبيه",
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "تنبيه صوتي واهتزاز واضح عند التقاط رسالة جديدة.",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary
                            )
                        }
                        Switch(
                            checked = settings.alertSoundAndVibrate,
                            onCheckedChange = { viewModel.setAlertSoundAndVibrate(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.accentContrast,
                                checkedTrackColor = colors.accent,
                                uncheckedTrackColor = colors.surfaceElevated
                            )
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            if (settings.alertDisplayMode.requiresOverlayPermission &&
                                !PermissionUtils.canDrawOverlays(context)
                            ) {
                                Toast.makeText(
                                    context,
                                    "يرجى تفعيل صلاحية الظهور فوق التطبيقات لعرض النوافذ العائمة",
                                    Toast.LENGTH_LONG
                                ).show()
                                PermissionUtils.openOverlayPermissionSettings(context)
                            } else {
                                viewModel.triggerPreviewAlert()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, colors.accent)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "تجربة التنبيه الآن",
                            color = colors.accent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = BorderStroke(1.dp, colors.surfaceBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "المفتاح الرئيسي للرد التلقائي",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "عند إيقافه، يتحول التطبيق بالكامل لوضع التنبيه فقط.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    }
                    Switch(
                        checked = settings.isMasterAutoReplyEnabled,
                        onCheckedChange = { viewModel.setMasterAutoReply(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.accentContrast,
                            checkedTrackColor = colors.accent,
                            uncheckedTrackColor = colors.surfaceElevated
                        )
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = BorderStroke(1.dp, colors.surfaceBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "ضوابط الحماية والمحاكاة البشرية",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = minDelayText,
                            onValueChange = { minDelayText = it.filter(Char::isDigit) },
                            label = { Text("أقل تأخير (ثانية)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = fieldColors
                        )
                        OutlinedTextField(
                            value = maxDelayText,
                            onValueChange = { maxDelayText = it.filter(Char::isDigit) },
                            label = { Text("أقصى تأخير (ثانية)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = fieldColors
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = cooldownText,
                            onValueChange = { cooldownText = it.filter(Char::isDigit) },
                            label = { Text("فترة التهدئة (دقيقة)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = fieldColors
                        )
                        OutlinedTextField(
                            value = dailyLimitText,
                            onValueChange = { dailyLimitText = it.filter(Char::isDigit) },
                            label = { Text("الحد اليومي للردود") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = fieldColors
                        )
                    }

                    LiquidPillButton(
                        text = "حفظ إعدادات الحماية",
                        onClick = {
                            val minD = minDelayText.toIntOrNull() ?: settings.minDelaySec
                            val maxD = maxDelayText.toIntOrNull() ?: settings.maxDelaySec
                            val cool = cooldownText.toIntOrNull() ?: settings.cooldownMinutes
                            val limit = dailyLimitText.toIntOrNull() ?: settings.dailyLimit
                            viewModel.updateDelayRange(minD, maxD.coerceAtLeast(minD))
                            viewModel.updateCooldownMinutes(cool)
                            viewModel.updateDailyLimit(limit)
                            Toast.makeText(context, "تم حفظ إعدادات الحماية", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            Text(
                text = "صلاحيات النظام",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PermissionShortcutCard(
                    icon = Icons.Rounded.Security,
                    title = "الوصول إلى الإشعارات",
                    subtitle = "السماح للرادار بقراءة إشعارات واتساب وتليجرام",
                    isGranted = permissionsState.hasNotificationListener,
                    onClick = { PermissionUtils.openNotificationListenerSettings(context) }
                )

                PermissionShortcutCard(
                    icon = Icons.Rounded.Layers,
                    title = "الظهور فوق التطبيقات الأخرى",
                    subtitle = "مطلوب للنافذة العائمة الجانبية والإشعار المنبثق وسط الشاشة",
                    isGranted = permissionsState.hasOverlayPermission,
                    onClick = { PermissionUtils.openOverlayPermissionSettings(context) }
                )

                PermissionShortcutCard(
                    icon = Icons.Rounded.NotificationsActive,
                    title = "إذن إرسال الإشعارات",
                    subtitle = "عرض إشعار حالة الرادار وتنبيهات الصيد من الأعلى",
                    isGranted = permissionsState.hasPostNotifications,
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            postNotificationsLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                )

                PermissionShortcutCard(
                    icon = Icons.Rounded.BatteryChargingFull,
                    title = "استثناء تحسين البطارية",
                    subtitle = "منع النظام من إيقاف الرادار في الخلفية",
                    isGranted = permissionsState.isIgnoringBatteryOptimizations,
                    onClick = { PermissionUtils.requestIgnoreBatteryOptimizations(context) }
                )

                Spacer(modifier = Modifier.height(6.dp))

                LiquidPillButton(
                    text = "إعادة عرض الدليل التعليمي",
                    icon = Icons.Rounded.PlayArrow,
                    outlined = true,
                    onClick = onReplayOnboarding,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ThemeOptionCard(
    theme: AppThemeStyle,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalRadarColors.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) colors.accentSoft else colors.surfaceElevated,
        border = BorderStroke(
            width = if (selected) 1.8.dp else 1.dp,
            color = if (selected) colors.accent else colors.surfaceBorderSubtle
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Dual color swatch preview (background + accent)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(theme.previewBg)
                    )
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(theme.previewAccent)
                    )
                }

                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "مختار",
                        tint = colors.accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = theme.shortLabel,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                maxLines = 1
            )
            Text(
                text = theme.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun PermissionShortcutCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isGranted: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalRadarColors.current
    val statusColor = if (isGranted) colors.success else colors.warning
    val statusText = if (isGranted) "مفعّل" else "غير مفعّل"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.surfaceBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = statusColor
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary
                )
            }
            Surface(
                color = statusColor.copy(alpha = 0.16f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = statusText,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor
                )
            }
        }
    }
}
