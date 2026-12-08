package com.brainwallet.ui.screens.settings

import android.app.Application
import com.brainwallet.data.model.AppSetting
import com.brainwallet.data.repository.LtcRepository
import com.brainwallet.data.repository.SettingRepository
import com.brainwallet.domain.LanguageSwitcherUseCase
import com.brainwallet.tools.manager.BRSharedPrefs
import com.brainwallet.tools.security.BRKeyStore
import com.brainwallet.util.MainDispatcherRule
import com.brainwallet.util.VersionCodeProvider
import com.brainwallet.wallet.BRPeerManager
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.runs
import io.mockk.unmockkStatic
import io.mockk.verifyOrder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class SettingsViewModelFilterModeTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val app: Application = mockk(relaxed = true)
    private val peerManager: BRPeerManager = mockk(relaxed = true)
    private val settingRepository: SettingRepository = mockk(relaxed = true)
    private var storedUsingCompactFilters = true

    // its own scheduler, run by hand: init's fee loop never ends, so nothing may drain it to idle
    private val ioDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        every { settingRepository.settings } returns MutableStateFlow(AppSetting())
        mockkStatic(BRPeerManager::class)
        every { BRPeerManager.getInstance() } returns peerManager
        mockkStatic(BRKeyStore::class)
        every { BRKeyStore.getTrustedNodeIPAddress(any(), any()) } returns null
        every { BRKeyStore.getTrustedNodePort(any(), any()) } returns 0
        every { BRKeyStore.getTrustedNodeSyncPreference(any(), any()) } returns false
        mockkStatic(BRSharedPrefs::class)
        every { BRSharedPrefs.getUsingCompactFilters(any()) } answers { storedUsingCompactFilters }
        every { BRSharedPrefs.putUsingCompactFilters(any(), any()) } answers {
            storedUsingCompactFilters = secondArg()
        }
        every { peerManager.loadPeerFilters() } just runs
    }

    @After
    fun tearDown() {
        unmockkStatic(BRKeyStore::class, BRPeerManager::class, BRSharedPrefs::class)
    }

    private fun runIo() = ioDispatcher.scheduler.runCurrent()

    private fun buildViewModel() = SettingsViewModel(
        settingRepository = settingRepository,
        languageSwitcherUseCase = mockk<LanguageSwitcherUseCase>(relaxed = true),
        ltcRepository = mockk<LtcRepository>(relaxed = true),
        versionCodeProvider = VersionCodeProvider({ 1 }, { "test" }),
        app = app,
        ioDispatcher = ioDispatcher,
    ).also { runIo() }

    @Test
    fun `stored filter mode is loaded into the state`() {
        storedUsingCompactFilters = false

        val viewModel = buildViewModel()

        assertFalse(viewModel.state.value.usingCompactFilters)
    }

    @Test
    fun `toggling to bloom saves the preference before reconnecting`() {
        val viewModel = buildViewModel()
        assertTrue(viewModel.state.value.usingCompactFilters)

        viewModel.onEvent(SettingsEvent.OnFilterModeToggle(false))
        assertFalse(viewModel.state.value.usingCompactFilters)
        runIo()

        verifyOrder {
            BRSharedPrefs.putUsingCompactFilters(app, false)
            peerManager.loadPeerFilters()
        }
        assertFalse(storedUsingCompactFilters)
    }

    @Test
    fun `toggling back to compact saves it and reconnects`() {
        storedUsingCompactFilters = false
        val viewModel = buildViewModel()

        viewModel.onEvent(SettingsEvent.OnFilterModeToggle(true))
        runIo()

        assertTrue(viewModel.state.value.usingCompactFilters)
        verifyOrder {
            BRSharedPrefs.putUsingCompactFilters(app, true)
            peerManager.loadPeerFilters()
        }
    }
}
