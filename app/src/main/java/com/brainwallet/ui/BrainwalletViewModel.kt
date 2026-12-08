package com.brainwallet.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brainwallet.BuildConfig
import com.brainwallet.di.AppModule.json
import com.brainwallet.navigation.UiEffect
import com.brainwallet.tools.manager.BRSharedPrefs
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.testing.FakeAppUpdateManager
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.serialization.json.JsonObject
import timber.log.Timber
import kotlin.coroutines.resume

/**
 * describe [BrainwalletViewModel] here
 */
abstract class BrainwalletViewModel<Event> : ViewModel() {
    private val _loadingState = MutableStateFlow(LoadingState())
    val loadingState: StateFlow<LoadingState> = _loadingState.asStateFlow()

    private val _uiEffect = MutableSharedFlow<UiEffect>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val uiEffect = _uiEffect.asSharedFlow()
    fun sendUiEffect(effect: UiEffect) {
        _uiEffect.tryEmit(effect)
    }

    private val _shouldEncourageUpgrade = MutableStateFlow(false)
    val shouldEncourageUpgrade: StateFlow<Boolean> = _shouldEncourageUpgrade.asStateFlow()

    abstract fun onEvent(event: Event)

    // Asks Play for a newer version and raises shouldEncourageUpgrade once per Play version.
    // Only MainViewModel calls this, so the prompt shows on the main screen and never in onboarding.
    protected fun checkAppVersion(
        context: Context,
        installedVersionCode: Int,
        appUpdateManager: AppUpdateManager = appUpdateManager(context, installedVersionCode),
        delayMillis: Long = APP_UPDATE_CHECK_DELAY_MILLIS,
    ) {
        viewModelScope.launch {
            delay(delayMillis)
            val storeVersionCode = playStoreVersionCode(appUpdateManager) ?: return@launch
            val lastPrompted = BRSharedPrefs.getLastPromptedStoreVersionCode(context)
            if (!shouldPromptUpgrade(installedVersionCode, storeVersionCode, lastPrompted)) return@launch
            BRSharedPrefs.putLastPromptedStoreVersionCode(context, storeVersionCode)
            _shouldEncourageUpgrade.value = true
        }
    }

    fun dismissUpgradePrompt() {
        _shouldEncourageUpgrade.value = false
    }

    // Opens Brainwallet's Play Store page, or the web page when no store app is installed
    fun openPlayStoreListing(context: Context) {
        dismissUpgradePrompt()
        val packageName = context.packageName
        val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(market)
        } catch (e: ActivityNotFoundException) {
            val web = Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
            context.startActivity(Intent(Intent.ACTION_VIEW, web).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    protected fun handleError(t: Throwable) {
        val errorMessage = t.message ?: "Oops, something went wrong"
        // todo more error handler

        if (t is retrofit2.HttpException) {
            val message = t.response()?.errorBody()?.string()?.let {
                runCatching {
                    json.decodeFromString<JsonObject>(it)["message"]?.toString()
                }.getOrNull()
            } ?: "Oops, something went wrong"

            sendUiEffect(
                UiEffect.ShowMessage(
                    type = UiEffect.ShowMessage.Type.Error,
                    message = message
                )
            )
            return
        }

        sendUiEffect(
            UiEffect.ShowMessage(
                type = UiEffect.ShowMessage.Type.Error,
                message = errorMessage
            )
        )
    }

    protected fun onLoading(
        visible: Boolean,
        message: String = "msg_please_wait"
    ) = _loadingState.getAndUpdate { it.copy(visible = visible, message = message) }

    companion object {
        const val APP_UPDATE_CHECK_DELAY_MILLIS = 3_000L

        // Debug builds get a fake Play that always has the next version, so the dialog shows locally
        fun appUpdateManager(
            context: Context,
            installedVersionCode: Int,
            isDebug: Boolean = BuildConfig.DEBUG,
        ): AppUpdateManager =
            if (isDebug) {
                FakeAppUpdateManager(context).apply { setUpdateAvailable(installedVersionCode + 1) }
            } else {
                AppUpdateManagerFactory.create(context)
            }

        // The Play version code when Play has a newer build, else null (also when not installed from Play)
        suspend fun playStoreVersionCode(appUpdateManager: AppUpdateManager): Int? =
            suspendCancellableCoroutine { continuation ->
                appUpdateManager.appUpdateInfo.addOnCompleteListener { task ->
                    val info = if (task.isSuccessful) task.result else null
                    if (info == null) Timber.d(task.exception, "timber: app update info unavailable")
                    val available = info?.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
                    continuation.resume(if (available) info?.availableVersionCode() else null)
                }
            }

        // Prompt only when Play is ahead of this build, and once per Play version code
        fun shouldPromptUpgrade(installed: Int, storeVersionCode: Int, lastPrompted: Int): Boolean =
            installed < storeVersionCode && lastPrompted != storeVersionCode
    }
}

data class LoadingState(
    val visible: Boolean = false,
    val message: String = "msg_please_wait"
)
