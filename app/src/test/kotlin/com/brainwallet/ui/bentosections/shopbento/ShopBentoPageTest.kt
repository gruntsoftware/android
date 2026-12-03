package com.brainwallet.ui.bentosections.shopbento

import com.brainwallet.ui.screens.settings.settingsrows.TrustedNodeStep
import com.brainwallet.ui.screens.settings.settingsrows.trustedNodeStartStep
import org.junit.Assert.assertEquals
import org.junit.Test

class ShopBentoPageTest {

    @Test
    fun `pages are in the requested order`() {
        assertEquals(
            listOf(
                ShopBentoPage.MoonPay,
                ShopBentoPage.ExportTransactions,
                ShopBentoPage.TrustedNode,
                ShopBentoPage.CardRefills,
            ),
            ShopBentoPage.entries.toList(),
        )
    }

    @Test
    fun `auto scroll advances one page and returns to the first after the last`() {
        val count = ShopBentoPage.entries.size
        assertEquals(listOf(1, 2, 3, 0), (0 until count).map { nextShopPage(it, count) })
        assertEquals(0, nextShopPage(0, 0))
        assertEquals(5_000L, SHOP_PAGE_PAUSE_MILLIS)
    }

    @Test
    fun `moonpay holds its finished layout for 5 s, other pages pause 5 s`() {
        assertEquals(1_900L + 5_000L, shopPagePauseMillis(ShopBentoPage.MoonPay))
        ShopBentoPage.entries.drop(1).forEach { assertEquals(5_000L, shopPagePauseMillis(it)) }
    }

    @Test
    fun `trusted node tap opens the paywall only when not unlocked and no node is set`() {
        assertEquals(TrustedNodeStep.Paywall, trustedNodeStartStep(entitled = false, trustedNodeAddress = null))
        assertEquals(TrustedNodeStep.AddressEntry, trustedNodeStartStep(entitled = true, trustedNodeAddress = null))
        assertEquals(
            TrustedNodeStep.AddressEntry,
            trustedNodeStartStep(entitled = false, trustedNodeAddress = "1.2.3.4")
        )
    }
}
