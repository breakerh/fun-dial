package com.fundial

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt

val KeyLetters = mapOf(
    '0' to "+", '2' to "ABC", '3' to "DEF", '4' to "GHI", '5' to "JKL",
    '6' to "MNO", '7' to "PQRS", '8' to "TUV", '9' to "WXYZ",
)

private class Geometry(val cx: Float, val cy: Float, val width: Float, val height: Float, val discR: Float)

private fun geometry(layout: DialLayout, disc: Boolean): Geometry {
    val half = layout.keySize / 2
    val minX = layout.keys.minOf { it.x } - half
    val maxX = layout.keys.maxOf { it.x } + half
    val minY = layout.keys.minOf { it.y } - half
    val maxY = layout.keys.maxOf { it.y } + half
    val cx = (minX + maxX) / 2
    val cy = (minY + maxY) / 2
    if (!disc) return Geometry(cx, cy, maxX - minX, maxY - minY, 0f)
    val r = layout.keys.maxOf { hypot(abs(it.x - cx) + half, abs(it.y - cy) + half) } * 1.1f
    return Geometry(cx, cy, 2 * r, 2 * r, r)
}

/**
 * Tekent een layout zo groot als past (tot style.maxKey per toets), gecentreerd.
 * preview = alleen tonen, voor de kiezer.
 */
@Composable
fun DialPad(
    layout: DialLayout,
    style: DialStyle,
    modifier: Modifier = Modifier,
    preview: Boolean = false,
    showLetters: Boolean = false,
    onKey: (Char) -> Unit = {},
    longPressKeys: Set<Char> = emptySet(),
    onLongKey: (Char) -> Unit = {},
) {
    val showDisc = style.disc != null
    val g = remember(layout, showDisc) { geometry(layout, showDisc) }
    BoxWithConstraints(modifier) {
        val density = LocalDensity.current
        val w = constraints.maxWidth.toFloat()
        val h = constraints.maxHeight.toFloat()
        var scale = min(w / g.width, h / g.height)
        if (!preview) scale = min(scale, with(density) { style.maxKey.toPx() } / layout.keySize)
        val keyPx = layout.keySize * scale

        if (style.disc != null) {
            val discPx = g.discR * scale
            val dotsR = if (style.skin != null) discPx * 0.92f else discPx
            val dots = remember(dotsR) {
                val discPx = dotsR
                val step = (discPx / 22f).coerceAtLeast(3f)
                buildList {
                    var y = -discPx
                    while (y <= discPx) {
                        var x = -discPx
                        while (x <= discPx) {
                            if (x * x + y * y < (discPx - step) * (discPx - step)) add(Offset(x, y))
                            x += step
                        }
                        y += step
                    }
                }
            }
            Canvas(Modifier.fillMaxSize()) {
                if (style.skin != null) {
                    drawSkinDisc(style.skin, discPx, dots)
                    return@Canvas
                }
                drawCircle(style.disc, discPx, center)
                style.discDots?.let { dotColor ->
                    drawPoints(
                        dots.map { it + center }, PointMode.Points, dotColor,
                        strokeWidth = (discPx / 90f).coerceAtLeast(1f), cap = StrokeCap.Round,
                    )
                }
            }
        }

        for (k in layout.keys) {
            val left = w / 2 + (k.x - g.cx) * scale - keyPx / 2
            val top = h / 2 + (k.y - g.cy) * scale - keyPx / 2
            DialKey(
                label = k.digit,
                keyPx = keyPx,
                style = style,
                preview = preview,
                showLetters = showLetters,
                onClick = { onKey(k.digit) },
                onLongClick = if (k.digit in longPressKeys) ({ onLongKey(k.digit) }) else null,
                modifier = Modifier.offset { IntOffset(left.roundToInt(), top.roundToInt()) },
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DialKey(
    label: Char,
    keyPx: Float,
    style: DialStyle,
    modifier: Modifier = Modifier,
    preview: Boolean = false,
    showLetters: Boolean = false,
    onClick: () -> Unit = {},
    onLongClick: (() -> Unit)? = null,
) {
    if (style.skin != null) {
        SkinKey(label, keyPx, style.skin, modifier, preview, showLetters, onClick, onLongClick)
        return
    }
    val density = LocalDensity.current
    val keyDp = with(density) { keyPx.toDp() }
    val digitSp = with(density) { (keyPx * style.digitScale).toSp() }
    val letterSp = with(density) { (keyPx * 0.15f).toSp() }
    val letters = KeyLetters[label]
    // Ook toetsen zonder letters (1, *, #) houden die regel vrij, zodat alle cijfers op één hoogte staan.
    val withLetters = showLetters && !preview && keyDp >= 44.dp && label in '0'..'9'

    // In de kiezer krijgen toetsen zonder vlak toch een lichte achtergrond, anders zie je de vorm niet.
    val fill = if (preview && style.keyFill.alpha == 0f) style.colorScheme.surfaceContainerHigh else style.keyFill

    var m = modifier.size(keyDp).clip(style.keyShape).background(fill, style.keyShape)
    style.keyBorder?.let { border ->
        m = m.border(with(density) { (keyPx * 0.035f).coerceAtLeast(1f).toDp() }, border, style.keyShape)
    }
    if (!preview) m = m.combinedClickable(onClick = onClick, onLongClick = onLongClick)

    Box(m, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label.toString(),
                color = style.digitColor,
                fontSize = digitSp,
                lineHeight = digitSp * 1.05f,
                fontFamily = style.fontFamily,
                fontWeight = style.digitWeight,
            )
            if (withLetters) {
                Text(
                    text = letters ?: " ",
                    color = style.letterColor,
                    fontSize = letterSp,
                    lineHeight = letterSp * 1.1f,
                    fontFamily = style.fontFamily,
                    letterSpacing = letterSp * 0.08f,
                )
            }
        }
    }
}
