package com.brainwallet.ui.screens.restore.prepare

import android.content.Context
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertSame
import org.junit.Test

class PrepareRestoreEventTest {

    @Test
    fun `OnLoad carries the context it was created with`() {
        val context = mockk<Context>()

        assertSame(context, PrepareRestoreEvent.OnLoad(context).context)
    }

    @Test
    fun `OnLoad instances with the same context are equal`() {
        val context = mockk<Context>()

        assertEquals(PrepareRestoreEvent.OnLoad(context), PrepareRestoreEvent.OnLoad(context))
    }

    @Test
    fun `OnLoad instances with different contexts are not equal`() {
        assertNotEquals(
            PrepareRestoreEvent.OnLoad(mockk<Context>()),
            PrepareRestoreEvent.OnLoad(mockk<Context>())
        )
    }
}
