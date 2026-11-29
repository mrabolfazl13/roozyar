package ir.roozkav.app.ui.components

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import ir.roozkav.app.data.AppSettings
import ir.roozkav.app.ui.theme.RoozkavTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SuggestionCardTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun suggestionCardShowsReasonAndTriggersAction() {
        var clicked = false
        composeRule.setContent {
            RoozkavTheme(AppSettings()) {
                RoozkavSuggestionCard(
                    kicker = "عقب‌افتاده",
                    title = "تماس با مشتری",
                    message = "این کار از موعد گذشته و هنوز باز است.",
                    actionLabel = "باز کردن کار",
                    onAction = { clicked = true }
                )
            }
        }

        composeRule.onNodeWithText("عقب‌افتاده").assertExists()
        composeRule.onNodeWithText("تماس با مشتری").assertExists()
        composeRule.onNodeWithText("این کار از موعد گذشته و هنوز باز است.").assertExists()
        composeRule.onNodeWithText("باز کردن کار").performClick()
        assertTrue(clicked)
    }
}