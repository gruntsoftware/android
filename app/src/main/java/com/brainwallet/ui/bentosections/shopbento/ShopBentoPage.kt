package com.brainwallet.ui.bentosections.shopbento

import com.brainwallet.ui.bentosections.shopbento.pages.MOONPAY_ANIMATION_MILLIS

/** The shop bento's pages, in the order the pager shows and auto-scrolls them. */
enum class ShopBentoPage { MoonPay, ExportTransactions, TrustedNode, CardRefills }

const val SHOP_PAGE_PAUSE_MILLIS = 5_000L
const val MOONPAY_LAYOUT_HOLD_MILLIS = 5_000L

fun shopPagePauseMillis(page: ShopBentoPage): Long = when (page) {
    ShopBentoPage.MoonPay -> MOONPAY_ANIMATION_MILLIS + MOONPAY_LAYOUT_HOLD_MILLIS
    else -> SHOP_PAGE_PAUSE_MILLIS
}

fun nextShopPage(current: Int, pageCount: Int): Int =
    if (pageCount <= 0) 0 else (current + 1) % pageCount
