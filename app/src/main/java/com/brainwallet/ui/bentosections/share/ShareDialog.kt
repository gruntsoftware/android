@file:OptIn(ExperimentalMaterial3Api::class)

package com.brainwallet.ui.bentosections.share

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.brainwallet.R
import com.brainwallet.constants.bentoBorderWidth
import com.brainwallet.constants.bentoSpacer
import com.brainwallet.data.model.AppSetting
import com.brainwallet.data.source.RemoteConfigSource
import com.brainwallet.tools.manager.AnalyticsManager
import com.brainwallet.ui.theme.BrainwalletAppTheme
import com.brainwallet.ui.theme.DesignTheme
import org.koin.compose.koinInject

/**
 * Modal for inviting someone to Brainwallet. The message comes from the Remote Config
 * key [RemoteConfigSource.KEY_SHARE_MESSAGE_CONTENT] and can be edited before sharing or copying.
 */
@Composable
fun ShareDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    remoteConfigSource: RemoteConfigSource = koinInject(),
) {
    val context = LocalContext.current
    var message by rememberSaveable {
        mutableStateOf(remoteConfigSource.getString(RemoteConfigSource.KEY_SHARE_MESSAGE_CONTENT).trim())
    }
    val whatsAppPackage = remember { installedWhatsAppPackage(context) }

    ShareDialogContent(
        message = message,
        modifier = modifier,
        onMessageChange = { message = it },
        onDismissRequest = onDismissRequest,
        onMessagesClick = {
            AnalyticsManager.logCustomEventWithParams("shared_messages", null)
            openGoogleMessages(context, message)
        },
        onWhatsAppClick = whatsAppPackage?.let { pkg ->
            {
                AnalyticsManager.logCustomEventWithParams("shared_whatsapp", null)
                openWhatsApp(context, message, pkg)
            }
        },
        onCopyClick = {
            copyText(context, message)
            Toast.makeText(context, R.string.Receive_copied, Toast.LENGTH_SHORT).show()
        },
    )
}

@Composable
private fun ShareDialogContent(
    message: String,
    modifier: Modifier = Modifier,
    onMessageChange: (String) -> Unit = {},
    onDismissRequest: () -> Unit = {},
    onMessagesClick: () -> Unit = {},
    onWhatsAppClick: (() -> Unit)? = null,
    onCopyClick: () -> Unit = {},
) {
    Box(
        modifier = modifier
            .background(DesignTheme.colors.content, shape = DesignTheme.shapes.large)
            .border(
                width = bentoBorderWidth,
                color = DesignTheme.colors.surface,
                shape = DesignTheme.shapes.large
            ),
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(bentoSpacer * 2),
        ) {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = DesignTheme.colors.content
                ),
                expandedHeight = 56.dp,
                title = {
                    Text(
                        text = stringResource(R.string.bottom_nav_item_share_title).uppercase(),
                        style = DesignTheme.typography.titleSmall.copy(
                            color = DesignTheme.colors.surface
                        )
                    )
                },
                actions = {
                    IconButton(
                        modifier = Modifier.testTag("buttonClose"),
                        onClick = onDismissRequest
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = stringResource(R.string.AccessibilityLabels_close),
                            tint = DesignTheme.colors.surface
                        )
                    }
                }
            )

            OutlinedTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shareMessage"),
                value = message,
                onValueChange = onMessageChange,
                minLines = 5,
                textStyle = DesignTheme.typography.bodyLarge.copy(
                    color = DesignTheme.colors.surface
                ),
                shape = DesignTheme.shapes.large,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DesignTheme.colors.surface,
                    unfocusedBorderColor = DesignTheme.colors.surface.copy(alpha = 0.5f),
                    cursorColor = DesignTheme.colors.surface,
                ),
            )

            OutlinedButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("buttonCopy"),
                enabled = message.isNotBlank(),
                onClick = onCopyClick,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_copy),
                    contentDescription = null,
                    tint = DesignTheme.colors.surface
                )
                Text(
                    modifier = Modifier.padding(start = bentoSpacer),
                    text = stringResource(R.string.URLHandling_copy),
                    color = DesignTheme.colors.surface
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(bentoSpacer * 2),
            ) {
                ShareAppButton(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("buttonMessages"),
                    text = stringResource(R.string.share_via_messages),
                    enabled = message.isNotBlank(),
                    onClick = onMessagesClick,
                )
                onWhatsAppClick?.let { onClick ->
                    ShareAppButton(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("buttonWhatsApp"),
                        text = stringResource(R.string.share_via_whatsapp),
                        enabled = message.isNotBlank(),
                        onClick = onClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun ShareAppButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        modifier = modifier.height(48.dp),
        enabled = enabled,
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = DesignTheme.colors.surface,
            contentColor = DesignTheme.colors.content
        ),
    ) {
        Text(text = text)
    }
}

private fun copyText(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Brainwallet", text))
}

@PreviewLightDark
@Composable
private fun ShareDialogPreview() {
    val appSetting = AppSetting(isDarkMode = isSystemInDarkTheme())
    BrainwalletAppTheme(appSetting) {
        ShareDialogContent(
            modifier = Modifier.padding(12.dp),
            message = "Hey! I'm using Brainwallet to send and receive Litecoin in minutes. " +
                "Get it here: https://download.brainwallet.co.",
            onWhatsAppClick = {},
        )
    }
}
