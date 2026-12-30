package com.halhaplus.radar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.halhaplus.radar.data.preferences.RadarSettings
import com.halhaplus.radar.ui.navigation.HalhaPlusRadarApp
import com.halhaplus.radar.ui.theme.HalhaPlusRadarTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appContainer = (application as HalhaPlusApplication).container

        setContent {
            val settings by appContainer.repository.settingsFlow.collectAsStateWithLifecycle(
                initialValue = RadarSettings()
            )
            HalhaPlusRadarTheme(themeStyle = settings.themeStyle) {
                HalhaPlusRadarApp(
                    appContainer = appContainer,
                    settings = settings
                )
            }
        }
    }
}
