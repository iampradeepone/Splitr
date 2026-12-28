package app.splitr.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Names, initials, group types, categories and currencies. */
class CatalogTest {
    private fun m(id: Long, name: String) = MemberEntity(id = id, groupId = 1, name = name, colorIndex = 0, isMe = false)

    // ---- shortNames
    @Test fun shortNamesUseFirstNames() = assertEquals(mapOf(1L to "Kabir", 2L to "Meera"), shortNames(listOf(m(1, "Kabir Mehta"), m(2, "Meera Iyer"))))
    @Test fun shortNamesAddSurnameOnClash() =
        assertEquals(mapOf(1L to "Rahul Sharma", 2L to "Rahul Verma"), shortNames(listOf(m(1, "Rahul Sharma"), m(2, "rahul Verma"))).mapValues { it.value.replaceFirstChar(Char::uppercase) })
    @Test fun shortNamesClashWithoutSurnameKeepsFirst() = assertEquals("Rahul", shortNames(listOf(m(1, "Rahul"), m(2, "Rahul Verma")))[1L])
    @Test fun shortNamesBlankIsSomeone() = assertEquals("Someone", shortNames(listOf(m(1, "   ")))[1L])
    @Test fun shortNamesCollapseSpaces() = assertEquals("Kabir", shortNames(listOf(m(1, "  Kabir    Mehta ")))[1L])

    // ---- initials
    @Test fun initialsTwoWords() = assertEquals("KM", initialsOf("Kabir Mehta"))
    @Test fun initialsFirstAndLast() = assertEquals("SK", initialsOf("Sana Ali Khan"))
    @Test fun initialsOneWord() = assertEquals("ME", initialsOf("meera"))
    @Test fun initialsSkipSuffixes() = assertEquals("BC", initialsOf("Bartholomew Christopherson III"))
    @Test fun initialsSuffixOnlyNameStillWorks() = assertEquals("JJ", initialsOf("Jr Jr"))
    @Test fun initialsEmpty() = assertEquals("?", initialsOf("  "))

    // ---- group names
    @Test fun groupNameTrimsAndCollapses() = assertEquals("Goa trip 2026", cleanGroupName("  Goa   trip  2026 "))
    @Test fun groupNameCapsLength() = assertTrue(cleanGroupName("x".repeat(80)).length <= GROUP_NAME_MAX)
    @Test fun groupNameNoTrailingSpaceAfterCut() {
        val n = cleanGroupName("a".repeat(GROUP_NAME_MAX - 1) + " bcdef")
        assertEquals(n.trim(), n)
    }

    // ---- titleCase
    @Test fun titleCaseKeepsSmallWords() = assertEquals("Send Group File to a Friend", "send group file to a friend".titleCase())
    @Test fun titleCaseFirstWordAlwaysCapital() = assertEquals("The Plan", "the plan".titleCase())

    // ---- group types
    @Test fun suggestsBeachForGoa() = assertEquals("beach_trip", GroupPresets.suggest("Goa 2026"))
    @Test fun suggestsWeddingBeforeTrip() = assertEquals("wedding_event", GroupPresets.suggest("Bachelor party in Goa"))
    @Test fun suggestsRoadTripPhrase() = assertEquals("road_trip", GroupPresets.suggest("Road trip to Coorg"))
    @Test fun shortKeywordsMustBeWholeWords() {
        assertNull(GroupPresets.suggest("Bus to Venus"))   // "us" inside words
        assertNull(GroupPresets.suggest("Bride side"))     // "ride" inside "bride"
    }
    @Test fun suggestsNothingForUnknown() = assertNull(GroupPresets.suggest("Zxqv"))
    @Test fun suggestsNothingForBlank() = assertNull(GroupPresets.suggest("   "))
    @Test fun resolveKnownId() = assertEquals("flatmates", GroupPresets.resolve("flatmates", "anything").id)
    @Test fun resolveLegacyIcon() = assertEquals("beach_trip", GroupPresets.resolve("trip", "Whatever").id)
    @Test fun resolveUnknownGuessesFromName() = assertEquals("office_team", GroupPresets.resolve("??", "Office lunch").id)
    @Test fun resolveNeverFails() { assertTrue(GroupPresets.resolve("??", "Zxqv").id.isNotEmpty()) }
    @Test fun presetIdsAreUnique() { val ids = GroupPresets.all.map { it.id }; assertEquals(ids.size, ids.toSet().size) }

