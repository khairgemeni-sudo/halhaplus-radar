package com.halhaplus.radar.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.halhaplus.radar.data.local.entity.RuleEntity
import com.halhaplus.radar.ui.theme.LocalRadarColors

@Composable
fun RuleEditorDialog(
    initialRule: RuleEntity?,
    onDismiss: () -> Unit,
    onSave: (RuleEntity) -> Unit
) {
    val colors = LocalRadarColors.current
    var name by remember { mutableStateOf(initialRule?.name ?: "") }
    var targetWhatsApp by remember { mutableStateOf(initialRule?.targetWhatsApp ?: true) }
    var targetTelegram by remember { mutableStateOf(initialRule?.targetTelegram ?: true) }
    var positiveKeywords by remember { mutableStateOf(initialRule?.positiveKeywords ?: "") }
    var negativeKeywords by remember { mutableStateOf(initialRule?.negativeKeywords ?: "") }
    var includedGroups by remember { mutableStateOf(initialRule?.includedGroups ?: "") }
    var excludedGroups by remember { mutableStateOf(initialRule?.excludedGroups ?: "") }
    var isAutoReplyEnabled by remember { mutableStateOf(initialRule?.isAutoReplyEnabled ?: false) }
    var replyTemplate by remember {
        mutableStateOf(
            initialRule?.replyTemplate ?: "أهلاً {الاسم}، متوفرين لخدمتك فوراً، تواصل معنا على الخاص."
        )
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colors.accent,
        unfocusedBorderColor = colors.surfaceBorder,
        focusedLabelColor = colors.accent,
        unfocusedLabelColor = colors.textSecondary,
        focusedTextColor = colors.textPrimary,
        unfocusedTextColor = colors.textPrimary,
        cursorColor = colors.accent
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(22.dp),
            color = colors.surfaceSolid,
            border = BorderStroke(1.dp, colors.surfaceBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Text(
                    text = if (initialRule == null) "إضافة قاعدة جديدة" else "تعديل القاعدة",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            validationError = null
                        },
                        label = { Text("اسم القاعدة") },
                        placeholder = { Text("مثال: طلبات البرمجة والتصميم") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = textFieldColors
                    )

                    Text(
                        text = "التطبيقات المستهدفة",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = targetWhatsApp,
                                onCheckedChange = { targetWhatsApp = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = colors.accent,
                                    checkmarkColor = colors.accentContrast
                                )
                            )
                            Text("واتساب", style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = targetTelegram,
                                onCheckedChange = { targetTelegram = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = colors.accent,
                                    checkmarkColor = colors.accentContrast
                                )
                            )
                            Text("تليجرام", style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
                        }
                    }

                    OutlinedTextField(
                        value = positiveKeywords,
                        onValueChange = {
                            positiveKeywords = it
                            validationError = null
                        },
                        label = { Text("الكلمات المفتاحية (افصل بفاصلة أو سطر جديد)") },
                        placeholder = { Text("مطلوب مبرمج، احتاج تطبيق، تصميم موقع") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                        colors = textFieldColors
                    )

                    OutlinedTextField(
                        value = negativeKeywords,
                        onValueChange = { negativeKeywords = it },
                        label = { Text("كلمات مستبعدة (اختياري)") },
                        placeholder = { Text("مجاني، تطوع، تدريب") },
                        minLines = 1,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                        colors = textFieldColors
                    )

                    OutlinedTextField(
                        value = includedGroups,
                        onValueChange = { includedGroups = it },
                        label = { Text("مجموعات مشمولة فقط (اتركه فارغاً للكل)") },
                        placeholder = { Text("سوق الخدمات، مشاريع برمجية") },
                        minLines = 1,
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                        colors = textFieldColors
                    )

                    OutlinedTextField(
                        value = excludedGroups,
                        onValueChange = { excludedGroups = it },
                        label = { Text("مجموعات مستبعدة (اختياري)") },
                        placeholder = { Text("العائلة، إعلانات") },
                        minLines = 1,
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                        colors = textFieldColors
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تفعيل الرد التلقائي لهذه القاعدة",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "عند الإيقاف، سيتم إرسال تنبيه محلي فقط دون رد.",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary
                            )
                        }
                        Switch(
                            checked = isAutoReplyEnabled,
                            onCheckedChange = { isAutoReplyEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.accentContrast,
                                checkedTrackColor = colors.accent,
                                uncheckedTrackColor = colors.surfaceElevated
                            )
                        )
                    }

                    if (isAutoReplyEnabled) {
                        OutlinedTextField(
                            value = replyTemplate,
                            onValueChange = { replyTemplate = it },
                            label = { Text("قالب الرد التلقائي") },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth(),
                            colors = textFieldColors
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "إدراج متغير:",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary
                            )
                            AssistChip(
                                onClick = { replyTemplate = "$replyTemplate {الاسم}".trim() },
                                label = { Text("{الاسم}") },
                                colors = AssistChipDefaults.assistChipColors(
                                    labelColor = colors.accent,
                                    containerColor = colors.accentSoft
                                )
                            )
                            AssistChip(
                                onClick = { replyTemplate = "$replyTemplate {المجموعة}".trim() },
                                label = { Text("{المجموعة}") },
                                colors = AssistChipDefaults.assistChipColors(
                                    labelColor = colors.accent,
                                    containerColor = colors.accentSoft
                                )
                            )
                        }
                    }

                    validationError?.let { errorMsg ->
                        Text(
                            text = errorMsg,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.danger
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("إلغاء", color = colors.textSecondary)
                    }
                    Button(
                        onClick = {
                            when {
                                name.isBlank() -> {
                                    validationError = "يرجى إدخال اسم القاعدة"
                                }
                                !targetWhatsApp && !targetTelegram -> {
                                    validationError = "اختر تطبيقاً واحداً على الأقل (واتساب أو تليجرام)"
                                }
                                positiveKeywords.isBlank() -> {
                                    validationError = "يرجى إدخال كلمة مفتاحية واحدة على الأقل"
                                }
                                isAutoReplyEnabled && replyTemplate.isBlank() -> {
                                    validationError = "يرجى كتابة قالب الرد التلقائي أو إيقاف الرد التلقائي"
                                }
                                else -> {
                                    onSave(
                                        RuleEntity(
                                            id = initialRule?.id ?: 0L,
                                            name = name.trim(),
                                            isEnabled = initialRule?.isEnabled ?: true,
                                            targetWhatsApp = targetWhatsApp,
                                            targetTelegram = targetTelegram,
                                            positiveKeywords = positiveKeywords.trim(),
                                            negativeKeywords = negativeKeywords.trim(),
                                            includedGroups = includedGroups.trim(),
                                            excludedGroups = excludedGroups.trim(),
                                            isAutoReplyEnabled = isAutoReplyEnabled,
                                            replyTemplate = replyTemplate.trim()
                                        )
                                    )
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = colors.accentContrast
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("حفظ القاعدة")
                    }
                }
            }
        }
    }
}
