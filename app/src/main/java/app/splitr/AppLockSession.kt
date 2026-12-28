package app.splitr

/** The unlock grant belongs to the running process, never to saved activity state. */
internal class AppLockSession {
    private var authenticated = false
    private var backgroundAt: Long? = null

    fun enter(lockEnabled: Boolean, now: Long): Boolean {
        val away = backgroundAt?.let { now - it }
        backgroundAt = null
        if (!lockEnabled || (away != null && away >= 30_000L)) authenticated = false
        return !lockEnabled || authenticated
    }

    fun background(now: Long) {
        backgroundAt = now
    }

    fun unlock() {
        authenticated = true
    }
}
