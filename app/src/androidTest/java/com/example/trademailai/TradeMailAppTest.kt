package com.example.trademailai

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

class TradeMailAppTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeScreenShowsFeatureButtons() {
        composeRule.onNodeWithText("Cold Email").assertIsDisplayed()
        composeRule.onNodeWithText("Follow-up Email").assertIsDisplayed()
        composeRule.onNodeWithText("Reply Generator").assertIsDisplayed()
    }
}
