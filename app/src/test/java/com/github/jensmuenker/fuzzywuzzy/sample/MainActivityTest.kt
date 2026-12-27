// SPDX-License-Identifier: MIT
package com.github.jensmuenker.fuzzywuzzy.sample

import android.view.WindowInsetsController
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class MainActivityTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun showsCompareScreen() {
        rule.onNodeWithText("Check").assertIsDisplayed()
    }

    /** The screen stays light in the dark system theme, so its bar icons have to stay dark. */
    @Test
    @Config(qualifiers = "night")
    fun barIconsStayDarkInDarkTheme() {
        val lightBars =
            WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS

        val appearance =
            rule.activity.window.insetsController
                ?.systemBarsAppearance ?: 0

        assertEquals(lightBars, appearance and lightBars)
    }
}
