package app.splitr.util

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SyncWireTest {
    private fun roundTrip(bytes: ByteArray, shuffle: Boolean = false): ByteArray? {
        val frames = SyncWire.frames(bytes).let { if (shuffle) it.shuffled(Random(3)) else it }
        val a = SyncWire.Assembler()
        var out: ByteArray? = null
        frames.forEach { f -> SyncWire.read(f)?.let { a.add(it) }?.let { out = it } }
        return out
    }

    @Test fun smallSnapshotIsOneFrame() = assertEquals(1, SyncWire.frames(ByteArray(10)).size)
    @Test fun emptySnapshotStillSendsAFrame() = assertArrayEquals(ByteArray(0), roundTrip(ByteArray(0))!!)
    @Test fun exactChunkBoundary() = assertEquals(2, SyncWire.frames(ByteArray(SyncWire.CHUNK * 2)).size)
    @Test fun roundTripInOrder() { val b = Random(1).nextBytes(SyncWire.CHUNK * 3 + 17); assertArrayEquals(b, roundTrip(b)!!) }
    @Test fun roundTripOutOfOrder() { val b = Random(2).nextBytes(SyncWire.CHUNK * 5 + 1); assertArrayEquals(b, roundTrip(b, shuffle = true)!!) }
    @Test fun realGzippedJsonRoundTrip() {
        val json = """{"group":"${"x".repeat(200_000)}"}"""
        assertEquals(json, Backup.gunzip(roundTrip(Backup.gzip(json))!!))
    }
    @Test fun incompleteSnapshotIsNotReturned() {
        val frames = SyncWire.frames(ByteArray(SyncWire.CHUNK * 2 + 5))
        val a = SyncWire.Assembler()
        assertNull(a.add(SyncWire.read(frames[0])!!)); assertNull(a.add(SyncWire.read(frames[2])!!))
    }
    @Test fun badFramesAreIgnored() {
        val a = SyncWire.Assembler()
        assertNull(SyncWire.read(ByteArray(3)))
        assertNull(a.add(SyncWire.Frame(5, 3, ByteArray(1))))      // index past the end
        assertNull(a.add(SyncWire.Frame(0, 0, ByteArray(1))))      // no chunks
        assertNull(a.add(SyncWire.Frame(0, SyncWire.MAX_CHUNKS + 1, ByteArray(1))))
        assertNull(a.add(SyncWire.Frame(SyncWire.PROOF, 0, ByteArray(1))))
    }
    @Test fun proofFrameReadsAsProof() {
        val f = SyncWire.read(SyncWire.proofFrame(ByteArray(32) { 7 }))!!
        assertEquals(SyncWire.PROOF, f.index); assertEquals(32, f.data.size)
    }

    // ---- group tag and proofs
    @Test fun groupTagIsStableAndShort() {
        assertEquals(SyncWire.groupTag("abc"), SyncWire.groupTag("abc")); assertEquals(16, SyncWire.groupTag("abc").length)
    }
    @Test fun groupTagDiffersPerGroup() = assertFalse(SyncWire.groupTag("a") == SyncWire.groupTag("b"))
    @Test fun groupTagHidesTheId() = assertFalse(SyncWire.groupTag("1f0e-uuid").contains("1f0e"))
    @Test fun proofMatchesOnlyWithSameSecretTokenAndRole() {
        val token = ByteArray(16) { it.toByte() }
        val p = SyncWire.proof("group-uuid", token, "out")
        assertArrayEquals(p, SyncWire.proof("group-uuid", token, "out"))
        assertFalse(p.contentEquals(SyncWire.proof("other-uuid", token, "out")))
        assertFalse(p.contentEquals(SyncWire.proof("group-uuid", token, "in")))       // can't be bounced back
        assertFalse(p.contentEquals(SyncWire.proof("group-uuid", ByteArray(16), "out")))
        assertNotNull(p); assertTrue(p.size == 32)
    }

    // ---- join codes (they end up in a screen route, so only real codes may pass)
    @Test fun codeAcceptsRealCode() = assertEquals("K7PQ2M", SyncWire.cleanCode("K7PQ2M"))
    @Test fun codeTidiesCaseAndSpaces() = assertEquals("K7PQ2M", SyncWire.cleanCode(" k7p q2m "))
    @Test fun codeTidiesDash() = assertEquals("K7PQ2M", SyncWire.cleanCode("K7P-Q2M"))
    @Test fun codeRejectsNull() = assertNull(SyncWire.cleanCode(null))
    @Test fun codeRejectsShort() = assertNull(SyncWire.cleanCode("K7PQ2"))
    @Test fun codeRejectsLong() = assertNull(SyncWire.cleanCode("K7PQ2MM"))
    @Test fun codeRejectsLookAlikes() { listOf("K7PQ20", "K7PQ2I", "K7PQ2O", "K7PQ21", "K7PQ2L").forEach { assertNull(it, SyncWire.cleanCode(it)) } }
    @Test fun codeRejectsRouteCharacters() { listOf("ABC/EF", "ABC?EF", "ABC%2F", "ABC&EF").forEach { assertNull(it, SyncWire.cleanCode(it)) } }
    @Test fun codeLettersHaveNoDuplicates() = assertEquals(SyncWire.CODE_LETTERS.length, SyncWire.CODE_LETTERS.toSet().size)

    // ---- the join handshake, as both phones run it
    /** What a phone sends: one proof per secret it knows, for its own role. */
    private fun sent(secrets: List<String>, token: ByteArray, iStarted: Boolean) =
        secrets.map { SyncWire.proof(it, token, if (iStarted) "out" else "in") }
    /** Whether a phone accepts the other side's proofs: the other side's role is the opposite of ours. */
    private fun accepts(secrets: List<String>, token: ByteArray, iStarted: Boolean, proofs: List<ByteArray>) =
        proofs.any { p -> secrets.any { java.security.MessageDigest.isEqual(SyncWire.proof(it, token, if (iStarted) "in" else "out"), p) } }

    private val tok = ByteArray(16) { (it * 7).toByte() }
    @Test fun joinerAndHostAcceptEachOther() {
        val host = listOf("group-uuid", "K7PQ2M"); val joiner = listOf("K7PQ2M")
        assertTrue(accepts(host, tok, iStarted = false, sent(joiner, tok, iStarted = true)))
        assertTrue(accepts(joiner, tok, iStarted = true, sent(host, tok, iStarted = false)))
    }
    @Test fun wrongCodeIsRefusedBothWays() {
        val host = listOf("group-uuid", "K7PQ2M"); val joiner = listOf("ZZZZZZ")
        assertFalse(accepts(host, tok, iStarted = false, sent(joiner, tok, iStarted = true)))
        assertFalse(accepts(joiner, tok, iStarted = true, sent(host, tok, iStarted = false)))
    }
    @Test fun twoGroupPhonesAcceptEachOther() {
        val a = listOf("group-uuid", "AAAAAA"); val b = listOf("group-uuid", "BBBBBB")
        assertTrue(accepts(a, tok, iStarted = true, sent(b, tok, iStarted = false)))
        assertTrue(accepts(b, tok, iStarted = false, sent(a, tok, iStarted = true)))
    }
    @Test fun proofCantBeEchoedBack() {
        val joiner = listOf("K7PQ2M")
        // A stranger replaying the joiner's own proof to it gets nothing
        assertFalse(accepts(joiner, tok, iStarted = true, sent(joiner, tok, iStarted = true)))
    }
}
