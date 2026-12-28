package app.splitr.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyTest {
    // ---- format
    @Test fun formatsWholeRupeesWithoutDecimals() = assertEquals("₹1,250", Money.format(125_000))
    @Test fun formatsPaiseWithTwoDecimals() = assertEquals("₹1,250.50", Money.format(125_050))
    @Test fun formatsSinglePaisa() = assertEquals("₹0.01", Money.format(1))
    @Test fun formatsZero() = assertEquals("₹0", Money.format(0))
    @Test fun formatsIndianGroupingForLakhs() = assertEquals("₹12,34,567", Money.format(123_456_700))
    @Test fun formatsCrores() = assertEquals("₹1,00,00,000", Money.format(1_000_000_000))
    @Test fun formatsNegativeWithMinusSign() = assertEquals("−₹45.20", Money.format(-4_520))

    // ---- short
    @Test fun shortUnderThousand() = assertEquals("₹999", Money.short(99_900))
    @Test fun shortThousands() = assertEquals("₹5.4k", Money.short(540_000))
    @Test fun shortRoundThousands() = assertEquals("₹2k", Money.short(200_000))
    @Test fun shortCrores() = assertEquals("₹12.4Cr", Money.short(12_366_000_000))
    @Test fun shortLakhs() = assertEquals("₹1.2L", Money.short(12_000_000))
    @Test fun shortIgnoresSign() = assertEquals("₹5.4k", Money.short(-540_000))

    // ---- parse
    @Test fun parsesPlainNumber() = assertEquals(25_000L, Money.parse("250"))
    @Test fun parsesDecimals() = assertEquals(25_050L, Money.parse("250.5"))
    @Test fun parsesCommasAndRupeeSign() = assertEquals(125_000L, Money.parse("₹1,250"))
    @Test fun parsesLeadingDot() = assertEquals(50L, Money.parse(".5"))
    @Test fun roundsThirdDecimalHalfUp() = assertEquals(101L, Money.parse("1.005"))
    @Test fun trimsSpaces() = assertEquals(1_000L, Money.parse("  10  "))
    @Test fun rejectsEmpty() = assertNull(Money.parse(""))
    @Test fun rejectsBlank() = assertNull(Money.parse("   "))
    @Test fun rejectsLetters() = assertNull(Money.parse("abc"))
    @Test fun rejectsNegative() = assertNull(Money.parse("-5"))
    @Test fun rejectsTwoDots() = assertNull(Money.parse("1.2.3"))

    /** A huge pasted number used to wrap around to a garbage (even negative) amount. */
    @Test fun rejectsAmountsTooLargeToStore() = assertNull(Money.parse("99999999999999999999"))
    @Test fun rejectsAmountsAboveTheAppLimit() = assertNull(Money.parse("100000000000"))
    @Test fun acceptsAmountAtTheAppLimit() = assertEquals(Money.MAX_PAISE, Money.parse("10000000000"))
    @Test fun rejectsScientificNotation() = assertNull(Money.parse("1e5"))

    // ---- parseSigned (adjustments)
    @Test fun signedPositive() = assertEquals(5_000L, Money.parseSigned("50"))
    @Test fun signedHyphenMinus() = assertEquals(-5_000L, Money.parseSigned("-50"))
    @Test fun signedUnicodeMinus() = assertEquals(-5_000L, Money.parseSigned("−50"))
    @Test fun signedExplicitPlus() = assertEquals(5_000L, Money.parseSigned("+50"))
    @Test fun signedLoneSignIsZero() = assertEquals(0L, Money.parseSigned("-"))
    @Test fun signedEmptyIsZero() = assertEquals(0L, Money.parseSigned(""))
    @Test fun signedGarbageIsNull() = assertNull(Money.parseSigned("-x"))

    // ---- toInput (editing an amount)
    @Test fun inputWhole() = assertEquals("250", Money.toInput(25_000))
    @Test fun inputDecimals() = assertEquals("250.50", Money.toInput(25_050))
    @Test fun inputRoundTripsThroughParse() {
        for (p in listOf(1L, 99L, 100L, 12_345L, 99_999_999L)) assertEquals(p, Money.parse(Money.toInput(p)))
    }
}
