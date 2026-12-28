package app.splitr.util

import app.splitr.R
import app.splitr.str
import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.wifi.WifiManager
import android.os.Build
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.AdvertisingOptions
import com.google.android.gms.nearby.connection.ConnectionInfo
import com.google.android.gms.nearby.connection.ConnectionLifecycleCallback
import com.google.android.gms.nearby.connection.ConnectionResolution
import com.google.android.gms.nearby.connection.ConnectionsClient
import com.google.android.gms.nearby.connection.DiscoveredEndpointInfo
import com.google.android.gms.nearby.connection.DiscoveryOptions
import com.google.android.gms.nearby.connection.EndpointDiscoveryCallback
import com.google.android.gms.nearby.connection.Payload
import com.google.android.gms.nearby.connection.PayloadCallback
import com.google.android.gms.nearby.connection.PayloadTransferUpdate
import com.google.android.gms.nearby.connection.Strategy
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import java.security.MessageDigest

/** A phone found nearby that's in the same group. */
data class Peer(val endpointId: String, val name: String)

enum class SyncFix { Permissions, Bluetooth, AirplaneMode, Location }

data class SyncUi(
    val active: Boolean = false,
    /** idle · searching · connecting · exchanging · done · error */
    val phase: String = "idle",
    val message: String = "",
    val code: String = "",
    val peers: List<Peer> = emptyList(),
    val syncedCount: Int = 0,
    /** Phones (by name) that finished a sync in this session: their row says so, not "Ready to sync". */
    val syncedNames: Set<String> = emptySet(),
    /** Joining, and nobody found after a while: the page offers Try again and Cancel. */
    val stillLooking: Boolean = false,
    val fix: SyncFix? = null,
    @StringRes val radioNotice: Int? = null,
)

/**
 * Offline sync over Google Nearby Connections (Bluetooth + Wi-Fi Direct, no internet).
 *
 * What nearby phones can see is only "S2|<group tag>|<first name>", where the tag is a one-way
 * hash of the group's id. The join code is never broadcast.
 *
 * Every connection is checked before any data moves. Nearby gives both phones the same random
 * token for the connection; each side sends HMAC(secret, token + its role), where the secret is
 * the group id (phones already in the group) or the code shown in the QR (a friend joining). Each
 * side only sends its snapshot after the other side's proof checks out, so a stranger in
 * Bluetooth range who doesn't know the group or the code gets nothing and can change nothing.
 *
 * A friend joining tries each Splitr phone nearby in turn until one proves it holds their code.
 * Both phones need this version: older versions use the earlier, unchecked handshake.
 */
class NearbySync(context: Context, private val scope: CoroutineScope) {
    private val app = context.applicationContext
    private val client: ConnectionsClient = Nearby.getConnectionsClient(app)
    private val state = MutableStateFlow(SyncUi())
    val ui: StateFlow<SyncUi> = state

    private var myName = str(R.string.app_name)
    private var groupUuid = ""
    private var joinCode: String? = null
    private var snapshot: suspend () -> String = { "{}" }
    private var onReceived: suspend (String) -> Unit = {}
    private val inbox = HashMap<String, SyncWire.Assembler>()
    private val names = HashMap<String, String>()
    private val receivedFrom = HashSet<String>()
    private val sentTo = HashSet<String>()
    private val completed = HashSet<String>()
    private val pendingPayloads = HashMap<String, MutableSet<Long>>()
    private val transferTimeouts = HashMap<String, Job>()

    /** Per-connection token from Nearby, and whether we started the connection. */
    private val tokens = HashMap<String, ByteArray>()
    private val outgoing = HashMap<String, Boolean>()
    /** Connections whose other side has proved it knows the group or the code. */
    private val verified = HashSet<String>()

