package com.brainwallet.ui

import android.content.Context
import com.brainwallet.tools.manager.BRSharedPrefs
import com.brainwallet.ui.BrainwalletViewModel.Companion.APP_UPDATE_CHECK_DELAY_MILLIS
import com.brainwallet.ui.BrainwalletViewModel.Companion.appUpdateManager
import com.brainwallet.ui.BrainwalletViewModel.Companion.playStoreVersionCode
import com.brainwallet.ui.BrainwalletViewModel.Companion.shouldPromptUpgrade
import com.brainwallet.util.MainDispatcherRule
import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.Task
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.testing.FakeAppUpdateManager
import com.google.android.play.core.install.model.UpdateAvailability
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.runs
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BrainwalletViewModelAppUpdateTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    private lateinit var context: Context
    private lateinit var manager: AppUpdateManager
    private lateinit var infoTask: Task<AppUpdateInfo>
    private lateinit var info: AppUpdateInfo

    private class TestViewModel : BrainwalletViewModel<Unit>() {
        override fun onEvent(event: Unit) = Unit

        fun check(context: Context, installed: Int, manager: AppUpdateManager) =
            checkAppVersion(context, installed, manager)
    }

    @Before
    fun setUp() {
        context = mockk(relaxed = true)
        manager = mockk()
        infoTask = mockk()
        info = mockk()
        every { manager.appUpdateInfo } returns infoTask
        // Resolve the Play task synchronously so no real Play services are needed
        every { infoTask.addOnCompleteListener(any()) } answers {
            firstArg<OnCompleteListener<AppUpdateInfo>>().onComplete(infoTask)
            infoTask
        }
        every { infoTask.exception } returns null

        mockkStatic(BRSharedPrefs::class)
        every { BRSharedPrefs.getLastPromptedStoreVersionCode(context) } returns 0
        every { BRSharedPrefs.putLastPromptedStoreVersionCode(context, any()) } just runs
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    private fun playHas(versionCode: Int, availability: Int = UpdateAvailability.UPDATE_AVAILABLE) {
        every { infoTask.isSuccessful } returns true
        every { infoTask.result } returns info
        every { info.updateAvailability() } returns availability
        every { info.availableVersionCode() } returns versionCode
    }

    // ── when to prompt ────────────────────────────────────────────────────

    @Test
    fun `prompts when Play has a newer version`() {
        assertTrue(shouldPromptUpgrade(installed = 100, storeVersionCode = 101, lastPrompted = 0))
    }

    @Test
    fun `prompts again for the next Play version`() {
        assertTrue(shouldPromptUpgrade(installed = 100, storeVersionCode = 102, lastPrompted = 101))
    }

    @Test
    fun `prompts once per Play version`() {
        assertFalse(shouldPromptUpgrade(installed = 100, storeVersionCode = 101, lastPrompted = 101))
    }

    @Test
    fun `no prompt when up to date or ahead of Play`() {
        assertFalse(shouldPromptUpgrade(installed = 101, storeVersionCode = 101, lastPrompted = 0))
        assertFalse(shouldPromptUpgrade(installed = 102, storeVersionCode = 101, lastPrompted = 0))
    }

    // ── Play lookup ───────────────────────────────────────────────────────

    @Test
    fun `lookup returns the Play version code when an update is available`() = runTest {
        playHas(202512010)
        assertEquals(202512010, playStoreVersionCode(manager))
    }

    @Test
    fun `lookup returns null when no update is available`() = runTest {
        playHas(202512010, UpdateAvailability.UPDATE_NOT_AVAILABLE)
        assertNull(playStoreVersionCode(manager))
    }

    @Test
    fun `lookup returns null when Play fails, as for a build not installed from Play`() = runTest {
        every { infoTask.isSuccessful } returns false
        every { infoTask.exception } returns RuntimeException("app not owned")
        assertNull(playStoreVersionCode(manager))
    }

    // ── checkAppVersion ───────────────────────────────────────────────────

    @Test
    fun `waits 3 seconds, then raises the prompt and saves the Play version`() = runTest {
        playHas(101)
        val viewModel = TestViewModel()

        viewModel.check(context, installed = 100, manager = manager)
        advanceTimeBy(APP_UPDATE_CHECK_DELAY_MILLIS - 1)
        assertFalse(viewModel.shouldEncourageUpgrade.value)
        verify(exactly = 0) { manager.appUpdateInfo }

        advanceUntilIdle()
        assertTrue(viewModel.shouldEncourageUpgrade.value)
        verify { BRSharedPrefs.putLastPromptedStoreVersionCode(context, 101) }
    }

    @Test
    fun `no prompt when this Play version was already shown`() = runTest {
        playHas(101)
        every { BRSharedPrefs.getLastPromptedStoreVersionCode(context) } returns 101
        val viewModel = TestViewModel()

        viewModel.check(context, installed = 100, manager = manager)
        advanceUntilIdle()

        assertFalse(viewModel.shouldEncourageUpgrade.value)
        verify(exactly = 0) { BRSharedPrefs.putLastPromptedStoreVersionCode(any(), any()) }
    }

    @Test
    fun `Later dismisses the prompt`() = runTest {
        playHas(101)
        val viewModel = TestViewModel()
        viewModel.check(context, installed = 100, manager = manager)
        advanceUntilIdle()

        viewModel.dismissUpgradePrompt()

        assertFalse(viewModel.shouldEncourageUpgrade.value)
    }

    // ── which update manager ──────────────────────────────────────────────

    @Test
    fun `debug builds use a fake Play that has the next version`() {
        val fake = appUpdateManager(context, installedVersionCode = 100, isDebug = true)

        assertTrue(fake is FakeAppUpdateManager)
        val info = fake.appUpdateInfo.result
        assertEquals(UpdateAvailability.UPDATE_AVAILABLE, info.updateAvailability())
        assertEquals(101, info.availableVersionCode())
    }
}
