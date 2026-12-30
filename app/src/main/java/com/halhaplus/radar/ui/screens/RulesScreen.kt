package com.halhaplus.radar.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Rule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.halhaplus.radar.data.local.entity.RuleEntity
import com.halhaplus.radar.engine.ArabicTextNormalizer
import com.halhaplus.radar.ui.theme.RadarBackground
import com.halhaplus.radar.ui.theme.RadarOnPrimary
import com.halhaplus.radar.ui.theme.RadarOutline
import com.halhaplus.radar.ui.theme.RadarPrimary
import com.halhaplus.radar.ui.theme.RadarSecondary
import com.halhaplus.radar.ui.theme.RadarSurface
import com.halhaplus.radar.ui.theme.RadarSurfaceVariant
import com.halhaplus.radar.ui.theme.RadarTextSecondary
import com.halhaplus.radar.ui.theme.StatusError
import com.halhaplus.radar.ui.theme.TelegramBlue
import com.halhaplus.radar.ui.theme.WhatsAppGreen
import com.halhaplus.radar.ui.viewmodel.RulesViewModel

@Composable
fun RulesScreen(
    viewModel: RulesViewModel,
    modifier: Modifier = Modifier
) {
    val rules by viewModel.rules.collectAsStateWithLifecycle()
    var editingRule by remember { mutableStateOf<RuleEntity?>(null) }
    var isCreatingNew by remember { mutableStateOf(false) }
    var deletingRule by remember { mutableStateOf<RuleEntity?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(RadarBackground)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "قواعد الصيد",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "حدد الكلمات المفتاحية والمجموعات وقوالب الرد التلقائي",
                    style = MaterialTheme.typography.bodyMedium,
                    color = RadarTextSecondary
                )
            }

            if (rules.isEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = RadarSurface),
                    border = BorderStroke(1.dp, RadarOutline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Rule,
                            contentDescription = null,
                            tint = RadarTextSecondary,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "لا توجد قواعد مضافة بعد",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "اضغط على زر (+) لإنشاء أول قاعدة مراقبة.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RadarTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = 88.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(rules, key = { it.id }) { rule ->
                        RuleItemCard(
                            rule = rule,
                            onToggle = { enabled -> viewModel.toggleRuleEnabled(rule, enabled) },
                            onEdit = { editingRule = rule },
                            onDelete = { deletingRule = rule }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { isCreatingNew = true },
            containerColor = RadarPrimary,
            contentColor = RadarOnPrimary,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(20.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "إضافة قاعدة جديدة"
            )
        }
    }

    if (isCreatingNew || editingRule != null) {
        RuleEditorDialog(
            initialRule = editingRule,
            onDismiss = {
                isCreatingNew = false
                editingRule = null
            },
            onSave = { savedRule ->
                viewModel.saveRule(savedRule)
                isCreatingNew = false
                editingRule = null
            }
        )
    }

    deletingRule?.let { ruleToDelete ->
        AlertDialog(
            onDismissRequest = { deletingRule = null },
            containerColor = RadarSurface,
            title = { Text("حذف القاعدة") },
            text = { Text("هل تريد حذف القاعدة \"${ruleToDelete.name}\" نهائياً؟") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteRule(ruleToDelete)
                        deletingRule = null
                    }
                ) {
                    Text("حذف", color = StatusError)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingRule = null }) {
                    Text("إلغاء", color = RadarTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun RuleItemCard(
    rule: RuleEntity,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val positiveCount = ArabicTextNormalizer.splitTerms(rule.positiveKeywords).size
    val negativeCount = ArabicTextNormalizer.splitTerms(rule.negativeKeywords).size

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = RadarSurface),
        border = BorderStroke(
            1.dp,
            if (rule.isEnabled) RadarPrimary.copy(alpha = 0.4f) else RadarOutline
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = rule.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "كلمات مطلوبة: $positiveCount • مستبعدة: $negativeCount",
                        style = MaterialTheme.typography.labelMedium,
                        color = RadarTextSecondary
                    )
                }

                Switch(
                    checked = rule.isEnabled,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = RadarOnPrimary,
                        checkedTrackColor = RadarPrimary,
                        uncheckedTrackColor = RadarSurfaceVariant
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (rule.targetWhatsApp) {
                        AppPill(label = "واتساب", color = WhatsAppGreen)
                    }
                    if (rule.targetTelegram) {
                        AppPill(label = "تليجرام", color = TelegramBlue)
                    }
                    if (rule.isAutoReplyEnabled) {
                        Surface(
                            color = RadarSecondary.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoMode,
                                    contentDescription = null,
                                    tint = RadarSecondary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "رد تلقائي",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RadarSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "تعديل",
                            tint = RadarTextSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "حذف",
                            tint = StatusError,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppPill(label: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.16f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}
