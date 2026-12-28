package app.splitr.util

import app.splitr.data.Builder
import app.splitr.data.Profile
import app.splitr.data.pendingReminderAmount
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PaymentsTest {
    // ---- UPI IDs
    @Test fun validIds() = listOf("tara@oksbi", "kabir.mehta@ybl", "98765-43210@paytm", "a_b@oksbi", "  meera@upi ").forEach { assertTrue(it, UpiLinks.isValidId(it)) }
    @Test fun invalidIds() = listOf("", "tara", "@okaxis", "p@", "p@ok", "ta ra@okaxis", "tara@1bank", "tara@@okaxis", "p@okaxis").forEach { assertFalse(it, UpiLinks.isValidId(it)) }

    // ---- amounts
    @Test fun amountTwoDecimals() = assertEquals("1250.50", UpiLinks.amount(125_050))
    @Test fun amountWhole() = assertEquals("1250.00", UpiLinks.amount(125_000))
    @Test fun amountPaise() = assertEquals("0.05", UpiLinks.amount(5))
    @Test fun amountLargeIsExact() = assertEquals("10000000000.00", UpiLinks.amount(1_000_000_000_000))

    // ---- links
    @Test fun linkHasAllParts() = assertEquals(
        "upi://pay?pa=kabir%40ybl&pn=Kabir%20Mehta&am=240.00&cu=INR&tn=Splitr%20%C2%B7%20Goa%20trip",
        UpiLinks.link(" kabir@ybl ", "Kabir Mehta", 24_000, "Splitr · Goa trip"),
    )
    @Test fun linkEncodesAmpersandsSoTheyCantInjectParams() {
        val l = UpiLinks.link("x@ybl", "A&am=1", 100, "n&pa=evil@ybl")
        assertEquals(1, Regex("&am=").findAll(l).count()); assertEquals(1, Regex("[?&]pa=").findAll(l).count())
    }
    @Test fun linkKeepsNoteShort() = assertTrue(UpiLinks.link("x@ybl", "A", 100, "n".repeat(200)).endsWith("tn=" + "n".repeat(UpiLinks.NOTE_MAX)))
    @Test fun encodeMatchesUriEncodeForUnicode() = assertEquals("%E0%A4%95%20%E2%82%B9", UpiLinks.encode("क ₹"))

    // ---- UPI app replies
    @Test fun successReply() = assertTrue(UpiLinks.succeeded("txnId=AB12&responseCode=00&Status=SUCCESS&txnRef=x"))
    @Test fun successReplyLowercaseKey() = assertTrue(UpiLinks.succeeded("status=success"))
    @Test fun bareSuccess() = assertTrue(UpiLinks.succeeded(" SUCCESS "))
    @Test fun outcomeSuccess() = assertEquals(UpiLinks.Outcome.Success, UpiLinks.outcome("Status=SUCCESS&txnId=1"))
    @Test fun outcomePending() = assertEquals(UpiLinks.Outcome.Pending, UpiLinks.outcome("txnId=1&Status=SUBMITTED"))
    @Test fun outcomeFailed() = assertEquals(UpiLinks.Outcome.Failed, UpiLinks.outcome("Status=FAILURE&txnId=1"))
    @Test fun outcomeBareFailed() = assertEquals(UpiLinks.Outcome.Failed, UpiLinks.outcome("FAILED"))
    @Test fun outcomeNoReply() = assertEquals(UpiLinks.Outcome.Unknown, UpiLinks.outcome(null))
    @Test fun referencePrefersApproval() = assertEquals("4349", UpiLinks.reference("txnId=AB&ApprovalRefNo=4349&Status=SUCCESS"))
    @Test fun referenceFallsBackToTxnRef() = assertEquals("R1", UpiLinks.reference("txnRef=R1&Status=SUCCESS"))
    @Test fun referenceNoneWhenMissing() = assertEquals(null, UpiLinks.reference("Status=SUCCESS"))
    @Test fun outcomeNoStatus() = assertEquals(UpiLinks.Outcome.Unknown, UpiLinks.outcome("txnId=1"))
    @Test fun failureReply() = assertFalse(UpiLinks.succeeded("txnId=AB12&responseCode=ZD&Status=FAILURE"))
    @Test fun submittedIsNotConfirmed() = assertFalse(UpiLinks.succeeded("Status=SUBMITTED"))
    @Test fun noReply() { assertFalse(UpiLinks.succeeded(null)); assertFalse(UpiLinks.succeeded("")) }
    @Test fun successInAnotherFieldDoesNotCount() = assertFalse(UpiLinks.succeeded("txnRef=SUCCESS&Status=FAILURE"))
    @Test fun valueWithEqualsSignStillParses() = assertTrue(UpiLinks.succeeded("note=a=b&Status=SUCCESS"))

    // ---- CSV
    @Test fun csvPlain() = assertEquals("Dinner", Csv.cell("Dinner"))
    @Test fun csvQuotesCommas() = assertEquals("\"Dinner, drinks\"", Csv.cell("Dinner, drinks"))
    @Test fun csvDoublesQuotes() = assertEquals("\"The \"\"best\"\" cafe\"", Csv.cell("The \"best\" cafe"))
    @Test fun csvQuotesNewlines() = assertEquals("\"a\nb\"", Csv.cell("a\nb"))
    @Test fun csvNeutralisesFormulas() { listOf("=SUM(A1)", "+cmd", "@x", "-x", "\tx").forEach { assertTrue(it, Csv.cell(it).trimStart('"').startsWith("'")) } }
    @Test fun csvKeepsNegativeNumbers() = assertEquals("-12.50", Csv.cell("-12.50"))
    @Test fun csvRupees() { assertEquals("1250.50", Csv.rupees(125_050)); assertEquals("-0.05", Csv.rupees(-5)) }

    // ---- group reminders
    @Test fun remindAllIncludesMyOwnDebtsAndNeverFalselyMarksCreditorSettled() {
        val b = Builder()
            .member(1, "Tara", me = true)
            .member(2, "Kabir")
            .member(3, "Meera")
            .member(4, "Sana")
            .member(5, "Dev")
        // Kabir owes Meera ₹500; Tara owes Sana ₹200; Dev is at ₹0
        b.expense(50_000, 3, mapOf(2L to 50_000L))
        b.expense(20_000, 4, mapOf(1L to 20_000L))
        val d = b.build()
        val pendingExcludingMe = d.simplifiedDebts(1).filter { it.from != 1L }
        val text = Sharing.remindAllText(d, 1, pendingExcludingMe, Profile(name = "Tara"))
        assertTrue(text.contains("Tara → Sana"))
        assertEquals(listOf("Dev"), Sharing.settledMemberNames(d, 1, pendingExcludingMe))
    }

    @Test fun reportPayerSummaryUsesRealNamesAndMultiPayers() {
        val b = Builder()
            .member(1, "Tara", me = true)
            .member(2, "Kabir")
            .member(3, "Meera")
        b.expense(90_000, 1, mapOf(1L to 30_000L, 2L to 30_000L, 3L to 30_000L), payers = mapOf(1L to 60_000L, 2L to 30_000L))
        val d = b.build()
        val r = Report(d, 1)
        val summary = r.payerSummary(d.expenses.first())
        assertTrue(summary, summary == "Tara & Kabir" || summary == "Kabir & Tara")
        assertFalse(summary.contains("You"))
    }

    @Test fun reminderStaysQuietWhenSettledViaTriangularPayment() {
        val b = Builder()
            .member(1, "Tara", me = true)
            .member(2, "Kabir")
            .member(3, "Meera")
        // Kabir owes Tara ₹100, Tara owes Meera ₹100; Kabir pays Meera ₹100 directly (simplified)
        b.expense(10_000, 1, mapOf(2L to 10_000L))
        b.expense(10_000, 3, mapOf(1L to 10_000L))
        b.settle(2, 3, 10_000)
        val d = b.build()
        assertTrue(d.isSettled(1))
        assertEquals(0L, pendingReminderAmount(d, 1, from = 2, to = 1))
    }
}
