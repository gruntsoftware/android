package com.brainwallet.ui.bentosections.share

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import com.brainwallet.R

private const val GOOGLE_MESSAGES_PACKAGE = "com.google.android.apps.messaging"
private val WHATSAPP_PACKAGES = listOf("com.whatsapp", "com.whatsapp.w4b")

/**
 * Opens a new Google Messages conversation with [text] prefilled, falling back
 * to the default SMS app when Google Messages isn't installed.
 */
fun openGoogleMessages(context: Context, text: String) {
    val smsIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")).apply {
        putExtra("sms_body", text)
    }
    try {
        context.startActivity(Intent(smsIntent).setPackage(GOOGLE_MESSAGES_PACKAGE))
    } catch (_: ActivityNotFoundException) {
        try {
            context.startActivity(smsIntent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, R.string.share_no_messaging_app, Toast.LENGTH_SHORT).show()
        }
    }
}

/**
 * The installed WhatsApp package (consumer first, then Business), or null.
 * Visible only because the manifest lists both packages under <queries>.
 */
fun installedWhatsAppPackage(context: Context): String? =
    WHATSAPP_PACKAGES.firstOrNull { packageName ->
        try {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }

/** Opens WhatsApp's contact picker with [text] prefilled. */
fun openWhatsApp(context: Context, text: String, whatsAppPackage: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
        setPackage(whatsAppPackage)
    }
    try {
        context.startActivity(sendIntent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, R.string.share_no_messaging_app, Toast.LENGTH_SHORT).show()
    }
}
