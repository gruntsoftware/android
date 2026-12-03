package com.brainwallet.ui.screens.restore.prepare

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.brainwallet.R
import com.brainwallet.navigation.Route
import com.brainwallet.navigation.UiEffect
import com.brainwallet.ui.theme.DesignTheme
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PrepareRestoreScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val resources = InstrumentationRegistry.getInstrumentation().targetContext.resources
    private val navigations = mutableListOf<UiEffect.Navigate>()
    private val viewModel = mockk<PrepareRestoreViewModel>(relaxed = true)

    @Before
    fun setUp() {
        navigations.clear()
        composeRule.setContent {
            DesignTheme(false) {
                PrepareRestoreScreen(
                    onNavigate = { navigations += it },
                    viewModel = viewModel,
                )
            }
        }
    }

    @Test
    fun sendsOnLoadOnceWhenShown() {
        composeRule.waitForIdle()

        verify(exactly = 1) { viewModel.onEvent(match { it is PrepareRestoreEvent.OnLoad }) }
    }

    @Test
    fun showsTitleAndRestoreButton() {
        composeRule.onNodeWithText(resources.getString(R.string.pre_restore_title)).assertIsDisplayed()
        composeRule.onNodeWithText(resources.getString(R.string.pre_restore_button_title)).assertIsDisplayed()
    }

    @Test
    fun restoreButtonNavigatesToRestore() {
        composeRule.onNodeWithText(resources.getString(R.string.pre_restore_button_title)).performClick()

        assertEquals(listOf(UiEffect.Navigate(Route.Restore())), navigations)
    }

    @Test
    fun backButtonNavigatesBack() {
        composeRule.onNodeWithContentDescription(resources.getString(R.string.back)).performClick()

        assertEquals(1, navigations.size)
        assertEquals(true, navigations.single().isBack())
    }
}
