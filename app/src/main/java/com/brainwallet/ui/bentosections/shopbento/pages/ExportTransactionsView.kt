package com.brainwallet.ui.bentosections.shopbento.pages

import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainwallet.R
import com.brainwallet.tools.manager.AnalyticsManager

@Composable
fun ExportTransactionsView(
    darkMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textColor = if (darkMode) Color.White else Color.Black
    var resizedLeadInFontSize by remember { mutableStateOf(16.sp) }
    var resizedDescriptionFontSize by remember { mutableStateOf(12.sp) }

    LaunchedEffect(Unit) {
        AnalyticsManager.logCustomEvent("user_did_tap_export_transactions_shop")
    }

    Box(modifier = modifier.fillMaxSize().clickable(onClick = onClick)) {
        // dark-mode background image goes here, as in TrustedNodeView
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(shopPagePadding),
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
        ) {
            ShrinkToFitText(
                text = stringResource(R.string.export_transactions_title_0),
                color = textColor,
                fontSize = resizedLeadInFontSize,
                fontWeight = FontWeight.SemiBold,
                onOverflow = { resizedLeadInFontSize *= 0.9f },
                textAlign = TextAlign.Start,
            )
            ShrinkToFitText(
                text = stringResource(R.string.export_transactions_description_1),
                color = textColor,
                fontSize = resizedDescriptionFontSize,
                fontWeight = FontWeight.Normal,
                onOverflow = { resizedDescriptionFontSize *= 0.9f },
                textAlign = TextAlign.Start,
            )
            Image(
                painter = painterResource(R.drawable.export),
                contentDescription = null,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .graphicsLayer {
                        translationX = size.width * 0.1f
                        translationY = size.height * 0.3f
                    },
                contentScale = ContentScale.FillWidth,
                alignment = Alignment.TopStart,
            )
        }
    }
}
