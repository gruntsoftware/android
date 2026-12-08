package com.brainwallet.ui.screens.home
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brainwallet.R
import com.brainwallet.constants.BWConstants
import com.brainwallet.constants.BWConstants.EXPAND_DURATION
import com.brainwallet.constants.BWConstants.FADE_IN_DURATION
import com.brainwallet.constants.BWConstants.FADE_OUT_DURATION
import com.brainwallet.constants.balanceGameBentoHt
import com.brainwallet.constants.bentoSpacer
import com.brainwallet.constants.gameHubHt
import com.brainwallet.constants.topNavButtonSize
import com.brainwallet.constants.topNavStartEndPadding
import com.brainwallet.constants.transactionRowHt
import com.brainwallet.data.model.AppSetting
import com.brainwallet.gameinterface.LocalGameSlot
import com.brainwallet.navigation.OnNavigate
import com.brainwallet.navigation.Route
import com.brainwallet.navigation.UiEffect
import com.brainwallet.tools.animation.BRAnimator
import com.brainwallet.tools.manager.BRSharedPrefs
import com.brainwallet.tools.util.withTheme
import com.brainwallet.ui.bentosections.balancebento.BalanceBentoScreen
import com.brainwallet.ui.bentosections.buyreceivebento.receive.ReceiveDialog
import com.brainwallet.ui.bentosections.gamehubbento.GameHubBentoScreen
import com.brainwallet.ui.bentosections.ltcpickerbento.LTCPickerBentoScreen
import com.brainwallet.ui.bentosections.shopbento.ShopBentoEvent
import com.brainwallet.ui.bentosections.shopbento.ShopBentoScreen
import com.brainwallet.ui.bentosections.shopbento.ShopBentoViewModel
import com.brainwallet.ui.bentosections.transactionbento.ExportTransactionsSheet
import com.brainwallet.ui.bentosections.transactionbento.TransactionsBentoScreen
import com.brainwallet.ui.bentosections.tutorials.TutorialsBentoScreen
import com.brainwallet.ui.bentosections.tutorials.send.TutorialSendPagerScreen
import com.brainwallet.ui.bentosections.tutorials.walkthrough.TutorialWalkthroughPagerScreen
import com.brainwallet.ui.composable.BentoBottomNavBar
import com.brainwallet.gameinterface.GameSplash
import com.brainwallet.ui.screens.gamehub.GameHubViewModel
import com.brainwallet.ui.screens.main.MainScreenEvent
import com.brainwallet.ui.screens.main.MainViewModel
import com.brainwallet.ui.screens.main.SettingsButton
import com.brainwallet.ui.screens.main.LockButton
import com.brainwallet.ui.screens.main.ThemeButton
import com.brainwallet.ui.screens.main.TopNavCapsule
import com.brainwallet.ui.screens.main.WebModalScreen
import com.brainwallet.ui.screens.emojis.EmojiPagerScreen
import com.brainwallet.ui.screens.emojis.SetNextEmojisScreen
import com.brainwallet.ui.screens.send.SendScreen
import com.brainwallet.ui.screens.settings.SettingsViewModel
import com.brainwallet.ui.screens.settings.settingsrows.HomeSettingDrawerSheet
import com.brainwallet.ui.screens.settings.settingsrows.TrustedNodeSheets
import com.brainwallet.ui.screens.settings.settingsrows.TrustedNodeStep
import com.brainwallet.ui.screens.settings.settingsrows.trustedNodeStartStep
import com.brainwallet.ui.theme.BrainwalletAppTheme
import com.brainwallet.ui.theme.bentoClearGradient
import com.brainwallet.ui.theme.bentoModalDarkGradient
import com.brainwallet.ui.theme.bentoSemiWhiteGradient
import com.brainwallet.ui.theme.blurAnimatedWith
import com.brainwallet.ui.theme.mainScreenDarkSurfaceGradient
import com.brainwallet.ui.theme.mainScreenLightSurfaceGradient
import com.brainwallet.util.EventBus
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import timber.log.Timber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onNavigate: OnNavigate,
    modifier: Modifier = Modifier,
    // Address from a scanned litecoin: QR code, carried here via Route.
    pendingSendAddress: String? = null,
    viewModel: MainViewModel = koinViewModel(),
    shopBentoViewModel: ShopBentoViewModel = koinViewModel(),
    gameHubViewModel: GameHubViewModel = koinViewModel(),
    settingsViewModel: SettingsViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    var currentRoute by remember { mutableStateOf<Route>(Route.Main()) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isSheetOpen by remember { mutableStateOf(false) }
    var modalContentRoute by remember { mutableStateOf<Route?>(null) }
    val settingsState by settingsViewModel.state.collectAsStateWithLifecycle()
    var trustedNodeStep by remember { mutableStateOf(TrustedNodeStep.None) }
    var showExportSheet by remember { mutableStateOf(false) }
    val shopBentoState by shopBentoViewModel.state.collectAsStateWithLifecycle()
    val appSetting by viewModel.appSetting.collectAsStateWithLifecycle()
    val isDarkMode = appSetting.isDarkMode
    val state by viewModel.state.collectAsStateWithLifecycle()
    val shouldEncourageUpgrade by viewModel.shouldEncourageUpgrade.collectAsStateWithLifecycle()
    val showTransactionDetail = state.showTransactionDetail

    if (shouldEncourageUpgrade) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissUpgradePrompt() },
            title = { Text(stringResource(R.string.AppUpdate_title)) },
            text = { Text(stringResource(R.string.AppUpdate_message)) },
            confirmButton = {
                TextButton(onClick = { viewModel.openPlayStoreListing(context) }) {
                    Text(stringResource(R.string.AppUpdate_update))
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissUpgradePrompt() }) {
                    Text(stringResource(R.string.AppUpdate_later))
                }
            }
        )
    }
    val noTxItemsPresent = state.transactionItems.isEmpty()

    // / Splash setup vars
    var splashAlpha by remember { mutableStateOf(0f) }
    val animatedSplashAlpha by animateFloatAsState(
        targetValue = splashAlpha,
        animationSpec = tween(durationMillis = 400),
        label = "splashAlpha"
    )

    var gameVisible by remember { mutableStateOf(false) }
    var isFirstComposition by remember { mutableStateOf(true) }

    // Game Hub bento + Game tab: first 3 emojis, then (after enough games) PIN + emojis 4 - 6,
    // otherwise straight into the game
    val openGameOrEmojiSetup: () -> Unit = {
        when {
            !BRSharedPrefs.wereEmojisChosen(context) -> {
                modalContentRoute = Route.EmojiPickerPager
                isSheetOpen = true
            }
            viewModel.shouldSetNextEmojis() -> {
                modalContentRoute = Route.SetNextEmojis
                isSheetOpen = true
            }
            else -> viewModel.onEvent(MainScreenEvent.OnToggleGameHub)
        }
    }

    val blurRadiusWhen by animateFloatAsState(
        targetValue = when {
            !isSheetOpen -> 0f
            modalContentRoute == Route.TutorialSend ||
                modalContentRoute == Route.TutorialWalkthrough -> 0f
            else -> 40f
        },
        animationSpec = tween(durationMillis = 400),
        label = "blurRadius"
    )

    val canUserSend = !state.brainwalletIsSyncing && state.isInternetReachable

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onEvent(MainScreenEvent.OnLoad(context))
        viewModel.onResume()
    }

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        viewModel.onPause()
    }

    LaunchedEffect(Unit) {
        EventBus.events
            .filter { it is EventBus.Event.Message }
            .map { it as EventBus.Event.Message }
            .collect {
                drawerState.close()
            }
    }

    LaunchedEffect(pendingSendAddress) {
        if (!pendingSendAddress.isNullOrBlank()) {
            val route = Route.Send(pendingSendAddress)
            currentRoute = route
            modalContentRoute = route
            isSheetOpen = true
        }
    }

    // / Splash setup animation
    // / sequence the open/close whenever isGameHubOpen flips
    LaunchedEffect(state.isGameHubOpen) {
        if (isFirstComposition) {
            isFirstComposition = false
            gameVisible = state.isGameHubOpen
            return@LaunchedEffect
        }
        if (state.isGameHubOpen) {
            splashAlpha = 0.6f
            delay(50)
            gameVisible = true
            delay(600)
            splashAlpha = 0f
        } else {
            splashAlpha = 0.6f
            delay(550)
            gameVisible = false
            delay(50)
            splashAlpha = 0f
            Timber.d(
                "timber splashAlpha=$splashAlpha"
            )
        }
    }

    LaunchedEffect(state.isDrawerOpen) {
        if (state.isDrawerOpen) {
            if (drawerState.isClosed) drawerState.open()
        } else {
            if (drawerState.isOpen) drawerState.close()
        }
    }

    LaunchedEffect(drawerState) {
        snapshotFlow { drawerState.currentValue }
            .collect { value ->
                val isOpen = value == DrawerValue.Open
                if (isOpen != state.isDrawerOpen) {
                    viewModel.onEvent(MainScreenEvent.OnDrawerVisibilityChanged(isOpen))
                }
            }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen,
        drawerContent = {
            HomeSettingDrawerSheet(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth()
                    .padding(
                        end = topNavStartEndPadding +
                            topNavStartEndPadding +
                            topNavButtonSize
                    ),
                isDrawerOpen = drawerState.isOpen
            )
        }
    ) {
        Box(Modifier.fillMaxSize()) {
            Scaffold(
                modifier = modifier
                    .background(
                        if (isDarkMode) {
                            mainScreenDarkSurfaceGradient
                        } else {
                            mainScreenLightSurfaceGradient
                        }
                    )
                    .blurAnimatedWith(blurRadiusWhen),
                containerColor = Color.Transparent,
                bottomBar = {
                    BentoBottomNavBar(
                        isDarkMode = appSetting.isDarkMode,
                        currentRoute = currentRoute,
                        isShowingTransactionDetail = showTransactionDetail,
                        canUserSend = canUserSend,
                        noTxItemsPresent = noTxItemsPresent,
                        onToggleTransactionDetail = {
                            viewModel.onEvent(MainScreenEvent.OnToggleTransactionsDetail)
                            if (showTransactionDetail) currentRoute = Route.Main()
                        },
                        onItemClick = { route: Route ->
                            currentRoute = route

                            if (route is Route.Main) {
                                scope.launch { sheetState.hide() }.invokeOnCompletion {
                                    if (!sheetState.isVisible) {
                                        isSheetOpen = false
                                    }
                                }
                                onNavigate.invoke(UiEffect.Navigate(route))
                            } else if (route == Route.History) {
                                viewModel.onEvent(MainScreenEvent.OnToggleTransactionsDetail)
                                if (showTransactionDetail) currentRoute = Route.Main()
                            } else if (route == Route.GameHub) {
                                openGameOrEmojiSetup()
                            } else {
                                modalContentRoute = route
                                isSheetOpen = true
                            }
                        },
                    )
                }

            ) { padding ->
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    val topNavRowHt = topNavButtonSize + (topNavStartEndPadding * 2)
                    val availableHeight = maxHeight -
                        topNavRowHt -
                        (bentoSpacer * 5) -
                        balanceGameBentoHt -
                        transactionRowHt -
                        gameHubHt
                    val transactionsDetailHeight = availableHeight + gameHubHt + balanceGameBentoHt
                    val ltcPickerBentoHeight = (availableHeight * 0.7f) - (bentoSpacer / 2)
                    val storeBentoHeight = (availableHeight * 0.3f) - (bentoSpacer / 2)
                    val transactionBentoHeight by animateDpAsState(
                        targetValue = if (showTransactionDetail) transactionsDetailHeight else transactionRowHt,
                        animationSpec = tween(EXPAND_DURATION),
                        label = "transactionHeight"
                    )
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = topNavStartEndPadding,
                                    vertical = topNavStartEndPadding
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TopNavCapsule(isDarkMode = isDarkMode) {
                                ThemeButton(
                                    isDarkMode = isDarkMode,
                                    onClick = {
                                        viewModel.onEvent(MainScreenEvent.OnToggleDarkMode)
                                    }
                                )
                                LockButton(
                                    isDarkMode = isDarkMode,
                                    onLock = { viewModel.onEvent(MainScreenEvent.OnLock) }
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            SettingsButton(
                                isDarkMode = isDarkMode,
                                onClick = { viewModel.onEvent(MainScreenEvent.OnToggleDrawer) }
                            )
                        }
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier
                                .padding(
                                    horizontal = bentoSpacer,
                                    vertical = 1.dp
                                )
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(bentoSpacer),
                            verticalArrangement = Arrangement.spacedBy(bentoSpacer),
                            userScrollEnabled = false
                        ) {
                            item(span = { GridItemSpan(2) }) {
                                Box(modifier = Modifier.height(balanceGameBentoHt)) {
                                    BalanceBentoScreen(transactions = state.transactionItems.toImmutableList())
                                }
                            }
                            item(span = { GridItemSpan(2) }) {
                                TransactionsBentoScreen(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(transactionBentoHeight),
                                    transactions = state.transactionItems.toImmutableList(),
                                    toggleState = state.filterState,
                                    showTransactionDetail = state.showTransactionDetail,
                                    shouldShowFiatValues = state.shouldShowFiatValues,
                                    onBentoTap = {
                                        if (noTxItemsPresent) {
                                            onNavigate.invoke(UiEffect.Navigate(Route.MoonPayBuy))
                                        } else {
                                            viewModel.onEvent(MainScreenEvent.OnToggleTransactionsDetail)
                                        }
                                    }
                                )
                            }
                            item(span = { GridItemSpan(1) }) {
                                AnimatedVisibility(
                                    visible = !showTransactionDetail,
                                    enter = fadeIn(tween(FADE_IN_DURATION)),
                                    exit = fadeOut(tween(FADE_OUT_DURATION)),
                                ) {
                                    Box(
                                        modifier = Modifier.height(availableHeight)
                                    ) {
                                        TutorialsBentoScreen(onClick = { page ->
                                            when (page) {
                                                0 -> {
                                                    modalContentRoute = Route.TutorialWalkthrough
                                                    isSheetOpen = true
                                                }

                                                1 -> {
                                                    modalContentRoute = Route.TutorialSend
                                                    isSheetOpen = true
                                                }
                                            }
                                        })
                                    }
                                }
                            }
                            item(span = { GridItemSpan(1) }) {
                                AnimatedVisibility(
                                    visible = !showTransactionDetail,
                                    enter = fadeIn(tween(FADE_IN_DURATION)),
                                    exit = fadeOut(tween(FADE_OUT_DURATION)),
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(bentoSpacer)) {
                                        Box(
                                            modifier = Modifier.height(
                                                ltcPickerBentoHeight
                                            )
                                        ) {
                                            LTCPickerBentoScreen()
                                        }
                                        Box(
                                            modifier = Modifier.height(
                                                storeBentoHeight
                                            )
                                        ) {
                                            ShopBentoScreen(
                                                onCardRefillsClick = {
                                                    modalContentRoute =
                                                        Route.BitrefillWeb(url = shopBentoState.shopBaseUrl)
                                                    isSheetOpen = true
                                                },
                                                onMoonPayClick = {
                                                    onNavigate.invoke(UiEffect.Navigate(Route.MoonPayBuy))
                                                },
                                                onTrustedNodeClick = {
                                                    trustedNodeStep = trustedNodeStartStep(
                                                        settingsState.trustedNodeEntitled,
                                                        settingsState.trustedNodeAddress
                                                    )
                                                },
                                                onExportTransactionsClick = { showExportSheet = true },
                                            )
                                        }
                                    }
                                }
                            }
                            item(span = { GridItemSpan(2) }) {
                                AnimatedVisibility(
                                    visible = !showTransactionDetail,
                                    enter = fadeIn(tween(FADE_IN_DURATION)),
                                    exit = fadeOut(tween(FADE_OUT_DURATION)),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .height(gameHubHt)
                                            .clickable(
                                                enabled = !showTransactionDetail
                                            ) {
                                                openGameOrEmojiSetup()
                                            }
                                    ) {
                                        GameHubBentoScreen(
                                            isGameHubOpen = state.isGameHubOpen,
                                            onToggle = {
                                                viewModel.onEvent(MainScreenEvent.OnToggleGameHub)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            val openGameSlot = LocalGameSlot.current
            openGameSlot?.Render(
                modifier = Modifier.fillMaxSize(),
                visible = gameVisible,
                launchParams = viewModel.produceLaunchParams(),
                onExit = { _, _ ->
                    modalContentRoute = null
                    currentRoute = Route.Main()
                }
            )

            // splash overlay — fades in/out OVER the surface,
            // masking the snap & first frame
            if (animatedSplashAlpha > 0f) {
                GameSplash(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = animatedSplashAlpha }
                )
            }
        }

        TrustedNodeSheets(
            step = trustedNodeStep,
            onStepChange = { trustedNodeStep = it },
            trustedNodeAddress = settingsState.trustedNodeAddress,
            trustedNodePort = settingsState.trustedNodePort,
            onEvent = settingsViewModel::onEvent,
            enableTrustedNodeOnSubmit = true,
        )

        if (showExportSheet) {
            ExportTransactionsSheet(
                transactions = state.transactionItems.toImmutableList(),
                darkMode = isDarkMode,
                onDismiss = { showExportSheet = false }
            )
        }

        if (isSheetOpen) {
            ModalBottomSheet(
                modifier = Modifier
                    .imePadding(),
                onDismissRequest = { isSheetOpen = false },
                sheetState = sheetState,
                dragHandle = { BottomSheetDefaults.DragHandle() },
                containerColor = Color.Transparent,
                contentWindowInsets = { WindowInsets(0) },
                scrimColor = if (isDarkMode) {
                    Color.White.copy(0.1f)
                } else {
                    Color.Black.copy(0.1f)
                },
                shape = RoundedCornerShape(24.dp),
                sheetGesturesEnabled = modalContentRoute != Route.EmojiPickerPager &&
                    modalContentRoute != Route.SetNextEmojis,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentWidth()
                        .fillMaxHeight(
                            if (modalContentRoute == Route.TutorialSend ||
                                modalContentRoute == Route.TutorialWalkthrough ||
                                modalContentRoute == Route.BitrefillWeb ||
                                modalContentRoute == Route.LinktreeWeb ||
                                modalContentRoute == Route.EmojiPickerPager ||
                                modalContentRoute == Route.SetNextEmojis
                            ) {
                                1f
                            } else {
                                0.85f
                            }
                        )
                        .background(
                            brush = if (modalContentRoute == Route.BuyReceive ||
                                modalContentRoute == Route.EmojiPickerPager ||
                                modalContentRoute == Route.SetNextEmojis
                            ) {
                                bentoClearGradient
                            } else if (isDarkMode && modalContentRoute is Route.Send) {
                                bentoModalDarkGradient
                            } else if (modalContentRoute == Route.TutorialSend ||
                                modalContentRoute == Route.TutorialWalkthrough
                            ) {
                                bentoSemiWhiteGradient
                            } else {
                                mainScreenLightSurfaceGradient
                            },
                            shape = RoundedCornerShape(24.dp)
                        )

                ) {
                    when (modalContentRoute) {
                        is Route.Send -> SendScreen(
                            address = (modalContentRoute as Route.Send).address,
                            onNavigate = onNavigate,
                            onOpenScanner = {
                                val activity = context as? FragmentActivity
                                activity?.let {
                                    BRAnimator.openScanner(
                                        it,
                                        BWConstants.SCANNER_REQUEST
                                    )
                                }
                            },
                            onDimissSendModal = { isSheetOpen = false }
                        )

                        Route.BuyReceive -> ReceiveDialog(
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .align(Alignment.Center),
                            onDismissRequest = { isSheetOpen = false }
                        )

                        Route.TutorialSend -> TutorialSendPagerScreen(
                            onNavigate = onNavigate,
                            onDismissTutorialSendModal = { isSheetOpen = false }
                        )

                        Route.TutorialWalkthrough -> TutorialWalkthroughPagerScreen(
                            onNavigate = onNavigate,
                            onDismissTutorialWalkthroughModal = { isSheetOpen = false }
                        )

                        Route.LinktreeWeb -> WebModalScreen(
                            modifier = Modifier
                                .fillMaxSize(),
                            onNavigate = onNavigate,
                            url = BWConstants.LINKTREE_URL
                        )
                        is Route.BitrefillWeb -> WebModalScreen(
                            modifier = Modifier.fillMaxSize(),
                            onNavigate = onNavigate,
                            url = (modalContentRoute as Route.BitrefillWeb).url.withTheme(
                                if (isDarkMode) "dark" else "light"
                            ),
                            invoiceCreated = { _, _ ->
                                shopBentoViewModel.onEvent(ShopBentoEvent.InvoiceCreated)
                            }
                        )
                        is Route.EmojiPickerPager -> EmojiPagerScreen(
                            modifier = Modifier.fillMaxSize(),
                            onNavigate = onNavigate,
                            onDismissPickEmojis = {
                                isSheetOpen = false
                                viewModel.onEvent(MainScreenEvent.OnToggleGameHub)
                            },
                            onDismiss = {
                                isSheetOpen = false
                            }
                        )
                        is Route.SetNextEmojis -> SetNextEmojisScreen(
                            modifier = Modifier.fillMaxSize(),
                            onEmojisSaved = {
                                isSheetOpen = false
                                viewModel.onEvent(MainScreenEvent.OnToggleGameHub)
                            },
                            onDismiss = {
                                isSheetOpen = false
                            }
                        )
                        else
                        -> {}
                    }
                }
            }
        }
    }
}

@Composable
@PreviewLightDark
fun MainScreenPreview() {
    BrainwalletAppTheme(appSetting = AppSetting(isDarkMode = isSystemInDarkTheme())) {
        MainScreen(onNavigate = {})
    }
}
