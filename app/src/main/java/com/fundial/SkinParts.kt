package com.fundial

import androidx.compose.ui.res.stringResource
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** De behuizing: kunststof met een zachte glans linksboven. */
fun Modifier.skinBody(skin: Skin): Modifier = this
    .background(Brush.verticalGradient(listOf(skin.bodyTop, skin.bodyBottom)))
    .drawBehind {
        val c = Offset(size.width * 0.25f, size.height * 0.10f)
        val r = size.width * 0.95f
        drawCircle(Brush.radialGradient(listOf(skin.bodyShine, Color.Transparent), c, r), r, c)
    }

/** Metalen ring met een gestippeld frontje, zoals de drukknoptoestellen uit de jaren 60. */
fun DrawScope.drawSkinDisc(skin: Skin, r: Float, dots: List<Offset>) {
    val c = center
    drawCircle(Color.Black.copy(alpha = 0.30f), r * 1.01f, c + Offset(0f, r * 0.035f))
    drawCircle(
        Brush.sweepGradient(
            listOf(skin.ringLight, skin.ringDark, skin.ringLight, skin.ringDark, skin.ringLight), c,
        ),
        r, c,
    )
    val inner = r * 0.92f
    drawCircle(Brush.radialGradient(listOf(skin.plate, skin.plateDark), c, inner), inner, c)
    drawPoints(
        dots.map { it + c }, PointMode.Points, skin.plateDots,
        strokeWidth = (r / 90f).coerceAtLeast(1f), cap = StrokeCap.Round,
    )
    drawCircle(Color.Black.copy(alpha = 0.35f), inner, c, style = Stroke(r * 0.025f))
}

/** Een toets die uit het toestel steekt en bij indrukken echt inzakt. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SkinKey(
    label: Char,
    keyPx: Float,
    skin: Skin,
    modifier: Modifier = Modifier,
    preview: Boolean = false,
    showLetters: Boolean = false,
    onClick: () -> Unit = {},
    onLongClick: (() -> Unit)? = null,
) {
    val density = LocalDensity.current
    val keyDp = with(density) { keyPx.toDp() }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 1f else 0f, tween(50), label = "press")
    val depth = keyPx * 0.08f
    val digitSp = with(density) { (keyPx * 0.40f).toSp() }
    val letterSp = with(density) { (keyPx * 0.14f).toSp() }
    val withLetters = showLetters && !preview && keyDp >= 44.dp && label in '0'..'9'

    var m = modifier.size(keyDp).drawBehind {
        val w = size.width
        val faceH = size.height - depth
        val r = CornerRadius(w * 0.18f)
        val y = depth * press
        // Schaduw op het toestel, kleiner als de toets ingedrukt is.
        drawRoundRect(
            Color.Black.copy(alpha = 0.35f * (1f - 0.6f * press)),
            topLeft = Offset(-w * 0.02f, depth * 1.5f), size = Size(w * 1.04f, faceH), cornerRadius = r,
        )
        // Zijkant van de toets.
        drawRoundRect(skin.keyEdge, topLeft = Offset(0f, depth), size = Size(w, faceH), cornerRadius = r)
        // Bovenkant.
        drawRoundRect(
            Brush.verticalGradient(listOf(skin.keyFace, skin.keyFaceDark), startY = y, endY = y + faceH),
            topLeft = Offset(0f, y), size = Size(w, faceH), cornerRadius = r,
        )
        // Glimrandje bovenaan.
        drawRoundRect(
            Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.7f), Color.Transparent), startY = y, endY = y + faceH * 0.5f,
            ),
            topLeft = Offset(0f, y), size = Size(w, faceH), cornerRadius = r,
            style = Stroke(width = (w * 0.03f).coerceAtLeast(1f)),
        )
    }
    if (!preview) {
        m = m.combinedClickable(
            interactionSource = interaction, indication = null,
            onClick = onClick, onLongClick = onLongClick,
        )
    }

    Box(m, contentAlignment = Alignment.Center) {
        Column(
            Modifier.graphicsLayer { translationY = depth * press - depth / 2 },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                label.toString(), color = skin.keyText, fontSize = digitSp, lineHeight = digitSp * 1.05f,
                fontWeight = FontWeight.SemiBold,
            )
            if (withLetters) {
                Text(
                    KeyLetters[label] ?: " ", color = skin.keyLetter, fontSize = letterSp,
                    lineHeight = letterSp * 1.1f, letterSpacing = letterSp * 0.08f,
                )
            }
        }
    }
}

/** Het nummerkaartje achter een plastic venster, in typemachineletters. */
@Composable
fun NumberCard(text: String, fontSize: TextUnit, skin: Skin, modifier: Modifier = Modifier) {
    Box(
        modifier.drawBehind {
            val r = CornerRadius(size.height * 0.16f)
            drawRoundRect(skin.cardFrame, cornerRadius = r)
            val inset = size.height * 0.08f
            val paperSize = Size(size.width - 2 * inset, size.height - 2 * inset)
            drawRoundRect(skin.cardPaper, Offset(inset, inset), paperSize, CornerRadius(size.height * 0.09f))
            // Gedrukte lijn onder de kop van het kaartje.
            val lineY = size.height * 0.34f
            drawLine(skin.cardCaption.copy(alpha = 0.6f), Offset(inset * 2.5f, lineY), Offset(size.width - inset * 2.5f, lineY), 1.5f)
            // Glans van het plastic venster.
            drawRoundRect(
                Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.45f), Color.Transparent, Color.White.copy(alpha = 0.12f)),
                    start = Offset.Zero, end = Offset(size.width, size.height),
                ),
                Offset(inset, inset), paperSize, CornerRadius(size.height * 0.09f),
            )
        },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            stringResource(R.string.card_caption), color = skin.cardCaption, fontSize = 9.sp, letterSpacing = 3.sp,
            fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 7.dp),
        )
        Text(
            text, color = skin.cardInk, fontSize = fontSize, maxLines = 1,
            fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 14.dp, start = 12.dp, end = 12.dp),
        )
    }
}

