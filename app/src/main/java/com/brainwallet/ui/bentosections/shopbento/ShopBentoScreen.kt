package com.brainwallet.ui.bentosections.shopbento

import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brainwallet.constants.bentoCornerRadius
import com.brainwallet.ui.bentosections.shopbento.pages.CardRefillsView
import com.brainwallet.ui.bentosections.shopbento.pages.ExportTransactionsView
import com.brainwallet.ui.bentosections.shopbento.pages.MoonPayView
import com.brainwallet.ui.bentosections.shopbento.pages.TrustNodeView
import com.brainwallet.ui.theme.balanceGameBentoSurface
import kotlinx.coroutines.delay
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ShopBentoScreen(
    modifier: Modifier = Modifier,
    onCardRefillsClick: () -> Unit = {},
    onMoonPayClick: () -> Unit = {},
    onTrustNodeClick: () -> Unit = {},
    onExportTransactionsClick: () -> Unit = {},
    viewModel: ShopBentoViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ShopBentoScreen(
        state = state,
        modifier = modifier,
        onCardRefillsClick = onCardRefillsClick,
        onMoonPayClick = onMoonPayClick,
        onTrustNodeClick = onTrustNodeClick,
        onExportTransactionsClick = onExportTransactionsClick,
    )
}

@Composable
internal fun ShopBentoScreen(
    state: ShopBentoState,
    modifier: Modifier = Modifier,
    onCardRefillsClick: () -> Unit = {},
    onMoonPayClick: () -> Unit = {},
    onTrustNodeClick: () -> Unit = {},
    onExportTransactionsClick: () -> Unit = {},
) {
    val pages = ShopBentoPage.entries
    val pagerState = rememberPagerState(pageCount = { pages.size })
    ShopPagerAutoScroll(pagerState)

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(bentoCornerRadius))
            .balanceGameBentoSurface(isDarkMode = state.darkMode)
    ) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { index ->
            when (pages[index]) {
                ShopBentoPage.CardRefills -> CardRefillsView(state = state, onClick = onCardRefillsClick)
                ShopBentoPage.MoonPay -> MoonPayView(darkMode = state.darkMode, onClick = onMoonPayClick)
                ShopBentoPage.TrustNode -> TrustNodeView(darkMode = state.darkMode, onClick = onTrustNodeClick)
                ShopBentoPage.ExportTransactions ->
                    ExportTransactionsView(darkMode = state.darkMode, onClick = onExportTransactionsClick)
            }
        }
    }
}

// pause on each page, then move on; a drag restarts the pause once the user lets go
@Composable
private fun ShopPagerAutoScroll(pagerState: PagerState) {
    val isDragged by pagerState.interactionSource.collectIsDraggedAsState()
    LaunchedEffect(pagerState, isDragged) {
        if (isDragged) return@LaunchedEffect
        while (true) {
            delay(shopPagePauseMillis(ShopBentoPage.entries[pagerState.currentPage]))
            pagerState.animateScrollToPage(nextShopPage(pagerState.currentPage, pagerState.pageCount))
        }
    }
}

@Preview
@Composable
private fun ShopBentoScreenPreview() {
    Box(modifier = Modifier.height(140.dp)) {
        ShopBentoScreen(state = ShopBentoState())
    }
}
