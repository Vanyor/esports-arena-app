package com.example

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.ArenaSeedData
import com.example.model.EsportsGame
import com.example.ui.components.ArenaTopBar
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.EsportsArenaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Esports Arena", appName)
    }

    @Test
    fun `home screen renders free fire and switches to bgmi`() {
        composeTestRule.setContent {
            EsportsArenaTheme {
                var selectedGame by remember { mutableStateOf(EsportsGame.FREE_FIRE) }
                val filtered = ArenaSeedData.matches.filter { it.game == selectedGame }
                HomeScreen(
                    selectedGame = selectedGame,
                    selectedModeFilter = null,
                    matches = filtered,
                    freeFireCount = ArenaSeedData.matches.count { it.game == EsportsGame.FREE_FIRE },
                    bgmiCount = ArenaSeedData.matches.count { it.game == EsportsGame.BGMI },
                    onSelectGame = { selectedGame = it },
                    onSelectModeFilter = {},
                    onJoinMatchClick = {},
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tab_free_fire").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tab_bgmi").assertIsDisplayed()
        composeTestRule.onNodeWithText("Solo Custom Room #1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_match_list")
            .performScrollToNode(hasTestTag("match_card_ff_solo_1"))
        composeTestRule.onNodeWithTag("join_now_button_ff_solo_1").assertExists()

        composeTestRule.onNodeWithTag("home_match_list")
            .performScrollToNode(hasTestTag("tab_free_fire"))
        composeTestRule.onNodeWithTag("tab_bgmi").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Erangel Solo Survivor #1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("join_now_button_bgmi_solo_1").assertExists()
    }

    @Test
    fun `top bar renders app name and wallet balance`() {
        composeTestRule.setContent {
            EsportsArenaTheme {
                ArenaTopBar(
                    walletBalanceInr = 250,
                    onWalletClick = {},
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Esports Arena").assertIsDisplayed()
        composeTestRule.onNodeWithText("₹250").assertIsDisplayed()
    }

    @Test
    fun `notification helper creates high importance room alerts channel`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        com.example.notifications.ArenaNotificationHelper.ensureRoomAlertsChannel(context)
        val manager = context.getSystemService(android.app.NotificationManager::class.java)
        val channel = manager.getNotificationChannel(
            com.example.notifications.ArenaNotificationHelper.CHANNEL_ID_ROOMS
        )
        org.junit.Assert.assertNotNull(channel)
        assertEquals(android.app.NotificationManager.IMPORTANCE_HIGH, channel.importance)
    }

    @Test
    fun `upi helper builds compliant uri and parses success response`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val uri = com.example.wallet.UpiPaymentHelper.buildUpiPaymentUri(
            context = context,
            amountInr = 100,
            txnRef = "EA123456",
        )
        assertEquals("upi", uri.scheme)
        assertEquals("pay", uri.authority)
        assertEquals("100.00", uri.getQueryParameter("am"))
        assertEquals("INR", uri.getQueryParameter("cu"))
        assertEquals("EA123456", uri.getQueryParameter("tr"))

        val resultIntent = android.content.Intent().putExtra(
            "response",
            "txnId=UPI998877&responseCode=00&Status=SUCCESS&txnRef=EA123456",
        )
        val parsed = com.example.wallet.UpiPaymentHelper.parseUpiResponse(resultIntent, "EA123456")
        org.junit.Assert.assertTrue(parsed is com.example.wallet.UpiCallbackResult.Success)
        assertEquals("UPI998877", (parsed as com.example.wallet.UpiCallbackResult.Success).upiTxnId)
    }

    @Test
    fun `withdraw screen enforces minimum threshold and valid upi id`() {
        var submittedAmount = 0
        var submittedUpi = ""
        composeTestRule.setContent {
            EsportsArenaTheme {
                com.example.ui.screens.WithdrawScreen(
                    winningsBalanceInr = 200,
                    withdrawalRequests = emptyList(),
                    isProcessing = false,
                    onSubmitWithdrawal = { amt, upi ->
                        submittedAmount = amt
                        submittedUpi = upi
                    },
                    onBack = {},
                )
            }
        }

        composeTestRule.waitForIdle()
        // Default amount is 50; UPI is blank -> submit disabled
        composeTestRule.onNodeWithTag("submit_withdrawal_button").assertIsNotEnabled()
        // Enter valid UPI -> enabled and submits
        composeTestRule.onNodeWithTag("withdraw_upi_input").performTextInput("winner@paytm")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("submit_withdrawal_button").assertIsEnabled()
        composeTestRule.onNodeWithTag("submit_withdrawal_button").performClick()
        assertEquals(50, submittedAmount)
        assertEquals("winner@paytm", submittedUpi)
    }

    @Test
    fun `profile setup dialog displays inline error message`() {
        composeTestRule.setContent {
            EsportsArenaTheme {
                com.example.ui.screens.ProfileSetupDialog(
                    initialName = "Aryan",
                    initialFfUid = "1948273610",
                    initialBgmiId = "",
                    isFirstTimeSetup = true,
                    isSaving = false,
                    errorMessage = "Permission denied saving user profile.",
                    onSaveProfile = { _, _, _ -> },
                    onDismiss = {},
                    onSignOut = {},
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_error_banner").assertIsDisplayed()
        composeTestRule.onNodeWithText("Permission denied saving user profile.").assertIsDisplayed()
    }
}
