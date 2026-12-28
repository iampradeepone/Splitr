package app.splitr.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SplitTest {
    private val abc = listOf(1L, 2L, 3L)

    // ---- splitEqually
    @Test fun equalSplitAddsUpExactly() {
        for (total in listOf(1L, 2L, 99L, 100L, 10_001L, 333_333L)) for (n in 1..9) assertEquals(total, splitEqually(total, n).sum())
    }
    @Test fun equalSplitGivesLeftoverPaiseToFirstPeople() = assertEquals(listOf(3_334L, 3_333L, 3_333L), splitEqually(10_000, 3))
    @Test fun equalSplitPartsDifferByAtMostOnePaisa() {
        val parts = splitEqually(1_000_007, 7 + 3)
        assertTrue(parts.max() - parts.min() <= 1)
    }
    @Test fun equalSplitOfNobodyIsEmpty() = assertEquals(emptyList<Long>(), splitEqually(1_000, 0))
    @Test fun equalSplitOfLessThanOnePaisaEach() = assertEquals(listOf(1L, 1L, 0L, 0L), splitEqually(2, 4))

    // ---- proportional
    @Test fun proportionalAddsUpExactly() {
        val r = proportional(10_000, listOf(1L to 1.0, 2L to 1.0, 3L to 1.0))
        assertEquals(10_000L, r.values.sum())
    }
    @Test fun proportionalRespectsWeights() = assertEquals(mapOf(1L to 2_000L, 2L to 6_000L, 3L to 2_000L), proportional(10_000, listOf(1L to 0.5, 2L to 1.5, 3L to 0.5)))
    @Test fun proportionalZeroWeightGetsNothing() {
        val r = proportional(999, listOf(1L to 0.0, 2L to 1.0, 3L to 2.0))
        assertEquals(0L, r[1L]); assertEquals(999L, r.values.sum())
    }
    @Test fun proportionalAllZeroWeightsGivesZeros() = assertEquals(mapOf(1L to 0L, 2L to 0L), proportional(500, listOf(1L to 0.0, 2L to 0.0)))
    @Test fun proportionalStaysExactOverManyAwkwardTotals() {
        for (total in 1L..400L) {
            val r = proportional(total, listOf(1L to 33.3, 2L to 33.3, 3L to 33.4))
            assertEquals("total $total", total, r.values.sum())
        }
    }

    // ---- computeSplit: guards
    @Test fun noMembersIsNotOk() = assertFalse(computeSplit(SplitMode.Equal, 1_000, emptyList(), emptyMap()).ok)
    @Test fun zeroTotalIsNotOk() = assertFalse(computeSplit(SplitMode.Equal, 0, abc, emptyMap()).ok)

    // ---- Equal
    @Test fun equalModeSplitsEvenly() {
        val r = computeSplit(SplitMode.Equal, 10_000, abc, emptyMap())
        assertTrue(r.ok); assertEquals(10_000L, r.shares.values.sum()); assertEquals(3_334L, r.shares[1L])
    }

    // ---- Exact
    @Test fun exactModeOkWhenAmountsMatch() {
        val r = computeSplit(SplitMode.Exact, 10_000, abc, mapOf(1L to "50", 2L to "30", 3L to "20"))
        assertTrue(r.ok); assertEquals(mapOf(1L to 5_000L, 2L to 3_000L, 3L to 2_000L), r.shares)
    }
    @Test fun exactModeShortIsNotOk() {
        val r = computeSplit(SplitMode.Exact, 10_000, abc, mapOf(1L to "50", 2L to "30"))
        assertFalse(r.ok); assertTrue(r.status, r.status.contains("left"))
    }
    @Test fun exactModeOverIsNotOk() {
        val r = computeSplit(SplitMode.Exact, 10_000, abc, mapOf(1L to "50", 2L to "30", 3L to "30"))
        assertFalse(r.ok); assertTrue(r.status, r.status.contains("over"))
    }
    @Test fun exactModeAcceptsCommasAndPaise() =
        assertTrue(computeSplit(SplitMode.Exact, 150_050, listOf(1L, 2L), mapOf(1L to "1,000.25", 2L to "500.25")).ok)

    // ---- Percent
    @Test fun percentModeOkAtHundred() {
        val r = computeSplit(SplitMode.Percent, 10_000, abc, mapOf(1L to "50", 2L to "25", 3L to "25"))
        assertTrue(r.ok); assertEquals(mapOf(1L to 5_000L, 2L to 2_500L, 3L to 2_500L), r.shares)
    }
    @Test fun percentModeThirdsAddUp() {
        val r = computeSplit(SplitMode.Percent, 10_000, abc, mapOf(1L to "33.33", 2L to "33.33", 3L to "33.34"))
        assertTrue(r.ok); assertEquals(10_000L, r.shares.values.sum())
    }
    @Test fun percentModeUnderHundredIsNotOk() = assertFalse(computeSplit(SplitMode.Percent, 10_000, abc, mapOf(1L to "50", 2L to "20")).ok)
    @Test fun percentModeOverHundredIsNotOk() = assertFalse(computeSplit(SplitMode.Percent, 10_000, abc, mapOf(1L to "80", 2L to "40")).ok)

    /** -50% and 150% add to 100 but would charge someone a negative amount. */
    @Test fun percentModeRejectsNegativePercentages() {
        val r = computeSplit(SplitMode.Percent, 10_000, listOf(1L, 2L), mapOf(1L to "-50", 2L to "150"))
        assertFalse(r.ok); assertTrue(r.shares.values.all { it >= 0 })
    }

    // ---- Shares
    @Test fun sharesModeDefaultsToOneEach() {
        val r = computeSplit(SplitMode.Shares, 9_000, abc, emptyMap())
        assertTrue(r.ok); assertEquals(mapOf(1L to 3_000L, 2L to 3_000L, 3L to 3_000L), r.shares)
    }
    @Test fun sharesModeWeights() {
        val r = computeSplit(SplitMode.Shares, 10_000, abc, mapOf(1L to "2", 2L to "1", 3L to "0.5"))
        assertTrue(r.ok); assertEquals(10_000L, r.shares.values.sum()); assertEquals(5_714L, r.shares[1L])
    }
    @Test fun sharesModeAllZeroIsNotOk() = assertFalse(computeSplit(SplitMode.Shares, 1_000, abc, mapOf(1L to "0", 2L to "0", 3L to "0")).ok)
    @Test fun sharesModeNegativeCountsAsZero() {
        val r = computeSplit(SplitMode.Shares, 1_000, listOf(1L, 2L), mapOf(1L to "-3", 2L to "1"))
        assertEquals(0L, r.shares[1L]); assertEquals(1_000L, r.shares[2L])
    }

    // ---- Adjust
    @Test fun adjustModeAddsExtras() {
        val r = computeSplit(SplitMode.Adjust, 10_000, abc, mapOf(1L to "10"))
        assertTrue(r.ok)
        assertEquals(10_000L, r.shares.values.sum())
        assertEquals(r.shares.getValue(2L) + 1_000, r.shares[1L])
    }
    @Test fun adjustModeSubtractsSkips() {
        val r = computeSplit(SplitMode.Adjust, 9_000, abc, mapOf(3L to "-30"))
        assertTrue(r.ok)
        assertEquals(9_000L, r.shares.values.sum())
        assertEquals(r.shares.getValue(1L) - 3_000, r.shares[3L])
    }
    @Test fun adjustModeExtrasBeyondTotalIsNotOk() = assertFalse(computeSplit(SplitMode.Adjust, 1_000, abc, mapOf(1L to "20")).ok)
    @Test fun adjustModeNegativeShareIsNotOk() = assertFalse(computeSplit(SplitMode.Adjust, 3_000, abc, mapOf(1L to "-20")).ok)

    // ---- SplitMode keys (stored on expenses and in group files)
    @Test fun splitModeKeysRoundTrip() { for (m in SplitMode.values()) assertEquals(m, SplitMode.of(m.key)) }
    @Test fun splitModeLegacyCustomIsExact() = assertEquals(SplitMode.Exact, SplitMode.of("custom"))
    @Test fun splitModeUnknownIsEqual() = assertEquals(SplitMode.Equal, SplitMode.of("whatever"))

    // ---- trimNum (percent/share labels)
    @Test fun trimNumDropsTrailingZeros() = assertEquals("2.5", trimNum(2.50))
    @Test fun trimNumWhole() = assertEquals("3", trimNum(3.0))
    @Test fun trimNumNegativeZero() = assertEquals("0", trimNum(-0.001))

    // ---- group default split serialization
    @Test fun defaultSplitEqualAllMembersIsEmpty() {
        val json = defaultSplitJson(SplitMode.Equal, mapOf("u1" to "", "u2" to ""), hasExcluded = false)
        assertEquals("", json)
        assertNull(parseDefaultSplit(json))
    }
    @Test fun defaultSplitEqualSubsetPreservesIncludedMembers() {
        val json = defaultSplitJson(SplitMode.Equal, mapOf("u1" to "", "u2" to ""), hasExcluded = true)
        val parsed = parseDefaultSplit(json)!!
        assertEquals(SplitMode.Equal, parsed.first)
        assertEquals(setOf("u1", "u2"), parsed.second.keys)
    }
    @Test fun defaultSplitSharesAndAdjustPreserveIncludedSet() {
        val sharesJson = defaultSplitJson(SplitMode.Shares, mapOf("u1" to "2", "u2" to "1"), hasExcluded = true)
        val parsedShares = parseDefaultSplit(sharesJson)!!
        assertEquals(SplitMode.Shares, parsedShares.first)
        assertEquals(mapOf("u1" to "2", "u2" to "1"), parsedShares.second)

        val adjustJson = defaultSplitJson(SplitMode.Adjust, mapOf("u1" to "50", "u2" to ""), hasExcluded = false)
        val parsedAdjust = parseDefaultSplit(adjustJson)!!
        assertEquals(SplitMode.Adjust, parsedAdjust.first)
        assertEquals(mapOf("u1" to "50", "u2" to ""), parsedAdjust.second)
    }
}
