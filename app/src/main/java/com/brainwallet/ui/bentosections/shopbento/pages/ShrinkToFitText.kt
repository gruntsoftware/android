package com.brainwallet.ui.bentosections.shopbento.pages

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainwallet.ui.theme.IBMPlexSans

internal val shopPagePadding = 10.dp
private val minShopFontSize = 9.sp
private val shopTextShadow = Shadow(
    color = Color.Black.copy(alpha = 0.4f),
    offset = Offset(x = 3f, y = 3f),
    blurRadius = 3f
)

// calls onOverflow (to shrink fontSize) while the text doesn't fit its two lines
@Composable
internal fun ShrinkToFitText(
    text: String,
    color: Color,
    fontSize: TextUnit,
    fontWeight: FontWeight,
    onOverflow: () -> Unit,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Center,
) {
    Text(
        text = text,
        color = color,
        maxLines = 2,
        overflow = TextOverflow.Clip,
        onTextLayout = { textLayoutResult ->
            if (textLayoutResult.hasVisualOverflow && fontSize > minShopFontSize) onOverflow()
        },
        modifier = modifier.fillMaxWidth(),
        style = TextStyle(
            fontFamily = IBMPlexSans,
            textAlign = textAlign,
            shadow = shopTextShadow,
            fontWeight = fontWeight,
            fontSize = fontSize,
            lineHeight = fontSize * 1.1f,
        ),
    )
}
