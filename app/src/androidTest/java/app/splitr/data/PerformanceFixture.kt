package app.splitr.data

import androidx.room.withTransaction
import androidx.test.platform.app.InstrumentationRegistry
import app.splitr.SplitrApp
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Run on an audit device before the benchmark APK replaces the debug build. */
class PerformanceFixture {
    @Test
    fun seed() = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("performanceFixture") == "true")
        val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as SplitrApp
        val profile = app.profileStore.profile.value
        if (!profile.onboarded) app.profileStore.save(profile.copy(name = "Benchmark", first = "Benchmark", onboarded = true))

        val db = SplitrDatabase.create(app)
        try {
            val dao = db.dao()
            db.withTransaction {
                dao.groupByUuid(FIXTURE_UUID)?.let { dao.deleteGroupCascade(it.id) }
                val group = dao.insertGroup(GroupEntity(name = "Benchmark trip", icon = "road_trip", uuid = FIXTURE_UUID))
                val members = listOf("Benchmark", "Ari", "Bela", "Devi", "Eli").mapIndexed { index, name ->
                    dao.insertMember(MemberEntity(groupId = group, name = name, isMe = index == 0, colorIndex = index))
                }
                val now = System.currentTimeMillis()
                repeat(1_200) { index ->
                    // Include a burst on one day and spread the remaining expenses over a full year.
                    val time = if (index < 300) now else now - TripHints.DAY_MS * (1 + (index - 300) * 364 / 899)
                    val amount = 5_000L + index * 5L
                    val category = if (index % 2 == 0) "food" else "transport"
                    val id = dao.insertExpenseRow(
                        ExpenseEntity(
                            groupId = group, title = "Benchmark expense ${index + 1}", amount = amount,
                            paidBy = members[index % members.size], category = category, splitMode = "equal", createdAt = time,
                        ),
                    )
                    dao.insertShares(members.map { ShareEntity(expenseId = id, memberId = it, amount = amount / members.size) })
                }
            }
        } finally {
            db.close()
        }
    }

    companion object {
        private const val FIXTURE_UUID = "performance-fixture"
    }
}
