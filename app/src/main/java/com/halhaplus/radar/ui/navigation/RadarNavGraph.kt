package com.halhaplus.radar.ui.navigation

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Rule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.halhaplus.radar.data.preferences.RadarSettings
import com.halhaplus.radar.di.AppContainer
import com.halhaplus.radar.service.RadarForegroundService
import com.halhaplus.radar.ui.screens.DashboardScreen
import com.halhaplus.radar.ui.screens.HuntLogScreen
import com.halhaplus.radar.ui.screens.RulesScreen
import com.halhaplus.radar.ui.screens.SettingsScreen
import com.halhaplus.radar.ui.theme.AppThemeStyle
import com.halhaplus.radar.ui.theme.LocalRadarColors
import com.halhaplus.radar.ui.theme.RadarThemedBackground
import com.halhaplus.radar.ui.viewmodel.DashboardViewModel
import com.halhaplus.radar.ui.viewmodel.HuntLogViewModel
import com.halhaplus.radar.ui.viewmodel.RulesViewModel
import com.halhaplus.radar.ui.viewmodel.SettingsViewModel
import com.halhaplus.radar.util.PermissionUtils
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

sealed class RadarDestination(
    val index: Int,
    val label: String,
    val icon: ImageVector
) {
    data object Dashboard : RadarDestination(0, "الرئيسية", Icons.Rounded.Dashboard)
    data object HuntLog : RadarDestination(1, "السجل", Icons.Rounded.History)
    data object Rules : RadarDestination(2, "القواعد", Icons.Rounded.Rule)
    data object Settings : RadarDestination(3, "الإعدادات", Icons.Rounded.Settings)
}

