@file:OptIn(ExperimentalMaterial3Api::class)

package com.brainwallet.ui.screens.restore.prepare

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainwallet.R
import com.brainwallet.navigation.OnNavigate
import com.brainwallet.navigation.Route
import com.brainwallet.navigation.UiEffect
import com.brainwallet.ui.composable.BorderedLargeButton
import com.brainwallet.ui.composable.BrainwalletScaffold
import com.brainwallet.ui.composable.BrainwalletTopAppBar
import org.koin.compose.koinInject

@Composable
fun PrepareRestoreScreen(
    onNavigate: OnNavigate,
    viewModel: PrepareRestoreViewModel = koinInject()
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.onEvent(PrepareRestoreEvent.OnLoad(context))
    }

    // / Layout values
    val leadingCopyPadding = 18

    val horizontalVerticalSpacing = 8
    val spacerHeight = 40

    val activeRowHeight = 70

    BrainwalletScaffold(
        topBar = {
            BrainwalletTopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = { onNavigate.invoke(UiEffect.Navigate.Back()) },
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                }
            )
        }

    ) { paddingValues ->

        Spacer(modifier = Modifier.height(spacerHeight.dp))
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(horizontal = leadingCopyPadding.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(horizontalVerticalSpacing.dp),
        ) {
            Spacer(modifier = Modifier.weight(0.5f))
            Row {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = stringResource(R.string.down_left_arrow),
                    modifier = Modifier
                        .rotate(45f)
                        .graphicsLayer(
                            scaleX = 2f,
                            scaleY = 2f
                        )
                )
                Spacer(modifier = Modifier.weight(0.3f))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.pre_restore_title),
                style = MaterialTheme.typography.displaySmall.copy(textAlign = TextAlign.Left),
                modifier = Modifier.fillMaxWidth(),
                fontWeight = FontWeight.Bold
            )

            Text(
                text = buildAnnotatedString {
                    append(stringResource(R.string.pre_restore_detail_1))
                    append("\n\n")
                    append(stringResource(R.string.pre_restore_detail_2))
                    append("\n\n")
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(stringResource(R.string.pre_restore_detail_3))
                    }
                },
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.weight(0.1f))

            BorderedLargeButton(
                onClick = {
                    onNavigate.invoke(UiEffect.Navigate(Route.Restore()))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(activeRowHeight.dp)
            ) {
                Text(
                    text = stringResource(R.string.pre_restore_button_title),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Normal
                )
            }
            Spacer(modifier = Modifier.weight(0.05f))
        }
    }
}
