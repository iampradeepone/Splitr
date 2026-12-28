package app.splitr

import androidx.activity.compose.ReportDrawn

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import app.splitr.util.NearbySync

import android.app.KeyguardManager
import android.graphics.Color
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.view.WindowManager
import androidx.activity.SystemBarStyle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import app.splitr.ui.LockedScreen
import app.splitr.ui.components.LocalPrivateAppWindow
import app.splitr.ui.components.NoticeHost
import app.splitr.ui.SplitrNav
import app.splitr.ui.theme.AppScale
import app.splitr.ui.theme.SplitrTheme

/*
 * App Lock:
 * - Locks on a cold start, and again when you come back after more than 30 seconds away.
 * - Re-locking covers the app instead of closing it, so you return to the same screen.
 * - While App Lock is on, the app-switcher preview is blank (Android 13+), or the window is marked
 *   secure on older versions (which also blocks screenshots there).
 */
class MainActivity : FragmentActivity() {

    /**
     * Splitr's type is drawn at its own weights. Android 12+ "Bold text" and makers' "Font weight"
     * sliders add to every weight (Regular turned SemiBold on a real phone), so they're set to 0
     * for this app. Font size still follows the phone.
     */
    override fun attachBaseContext(newBase: android.content.Context) {
        val config = newBase.resources.configuration
        val ctx = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && config.fontWeightAdjustment != 0) {
            newBase.createConfigurationContext(android.content.res.Configuration(config).apply { fontWeightAdjustment = 0 })
        } else newBase
        super.attachBaseContext(ctx)
    }

    private var unlocked by mutableStateOf(false)
    private val app get() = application as SplitrApp
    private val privateWindows = mutableSetOf<View>()
    private var stoppedForPrivacy = false
    /** The PIN / pattern screen is its own activity; leaving for it mustn't count as going away. */
    private var authenticating = false

    /** A notification destination or an invitation to confirm after unlocking. */
    private var deepLink by mutableStateOf<String?>(null)

    companion object {
        const val EXTRA_ROUTE = "app.splitr.ROUTE"
        const val NOTIFICATION_ENTRY = "NotificationEntry"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        // Text read through str() follows this activity's language from here on
        AppText.res = resources
        val store = app.profileStore
        val profile = store.profile.value
        applyPrivacy(profile.lock, profile.noShots)
        unlocked = app.appLock.enter(profile.lock, SystemClock.elapsedRealtime())
        // After a rotation, only a link not yet opened
        deepLink = if (savedInstanceState == null) routeOf(intent) else savedInstanceState.getString("deepLink")
        createPrompt()

        setContent {
            val profile by store.profile.collectAsStateWithLifecycle()
            val screens = rememberSaveableStateHolder()
            SideEffect {
                applyPrivacy(profile.lock, profile.noShots)
                if (!stoppedForPrivacy) setMainContentVisible(true)
            }
            SplitrTheme(profile.theme, AppScale) {
                if (unlocked) {
                    Box {
                        CompositionLocalProvider(LocalPrivateAppWindow provides ::trackPrivateWindow) {
                            screens.SaveableStateProvider("screens") {
                                SplitrNav(deepLink = deepLink, onDeepLinkHandled = { deepLink = null })
                            }
                        }
                        NoticeHost()
                    }
                } else {
                    ReportDrawn()
                    BackHandler { moveTaskToBack(true) }
                    LockedScreen(onUnlock = { authenticate(fromButton = true) }, authenticationUnavailable = authenticationUnavailable)
                }
            }
        }
        if (!unlocked) authenticate()
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        routeOf(intent)?.let { deepLink = it }
    }

    /** The screen an intent asks for: a notification's route, or joining from a scanned invite. */
    private fun routeOf(intent: android.content.Intent?): String? {
        if (intent == null) return null
        if (intent.component?.className == "$packageName.$NOTIFICATION_ENTRY") {
            val route = intent.getStringExtra(EXTRA_ROUTE) ?: return null
            if (route == "backup") return route
            val destination = route.substringBefore('/')
            val id = route.substringAfter('/', "").toLongOrNull() ?: return null
            return if (id > 0 && (destination == "group" || destination == "settle")) "$destination/$id" else null
        }
        if (intent.action != Intent.ACTION_VIEW) return null
        // A launcher shortcut: splitr://shortcut/add, /scan or /settle
        if (intent.data?.scheme == "splitr" && intent.data?.host == "shortcut") {
            return when (val which = intent.data?.lastPathSegment) {
                "add", "scan", "settle" -> "shortcut/$which"
                else -> null
            }
        }
        val code = intent.dataString?.let { NearbySync.parseQr(it) }
        // A splitr://join link with a missing or broken code still gets an answer: "invite/" says so
        if (code == null) return if (intent.data?.scheme == "splitr" && intent.data?.host == "join") "invite/" else null
        return "invite/$code"
    }

    override fun onStart() {
        super.onStart()
        stoppedForPrivacy = false
        val canEnter = app.appLock.enter(app.profileStore.profile.value.lock, SystemClock.elapsedRealtime())
        if (unlocked && !canEnter) {
            unlocked = false
            // The saved draft and its dialogs stay hidden until the lock screen has been composed.
            authenticate()
        } else {
            setMainContentVisible(true)
            if (unlocked) privateWindows.forEach { it.alpha = 1f }
        }
    }

    override fun onStop() {
        if (!isChangingConfigurations) {
            if (!authenticating) app.appLock.background(SystemClock.elapsedRealtime())
            if (app.profileStore.profile.value.lock) {
                stoppedForPrivacy = true
                setMainContentVisible(false)
                privateWindows.forEach { it.alpha = 0f }
            }
        }
        super.onStop()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("deepLink", deepLink)
    }

    override fun onDestroy() {
        pendingOpen?.let(window.decorView::removeCallbacks)
        super.onDestroy()
    }

    private fun setMainContentVisible(visible: Boolean) {
        findViewById<View>(android.R.id.content).alpha = if (visible) 1f else 0f
    }

    private fun trackPrivateWindow(root: View, register: Boolean) {
        if (root == window.decorView) return
        if (register) {
            privateWindows.add(root)
            if (stoppedForPrivacy) root.alpha = 0f
        } else {
            privateWindows.remove(root)
        }
    }

    /**
     * App lock keeps Splitr's last screen out of recent apps. Block screenshots goes further: the
     * window is marked secure, so screenshots and screen recordings come out blank (and recents too).
     */
    private fun applyPrivacy(lock: Boolean, noShots: Boolean) {
        val oldAndroid = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
        if (!oldAndroid) setRecentsScreenshotEnabled(!(lock || noShots))
        if (noShots || (lock && oldAndroid)) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        else window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
    }

    private fun authenticators(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) BIOMETRIC_WEAK or DEVICE_CREDENTIAL else BIOMETRIC_WEAK

    /**
     * One prompt for the activity's lifetime, created in onCreate as BiometricPrompt requires.
     * (A prompt created later can lose its callback after the first cancel, which left the
     * Unlock button doing nothing.)
     */
    private lateinit var prompt: BiometricPrompt
    private var pendingOpen: Runnable? = null
    private var authenticationUnavailable by mutableStateOf(false)
    private val confirmDeviceCredential = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        authenticating = false
        val confirm = pendingConfirm.also { pendingConfirm = null }
        if (result.resultCode == RESULT_OK) { if (confirm != null) confirm() else completeAuthentication() }
    }

    /** What to do once the person confirms it's them, for a privacy setting (not the lock screen). */
    private var pendingConfirm: (() -> Unit)? = null

    private fun completeAuthentication() {
        authenticationUnavailable = false
        app.appLock.unlock()
        unlocked = true
    }

    private fun createPrompt() {
        prompt = BiometricPrompt(this, ContextCompat.getMainExecutor(this), object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                authenticating = false
                val confirm = pendingConfirm.also { pendingConfirm = null }
                if (confirm != null) confirm() else completeAuthentication()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                // Cancelled, timed out or too many tries: stay locked; the Unlock button tries again.
                // A privacy setting that asked stays as it was.
                authenticating = false
                pendingConfirm = null
            }
        })
    }

    /**
     * Asks for a fingerprint or the phone's PIN before a privacy setting changes, and runs
     * [onConfirmed] only if it's them. A phone with no screen lock has nothing to check against,
     * so the change goes ahead.
     */
    @Suppress("DEPRECATION") // The platform credential activity also works on Android 8 and 9.
    fun confirmIdentity(reason: String, onConfirmed: () -> Unit) {
        val keyguard = getSystemService(KeyguardManager::class.java)
        if (keyguard?.isDeviceSecure != true) { onConfirmed(); return }
        if (authenticating) return
        pendingConfirm = onConfirmed
        authenticating = true
        if (BiometricManager.from(this).canAuthenticate(authenticators()) != BiometricManager.BIOMETRIC_SUCCESS) {
            val credential = keyguard.createConfirmDeviceCredentialIntent(str(R.string.confirm_its_you), reason)
            val launched = credential != null && runCatching { confirmDeviceCredential.launch(credential) }.isSuccess
            if (!launched) { authenticating = false; pendingConfirm = null }
            return
        }
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(str(R.string.confirm_its_you))
            .setSubtitle(reason)
            .setAllowedAuthenticators(authenticators())
            .apply { if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) setNegativeButtonText(str(R.string.cancel).ifEmpty { "Cancel" }) }
            .build()
        runCatching { prompt.authenticate(info) }.onFailure { authenticating = false; pendingConfirm = null }
    }

    /** [fromButton]: the person tapped Unlock, so always (re)start the prompt, even if one seems open. */
    @Suppress("DEPRECATION") // The platform credential activity also works on Android 8 and 9.
    private fun authenticate(fromButton: Boolean = false) {
        if (authenticating && !fromButton) return
        authenticationUnavailable = false
        val manager = BiometricManager.from(this)
        if (manager.canAuthenticate(authenticators()) != BiometricManager.BIOMETRIC_SUCCESS) {
            val credential = getSystemService(KeyguardManager::class.java)
                ?.createConfirmDeviceCredentialIntent(str(R.string.unlock_splitr), str(R.string.your_balances_stay_private))
            if (credential == null) {
                authenticationUnavailable = true
            } else {
                authenticating = true
                runCatching { confirmDeviceCredential.launch(credential) }.onFailure {
                    authenticating = false
                    authenticationUnavailable = true
                }
            }
            return
        }
        if (!::prompt.isInitialized) createPrompt()
        // A prompt that seems open (Android didn't report its close) is closed first, and the new one
        // waits a moment so the closing one can't swallow it
        val restarting = authenticating
        if (restarting) runCatching { prompt.cancelAuthentication() }
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(str(R.string.unlock_splitr).ifEmpty { "Unlock Splitr" })
            .setSubtitle(str(R.string.your_balances_stay_private).ifEmpty { "Your balances stay private" })
            .setAllowedAuthenticators(authenticators())
            .apply { if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) setNegativeButtonText(str(R.string.cancel).ifEmpty { "Cancel" }) }
            .build()
        val open = Runnable {
            if (unlocked || isFinishing || isDestroyed) return@Runnable
            authenticating = true
            runCatching { prompt.authenticate(info) }.onFailure { authenticating = false }
        }
        // One pending open at a time (a double tap mustn't queue two prompts)
        window.decorView.removeCallbacks(pendingOpen)
        pendingOpen = open
        if (restarting) window.decorView.postDelayed(open, 350) else window.decorView.post(open)
    }
}
