package app.splitr.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PersonalOnHomeTest {
    private val trip = GroupEntity(id = 1, name = "Goa trip", icon = "beach_trip")
    private val me = GroupEntity(id = 2, name = "Just me", icon = "x", kind = GroupKind.PERSONAL)
    private fun spent(deleted: Boolean = false) =
        ExpenseEntity(id = 9, groupId = 2, title = "Lunch", amount = 25000, paidBy = 1, category = "dining_out", splitMode = "equal", deleted = deleted)

    @Test fun emptyIsLeftOffBesideAGroup() = assertNull(AppData(listOf(trip, me)).personalOnHome)
    @Test fun aDeletedExpenseDoesNotCount() = assertNull(AppData(listOf(trip, me), allExpenses = listOf(spent(deleted = true))).personalOnHome)
    @Test fun shownOnceItHasAnExpense() = assertEquals(me, AppData(listOf(trip, me), allExpenses = listOf(spent())).personalOnHome)
    @Test fun shownWhenItIsAllThereIs() = assertEquals(me, AppData(listOf(me)).personalOnHome)
    @Test fun shownWhenEveryGroupIsHidden() = assertEquals(me, AppData(listOf(trip.copy(hidden = true), me)).personalOnHome)
}
