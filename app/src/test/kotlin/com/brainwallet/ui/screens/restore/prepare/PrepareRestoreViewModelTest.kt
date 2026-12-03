package com.brainwallet.ui.screens.restore.prepare

import android.content.Context
import app.cash.turbine.test
import com.brainwallet.ui.LoadingState
import com.brainwallet.util.MainDispatcherRule
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PrepareRestoreViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val context = mockk<Context>(relaxed = true)

    private lateinit var viewModel: PrepareRestoreViewModel

    @Before
    fun setUp() {
        viewModel = PrepareRestoreViewModel()
    }

    @Test
    fun `starts with the default loading state`() {
        assertEquals(LoadingState(), viewModel.loadingState.value)
    }

    @Test
    fun `OnLoad emits no ui effect`() = runTest {
        viewModel.uiEffect.test {
            viewModel.onEvent(PrepareRestoreEvent.OnLoad(context))
            expectNoEvents()
        }
    }

    @Test
    fun `OnLoad leaves the loading state unchanged`() {
        viewModel.onEvent(PrepareRestoreEvent.OnLoad(context))

        assertEquals(LoadingState(), viewModel.loadingState.value)
    }

    @Test
    fun `repeated OnLoad is safe`() = runTest {
        viewModel.uiEffect.test {
            repeat(3) { viewModel.onEvent(PrepareRestoreEvent.OnLoad(context)) }
            expectNoEvents()
        }
        assertEquals(LoadingState(), viewModel.loadingState.value)
    }
}
