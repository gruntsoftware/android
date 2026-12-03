package com.brainwallet.di

import com.brainwallet.R
import com.brainwallet.data.source.RemoteConfigSource
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.koin.dsl.koinApplication
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * [remoteConfigModule]'s FirebaseRemoteConfig overrides the one the annotated
 * FirebaseRemoteConfigRepository sets up, so its defaults are the ones the app runs with until the
 * first fetch lands.
 */
class RemoteConfigModuleTest {

    private val firebaseRemoteConfig: FirebaseRemoteConfig = mockk(relaxed = true)

    @After
    fun tearDown() {
        unmockkStatic(FirebaseRemoteConfig::class)
    }

    @Test
    fun `module loads every default from the xml, not a partial map`() {
        mockkStatic(FirebaseRemoteConfig::class)
        every { FirebaseRemoteConfig.getInstance() } returns firebaseRemoteConfig

        val koin = koinApplication { modules(remoteConfigModule) }.koin
        koin.get<FirebaseRemoteConfig>()

        verify(exactly = 1) { firebaseRemoteConfig.setDefaultsAsync(R.xml.remote_config_defaults) }
        verify(exactly = 0) { firebaseRemoteConfig.setDefaultsAsync(any<Map<String, Any>>()) }
    }

    @Test
    fun `xml defaults enable the nodes api and keep the hub and shop empty`() {
        val defaults = readXmlDefaults()

        assertEquals("true", defaults[RemoteConfigSource.KEY_FEATURE_SELECTED_PEERS_ENABLED])
        // no bundled hub or shop content: until a fetch succeeds these stay empty, as with the old map
        assertEquals("""{"hubcontent":[]}""", defaults[RemoteConfigSource.KEY_FEATURE_GAMEHUB_CONTENT])
        assertEquals("""{"shop_data":{}}""", defaults[RemoteConfigSource.PATH_SHOP_CONTENT])
    }

    // unit tests run from the module directory
    private fun readXmlDefaults(): Map<String, String> {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(File("src/main/res/xml/remote_config_defaults.xml"))
        val entries = document.getElementsByTagName("entry")
        return (0 until entries.length).associate { i ->
            val entry = entries.item(i) as org.w3c.dom.Element
            val key = entry.getElementsByTagName("key").item(0).textContent.trim()
            val value = entry.getElementsByTagName("value").item(0)?.textContent?.trim().orEmpty()
            key to value
        }
    }
}
