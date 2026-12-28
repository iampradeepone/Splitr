package app.splitr

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLockSessionTest {
    @Test fun anUnlockGrantExpiresAtTheBackgroundTimeout() {
        val session = AppLockSession()
        session.unlock()
        session.background(now = 100L)
        assertTrue(session.enter(lockEnabled = true, now = 30_099L))

        session.background(now = 40_000L)
        assertFalse(session.enter(lockEnabled = true, now = 70_000L))
        assertFalse(session.enter(lockEnabled = true, now = 80_000L))
    }

    @Test fun aNewProcessNeedsItsOwnUnlockGrant() {
        val previous = AppLockSession()
        previous.unlock()
        assertTrue(previous.enter(lockEnabled = true, now = 0L))
        assertFalse(AppLockSession().enter(lockEnabled = true, now = 1L))
    }

    @Test fun aSessionWithoutAppLockAllowsEntry() {
        val session = AppLockSession()
        assertTrue(session.enter(lockEnabled = false, now = 0L))
        assertFalse(session.enter(lockEnabled = true, now = 1L))
    }
}
