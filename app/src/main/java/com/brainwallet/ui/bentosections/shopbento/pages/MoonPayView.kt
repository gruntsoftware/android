package com.brainwallet.ui.bentosections.shopbento.pages

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainwallet.R
import com.brainwallet.tools.manager.AnalyticsManager
import com.brainwallet.ui.theme.IBMPlexSans
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

const val MOONPAY_SYMBOL_FADE_MILLIS = 400
const val MOONPAY_SYMBOL_SPIN_MILLIS = 1_000
const val MOONPAY_SYMBOL_MOVE_MILLIS = 500
const val MOONPAY_SUBTITLE_FADE_MILLIS = 400
const val MOONPAY_ANIMATION_MILLIS =
    MOONPAY_SYMBOL_SPIN_MILLIS + MOONPAY_SYMBOL_MOVE_MILLIS + MOONPAY_SUBTITLE_FADE_MILLIS

private val symbolSize = 55.dp
private val pagePadding = 10.dp
private val minPromoFontSize = 9.sp

private val symbolPivot =
    TransformOrigin(pivotFractionX = 367.65f / 865f, pivotFractionY = 499.55f / 865f)

private val promoTextShadow = Shadow(
    color = Color.Black.copy(alpha = 0.4f),
    offset = Offset(x = 3f, y = 3f),
    blurRadius = 3f
)
private const val SYMBOL_START_DEGREES = -420f
private const val SYMBOL_FADED_IN_DEGREES = -60f

/**
 * MoonPay promo page: the symbol fades in spinning clockwise, spins over to the right as the
 * title appears, then the subtitle fades in. Replays each time the page comes on screen.
 *
 * @param darkMode picks the white or black symbol and text to match the bento surface
 * @param onClick what tapping anywhere on the page opens
 */
@Composable
fun MoonPayView(
    darkMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textColor = if (darkMode) Color.White else Color.Black
    val symbolAlpha = remember { Animatable(0f) }
    val rotation = remember { Animatable(SYMBOL_START_DEGREES) }
    val move = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val subtitleAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        AnalyticsManager.logCustomEvent("user_did_tap_moonpay_shop")
    }
    LaunchedEffect(Unit) {
        coroutineScope {
            launch {
                symbolAlpha.animateTo(
                    1f,
                    tween(
                        MOONPAY_SYMBOL_FADE_MILLIS,
                        easing = LinearEasing
                    )
                )
            }
            rotation.animateTo(
                SYMBOL_FADED_IN_DEGREES,
                tween(
                    MOONPAY_SYMBOL_SPIN_MILLIS,
                    easing = LinearEasing
                )
            )
        }
        coroutineScope {
            launch {
                rotation.animateTo(
                    0f,
                    tween(
                        MOONPAY_SYMBOL_MOVE_MILLIS,
                        easing = FastOutSlowInEasing
                    )
                )
            }
            launch {
                titleAlpha.animateTo(
                    1f,
                    tween(MOONPAY_SYMBOL_MOVE_MILLIS)
                )
            }
            move.animateTo(
                1f,
                tween(
                    MOONPAY_SYMBOL_MOVE_MILLIS,
                    easing = FastOutSlowInEasing
                )
            )
        }
        subtitleAlpha.animateTo(
            1f,
            tween(MOONPAY_SUBTITLE_FADE_MILLIS)
        )
    }

    var symbolPivotPoint by remember { mutableStateOf(Offset.Zero) }
    var pageCentre by remember { mutableStateOf(Offset.Zero) }
    var resizedTitleFontSize by remember { mutableStateOf(18.sp) }
    var resizedSubtitleFontSize by remember { mutableStateOf(16.sp) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .clickable(onClick = onClick)
            .padding(pagePadding)
            .onGloballyPositioned { pageCentre = it.boundsInRoot().center },
        verticalArrangement = Arrangement.spacedBy((-6).dp, Alignment.CenterVertically),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                text = stringResource(R.string.moonpay_promo_title),
                color = textColor,
                maxLines = 2,
                overflow = TextOverflow.Clip,
                onTextLayout = { textLayoutResult ->
                    if (textLayoutResult.hasVisualOverflow &&
                        resizedTitleFontSize > minPromoFontSize
                    ) {
                        resizedTitleFontSize *= 0.9f
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 4.dp)
                    .graphicsLayer { alpha = titleAlpha.value },
                style = TextStyle(
                    fontFamily = IBMPlexSans,
                    shadow = promoTextShadow,
                    fontWeight = FontWeight.Bold,
                    fontSize = resizedTitleFontSize,
                    lineHeight = resizedTitleFontSize * 1.1f,
                ),
            )
            Image(
                painter = painterResource(
                    if (darkMode) {
                        R.drawable.moonpay_symbol_wht
                    } else {
                        R.drawable.moonpay_symbol_blk
                    }
                ),
                contentDescription = stringResource(R.string.powered_by_moonpay),
                modifier = Modifier
                    .offset(y = (-8).dp)
                    .size(symbolSize)
                    .onGloballyPositioned {
                        val bounds = it.boundsInRoot()
                        symbolPivotPoint = bounds.topLeft + Offset(
                            bounds.width * symbolPivot.pivotFractionX,
                            bounds.height * symbolPivot.pivotFractionY,
                        )
                    }
                    .graphicsLayer {
                        alpha = symbolAlpha.value
                        transformOrigin = symbolPivot
                        rotationZ = rotation.value
                        val startOffset = pageCentre - symbolPivotPoint
                        translationX = startOffset.x * (1f - move.value)
                        translationY = startOffset.y * (1f - move.value)
                    },
            )
        }
        Text(
            text = stringResource(R.string.moonpay_promo_subtitle),
            color = textColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            onTextLayout = { textLayoutResult ->
                if (textLayoutResult.hasVisualOverflow && resizedSubtitleFontSize > minPromoFontSize) {
                    resizedSubtitleFontSize *= 0.9f
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { alpha = subtitleAlpha.value },
            style = TextStyle(
                fontFamily = IBMPlexSans,
                shadow = promoTextShadow,
                fontWeight = FontWeight.Light,
                fontSize = resizedSubtitleFontSize,
                lineHeight = resizedSubtitleFontSize * 1.1f,
            ),
        )
    }
}

@Preview(
    widthDp = 200,
    heightDp = 140,
    backgroundColor = 0xFF2A2560,
    showBackground = true
)
@Composable
private fun MoonPayViewPreview() {
    MoonPayView(darkMode = true, onClick = {})
}