    // ---- categories
    @Test fun categoryIdsAreUnique() { val ids = Categories.allSubs.map { it.id }; assertEquals(ids.size, ids.toSet().size) }
    @Test fun everySubHasAMain() { Categories.allSubs.forEach { assertEquals(it.mainId, Categories.mainOf(it.id).id) } }
    @Test fun guessesGroceries() = assertEquals("groceries", CategoryGuess.of("Blinkit order"))
    @Test fun guessesInstamartEvenInsideWords() = assertEquals("groceries", CategoryGuess.of("swiggyinstamart"))
    @Test fun guessesCab() = assertEquals("cabs_rideshare", CategoryGuess.of("Uber to airport"))
    @Test fun guessesNothingForBlank() = assertNull(CategoryGuess.of("  "))
    @Test fun guessesNothingForNonsense() = assertNull(CategoryGuess.of("zxqv"))
    @Test fun guessIsCaseInsensitive() = assertEquals(CategoryGuess.of("blinkit"), CategoryGuess.of("BLINKIT"))
    @Test fun everyGuessIsARealCategory() {
        listOf("Blinkit", "Uber", "Netflix", "Rent", "Dinner", "Petrol", "Movie", "Medicine", "Flight").forEach { t ->
            CategoryGuess.of(t)?.let { assertTrue(t, Categories.sub(it) != null) }
        }
    }
    @Test fun resolveCurrentId() = assertEquals("groceries", Categories.resolve("groceries", "anything").id)
    @Test fun resolveLegacyFromTitle() = assertEquals("groceries", Categories.resolve("Food", "Zepto run").id)
    @Test fun resolveLegacyFallback() = assertEquals("dining_out", Categories.resolve("Food", "zxqv").id)
    @Test fun resolveUnknownIsGeneral() = assertEquals(Categories.DEFAULT, Categories.resolve("??", "zxqv").id)

    // ---- currencies
    @Test fun currencyFormatUsd() = assertEquals("$120.5", Currencies.format("USD", 12_050))
    @Test fun currencyFormatZeroDecimals() = assertEquals("¥1,200", Currencies.format("JPY", 1_200))
    @Test fun currencyFormatInrUsesRupees() = assertEquals("₹1,200", Currencies.format("INR", 120_000))
    @Test fun currencyUnknownShowsCode() = assertTrue(Currencies.format("XYZ", 1_000).startsWith("XYZ"))
    @Test fun currencyParseCents() = assertEquals(12_050L, Currencies.parse("USD", "120.50"))
    @Test fun currencyParseYenWhole() = assertEquals(1_200L, Currencies.parse("JPY", "1200"))
    @Test fun currencyParseRejectsNegative() = assertNull(Currencies.parse("USD", "-1"))
    @Test fun currencyParseRejectsHuge() = assertNull(Currencies.parse("USD", "99999999999999999999"))
    @Test fun currencyToPaise() = assertEquals(1_005_000L, Currencies.toPaise("USD", 12_000, 83.75))
    @Test fun currencyToPaiseYen() = assertEquals(56_000L, Currencies.toPaise("JPY", 1_000, 0.56))
    @Test fun rateParsesDecimals() = assertEquals(83.75, Currencies.parseRate("83.75")!!, 1e-9)
    @Test fun rateAcceptsCommas() = assertEquals(1_234.5, Currencies.parseRate("1,234.5")!!, 1e-9)
    @Test fun rateRejectsZero() = assertNull(Currencies.parseRate("0"))
    @Test fun rateRejectsNegative() = assertNull(Currencies.parseRate("-2"))
    @Test fun rateRejectsInfinity() = assertNull(Currencies.parseRate("Infinity"))
    @Test fun rateRejectsNaN() = assertNull(Currencies.parseRate("NaN"))
    @Test fun rateRejectsScientific() = assertNull(Currencies.parseRate("1e9"))
    @Test fun rateRejectsAbsurd() = assertNull(Currencies.parseRate("1000000"))
    @Test fun rateRejectsEmpty() = assertNull(Currencies.parseRate(""))
    @Test fun currencyCodesUnique() { val c = Currencies.all.map { it.code }; assertEquals(c.size, c.toSet().size) }
    @Test fun popularCurrenciesExist() { Currencies.popular.forEach { assertEquals(it, Currencies.of(it).code) } }

    // ---- search
    private val searchData = Builder().member(1, me = true).member(2).also { it.equal(240_000, 1, listOf(1L, 2L)) }.build()
    private val exp get() = searchData.expenses.first()
    @Test fun searchEmptyMatchesAll() = assertTrue(searchData.expenseMatches(exp, "  "))
    @Test fun searchTitleIgnoresCase() = assertTrue(searchData.expenseMatches(exp, "e1"))
    @Test fun searchGroupName() = assertTrue(searchData.expenseMatches(exp, "goa"))
    @Test fun searchAmountPlain() = assertTrue(searchData.expenseMatches(exp, "2400"))
    @Test fun searchAmountFormatted() = assertTrue(searchData.expenseMatches(exp, "₹2,400.00"))
    @Test fun searchOtherAmount() = assertFalse(searchData.expenseMatches(exp, "2401"))
    @Test fun searchNoMatch() = assertFalse(searchData.expenseMatches(exp, "zxqv"))

    // ---- person names
    @Test fun personNameTrimsAndCollapses() = assertEquals("Kabir Mehta", cleanPersonName("  Kabir    Mehta "))
    @Test fun personNameCapped() = assertTrue(cleanPersonName("x".repeat(200)).length <= PERSON_NAME_MAX)

    // ---- dynamic enum labels
    @Test fun navTabLabelsAreNonEmptyWithoutAndroidResources() {
        assertTrue(app.splitr.ui.components.Tab.entries.all { it.label.isNotBlank() })
    }
}
