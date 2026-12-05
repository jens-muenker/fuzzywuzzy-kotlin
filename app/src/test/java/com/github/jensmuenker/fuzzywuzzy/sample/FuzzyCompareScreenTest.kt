// SPDX-License-Identifier: GPL-2.0-or-later
package com.github.jensmuenker.fuzzywuzzy.sample

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FuzzyCompareScreenTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun emptyInputShowsHint() {
        rule.setContent { FuzzyCompareScreen() }
        rule.onNodeWithText("Check").performClick()
        rule.onNodeWithText("Please enter text in both fields").assertIsDisplayed()
    }

    @Test
    fun filledInputShowsRatio() {
        rule.setContent { FuzzyCompareScreen() }
        rule.onNodeWithText("Text One").performTextInput("abc")
        rule.onNodeWithText("Text Two").performTextInput("abc")
        rule.onNodeWithText("Check").performClick()
        rule.onNodeWithText("Ratio: 100").assertIsDisplayed()
    }
}
