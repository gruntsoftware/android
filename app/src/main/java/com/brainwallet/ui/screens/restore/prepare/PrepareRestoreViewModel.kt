package com.brainwallet.ui.screens.restore.prepare

import com.brainwallet.ui.BrainwalletViewModel
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class PrepareRestoreViewModel : BrainwalletViewModel<PrepareRestoreEvent>() {

    override fun onEvent(event: PrepareRestoreEvent) {
        when (event) {
            is PrepareRestoreEvent.OnLoad -> Unit
        }
    }
}