@Composable
fun HalhaPlusRadarApp(
    appContainer: AppContainer,
    settings: RadarSettings,
    onReplayOnboarding: () -> Unit = {}
) {
    val colors = LocalRadarColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 4 })

    val dashboardVm: DashboardViewModel = viewModel(
        factory = DashboardViewModel.factory(appContainer.repository)
    )
    val huntLogVm: HuntLogViewModel = viewModel(
        factory = HuntLogViewModel.factory(appContainer.repository)
    )
    val rulesVm: RulesViewModel = viewModel(
        factory = RulesViewModel.factory(appContainer.repository)
    )
    val settingsVm: SettingsViewModel = viewModel(
        factory = SettingsViewModel.factory(
            repository = appContainer.repository,
            alertDispatcher = appContainer.alertDispatcher
        )
    )

    val navigateToPage: (Int) -> Unit = { pageIndex ->
        scope.launch {
            pagerState.animateScrollToPage(
                page = pageIndex,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    RadarThemedBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top Brand Header + Quick Theme Cycle Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .shadow(
                                elevation = 8.dp,
                                shape = RoundedCornerShape(14.dp),
                                ambientColor = colors.accent,
                                spotColor = colors.accent
                            )
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(listOf(colors.accent, colors.accent2))
                            )
                            .border(
                                1.2.dp,
                                Color.White.copy(alpha = 0.55f),
                                RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = colors.accentContrast,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "رادار حلها بلس",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (settings.isRadarEnabled) colors.success else colors.textMuted
                                    )
                            )
                        }
                        Text(
                            text = if (settings.isRadarEnabled) "الرادار نشط • يراقب الآن" else "اسحب يميناً أو يساراً للتنقل",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }
                }

                // Quick Theme Switcher Pill
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable {
                            scope.launch {
                                val nextTheme = settings.themeStyle.next()
                                appContainer.repository.setThemeStyle(nextTheme)
                            }
                        },
                    shape = RoundedCornerShape(999.dp),
                    color = colors.surface,
                    border = BorderStroke(
                        1.2.dp,
                        Brush.linearGradient(listOf(colors.glassHighlight, colors.surfaceBorder))
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = "تبديل الثيم",
                            tint = colors.accent,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = settings.themeStyle.shortLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.accent
                        )
                    }
                }
            }

            // Swipeable Animated HorizontalPager + Floating Bottom Dock
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                HorizontalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 86.dp)
                ) { page ->
                    val pageOffset = (
                        (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                    ).absoluteValue

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val scale = 1f - (pageOffset.coerceIn(0f, 1f) * 0.045f)
                                scaleX = scale
                                scaleY = scale
                                alpha = 1f - (pageOffset.coerceIn(0f, 1f) * 0.30f)
                            }
                    ) {
                        when (page) {
                            0 -> DashboardScreen(
                                viewModel = dashboardVm,
                                actionExecutor = appContainer.actionExecutor
                            )
                            1 -> HuntLogScreen(
                                viewModel = huntLogVm,
                                actionExecutor = appContainer.actionExecutor
                            )
                            2 -> RulesScreen(viewModel = rulesVm)
                            3 -> SettingsScreen(
                                viewModel = settingsVm,
                                onReplayOnboarding = onReplayOnboarding
                            )
                        }
                    }
                }

                // Floating Pill Bottom Navigation Dock + Central Glowing FAB
                FloatingBottomNavDock(
                    currentPage = pagerState.currentPage,
                    themeStyle = settings.themeStyle,
                    isRadarEnabled = settings.isRadarEnabled,
                    onSelectPage = navigateToPage,
                    onCenterAction = {
                        scope.launch {
                            if (!settings.isRadarEnabled && !PermissionUtils.isNotificationListenerEnabled(context)) {
                                Toast.makeText(
                                    context,
                                    "يرجى تفعيل صلاحية الوصول للإشعارات أولاً",
                                    Toast.LENGTH_SHORT
                                ).show()
                                PermissionUtils.openNotificationListenerSettings(context)
                            } else {
                                val nextState = !settings.isRadarEnabled
                                appContainer.repository.setRadarEnabled(nextState)
                                if (nextState) {
                                    RadarForegroundService.start(context)
                                    Toast.makeText(context, "تم تشغيل الرادار", Toast.LENGTH_SHORT).show()
                                } else {
                                    RadarForegroundService.stop(context)
                                    Toast.makeText(context, "تم إيقاف الرادار", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun FloatingBottomNavDock(
    currentPage: Int,
    themeStyle: AppThemeStyle,
    isRadarEnabled: Boolean,
    onSelectPage: (Int) -> Unit,
    onCenterAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalRadarColors.current

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(999.dp),
                    ambientColor = colors.accent.copy(alpha = 0.30f),
                    spotColor = Color.Black.copy(alpha = 0.35f)
                ),
            shape = RoundedCornerShape(999.dp),
            color = colors.navBg,
            border = BorderStroke(
                1.2.dp,
                Brush.linearGradient(listOf(colors.glassHighlight, colors.navBorder))
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DockNavItem(
                    destination = RadarDestination.Dashboard,
                    selected = currentPage == RadarDestination.Dashboard.index,
                    onClick = { onSelectPage(RadarDestination.Dashboard.index) },
                    modifier = Modifier.weight(1f)
                )
                DockNavItem(
                    destination = RadarDestination.HuntLog,
                    selected = currentPage == RadarDestination.HuntLog.index,
                    onClick = { onSelectPage(RadarDestination.HuntLog.index) },
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(62.dp))

                DockNavItem(
                    destination = RadarDestination.Rules,
                    selected = currentPage == RadarDestination.Rules.index,
                    onClick = { onSelectPage(RadarDestination.Rules.index) },
                    modifier = Modifier.weight(1f)
                )
                DockNavItem(
                    destination = RadarDestination.Settings,
                    selected = currentPage == RadarDestination.Settings.index,
                    onClick = { onSelectPage(RadarDestination.Settings.index) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Center Glowing FAB
        val fabRotation = if (themeStyle == AppThemeStyle.GOLD_NEON) 45f else 0f
        val fabShape = when (themeStyle) {
            AppThemeStyle.GOLD_NEON -> RoundedCornerShape(14.dp)
            AppThemeStyle.TACTILE_DARK -> RoundedCornerShape(18.dp)
            else -> CircleShape
        }

        Box(
            modifier = Modifier
                .offset(y = (-18).dp)
                .size(54.dp)
                .rotate(fabRotation)
                .shadow(
                    elevation = 16.dp,
                    shape = fabShape,
                    ambientColor = colors.accent,
                    spotColor = colors.accent
                )
                .clip(fabShape)
                .background(
                    if (isRadarEnabled) {
                        Brush.linearGradient(listOf(colors.accent, colors.accent2))
                    } else {
                        Brush.linearGradient(listOf(colors.surfaceElevated, colors.surfaceSolid))
                    }
                )
                .clickable(onClick = onCenterAction),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color.Transparent,
                shape = fabShape,
                border = BorderStroke(
                    2.dp,
                    if (isRadarEnabled) Color.White.copy(alpha = 0.7f) else colors.accent
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = if (isRadarEnabled) "إيقاف الرادار" else "تشغيل الرادار",
                        tint = if (isRadarEnabled) colors.accentContrast else colors.accent,
                        modifier = Modifier
                            .size(24.dp)
                            .rotate(-fabRotation)
                    )
                }
            }
        }
    }
}

@Composable
private fun DockNavItem(
    destination: RadarDestination,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalRadarColors.current
    val bgColor by animateColorAsState(
        targetValue = if (selected) colors.navActiveBg else Color.Transparent,
        animationSpec = tween(260),
        label = "navBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) colors.navActiveText else colors.navInactiveText,
        animationSpec = tween(260),
        label = "navFg"
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.05f else 0.96f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "navScale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .height(48.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(bgColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = destination.icon,
                contentDescription = destination.label,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = destination.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}
