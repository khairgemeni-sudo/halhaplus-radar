package com.halhaplus.radar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.halhaplus.radar.ui.navigation.HalhaPlusRadarApp
import com.halhaplus.radar.ui.theme.HalhaPlusRadarTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appContainer = (application as HalhaPlusApplication).container

        setContent {
            HalhaPlusRadarTheme {
                HalhaPlusRadarApp(appContainer = appContainer)
            }
        }
    }
}
