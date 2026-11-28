package com.brainwallet.wallet

import android.content.Context
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.brainwallet.ui.BrainwalletActivity
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Covers the native `setFixedPeer` JNI wrapper in `jni/transition/PeerManager.c`
 */
@LargeTest
@RunWith(AndroidJUnit4::class)
class BRPeerManagerInstrumentationTest {

    private lateinit var context: Context
    private lateinit var scenario: ActivityScenario<BrainwalletActivity>
    private val peerManager = BRPeerManager.getInstance()

    @Before
    fun setUp() {
        System.loadLibrary("core-lib")
        context = ApplicationProvider.getApplicationContext()
        scenario = ActivityScenario.launch(BrainwalletActivity::class.java)
        assumeTrue("Skipping — no wallet on this device, so no peer manager", awaitPeerManager())
    }

    @After
    fun tearDown() {
        if (peerManager.isCreated) peerManager.updateFixedPeer(context)
        scenario.close()
    }

    // initWallet runs on a background executor with no completion callback, so poll with a deadline
    private fun awaitPeerManager(): Boolean {
        val deadline = System.currentTimeMillis() + CREATE_TIMEOUT_MILLIS
        while (!peerManager.isCreated && System.currentTimeMillis() < deadline) {
            Thread.sleep(POLL_MILLIS)
        }
        return peerManager.isCreated
    }

    @Test
    fun setFixedPeer_rejects_unusable_input_without_crashing() {
        // repeated so the old per-call string leak would build up, the rejections are what's asserted
        repeat(REPEATS) {
            assertFalse(peerManager.setFixedPeer(null, 0))
            assertFalse(peerManager.setFixedPeer("not-an-ip", 0))
            assertFalse(peerManager.setFixedPeer("999.1.1.1", 0))
            assertFalse(peerManager.setFixedPeer("1.2.3.4", 70_000)) // was truncated to port 4464
            assertFalse(peerManager.setFixedPeer("1.2.3.4", -1))
        }
    }

    @Test
    fun setFixedPeer_accepts_ipv4_ipv6_and_clearing() {
        assertTrue(peerManager.setFixedPeer("127.0.0.1", 0))
        assertTrue(peerManager.setFixedPeer("127.0.0.1", 9333))
        assertTrue(peerManager.setFixedPeer("::1", 9333)) // IPv4-only before the fix
        assertTrue(peerManager.setFixedPeer("", 0)) // clears the pin
    }

    private companion object {
        const val REPEATS = 500
        const val CREATE_TIMEOUT_MILLIS = 30_000L
        const val POLL_MILLIS = 100L
    }
}
