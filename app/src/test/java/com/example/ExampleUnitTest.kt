package com.example

import com.example.data.AppLanguage
import com.example.localization.appStringsFor
import com.example.model.EsportsGame
import com.example.model.JoinedMatchRecord
import com.example.model.MatchMode
import com.example.model.PaymentRecord
import com.example.model.TournamentMatch
import com.example.model.UserProfile
import com.example.model.WithdrawalRequest
import com.example.model.formatCountdownRemaining
import com.example.model.totalApprovedWithdrawnInr
import com.example.notifications.ArenaNotificationHelper
import com.example.wallet.UpiAppOption
import com.example.wallet.UpiPaymentHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun buildMatchTopicName_formatsAndSanitizes() {
        assertEquals("match_ff_solo_1", ArenaNotificationHelper.buildMatchTopicName("ff_solo_1"))
        assertEquals("match_bgmi_erangel_2", ArenaNotificationHelper.buildMatchTopicName("bgmi erangel/2"))
    }

    @Test
    fun isValidUpiId_validatesStandardFormats() {
        assertTrue(UpiPaymentHelper.isValidUpiId("player@paytm"))
        assertTrue(UpiPaymentHelper.isValidUpiId("pro.gamer-99@okaxis"))
        assertFalse(UpiPaymentHelper.isValidUpiId("invalid-upi"))
        assertFalse(UpiPaymentHelper.isValidUpiId("@paytm"))
        assertFalse(UpiPaymentHelper.isValidUpiId("player@"))
    }

    @Test
    fun userProfileAndPaymentRecord_defaultStates() {
        val activeUser = UserProfile(uid = "u1", depositedBalance = 150L, winningBalance = 50L)
        assertFalse(activeUser.isBlocked)
        assertEquals(200, activeUser.totalBalanceInr)

        val adminUpdatedUser = activeUser.copy(walletBalance = 750L)
        assertEquals(750, adminUpdatedUser.totalBalanceInr)

        val blockedUser = activeUser.copy(isBlocked = true)
        assertTrue(blockedUser.isBlocked)

        val pendingPayment = PaymentRecord(
            id = "p1",
            transactionId = "UTR123456789",
            userId = "u1",
            amount = 250L,
        )
        assertEquals("pending", pendingPayment.verificationStatus)
        assertEquals("", pendingPayment.qrCodeUrl)

        val withdrawalByAmount = WithdrawalRequest(id = "w1", userId = "u1", amount = 300L, upiId = "a@paytm")
        assertEquals(300, withdrawalByAmount.resolvedAmountInr)

        val withdrawalLegacy = WithdrawalRequest(id = "w2", userId = "u1", amountInr = 120L, upiId = "a@paytm")
        assertEquals(120, withdrawalLegacy.resolvedAmountInr)
    }

    @Test
    fun totalApprovedWithdrawnInr_sumsOnlyApprovedRequests() {
        val requests = listOf(
            WithdrawalRequest(id = "w1", userId = "u1", amount = 250L, upiId = "a@paytm", status = "approved"),
            WithdrawalRequest(id = "w2", userId = "u1", amount = 100L, upiId = "a@paytm", status = "pending"),
            WithdrawalRequest(id = "w3", userId = "u1", amount = 150L, upiId = "a@paytm", status = "rejected"),
            WithdrawalRequest(id = "w4", userId = "u1", amountInr = 350L, upiId = "a@paytm", status = "APPROVED "),
        )
        assertEquals(600, requests.totalApprovedWithdrawnInr())
        assertEquals(0, emptyList<WithdrawalRequest>().totalApprovedWithdrawnInr())
    }

    @Test
    fun tournamentMatch_winnerDeclaredHelpers() {
        val base = TournamentMatch(
            id = "m1",
            game = EsportsGame.FREE_FIRE,
            title = "Bermuda Clash",
            mapName = "Bermuda",
            mode = MatchMode.SOLO,
            perspective = "Classic",
            dateTimeLabel = "8:00 PM",
            entryFeeInr = 20,
            prizePoolInr = 500,
            perKillInr = 10,
            filledSlots = 48,
            totalSlots = 48,
            adminInGameId = "7700112299",
            adminInGameName = "ArenaHostFF",
            status = "upcoming",
            winnerId = "u1",
            winnerName = "GhostRiderOP",
        )
        assertTrue(base.hasAdminHostInfo)
        assertFalse(base.hasWinnerDeclared)

        val completedWithName = base.copy(status = "completed", winnerPrizeInr = 350)
        assertTrue(completedWithName.hasWinnerDeclared)
        assertEquals("GhostRiderOP", completedWithName.displayWinnerName)
        assertEquals(350, completedWithName.displayWinnerPrizeInr)

        val completedFallbackPrizeAndId = base.copy(
            status = "completed",
            winnerName = "",
            winnerId = "uid_winner_9",
            winnerPrizeInr = 0,
        )
        assertTrue(completedFallbackPrizeAndId.hasWinnerDeclared)
        assertEquals("uid_winner_9", completedFallbackPrizeAndId.displayWinnerName)
        assertEquals(500, completedFallbackPrizeAndId.displayWinnerPrizeInr)
    }

    @Test
    fun formatCountdownRemaining_formatsHoursMinutesSeconds() {
        assertEquals("00h 00m 00s", formatCountdownRemaining(0L))
        assertEquals("00h 00m 00s", formatCountdownRemaining(-5000L))
        val twoHoursFiveMinNineSec = ((2 * 3600) + (5 * 60) + 9) * 1000L
        assertEquals("02h 05m 09s", formatCountdownRemaining(twoHoursFiveMinNineSec))
        val oneDayTwoHoursFiveSec = ((26 * 3600) + 5) * 1000L
        assertEquals("1d 02h 00m 05s", formatCountdownRemaining(oneDayTwoHoursFiveSec))
    }

    @Test
    fun upiAppOptions_includeMajorIndianUpiApps() {
        val packages = UpiAppOption.entries.mapNotNull { it.packageName }.toSet()
        assertTrue(packages.contains("com.google.android.apps.nbu.paisa.user"))
        assertTrue(packages.contains("com.phonepe.app"))
        assertTrue(packages.contains("net.one97.paytm"))
        assertTrue(packages.contains("in.org.npci.upiapp"))
        assertEquals(null, UpiAppOption.ANY_UPI.packageName)
    }

    @Test
    fun joinedMatchRecord_resolvesInGameNameAndInGameId() {
        val record = JoinedMatchRecord(
            joinId = "m1_u1",
            userId = "u1",
            matchId = "m1",
            ign = "LegacyIgn",
            inGameName = "GhostRiderOP",
            inGameId = "1948273610",
        )
        assertEquals("GhostRiderOP", record.resolvedInGameName)
        assertEquals("1948273610", record.resolvedInGameId)

        val legacyRecord = JoinedMatchRecord(
            joinId = "m2_u1",
            userId = "u1",
            matchId = "m2",
            ign = "OldIgn",
        )
        assertEquals("OldIgn", legacyRecord.resolvedInGameName)
        assertEquals("", legacyRecord.resolvedInGameId)
    }

    @Test
    fun appLanguage_resolvesCodesAndLabels() {
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode(null))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("unknown"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("en"))
        assertEquals(AppLanguage.HINDI, AppLanguage.fromCode("HI"))
        assertEquals("English", AppLanguage.ENGLISH.formattedLabel)
        assertEquals("Hindi / हिंदी", AppLanguage.HINDI.formattedLabel)
    }

    @Test
    fun appStringsFor_returnsLocalizedEnglishAndHindiStrings() {
        val en = appStringsFor(AppLanguage.ENGLISH)
        val hi = appStringsFor(AppLanguage.HINDI)

        assertEquals("Home", en.navHome)
        assertEquals("My Matches", en.navMyMatches)
        assertEquals("Wallet", en.navWallet)
        assertEquals("Add Money", en.addMoneyButton)
        assertEquals("Withdraw", en.withdrawButton)

        assertEquals("होम", hi.navHome)
        assertEquals("मेरे मैच", hi.navMyMatches)
        assertEquals("वॉलेट", hi.navWallet)
        assertEquals("एंट्री फीस", hi.entryFeeLabel)
        assertEquals("इनाम राशि", hi.prizePoolLabel)
        assertEquals("मैच जॉइन करें", hi.joinMatchCta)
        assertEquals("जॉइन हो चुके हैं", hi.joinedCta)
        assertEquals("मैच लाइव है", hi.matchLiveCta)
        assertEquals("विजेता घोषित", hi.winnerDeclaredLabel)
        assertEquals("मौजूदा बैलेंस", hi.currentBalanceHeader)
        assertEquals("पैसे जोड़ें", hi.addMoneyButton)
        assertEquals("पैसे निकालें", hi.withdrawButton)
        assertEquals("कुल निकाली गई राशि", hi.totalWithdrawnLabel)
        assertEquals("अप्रूवल बाकी है", hi.statusPendingApproval)
        assertEquals("स्वीकृत", hi.statusApproved)
        assertEquals("अस्वीकृत", hi.statusRejected)
        assertEquals("भाषा", hi.languageTitle)
        assertEquals("सहायता और सपोर्ट", hi.helpAndSupportTitle)
        assertEquals("नियम और शर्तें", hi.rulesAndFairPlayTitle)
        assertEquals("लॉगआउट", hi.logoutTitle)
        assertEquals("रद्द करें", hi.cancel)
        assertEquals("पुष्टि करें", hi.confirm)
        assertEquals("सबमिट करें", hi.submit)
    }
}
