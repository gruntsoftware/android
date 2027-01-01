package com.brainwallet.data.repository

import com.brainwallet.BuildConfig
import com.brainwallet.data.source.RemoteConfigSource
import com.google.firebase.remoteconfig.ConfigUpdate
import com.google.firebase.remoteconfig.ConfigUpdateListener
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException
import com.google.firebase.remoteconfig.remoteConfigSettings
import kotlinx.coroutines.suspendCancellableCoroutine
import timber.log.Timber
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * The app's only [RemoteConfigSource]. [initialize] fetches and activates at launch, then
 * listens for real-time publishes and activates each one, so new values apply without a restart.
 */
class FirebaseRemoteConfigRepositoryImpl(
    private val firebaseRemoteConfig: FirebaseRemoteConfig,
) : RemoteConfigSource {

    init {
        firebaseRemoteConfig.setConfigSettingsAsync(
            remoteConfigSettings {
                minimumFetchIntervalInSeconds = if (BuildConfig.DEBUG) 0 else RELEASE_FETCH_INTERVAL_SECONDS
            }
        )
    }

    override fun initialize() {
        firebaseRemoteConfig.fetchAndActivate()
            .addOnSuccessListener { Timber.d("timber: [RemoteConfig] fetchAndActivate activated=$it") }
            .addOnFailureListener { Timber.d(it, "timber: [RemoteConfig] fetchAndActivate failed") }

        firebaseRemoteConfig.addOnConfigUpdateListener(object : ConfigUpdateListener {
            override fun onUpdate(configUpdate: ConfigUpdate) {
                Timber.d("timber: [RemoteConfig] onUpdate ${configUpdate.updatedKeys}")
                firebaseRemoteConfig.activate()
            }

            override fun onError(error: FirebaseRemoteConfigException) {
                Timber.d("timber: [RemoteConfig] onError ${error.code} | ${error.message}")
            }
        })
    }

    override suspend fun fetchAndActivate(): Boolean =
        suspendCancellableCoroutine { continuation ->
            firebaseRemoteConfig.fetchAndActivate()
                .addOnSuccessListener { activated -> continuation.resume(activated) }
                .addOnFailureListener { e -> continuation.resumeWithException(e) }
        }

    override fun getString(key: String): String =
        firebaseRemoteConfig.getString(key)

    override fun getNumber(key: String): Double =
        firebaseRemoteConfig.getDouble(key)

    override fun getBoolean(key: String): Boolean =
        firebaseRemoteConfig.getBoolean(key)

    private companion object {
        const val RELEASE_FETCH_INTERVAL_SECONDS = 60L * 180 // 3 hours
    }
}
