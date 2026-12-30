package com.halhaplus.radar.ui.navigation

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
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

sealed class RadarDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Dashboard : RadarDestination("dashboard", "الرئيسية", Icons.Rounded.Dashboard)
    data object HuntLog : RadarDestination("hunt_log", "السجل", Icons.Rounded.History)
    data object Rules : RadarDestination("rules", "القواعد", Icons.Rounded.Rule)
    data object Settings : RadarDestination("settings", "الإعدادات", Icons.Rounded.Settings)
}

@Composable
fun HalhaPlusRadarApp(
    appContainer: AppContainer,
    settings: RadarSettings
) {
    val navController = rememberNavController()
    val colors = LocalRadarColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val navigateTo: (RadarDestination) -> Unit = { destination ->
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    RadarThemedBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top Studio Brand Header + Quick Theme Cycle Button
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
                            text = if (settings.isRadarEnabled) "الرادار نشط • يراقب الآن" else "مراقبة واتساب وتليجرام",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }
                }

                // Quick Theme Switcher Pill
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            scope.launch {
                                val nextTheme = settings.themeStyle.next()
                                appContainer.repository.setThemeStyle(nextTheme)
                            }
                        },
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.surfaceBorder)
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

            // Main Content + Floating Bottom Dock Overlay
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                NavHost(
                    navController = navController,
                    startDestination = RadarDestination.Dashboard.route,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 86.dp)
                ) {
                    composable(RadarDestination.Dashboard.route) {
                        val vm: DashboardViewModel = viewModel(
                            factory = DashboardViewModel.factory(appContainer.repository)
                        )
                        DashboardScreen(
                            viewModel = vm,
                            actionExecutor = appContainer.actionExecutor
                        )
                    }
                    composable(RadarDestination.HuntLog.route) {
                        val vm: HuntLogViewModel = viewModel(
                            factory = HuntLogViewModel.factory(appContainer.repository)
                        )
                        HuntLogScreen(
                            viewModel = vm,
                            actionExecutor = appContainer.actionExecutor
                        )
                    }
                    composable(RadarDestination.Rules.route) {
                        val vm: RulesViewModel = viewModel(
                            factory = RulesViewModel.factory(appContainer.repository)
                        )
                        RulesScreen(viewModel = vm)
                    }
                    composable(RadarDestination.Settings.route) {
                        val vm: SettingsViewModel = viewModel(
                            factory = SettingsViewModel.factory(
                                repository = appContainer.repository,
                                alertDispatcher = appContainer.alertDispatcher
                            )
                        )
                        SettingsScreen(viewModel = vm)
                    }
                }

                // Floating Pill Bottom Navigation Dock + Central Glowing FAB
                FloatingBottomNavDock(
                    currentRoute = currentRoute,
                    themeStyle = settings.themeStyle,
                    isRadarEnabled = settings.isRadarEnabled,
                    onSelect = navigateTo,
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
    currentRoute: String?,
    themeStyle: AppThemeStyle,
    isRadarEnabled: Boolean,
    onSelect: (RadarDestination) -> Unit,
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
                    shape = RoundedCornerShape(26.dp),
                    ambientColor = Color.Black.copy(alpha = 0.45f),
                    spotColor = Color.Black.copy(alpha = 0.45f)
                ),
            shape = RoundedCornerShape(26.dp),
            color = colors.navBg,
            border = BorderStroke(1.dp, colors.navBorder)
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
                    selected = currentRoute == RadarDestination.Dashboard.route,
                    onClick = { onSelect(RadarDestination.Dashboard) },
                    modifier = Modifier.weight(1f)
                )
                DockNavItem(
                    destination = RadarDestination.HuntLog,
                    selected = currentRoute == RadarDestination.HuntLog.route,
                    onClick = { onSelect(RadarDestination.HuntLog) },
                    modifier = Modifier.weight(1f)
                )

                // Space for Central Glowing FAB
                Spacer(modifier = Modifier.width(62.dp))

                DockNavItem(
                    destination = RadarDestination.Rules,
                    selected = currentRoute == RadarDestination.Rules.route,
                    onClick = { onSelect(RadarDestination.Rules) },
                    modifier = Modifier.weight(1f)
                )
                DockNavItem(
                    destination = RadarDestination.Settings,
                    selected = currentRoute == RadarDestination.Settings.route,
                    onClick = { onSelect(RadarDestination.Settings) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Center Glowing FAB (Diamond in Gold Neon, Orb in Sage/Icy, Rounded Square in Tactile Dark)
        val fabRotation = if (themeStyle == AppThemeStyle.GOLD_NEON) 45f else 0f
        val fabShape = when (themeStyle) {
            AppThemeStyle.GOLD_NEON -> RoundedCornerShape(14.dp)
            AppThemeStyle.TACTILE_DARK -> RoundedCornerShape(18.dp)
            else -> CircleShape
        }

        Box(
            modifier = Modifier
                .offset(y = (-18).dp)
                .size(52.dp)
                .rotate(fabRotation)
                .shadow(
                    elevation = 14.dp,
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
                    if (isRadarEnabled) colors.surfaceSolid else colors.accent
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
    val contentColor = if (selected) colors.navActiveText else colors.navInactiveText

    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) colors.navActiveBg else Color.Transparent)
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