    /** Joining: Splitr phones nearby still to try, and the one being tried. */
    private val candidates = ArrayDeque<Peer>()
    private val tried = HashSet<String>()
    private var trying: String? = null
    /** Failed attempts per phone: a dropped Bluetooth link deserves another go, a wrong group doesn't. */
    private val attempts = HashMap<String, Int>()
    /** Connections we've already sent our proof on; ours always goes before our snapshot. */
    private val proofSent = HashSet<String>()
    private var hint: Job? = null
    private var listeningForRadios = false
    private val radioChanges = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val current = state.value
            if (current.active && !showRadioBlock(current.code)) {
                update { copy(radioNotice = wifiNotice()) }
            } else if (current.fix in setOf(SyncFix.Bluetooth, SyncFix.AirplaneMode, SyncFix.Location) && !showRadioBlock(current.code)) {
                val code = joinCode
                if (code != null) startJoining(code, myName, onReceived)
                else startHosting(groupUuid, myName, snapshot, onReceived)
            }
        }
    }

    companion object {
        private const val SERVICE_ID = "app.splitr.sync"
        private const val TRANSFER_IDLE_MS = 30_000L

        fun permissions(): Array<String> = buildList {
            // Location only where Android requires it for nearby scanning (12 and older)
            if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) add(Manifest.permission.ACCESS_FINE_LOCATION)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(Manifest.permission.BLUETOOTH_SCAN)
                add(Manifest.permission.BLUETOOTH_ADVERTISE)
                add(Manifest.permission.BLUETOOTH_CONNECT)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.NEARBY_WIFI_DEVICES)
        }.toTypedArray()

        fun newCode(): String {
            val random = java.security.SecureRandom()
            return (1..SyncWire.CODE_LENGTH).map { SyncWire.CODE_LETTERS[random.nextInt(SyncWire.CODE_LETTERS.length)] }.joinToString("")
        }

        /** What the QR code contains. */
        fun qrText(code: String, groupUuid: String, groupName: String): String =
            "splitr://join?c=${code}&g=${groupUuid}&n=${android.net.Uri.encode(groupName)}"

        fun parseQr(text: String): String? = runCatching {
            val uri = android.net.Uri.parse(text)
            if (uri.scheme == "splitr" && uri.host == "join") SyncWire.cleanCode(uri.getQueryParameter("c")) else null
        }.getOrNull()

        /** One-way tag for a group id: lets group phones find each other without revealing the id. */
        fun groupTag(uuid: String): String = SyncWire.groupTag(uuid)

        private fun hmac(secret: String, token: ByteArray, role: String): ByteArray = SyncWire.proof(secret, token, role)
    }

    private fun update(block: SyncUi.() -> SyncUi) { state.value = state.value.block() }

    /** The secrets this phone can prove: the group id when hosting, the join code it shows or scanned. */
    private fun secrets(): List<String> = buildList {
        if (groupUuid.isNotEmpty()) add(groupUuid)
        val code = joinCode ?: state.value.code
        if (code.isNotEmpty()) add(code.uppercase())
    }

    /**
     * Nearby no longer switches Bluetooth on by itself, and on Android 12 and older scanning finds
     * nothing while location is off. Either way it would search forever in silence, so check first.
     */
    private fun radioProblem(): SyncFix? {
        if (permissions().any { ContextCompat.checkSelfPermission(app, it) != PackageManager.PERMISSION_GRANTED }) {
            return SyncFix.Permissions
        }
        val bt = app.getSystemService(BluetoothManager::class.java)?.adapter
        if (bt?.isEnabled == false) return if (airplaneMode()) SyncFix.AirplaneMode else SyncFix.Bluetooth
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
            val lm = app.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            if (lm != null && !LocationManagerCompat.isLocationEnabled(lm)) return SyncFix.Location
        }
        return null
    }

    private fun airplaneMode() = Settings.Global.getInt(app.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) == 1

    private fun wifiOff() = app.getSystemService(WifiManager::class.java)?.isWifiEnabled == false

    private fun wifiNotice(): Int? = if (wifiOff()) R.string.sync_wifi_off else null

    private fun permissionMessage() = str(
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) R.string.sync_needs_nearby_devices
        else R.string.splitr_needs_nearby_devices_and_location,
    )

    /** Stop the attempt if Bluetooth, location, or permissions are unavailable. */
    private fun showRadioBlock(code: String): Boolean {
        val fix = radioProblem() ?: return false
        if (state.value.active) stopAttempt()
        state.value = SyncUi(
            phase = "error", code = if (groupUuid.isEmpty()) code else "", fix = fix,
            message = when (fix) {
                SyncFix.Permissions -> permissionMessage()
                SyncFix.Bluetooth -> str(R.string.turn_on_bluetooth_to_sync)
                SyncFix.AirplaneMode -> str(R.string.sync_airplane_bluetooth_off)
                SyncFix.Location -> str(R.string.turn_on_location_to_find_phones)
            },
        )
        if (fix != SyncFix.Permissions && !listeningForRadios) monitorRadios()
        return true
    }

    private fun monitorRadios() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED)
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction(WifiManager.WIFI_STATE_CHANGED_ACTION)
            addAction(LocationManager.MODE_CHANGED_ACTION)
        }
        // The Bluetooth process sends state changes from outside the system UID.
        // Read the current platform state instead of using the broadcast's extras.
        ContextCompat.registerReceiver(app, radioChanges, filter, ContextCompat.RECEIVER_EXPORTED)
        listeningForRadios = true
    }

    /** Be visible to the group and look for its other phones. */
    fun startHosting(groupUuid: String, myName: String, snapshot: suspend () -> String, onReceived: suspend (String) -> Unit) {
        stop()
        this.groupUuid = groupUuid
        this.myName = myName.take(20).ifBlank { str(R.string.app_name) }.replace("|", " ")
        this.snapshot = snapshot
        this.onReceived = onReceived
        joinCode = null
        // No QR until the phone can actually be found
        if (showRadioBlock("")) return
        val code = newCode()
        state.value = SyncUi(active = true, phase = "searching", message = str(R.string.looking_for_nearby_phones),
            code = code, radioNotice = wifiNotice())
        monitorRadios()
        advertise()
        discover()
    }

    /** Join a group from a scanned code: find the phone showing it and connect. */
    fun startJoining(code: String, myName: String, onReceived: suspend (String) -> Unit) {
        stop()
        this.groupUuid = ""
        this.myName = myName.take(20).ifBlank { str(R.string.app_name) }.replace("|", " ")
        this.snapshot = { "{}" }
        this.onReceived = onReceived
        joinCode = code.uppercase()
        if (showRadioBlock(code)) return
        state.value = SyncUi(active = true, phase = "searching", message = str(R.string.looking_for_your_friends_phone),
            code = code, radioNotice = wifiNotice())
        monitorRadios()
        discover()
        // Still nothing after a while: say what usually fixes it, and keep looking
        hint = scope.launch {
            delay(20_000)
            if (state.value.phase == "searching" && verified.isEmpty()) update { copy(message = str(R.string.still_looking_for_friends_phone), stillLooking = true) }
        }
    }

    fun connectTo(peer: Peer) {
        if (showRadioBlock(state.value.code)) return
        update { copy(phase = "connecting", message = str(R.string.connecting_to_x, peer.name)) }
        outgoing[peer.endpointId] = true
        client.requestConnection("R|${myName}", peer.endpointId, lifecycle)
            .addOnFailureListener {
                outgoing.remove(peer.endpointId)
                if (joinCode != null) { retryLater(peer); tryNextSoon() }
                else update { copy(phase = "error", message = str(R.string.couldnt_reach_x_try_again, peer.name)) }
            }
    }

    fun stop() {
        stopAttempt()
        snapshot = { "{}" }
        onReceived = {}
        groupUuid = ""
        joinCode = null
    }

    private fun stopAttempt() {
        if (listeningForRadios) {
            app.unregisterReceiver(radioChanges)
            listeningForRadios = false
        }
        transferTimeouts.values.forEach { it.cancel() }
        transferTimeouts.clear()
        pendingPayloads.clear()
        runCatching {
            client.stopAdvertising()
            client.stopDiscovery()
            client.stopAllEndpoints()
        }
        inbox.clear(); names.clear(); receivedFrom.clear(); sentTo.clear(); completed.clear()
        tokens.clear(); outgoing.clear(); verified.clear(); proofSent.clear()
        candidates.clear(); tried.clear(); attempts.clear(); trying = null
        hint?.cancel(); hint = null
        state.value = SyncUi()
    }

    private fun advertise() {
        val name = "S2|${groupTag(groupUuid)}|${myName}"
        client.startAdvertising(name, SERVICE_ID, lifecycle, AdvertisingOptions.Builder().setStrategy(Strategy.P2P_CLUSTER).build())
            .addOnFailureListener(::showDiscoveryError)
    }

    private fun discover() {
        client.startDiscovery(SERVICE_ID, discovery, DiscoveryOptions.Builder().setStrategy(Strategy.P2P_CLUSTER).build())
            .addOnFailureListener(::showDiscoveryError)
    }

    private fun showDiscoveryError(error: Exception) {
        if (!state.value.active || showRadioBlock(state.value.code)) return
        val text = error.message.orEmpty()
        when {
            "MISSING_PERMISSION" in text || "8034" in text ->
                update { copy(phase = "error", message = permissionMessage(), fix = SyncFix.Permissions) }
            wifiOff() -> showInterruption()
            else -> update { copy(phase = "error", message = str(R.string.nearby_sync_isnt_available_on_this)) }
        }
    }

    /**
     * Joining: a connection to [peer] failed before any check (radio hiccup, busy phone). Put it back
     * in the queue a couple of times, so one bad moment with the right phone doesn't strand the join.
     */
    private fun retryLater(peer: Peer) {
        val n = (attempts[peer.endpointId] ?: 0) + 1
        attempts[peer.endpointId] = n
        if (n < 3 && candidates.none { it.endpointId == peer.endpointId }) {
            tried -= peer.endpointId
            candidates.addLast(peer)
        }
    }

    /** After a failed attempt, give the radio a moment before the next one. */
    private fun tryNextSoon() {
        trying = null
        scope.launch {
            delay(1_500)
            if (trying == null) tryNextCandidate()
        }
    }

    /** Joining: try the next Splitr phone nearby, one at a time. */
    private fun tryNextCandidate() {
        trying = null
        if (joinCode == null || state.value.phase == "exchanging" || state.value.phase == "done") return
        val next = candidates.removeFirstOrNull()
        if (next == null) {
            update { copy(phase = "searching", message = str(R.string.looking_for_your_friends_phone)) }
            return
        }
        trying = next.endpointId
        tried += next.endpointId
        connectTo(next)
    }

    private val discovery = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            val parts = info.endpointName.split("|")
            if (parts.size < 3 || parts[0] != "S2") return
            val tag = parts[1]
            val name = parts.drop(2).joinToString("|")
            names[endpointId] = name
            if (joinCode != null) {
                if (endpointId !in tried && candidates.none { it.endpointId == endpointId }) {
                    candidates.addLast(Peer(endpointId, name))
                    if (trying == null) tryNextCandidate()
                }
            } else if (tag == groupTag(groupUuid) && state.value.peers.none { it.endpointId == endpointId }) {
                update { copy(peers = peers + Peer(endpointId, name), message = if (phase == "searching") str(R.string.tap_a_phone_to_sync) else message) }
            }
        }

        override fun onEndpointLost(endpointId: String) {
            candidates.removeAll { it.endpointId == endpointId }
            update { copy(peers = peers.filterNot { it.endpointId == endpointId }) }
        }
    }

    private val lifecycle = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, info: ConnectionInfo) {
            names[endpointId] = info.endpointName.split("|").lastOrNull() ?: info.endpointName
            tokens[endpointId] = info.rawAuthenticationToken
            outgoing[endpointId] = !info.isIncomingConnection
            // Accepting only opens the channel; nothing is sent until the other side proves itself.
            client.acceptConnection(endpointId, payloads)
        }

        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            if (!state.value.active) return
            if (result.status.isSuccess) {
                update { copy(phase = "connecting", message = str(R.string.checking_x, names[endpointId] ?: str(R.string.the_other_phone))) }
                sendProof(endpointId)
                // No valid proof in time: hang up (and, when joining, try the next phone)
                scope.launch {
                    delay(10_000)
                    if (endpointId in tokens && endpointId !in verified) drop(endpointId, str(R.string.that_phone_isnt_part_of_this))
                }
            } else if (joinCode != null && endpointId == trying) {
                retryLater(Peer(endpointId, names[endpointId] ?: ""))
                tryNextSoon()
            } else if (outgoing[endpointId] == true) {
                // Only for a connection we asked for: a stranger's failed attempt isn't our error
                update { copy(phase = "error", message = str(R.string.connection_was_declined_or_dropped_try)) }
            }
        }

        override fun onDisconnected(endpointId: String) {
            val wasTrying = endpointId == trying
            val wasCompleted = endpointId in completed
            val wasVerified = endpointId in verified
            forget(endpointId)
            if (wasCompleted) return
            when {
                wasVerified -> showInterruption()
                joinCode != null && wasTrying && state.value.phase != "done" -> tryNextCandidate()
            }
        }
    }

    private fun roleOf(endpointId: String, mine: Boolean): String {
        val iStarted = outgoing[endpointId] == true
        val started = if (mine) iStarted else !iStarted
        return if (started) "out" else "in"
    }

    /** Proves we know the group (or the code) for this connection, without revealing either. */
    private fun sendProof(endpointId: String) {
        val token = tokens[endpointId] ?: return
        if (!proofSent.add(endpointId)) return
        val role = roleOf(endpointId, mine = true)
        secrets().forEach { secret ->
            client.sendPayload(endpointId, Payload.fromBytes(SyncWire.proofFrame(hmac(secret, token, role))))
        }
    }

    private fun checkProof(endpointId: String, proof: ByteArray): Boolean {
        val token = tokens[endpointId] ?: return false
        val role = roleOf(endpointId, mine = false)
        return secrets().any { MessageDigest.isEqual(hmac(it, token, role), proof) }
    }

    private fun forget(endpointId: String) {
        transferTimeouts.remove(endpointId)?.cancel()
        pendingPayloads.remove(endpointId)
        inbox.remove(endpointId); tokens.remove(endpointId); outgoing.remove(endpointId); verified.remove(endpointId); proofSent.remove(endpointId)
        sentTo.remove(endpointId); receivedFrom.remove(endpointId); completed.remove(endpointId)
        if (trying == endpointId) trying = null
    }

    private fun showInterruption() {
        if (!state.value.active || showRadioBlock(state.value.code)) return
        update {
            copy(phase = "error", message = str(
                if (wifiOff()) R.string.sync_interrupted_wifi_off else R.string.disconnected_before_finishing_try_again,
            ))
        }
    }

    private fun abortTransfer(endpointId: String, @StringRes problem: Int? = null) {
        if (endpointId !in verified || endpointId in completed) return
        forget(endpointId)
        client.disconnectFromEndpoint(endpointId)
        if (problem == null) showInterruption()
        else update { copy(phase = "error", message = str(problem)) }
    }

    private fun watchTransfer(endpointId: String) {
        transferTimeouts.remove(endpointId)?.cancel()
        transferTimeouts[endpointId] = scope.launch {
            delay(TRANSFER_IDLE_MS)
            abortTransfer(endpointId)
        }
    }

    private fun drop(endpointId: String, reason: String) {
        val wasTrying = endpointId == trying
        val ours = outgoing[endpointId] == true || endpointId in verified
        runCatching { client.disconnectFromEndpoint(endpointId) }
        forget(endpointId)
        if (joinCode != null && wasTrying) tryNextCandidate()
        // A stranger (or a friend joining another group) that failed the check: hang up quietly
        else if (ours && state.value.phase != "done") update { copy(phase = "error", message = reason) }
        else if (!ours && state.value.phase == "connecting") update { copy(phase = "searching", message = str(R.string.looking_for_nearby_phones)) }
    }

    private val payloads = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            val frame = SyncWire.read(payload.asBytes() ?: return) ?: return
            val data = frame.data

            if (frame.index == SyncWire.PROOF) {
                if (endpointId in verified) return
                if (checkProof(endpointId, data)) {
                    verified += endpointId
                    hint?.cancel()
                    // Our proof must reach them before our snapshot, or they'd discard the snapshot
                    sendProof(endpointId)
                    if (joinCode != null) runCatching { client.stopDiscovery() }
                    update { copy(phase = "exchanging", message = str(R.string.exchanging_expenses_with_x, names[endpointId] ?: str(R.string.your_friend))) }
                    watchTransfer(endpointId)
                    scope.launch {
                        try {
                            send(endpointId, snapshot())
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                            abortTransfer(endpointId)
                        }
                    }
                }
                // A wrong proof is simply ignored: the other proof (if any) may match, else the timeout hangs up.
                return
            }

            // Snapshot chunks only count from a phone that has proved itself.
            if (endpointId !in verified || endpointId in completed || endpointId in receivedFrom) return
            watchTransfer(endpointId)
            val all = inbox.getOrPut(endpointId) { SyncWire.Assembler() }.add(frame) ?: return
            inbox.remove(endpointId)
            val receiveSnapshot = onReceived
            scope.launch {
                val json = try {
                    Backup.gunzip(all)
                } catch (_: IOException) {
                    abortTransfer(endpointId, R.string.sync_damaged_try_again)
                    return@launch
                }
                try {
                    receiveSnapshot(json)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    abortTransfer(endpointId, R.string.vm_sync_unreadable)
                    return@launch
                }
                if (endpointId !in verified) return@launch
                receivedFrom += endpointId
                finishIfDone(endpointId)
            }
        }

        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) {
            val pending = pendingPayloads[endpointId] ?: return
            if (update.payloadId !in pending) return
            when (update.status) {
                PayloadTransferUpdate.Status.SUCCESS -> {
                    watchTransfer(endpointId)
                    pending.remove(update.payloadId)
                    if (pending.isEmpty()) {
                        pendingPayloads.remove(endpointId)
                        sentTo += endpointId
                        scope.launch { finishIfDone(endpointId) }
                    }
                }
                PayloadTransferUpdate.Status.IN_PROGRESS -> watchTransfer(endpointId)
                PayloadTransferUpdate.Status.FAILURE, PayloadTransferUpdate.Status.CANCELED -> abortTransfer(endpointId)
            }
        }
    }

    private fun send(endpointId: String, json: String) {
        if (endpointId !in verified) return
        val payloads = SyncWire.frames(Backup.gzip(json)).map(Payload::fromBytes)
        pendingPayloads[endpointId] = payloads.mapTo(mutableSetOf()) { it.id }
        payloads.forEach { payload ->
            client.sendPayload(endpointId, payload).addOnFailureListener {
                if (pendingPayloads[endpointId]?.contains(payload.id) == true) abortTransfer(endpointId)
            }
        }
    }

    private suspend fun finishIfDone(endpointId: String) {
        if (endpointId !in sentTo || endpointId !in receivedFrom || !completed.add(endpointId)) return
        transferTimeouts.remove(endpointId)?.cancel()
        val name = names[endpointId] ?: str(R.string.your_friend)
        // Both sides have each other's data; a joining phone still picks who it is before saving,
        // so the host says it was shared rather than claiming the other phone is done (I14)
        update { copy(phase = "done", syncedCount = syncedCount + 1, syncedNames = syncedNames + name, message = str(R.string.synced_with_x, name)) }
        delay(1500) // let our last chunk land before hanging up
        if (endpointId !in completed || !state.value.active) return
        client.disconnectFromEndpoint(endpointId)
        forget(endpointId)
        // In group mode, advertising and discovery keep running so more phones can sync.
        if (joinCode != null) client.stopAllEndpoints()
    }
}