/** Hoorn op de haak. Indrukken tilt hem op; loslaten belt. */
@Composable
fun Handset(skin: Skin, onCall: () -> Unit, modifier: Modifier = Modifier) {
    val callLabel = stringResource(R.string.call)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val lift by animateFloatAsState(if (pressed) 1f else 0f, spring(dampingRatio = 0.55f), label = "lift")

    Canvas(
        modifier
            .semantics { contentDescription = callLabel }
            .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onCall),
    ) {
        val w = size.width
        val h = size.height
        // Haak met twee uitsteeksels.
        drawRoundRect(skin.cradle, Offset(w * 0.04f, h * 0.56f), Size(w * 0.92f, h * 0.44f), CornerRadius(h * 0.18f))
        drawRoundRect(skin.cradle, Offset(w * 0.12f, h * 0.40f), Size(w * 0.13f, h * 0.30f), CornerRadius(h * 0.07f))
        drawRoundRect(skin.cradle, Offset(w * 0.75f, h * 0.40f), Size(w * 0.13f, h * 0.30f), CornerRadius(h * 0.07f))
        drawRoundRect(
            Color.White.copy(alpha = 0.10f), Offset(w * 0.08f, h * 0.60f), Size(w * 0.84f, h * 0.06f), CornerRadius(h * 0.03f),
        )

        translate(top = -lift * h * 0.30f) {
            rotate(-7f * lift, pivot = Offset(w * 0.5f, h * 0.45f)) {
                // Schaduw van de hoorn.
                drawRoundRect(
                    Color.Black.copy(alpha = 0.25f + 0.1f * lift),
                    Offset(w * 0.03f, h * (0.36f + 0.1f * lift)), Size(w * 0.94f, h * 0.40f), CornerRadius(h * 0.2f),
                )
                val body = Brush.verticalGradient(listOf(skin.handsetShine, skin.handset), startY = 0f, endY = h * 0.75f)
                // Oor- en spreekschelp.
                drawRoundRect(body, Offset(0f, h * 0.26f), Size(w * 0.30f, h * 0.44f), CornerRadius(h * 0.18f))
                drawRoundRect(body, Offset(w * 0.70f, h * 0.26f), Size(w * 0.30f, h * 0.44f), CornerRadius(h * 0.18f))
                // Handgreep.
                drawRoundRect(body, Offset(w * 0.13f, h * 0.04f), Size(w * 0.74f, h * 0.30f), CornerRadius(h * 0.15f))
                // Glans.
                drawRoundRect(
                    Color.White.copy(alpha = 0.28f), Offset(w * 0.20f, h * 0.08f), Size(w * 0.60f, h * 0.06f), CornerRadius(h * 0.03f),
                )
            }
        }
    }
}
