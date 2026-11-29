package com.brainwallet.ui.screens.settings

import android.app.Application
import com.brainwallet.data.model.AppSetting
import com.brainwallet.data.repository.LtcRepository
import com.brainwallet.data.repository.SettingRepository
import com.brainwallet.domain.LanguageSwitcherUseCase
import com.brainwallet.tools.security.BRKeyStore
import com.brainwallet.util.MainDispatcherRule
import com.brainwallet.util.VersionCodeProvider
import com.brainwallet.wallet.BRPeerManager
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import io.mockk.verifyOrder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class SettingsViewModelTrustedNodeTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val app: Application = mockk(relaxed = true)
    private val peerManager: BRPeerManager = mockk(relaxed = true)
    private val settingRepository: SettingRepository = mockk(relaxed = true)
    private var storedPreference = false

    // its own scheduler, run by hand: init's fee loop never ends, so nothing may drain it to idle
    private val ioDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        every { settingRepository.settings } returns MutableStateFlow(AppSetting())
        mockkStatic(BRPeerManager::class)
        every { BRPeerManager.getInstance() } returns peerManager
        mockkStatic(BRKeyStore::class)
        every { BRKeyStore.getTrustedNodeIPAddress(any(), any()) } returns "1.2.3.4"
        every { BRKeyStore.getTrustedNodePort(any(), any()) } returns 9333
        every { BRKeyStore.getTrustedNodeSyncPreference(any(), any()) } answers { storedPreference }
        every { BRKeyStore.putTrustedNodeIPAddress(any(), any(), any()) } returns true
        every { BRKeyStore.putTrustedNodePort(any(), any(), any()) } returns true
        every { BRKeyStore.putTrustedNodeSyncPreference(any(), any(), any()) } answers {
            storedPreference = firstArg()
            true
        }
    }

    @After
    fun tearDown() {
        unmockkStatic(BRKeyStore::class, BRPeerManager::class)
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
    fun `address submitted from outside settings turns trusted-node mode on before re-pinning`() {
        val viewModel = buildViewModel()

        viewModel.onEvent(SettingsEvent.OnTrustedNodeAddressSubmitted("1.2.3.4:9333", enableTrustedNode = true))
        runIo()

        verifyOrder {
            BRKeyStore.putTrustedNodeIPAddress("1.2.3.4", app, 0)
            BRKeyStore.putTrustedNodePort(9333, app, 0)
            BRKeyStore.putTrustedNodeSyncPreference(true, app, 0)
            peerManager.updateFixedPeer(app)
        }
        assertTrue(viewModel.state.value.userPrefersTrustedNode)
        assertEquals("1.2.3.4", viewModel.state.value.trustedNodeAddress)
    }

    @Test
    fun `address submitted from settings leaves the sync mode alone`() {
        val viewModel = buildViewModel()

        viewModel.onEvent(SettingsEvent.OnTrustedNodeAddressSubmitted("1.2.3.4:9333"))
        runIo()

        verify(exactly = 0) { BRKeyStore.putTrustedNodeSyncPreference(any(), any(), any()) }
        verify(exactly = 1) { peerManager.updateFixedPeer(app) }
        assertFalse(viewModel.state.value.userPrefersTrustedNode)
    }
}
