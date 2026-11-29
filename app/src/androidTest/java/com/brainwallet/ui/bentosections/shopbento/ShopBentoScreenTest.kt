package com.brainwallet.ui.bentosections.shopbento

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.brainwallet.R
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ShopBentoScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val clicks = mutableListOf<ShopBentoPage>()
    private fun text(id: Int) = InstrumentationRegistry.getInstrumentation().targetContext.getString(id)

    // each page's text, in page order
    private val pageTexts by lazy {
        listOf(
            text(R.string.moonpay_promo_title),
            text(R.string.export_transactions_title_0),
            text(R.string.trusted_node_entry_title_1),
            text(R.string.shop_tagline),
        )
    }

    @Before
    fun setUp() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            Box(modifier = Modifier.size(width = 200.dp, height = 140.dp)) {
                ShopBentoScreen(
                    state = ShopBentoState(),
                    onCardRefillsClick = { clicks += ShopBentoPage.CardRefills },
                    onMoonPayClick = { clicks += ShopBentoPage.MoonPay },
                    onTrustedNodeClick = { clicks += ShopBentoPage.TrustedNode },
                    onExportTransactionsClick = { clicks += ShopBentoPage.ExportTransactions },
                )
            }
        }
    }

    // past the pause plus enough frames for the page animation to settle
    private fun advanceOnePage(from: ShopBentoPage) {
        composeRule.mainClock.advanceTimeBy(shopPagePauseMillis(from) + 1_000)
        composeRule.waitForIdle()
    }

    @Test
    fun autoScrollsThroughEveryPageThenReturnsToTheFirst() {
        composeRule.onNodeWithText(pageTexts[0]).assertIsDisplayed()
        for (next in listOf(1, 2, 3, 0)) {
            advanceOnePage(ShopBentoPage.entries[(next + 3) % 4])
            composeRule.onNodeWithText(pageTexts[next]).assertIsDisplayed()
        }
    }

    @Test
    fun staysOnAPageUntilThePauseEnds() {
        composeRule.mainClock.advanceTimeBy(shopPagePauseMillis(ShopBentoPage.MoonPay) - 200)
        composeRule.waitForIdle()
        composeRule.onNodeWithText(pageTexts[0]).assertIsDisplayed()
        composeRule.onNodeWithText(pageTexts[1]).assertDoesNotExist()
    }

    @Test
    fun eachPageCallsItsOwnTapHandler() {
        for (page in ShopBentoPage.entries) {
            composeRule.onNodeWithText(pageTexts[page.ordinal]).performClick()
            advanceOnePage(page)
        }
        assertEquals(ShopBentoPage.entries.toList(), clicks)
    }
}
