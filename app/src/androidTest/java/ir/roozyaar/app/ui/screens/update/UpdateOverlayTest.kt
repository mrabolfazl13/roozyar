package ir.roozyaar.app.ui.screens.update

import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import ir.roozyaar.app.data.AppSettings
import ir.roozyaar.app.domain.model.UpdateManifest
import ir.roozyaar.app.ui.theme.RoozyaarTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UpdateOverlayTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val manifest = UpdateManifest(
        productId = "roozyar",
        platform = "android",
        latestVersion = "1.1.0",
        minimumSupportedVersion = "1.0.0",
        forceUpdate = false,
        updatePolicy = "optional",
        releaseChannel = "stable",
        downloadUrl = "https://cafebazaar.ir/app/ir.roozyaar.app",
        sha256 = "a".repeat(64),
        releaseNotes = "بهبود تجربه روزمره",
        publishedAt = "2026-11-28T10:00:00Z",
        versionCode = 2
    )

    @Test
    fun optionalUpdateCanBePostponed() {
        var dismissed = false
        composeRule.setContent {
            RoozyaarTheme(AppSettings()) {
                UpdateOverlay(
                    state = UpdateUiState(
                        phase = UpdatePhase.AVAILABLE,
                        manifest = manifest,
                        mandatory = false,
                        currentVersion = "1.0.0"
                    ),
                    onRetry = {},
                    onDismiss = { dismissed = true },
                    onOpenBazaar = {},
                    onCloseMessage = {}
                )
            }
        }

        composeRule.onNodeWithText("نسخه تازه روزیار آماده است").assertIsDisplayed()
        composeRule.onNodeWithText("بعداً").performClick()
        composeRule.runOnIdle { assertTrue(dismissed) }
    }

    @Test
    fun forcedUpdateHasNoPostponeAction() {
        composeRule.setContent {
            RoozyaarTheme(AppSettings()) {
                UpdateOverlay(
                    state = UpdateUiState(
                        phase = UpdatePhase.FORCED,
                        manifest = manifest.copy(forceUpdate = true, updatePolicy = "forced"),
                        mandatory = true,
                        currentVersion = "1.0.0"
                    ),
                    onRetry = {},
                    onDismiss = {},
                    onOpenBazaar = {},
                    onCloseMessage = {}
                )
            }
        }

        composeRule.onNodeWithText("به‌روزرسانی الزامی").assertIsDisplayed()
        composeRule.onNodeWithText("رفتن به بازار").assertIsDisplayed()
        composeRule.onNodeWithText("بعداً").assertDoesNotExist()
    }

    @Test
    fun bazaarButtonInvokesStoreCallback() {
        var opened = false
        composeRule.setContent {
            RoozyaarTheme(AppSettings()) {
                UpdateOverlay(
                    state = UpdateUiState(
                        phase = UpdatePhase.AVAILABLE,
                        manifest = manifest,
                        mandatory = false,
                        currentVersion = "1.0.0"
                    ),
                    onRetry = {},
                    onDismiss = {},
                    onOpenBazaar = { opened = true },
                    onCloseMessage = {}
                )
            }
        }

        composeRule.onNodeWithText("رفتن به بازار").performClick()
        composeRule.runOnIdle { assertTrue(opened) }
    }
}
