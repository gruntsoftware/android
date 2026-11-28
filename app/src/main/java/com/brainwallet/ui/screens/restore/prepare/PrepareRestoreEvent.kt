package com.brainwallet.ui.screens.restore.prepare

import android.content.Context

sealed class PrepareRestoreEvent {
    data class OnLoad(val context: Context) : PrepareRestoreEvent()
}
