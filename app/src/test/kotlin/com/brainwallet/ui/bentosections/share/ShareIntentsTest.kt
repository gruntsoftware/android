package com.brainwallet.ui.bentosections.share

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.widget.Toast
import com.brainwallet.R
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class ShareIntentsTest {

    private lateinit var context: Context
    private lateinit var packageManager: PackageManager
    private lateinit var toast: Toast

    @Before
    fun setUp() {
        packageManager = mockk()
        context = mockk(relaxed = true)
        every { context.packageManager } returns packageManager

        // android.jar stubs return null from builder methods, so hand back the real instance
        mockkConstructor(Intent::class)
        every { anyConstructed<Intent>().setPackage(any()) } answers { self as Intent }

        toast = mockk(relaxed = true)
        mockkStatic(Toast::class)
        every { Toast.makeText(any<Context>(), any<Int>(), any()) } returns toast
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `openGoogleMessages targets Google Messages with the text prefilled`() {
        openGoogleMessages(context, MESSAGE)

        verify { anyConstructed<Intent>().putExtra("sms_body", MESSAGE) }
        verify { anyConstructed<Intent>().setPackage("com.google.android.apps.messaging") }
        verify(exactly = 1) { context.startActivity(any()) }
        verify(exactly = 0) { toast.show() }
    }

    @Test
    fun `openGoogleMessages falls back to the default SMS app when Google Messages is missing`() {
        var calls = 0
        every { context.startActivity(any()) } answers {
            if (calls++ == 0) throw ActivityNotFoundException()
        }

        openGoogleMessages(context, MESSAGE)

        verify(exactly = 2) { context.startActivity(any()) }
        verify(exactly = 0) { toast.show() }
    }

    @Test
    fun `openGoogleMessages shows a toast when no messaging app is installed`() {
        every { context.startActivity(any()) } throws ActivityNotFoundException()

        openGoogleMessages(context, MESSAGE)

        verify { Toast.makeText(context, R.string.share_no_messaging_app, Toast.LENGTH_SHORT) }
        verify(exactly = 1) { toast.show() }
    }

    @Test
    fun `installedWhatsAppPackage prefers WhatsApp, then Business, else null`() {
        givenInstalled(WHATSAPP, WHATSAPP_BUSINESS)
        assertEquals(WHATSAPP, installedWhatsAppPackage(context))

        givenInstalled(WHATSAPP_BUSINESS)
        assertEquals(WHATSAPP_BUSINESS, installedWhatsAppPackage(context))

        givenInstalled()
        assertNull(installedWhatsAppPackage(context))
    }

    @Test
    fun `openWhatsApp sends the text to the given WhatsApp package`() {
        openWhatsApp(context, MESSAGE, WHATSAPP_BUSINESS)

        verify { anyConstructed<Intent>().putExtra(Intent.EXTRA_TEXT, MESSAGE) }
        verify { anyConstructed<Intent>().setPackage(WHATSAPP_BUSINESS) }
        verify(exactly = 1) { context.startActivity(any()) }
        verify(exactly = 0) { toast.show() }
    }

    private fun givenInstalled(vararg packages: String) {
        every { packageManager.getPackageInfo(any<String>(), any<Int>()) } answers {
            if (firstArg<String>() in packages) {
                PackageInfo()
            } else {
                throw PackageManager.NameNotFoundException()
            }
        }
    }

    private companion object {
        const val MESSAGE = "Hey! Download it here: https://download.brainwallet.co"
        const val WHATSAPP = "com.whatsapp"
        const val WHATSAPP_BUSINESS = "com.whatsapp.w4b"
    }
}
