package com.brainwallet.ui.bentosections.shopbento.pages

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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainwallet.R
import com.brainwallet.tools.manager.AnalyticsManager

@Composable
fun TrustedNodeView(
    darkMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textColor = if (darkMode) Color.White else Color.Black
    var resizedLeadInFontSize by remember { mutableStateOf(11.sp) }
    var resizedHeadlineFontSize by remember { mutableStateOf(20.sp) }
    var resizedDescriptionFontSize by remember { mutableStateOf(13.sp) }

    LaunchedEffect(Unit) {
        AnalyticsManager.logCustomEvent("user_did_tap_trusted_node_shop")
    }

    Box(modifier = modifier.fillMaxSize().clickable(onClick = onClick)) {
        if (darkMode) {
            Image(
                painter = painterResource(R.drawable.trusted_node_bk),
                contentDescription = null,
                modifier = Modifier.fillMaxSize()
                    .alpha(0.8f),
                contentScale = ContentScale.Crop,
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(shopPagePadding),
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
        ) {
            ShrinkToFitText(
                text = stringResource(R.string.trusted_node_entry_title_0),
                color = textColor,
                fontSize = resizedLeadInFontSize,
                fontWeight = FontWeight.Medium,
                onOverflow = { resizedLeadInFontSize *= 0.9f },
            )
            ShrinkToFitText(
                text = stringResource(R.string.trusted_node_entry_title_1),
                color = textColor,
                fontSize = resizedHeadlineFontSize,
                fontWeight = FontWeight.Bold,
                onOverflow = { resizedHeadlineFontSize *= 0.9f },
            )
            ShrinkToFitText(
                text = stringResource(R.string.trusted_node_entry_description_1),
                color = textColor,
                fontSize = resizedDescriptionFontSize,
                fontWeight = FontWeight.Normal,
                onOverflow = { resizedDescriptionFontSize *= 0.9f },
            )
        }
    }
}
