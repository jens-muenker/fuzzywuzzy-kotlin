// SPDX-License-Identifier: MIT
package com.github.jensmuenker.fuzzywuzzy.sample

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier

/** Hosts the demo screen behind the system bars. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // The demo is light only, so the bar icons stay dark even if the system uses its dark theme.
        val lightBars = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = lightBars, navigationBarStyle = lightBars)
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                // The surface fills the window, and only its content keeps clear of bars, cutouts and keyboard.
                Surface { FuzzyCompareScreen(Modifier.safeDrawingPadding()) }
            }
        }
    }
}
