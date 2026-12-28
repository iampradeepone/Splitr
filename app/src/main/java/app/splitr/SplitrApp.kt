package app.splitr

import android.app.Application
import app.splitr.data.ProfileStore
import app.splitr.data.Repository
import app.splitr.data.SplitrDatabase

class SplitrApp : Application() {
    internal val appLock = AppLockSession()
    lateinit var repository: Repository
        private set
    lateinit var profileStore: ProfileStore
        private set

    override fun onCreate() {
        super.onCreate()
        AppText.res = resources
        val db = SplitrDatabase.create(this)
        repository = Repository(db.dao(), db)
        profileStore = ProfileStore(this)
        app.splitr.util.Notifications.createChannels(this)
        app.splitr.util.RecurringWorker.schedule(this)
        app.splitr.util.AutoBackup.schedule(this, replace = false)
    }
}
