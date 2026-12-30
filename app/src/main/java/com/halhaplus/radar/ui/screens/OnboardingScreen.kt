package com.halhaplus.radar.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.halhaplus.radar.ui.components.LiquidGlassCard
import com.halhaplus.radar.ui.components.LiquidPillButton
import com.halhaplus.radar.ui.components.LiquidStepDots
import com.halhaplus.radar.ui.theme.LocalRadarColors
import com.halhaplus.radar.ui.theme.RadarThemedBackground
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

private data class OnboardingPage(
    val icon: ImageVector,
    val badge: String,
    val title: String,
    val description: String,
    val tip: String
)

private val onboardingPages = listOf(
    OnboardingPage(
        icon = Icons.Rounded.Radar,
        badge = "الخطوة 1 من 4",
        title = "رصد فوري ومحلي 100%",
        description = "يراقب رادار حلها بلس إشعارات واتساب، واتساب أعمال، وتليجرام محلياً على جهازك دون روت أو أي خوادم خارجية.",
        tip = "خصوصيتك محفوظة بالكامل على هاتفك."
    ),
    OnboardingPage(
        icon = Icons.Rounded.FilterAlt,
        badge = "الخطوة 2 من 4",
        title = "ذكاء في فهم النص العربي",
        description = "أنشئ قواعد بكلمات مفتاحية ومستبعدة ومجموعات محددة. المحرك يوحّد الهمزات ويزيل التشكيل تلقائياً لعدم تفويت أي صيدة.",
        tip = "اسحب يميناً ويساراً للتنقل السريع بين شاشات التطبيق."
    ),
    OnboardingPage(
        icon = Icons.Rounded.Layers,
        badge = "الخطوة 3 من 4",
        title = "إشعارات عائمة ومنبثقة تفاعلية",
        description = "اختر بين نافذة عائمة من الجنب، إشعار منبثق وسط الشاشة، أو إشعار علوي واضح مع أزرار الرد الفوري ومراسلة الخاص وفتح الرسالة في الجروب.",
        tip = "يمكنك تخصيص النمط والثيم وتجربته فوراً من الإعدادات."
    ),
    OnboardingPage(
        icon = Icons.Rounded.AutoAwesome,
        badge = "الخطوة 4 من 4",
        title = "ردود بشرية آمنة وجاهز للانطلاق",
        description = "تأخير عشوائي بشري، فترة تهدئة، وحد يومي للردود لحماية حسابك. امنح الصلاحيات من لوحة التحكم وابدأ الصيد الآن!",
        tip = "يمكنك إعادة تشغيل هذه الجولة في أي وقت من الإعدادات."
    )
)

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit
) {
    val colors = LocalRadarColors.current
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val scope = rememberCoroutineScope()

    val infiniteTransition = rememberInfiniteTransition(label = "onboardingFloat")
    val iconFloat by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "iconFloat"
    )

    RadarThemedBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "الدليل السريع",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                TextButton(onClick = onComplete) {
                    Text(
                        text = "تخطي",
                        color = colors.accent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                val page = onboardingPages[pageIndex]
                val pageOffset = (
                    (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction
                ).absoluteValue

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val scale = 1f - (pageOffset.coerceIn(0f, 1f) * 0.08f)
                            scaleX = scale
                            scaleY = scale
                            alpha = 1f - (pageOffset.coerceIn(0f, 1f) * 0.35f)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        cornerRadius = 28.dp,
                        contentPadding = 24.dp
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(colors.accentSoft)
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = page.badge,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.accent,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // Liquid Glass Floating Icon Orb
                            Box(
                                modifier = Modifier
                                    .size(124.dp)
                                    .scale(iconFloat),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(120.dp)
                                        .clip(CircleShape)
                                        .background(colors.accentSoft)
                                        .border(1.5.dp, colors.glassHighlight, CircleShape)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(86.dp)
                                        .shadow(
                                            elevation = 16.dp,
                                            shape = CircleShape,
                                            ambientColor = colors.accent,
                                            spotColor = colors.accent
                                        )
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(listOf(colors.accent, colors.accent2))
                                        )
                                        .border(
                                            1.5.dp,
                                            Color.White.copy(alpha = 0.75f),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = page.icon,
                                        contentDescription = null,
                                        tint = colors.accentContrast,
                                        modifier = Modifier.size(42.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Text(
                                text = page.title,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = page.description,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(CircleShape)
                                    .background(colors.surfaceElevated)
                                    .border(1.dp, colors.surfaceBorderSubtle, CircleShape)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = page.tip,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.accent,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LiquidStepDots(
                totalSteps = onboardingPages.size,
                currentStep = pagerState.currentPage
            )

            Spacer(modifier = Modifier.height(18.dp))

            val isLastPage = pagerState.currentPage == onboardingPages.lastIndex
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (pagerState.currentPage > 0) {
                    LiquidPillButton(
                        text = "السابق",
                        outlined = true,
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage - 1)
                            }
                        },
                        modifier = Modifier.weight(0.8f)
                    )
                }

                LiquidPillButton(
                    text = if (isLastPage) "ابدأ الاستخدام الآن" else "التالي",
                    icon = if (isLastPage) Icons.Rounded.CheckCircle else null,
                    onClick = {
                        if (isLastPage) {
                            onComplete()
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    },
                    modifier = Modifier.weight(1.3f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
