package com.brainwallet.ui.bentosections.shopbento

import com.brainwallet.tools.manager.AnalyticsManager
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ShopBentoTapAnalyticsTest {

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `each tracked page has its own tap event and card refills is untracked`() {
        assertEquals("user_did_tap_moonpay_shop", ShopBentoPage.MoonPay.tapEvent)
        assertEquals("user_did_tap_export_transactions_shop", ShopBentoPage.ExportTransactions.tapEvent)
        assertEquals("user_did_tap_trusted_node_shop", ShopBentoPage.TrustedNode.tapEvent)
        assertNull(ShopBentoPage.CardRefills.tapEvent)

        val events = ShopBentoPage.entries.mapNotNull { it.tapEvent }
        assertEquals(events.size, events.toSet().size)
    }

    @Test
    fun `a tap logs exactly one event for that page then runs the click`() {
        ShopBentoPage.entries.filter { it.tapEvent != null }.forEach { page ->
            val calls = mutableListOf<String>()

            onShopPageTap(page, onClick = { calls += "click" }, logEvent = { calls += it })

            assertEquals(listOf(page.tapEvent, "click"), calls)
        }
    }

    @Test
    fun `tapping an untracked page only runs the click`() {
        val logged = mutableListOf<String>()
        var clicks = 0

        onShopPageTap(ShopBentoPage.CardRefills, onClick = { clicks++ }, logEvent = { logged += it })

        assertTrue(logged.isEmpty())
        assertEquals(1, clicks)
    }

    @Test
    fun `default logger sends the tap event to AnalyticsManager`() {
        mockkStatic(AnalyticsManager::class)
        every { AnalyticsManager.logCustomEvent(any()) } returns null

        onShopPageTap(ShopBentoPage.TrustedNode, onClick = {})

        verify(exactly = 1) { AnalyticsManager.logCustomEvent("user_did_tap_trusted_node_shop") }
    }

    @Test
    fun `shop page composables do not log analytics on their own`() {
        // Pages recompose on every auto-scroll; logging there counts views, not taps.
        val pagesDir = listOf(
            File("src/main/java/com/brainwallet/ui/bentosections/shopbento/pages"),
            File("app/src/main/java/com/brainwallet/ui/bentosections/shopbento/pages"),
        ).first { it.isDirectory }

        val offenders = pagesDir.listFiles { f -> f.extension == "kt" }!!
            .filter { it.readText().contains("AnalyticsManager.") }
            .map { it.name }

        assertFalse("Analytics logged inside shop pages: $offenders", offenders.isNotEmpty())
    }
}
