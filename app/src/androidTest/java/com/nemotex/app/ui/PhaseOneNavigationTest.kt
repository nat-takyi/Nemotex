package com.nemotex.app.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nemotex.app.MainActivity
import com.nemotex.app.ui.conversation.MESSAGE_INPUT_TAG
import com.nemotex.app.ui.conversation.SAVE_MESSAGE_TAG
import java.util.UUID
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PhaseOneNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun welcomeNavigatesToLocalConversationAndSavedMessageRemainsVisible() {
        composeRule.onNodeWithText("NEMOTEX").assertIsDisplayed()
        composeRule.onNodeWithText("Open local demo").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Your local demos").assertIsDisplayed()
        composeRule.onNodeWithText("DEMO DATA · Stored on this device only. Nothing is sent to anyone.")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Demo contact one").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Example · demo contact").assertIsDisplayed()
        composeRule.onNodeWithText("Sample only · Not sent").assertIsDisplayed()

        val message = "UI test local message ${UUID.randomUUID()}"
        composeRule.onNodeWithTag(MESSAGE_INPUT_TAG).performTextInput(message)
        composeRule.onNodeWithTag(SAVE_MESSAGE_TAG).performClick()
        composeRule.onNodeWithText(message).assertIsDisplayed()
        composeRule.onNodeWithText("Saved on this device · Not delivered").assertIsDisplayed()

        composeRule.onNodeWithText("Back").performClick()
        composeRule.onNodeWithText("Demo contact one").performClick()
        composeRule.onNodeWithText(message).assertIsDisplayed()
    }
}
