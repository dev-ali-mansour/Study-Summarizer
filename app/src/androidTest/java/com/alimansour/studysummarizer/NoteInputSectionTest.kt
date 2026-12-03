package com.alimansour.studysummarizer

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.alimansour.studysummarizer.ui.components.NoteInputSection
import com.alimansour.studysummarizer.ui.theme.StudySummarizerTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class NoteInputSectionTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun buttonIsDisabledWhenInputIsBlank() {
        composeTestRule.setContent {
            StudySummarizerTheme {
                NoteInputSection(
                    noteText = "   ",
                    isLoading = false,
                    onTextChange = {},
                    onSummarizeClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Summarize with Gemini").assertIsNotEnabled()
    }

    @Test
    fun buttonShowsLoadingTextAndIsDisabledWhileLoading() {
        composeTestRule.setContent {
            StudySummarizerTheme {
                NoteInputSection(
                    noteText = "Coroutines notes",
                    isLoading = true,
                    onTextChange = {},
                    onSummarizeClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Summarizing...").assertIsDisplayed().assertIsNotEnabled()
    }

    @Test
    fun clickingSummarizeInvokesCallbackWhenInputIsValid() {
        var clicked = false
        composeTestRule.setContent {
            StudySummarizerTheme {
                NoteInputSection(
                    noteText = "Coroutines notes",
                    isLoading = false,
                    onTextChange = {},
                    onSummarizeClick = { clicked = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Summarize with Gemini")
            .assertIsEnabled()
            .performClick()

        assertTrue(clicked)
    }
}
