package com.brainwallet.data.repository

import com.brainwallet.data.source.RemoteConfigSource
import com.google.android.gms.tasks.Tasks
import com.google.firebase.remoteconfig.ConfigUpdate
import com.google.firebase.remoteconfig.ConfigUpdateListener
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class FirebaseRemoteConfigRepositoryImplTest {

    private val firebaseRemoteConfig: FirebaseRemoteConfig = mockk(relaxed = true)
    private lateinit var remoteConfigSource: RemoteConfigSource

    @Before
    fun setUp() {
        remoteConfigSource = FirebaseRemoteConfigRepositoryImpl(firebaseRemoteConfig)
    }

    @Test
    fun `call initialize, then should return success`() {
        every {
            firebaseRemoteConfig.fetchAndActivate()
                .addOnSuccessListener(any())
                .addOnFailureListener(any())
        } answers { Tasks.forResult(true) }

        every { firebaseRemoteConfig.addOnConfigUpdateListener(any()) } returns mockk(relaxed = true)

        remoteConfigSource.initialize()

        verify {
            firebaseRemoteConfig.fetchAndActivate()
                .addOnSuccessListener(any())
                .addOnFailureListener(any())
        }
        verify { firebaseRemoteConfig.addOnConfigUpdateListener(any()) }
    }

    @Test
    fun `a real-time publish is activated right away`() {
        val listener = slot<ConfigUpdateListener>()
        every { firebaseRemoteConfig.addOnConfigUpdateListener(capture(listener)) } returns mockk(relaxed = true)

        remoteConfigSource.initialize()
        verify(exactly = 0) { firebaseRemoteConfig.activate() }

        listener.captured.onUpdate(mockk<ConfigUpdate>(relaxed = true))

        verify(exactly = 1) { firebaseRemoteConfig.activate() }
    }

    @Test
    fun `fetch interval is set on creation, zero in debug builds`() {
        val settings = slot<FirebaseRemoteConfigSettings>()
        verify { firebaseRemoteConfig.setConfigSettingsAsync(capture(settings)) }

        val expected = if (com.brainwallet.BuildConfig.DEBUG) 0L else 60L * 180
        assertEquals(expected, settings.captured.minimumFetchIntervalInSeconds)
    }

    @Test
    fun `call getString, then should return with expected config value`() {
        every {
            firebaseRemoteConfig.getString(any())
        } returns """
            {"enabled":false,"title":"brainwallet-co-android repository","url":"https://github.com/brainwallet-co/android"}
        """.trimIndent()
        val actual =
            remoteConfigSource.getString(RemoteConfigSource.KEY_FEATURE_MENU_HIDDEN_EXAMPLE)
        runCatching { JSONObject(actual) }
            .onSuccess { configValue ->
                assertEquals(false, configValue.optBoolean("enabled"))
                assertEquals("brainwallet-co-android repository", configValue.optString("title"))
                assertEquals(
                    "https://github.com/brainwallet-co/android",
                    configValue.optString("url")
                )
            }
    }

    @Test
    fun `call getBoolean, then should return with expected config value`() {
        every { firebaseRemoteConfig.getBoolean(any()) } returns true

        val actual = remoteConfigSource.getBoolean("TEST_KEY")

        assertEquals(true, actual)
    }

    @Test
    fun `call getNumber, then should return with expected config value`() {
        every { firebaseRemoteConfig.getDouble(any()) } returns 100.0

        val actual = remoteConfigSource.getNumber("TEST_KEY")

        assertEquals(100.0, actual, .1)
    }
}
