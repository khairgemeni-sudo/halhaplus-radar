package com.halhaplus.radar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.halhaplus.radar.data.preferences.RadarSettings
import com.halhaplus.radar.ui.navigation.HalhaPlusRadarApp
import com.halhaplus.radar.ui.screens.OnboardingScreen
import com.halhaplus.radar.ui.screens.SplashScreen
import com.halhaplus.radar.ui.theme.HalhaPlusRadarTheme
import kotlinx.coroutines.launch

private enum class AppLaunchStage {
    SPLASH,
    ONBOARDING,
    MAIN
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appContainer = (application as HalhaPlusApplication).container

        setContent {
            val settings by appContainer.repository.settingsFlow.collectAsStateWithLifecycle(
                initialValue = RadarSettings()
            )
            val scope = rememberCoroutineScope()
            var splashFinished by rememberSaveable { mutableStateOf(false) }
            var replayOnboarding by remember { mutableStateOf(false) }

            val stage = when {
                !splashFinished -> AppLaunchStage.SPLASH
                !settings.hasCompletedOnboarding || replayOnboarding -> AppLaunchStage.ONBOARDING
                else -> AppLaunchStage.MAIN
            }

            HalhaPlusRadarTheme(themeStyle = settings.themeStyle) {
                AnimatedContent(
                    targetState = stage,
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(420)) +
                            scaleIn(initialScale = 0.96f, animationSpec = tween(420)))
                            .togetherWith(fadeOut(animationSpec = tween(320)))
                    },
                    label = "appStageTransition"
                ) { currentStage ->
                    when (currentStage) {
                        AppLaunchStage.SPLASH -> {
                            SplashScreen(
                                onFinished = { splashFinished = true }
                            )
                        }
                        AppLaunchStage.ONBOARDING -> {
                            OnboardingScreen(
                                onComplete = {
                                    replayOnboarding = false
                                    scope.launch {
                                        appContainer.repository.setOnboardingCompleted(true)
                                    }
                                }
                            )
                        }
                        AppLaunchStage.MAIN -> {
                            HalhaPlusRadarApp(
                                appContainer = appContainer,
                                settings = settings,
                                onReplayOnboarding = { replayOnboarding = true }
                            )
                        }
                    }
                }
            }
        }
    }
}
