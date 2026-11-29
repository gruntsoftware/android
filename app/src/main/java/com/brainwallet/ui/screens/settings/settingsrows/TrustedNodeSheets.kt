package com.brainwallet.ui.screens.settings.settingsrows

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.brainwallet.ui.screens.settings.SettingsEvent
import com.brainwallet.ui.theme.DesignTheme
import com.grunt.brainwallet.iap.trustednode.TrustedLTCNodeSheet

/** The trusted-node sheet showing: none, the purchase paywall, or address entry. */
enum class TrustedNodeStep { None, Paywall, AddressEntry }

// address entry once the node is unlocked or one is already set, otherwise the paywall first
fun trustedNodeStartStep(entitled: Boolean, trustedNodeAddress: String?): TrustedNodeStep =
    if (entitled || trustedNodeAddress != null) TrustedNodeStep.AddressEntry else TrustedNodeStep.Paywall

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrustedNodeSheets(
    step: TrustedNodeStep,
    onStepChange: (TrustedNodeStep) -> Unit,
    trustedNodeAddress: String?,
    trustedNodePort: String?,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
    enableTrustedNodeOnSubmit: Boolean = false,
) {
    val paywallSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val addressEntrySheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    when (step) {
        TrustedNodeStep.None -> Unit

        // containerColor follows DesignTheme: the M3 default stays light and hid the text in dark mode
        TrustedNodeStep.Paywall -> ModalBottomSheet(
            modifier = modifier,
            sheetState = paywallSheetState,
            onDismissRequest = { onStepChange(TrustedNodeStep.None) },
            containerColor = DesignTheme.colors.surface
        ) {
            TrustedLTCNodeSheet(
                onPurchased = {
                    onEvent(SettingsEvent.OnTrustedNodePurchased)
                    onStepChange(TrustedNodeStep.AddressEntry)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        TrustedNodeStep.AddressEntry -> ModalBottomSheet(
            modifier = modifier,
            sheetState = addressEntrySheetState,
            onDismissRequest = { onStepChange(TrustedNodeStep.None) },
            containerColor = DesignTheme.colors.surface
        ) {
            SetTrustedNodeSheet(
                currentHost = trustedNodeAddress,
                currentPort = trustedNodePort,
                onSubmit = { addressAndPort ->
                    onEvent(
                        SettingsEvent.OnTrustedNodeAddressSubmitted(
                            addressAndPort = addressAndPort,
                            enableTrustedNode = enableTrustedNodeOnSubmit,
                        )
                    )
                    onStepChange(TrustedNodeStep.None)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
