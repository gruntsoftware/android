package com.brainwallet.ui.bentosections.shopbento.pages

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainwallet.R
import com.brainwallet.ui.theme.IBMPlexSans
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

const val MOONPAY_SYMBOL_FADE_MILLIS = 400
const val MOONPAY_SYMBOL_SPIN_MILLIS = 1_000
const val MOONPAY_SYMBOL_MOVE_MILLIS = 500
const val MOONPAY_SUBTITLE_FADE_MILLIS = 400
const val MOONPAY_ANIMATION_MILLIS =
    MOONPAY_SYMBOL_SPIN_MILLIS + MOONPAY_SYMBOL_MOVE_MILLIS + MOONPAY_SUBTITLE_FADE_MILLIS

private val symbolSize = 56.dp
private val pagePadding = 12.dp

// clockwise spin: negative start angle settling at the symbol's upright pose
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
        coroutineScope {
            launch { symbolAlpha.animateTo(1f, tween(MOONPAY_SYMBOL_FADE_MILLIS, easing = LinearEasing)) }
            rotation.animateTo(SYMBOL_FADED_IN_DEGREES, tween(MOONPAY_SYMBOL_SPIN_MILLIS, easing = LinearEasing))
        }
        coroutineScope {
            launch { rotation.animateTo(0f, tween(MOONPAY_SYMBOL_MOVE_MILLIS, easing = FastOutSlowInEasing)) }
            launch { titleAlpha.animateTo(1f, tween(MOONPAY_SYMBOL_MOVE_MILLIS)) }
            move.animateTo(1f, tween(MOONPAY_SYMBOL_MOVE_MILLIS, easing = FastOutSlowInEasing))
        }
        subtitleAlpha.animateTo(1f, tween(MOONPAY_SUBTITLE_FADE_MILLIS))
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .clickable(onClick = onClick)
            .padding(pagePadding),
    ) {
        // distance from the centre to the symbol's resting place at the right edge
        val centreOffsetPx = with(LocalDensity.current) { ((maxWidth - symbolSize) / 2).toPx() }

        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(end = symbolSize + 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = stringResource(R.string.moonpay_promo_title),
                color = textColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.graphicsLayer { alpha = titleAlpha.value },
                style = TextStyle(
                    fontFamily = IBMPlexSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    lineHeight = 18.sp,
                ),
            )
            Text(
                text = stringResource(R.string.moonpay_promo_subtitle),
                color = textColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.graphicsLayer { alpha = subtitleAlpha.value },
                style = TextStyle(
                    fontFamily = IBMPlexSans,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    lineHeight = 15.sp,
                ),
            )
        }

        Image(
            painter = painterResource(
                if (darkMode) R.drawable.moonpay_symbol_wht else R.drawable.moonpay_symbol_blk
            ),
            contentDescription = stringResource(R.string.powered_by_moonpay),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(symbolSize)
                .graphicsLayer {
                    alpha = symbolAlpha.value
                    rotationZ = rotation.value
                    translationX = -centreOffsetPx * (1f - move.value)
                },
        )
    }
}

@Preview(widthDp = 200, heightDp = 140, backgroundColor = 0xFF2A2560, showBackground = true)
@Composable
private fun MoonPayViewPreview() {
    MoonPayView(darkMode = true, onClick = {})
}
