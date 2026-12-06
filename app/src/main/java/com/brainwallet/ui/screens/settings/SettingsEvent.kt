package com.brainwallet.ui.screens.settings

import com.brainwallet.data.model.CurrencyEntity
import com.brainwallet.data.model.Language

import com.brainwallet.data.repository.SyncAnalyticsRepository

sealed class SettingsEvent {
    data class OnLoad(
        val shareAnalyticsDataEnabled: Boolean = false,
        val lastSyncMetadata: SyncAnalyticsRepository.SyncMetadata? = null,
    ) : SettingsEvent()
    object OnSecurityUpdatePinClick : SettingsEvent()
    object OnSecuritySeedPhraseClick : SettingsEvent()
    object OnSecurityBrainwalletPhraseClick : SettingsEvent()
    object OnSecurityShareAnalyticsDataClick : SettingsEvent()

    object OnToggleDarkMode : SettingsEvent()
    object OnToggleLock : SettingsEvent()
    object OnLanguageSelectorButtonClick : SettingsEvent()
    object OnLanguageSelectorDismiss : SettingsEvent()
    data class OnLanguageChange(val language: Language) : SettingsEvent()
    object OnFiatButtonClick : SettingsEvent()
    object OnFiatSelectorDismiss : SettingsEvent()
    data class OnFiatChange(val currency: CurrencyEntity) : SettingsEvent()
    object OnBlockchainSyncClick : SettingsEvent()

    /** The trusted-LTC-node non-consumable was purchased from [LitecoinBlockchainDetail]'s IAP sheet. */
    object OnTrustedNodePurchased : SettingsEvent()
    data class OnTrustedNodeToggle(val userPrefersTrustedNode: Boolean) : SettingsEvent()

    /**
     * A trusted-node address ("host" or "host:port") the user entered in the set-trusted-node
     * sheet after purchasing. Already syntactically validated by the sheet; the ViewModel
     * re-checks with [com.brainwallet.tools.util.TrustedNode.isValid] before persisting.
     */
    data class OnTrustedNodeAddressSubmitted(
        val addressAndPort: String,
        // true when entered outside Settings, so the node is used without the mode switch
        val enableTrustedNode: Boolean = false,
    ) : SettingsEvent()
    data class OnFeeTypeChange(val feeType: String) : SettingsEvent()

    // true: compact block filters (BIP157/158), false: bloom filters (BIP37)
    data class OnFilterModeToggle(val usingCompactFilters: Boolean) : SettingsEvent()
}
