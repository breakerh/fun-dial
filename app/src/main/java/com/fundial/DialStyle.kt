package com.fundial

import android.content.Context
import android.os.Build
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class ThemeChoice(val title: String, val description: String) {
    SYSTEM("Systeem (Material You)", "Volgt de kleuren van je achtergrond en de donkere modus"),
    ONEUI("One UI", "Lijkt op de Samsung Telefoon-app"),
    RETRO("Retro 1960", "Zoals de tekeningen uit het Bell Labs-onderzoek"),
    BAKELITE("Zwart bakeliet", "Glanzend zwart toestel uit de jaren 50–60"),
    OFFICE("Beige kantoortoestel", "Het drukknoptoestel uit de jaren 70"),
    COLOR("Rood plastic", "Gekleurd toestel uit de jaren 70"),
}

/** Materiaal en kleur van een "echte" oude telefoon. */
data class Skin(
    val bodyTop: Color, val bodyBottom: Color, val bodyShine: Color,
    val keyFace: Color, val keyFaceDark: Color, val keyEdge: Color, val keyText: Color, val keyLetter: Color,
    val ringLight: Color, val ringDark: Color, val plate: Color, val plateDark: Color, val plateDots: Color,
    val cardPaper: Color, val cardInk: Color, val cardFrame: Color, val cardCaption: Color,
    val handset: Color, val handsetShine: Color, val cradle: Color,
)

data class DialStyle(
    val colorScheme: ColorScheme,
    val isLight: Boolean,
    val background: Color,
    val content: Color,
    val subtle: Color,
    val keyFill: Color,
    val keyBorder: Color?,
    val keyShape: Shape,
    val digitColor: Color,
    val letterColor: Color,
    val fontFamily: FontFamily,
    val digitWeight: FontWeight,
    val digitScale: Float,
    val callColor: Color,
    val onCall: Color,
    val callShape: Shape,
    val disc: Color?,
    val discDots: Color?,
    val maxKey: Dp,
    val skin: Skin? = null,
)

private val CallGreen = Color(0xFF3DBB5C)

fun dialStyle(choice: ThemeChoice, dark: Boolean, context: Context): DialStyle = when (choice) {
    ThemeChoice.SYSTEM -> {
        val cs = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
                if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            dark -> darkColorScheme()
            else -> lightColorScheme()
        }
        DialStyle(
            colorScheme = cs, isLight = !dark,
            background = cs.surface, content = cs.onSurface, subtle = cs.onSurfaceVariant,
            keyFill = cs.surfaceContainerHigh, keyBorder = null, keyShape = CircleShape,
            digitColor = cs.onSurface, letterColor = cs.onSurfaceVariant,
            fontFamily = FontFamily.Default, digitWeight = FontWeight.Normal, digitScale = 0.40f,
            callColor = CallGreen, onCall = Color.White, callShape = RoundedCornerShape(50),
            disc = null, discDots = null, maxKey = 84.dp,
        )
    }
    ThemeChoice.ONEUI -> {
        val bg = if (dark) Color(0xFF000000) else Color(0xFFFCFCFC)
        val fg = if (dark) Color(0xFFFAFAFA) else Color(0xFF111111)
        val subtle = if (dark) Color(0xFF8E8E8E) else Color(0xFF7A7A7A)
        val cs = (if (dark) darkColorScheme() else lightColorScheme()).copy(
            primary = if (dark) Color(0xFF8AB4FF) else Color(0xFF3E6FE0),
            background = bg, surface = bg, onSurface = fg, onBackground = fg,
            onSurfaceVariant = subtle,
            surfaceContainerHigh = if (dark) Color(0xFF1C1C1E) else Color(0xFFF0F0F2),
        )
        DialStyle(
            colorScheme = cs, isLight = !dark,
            background = bg, content = fg, subtle = subtle,
            keyFill = Color.Transparent, keyBorder = null, keyShape = CircleShape,
            digitColor = fg, letterColor = subtle,
            fontFamily = FontFamily.Default, digitWeight = FontWeight.Light, digitScale = 0.46f,
            callColor = CallGreen, onCall = Color.White, callShape = CircleShape,
            disc = null, discDots = null, maxKey = 92.dp,
        )
    }
    ThemeChoice.RETRO -> {
        val ink = Color(0xFF1E1E1E)
        val paper = Color(0xFFEDE6D6)
        val cs = lightColorScheme(
            primary = ink, onPrimary = paper,
            background = paper, surface = paper, onSurface = ink, onBackground = ink,
            onSurfaceVariant = Color(0xFF5C574C), outline = ink, outlineVariant = Color(0xFFB9B1A0),
            surfaceContainerHigh = Color(0xFFE2DACA),
        )
        DialStyle(
            colorScheme = cs, isLight = true,
            background = paper, content = ink, subtle = Color(0xFF5C574C),
            keyFill = Color(0xFFFBF8F0), keyBorder = ink, keyShape = RoundedCornerShape(12),
            digitColor = ink, letterColor = Color(0xFF5C574C),
            fontFamily = FontFamily.Monospace, digitWeight = FontWeight.Bold, digitScale = 0.48f,
            callColor = ink, onCall = paper, callShape = RoundedCornerShape(14),
            disc = Color(0xFFD3CCBC), discDots = Color(0xFFB4AB98), maxKey = 72.dp,
        )
    }
    ThemeChoice.BAKELITE -> skinStyle(
        dark = true, page = Color(0xFF121212), text = Color(0xFFEDE6D6), subtle = Color(0xFF9C9486),
        accent = Color(0xFFE3C98A),
        skin = Skin(
            bodyTop = Color(0xFF2B2B2D), bodyBottom = Color(0xFF0E0E0F), bodyShine = Color.White.copy(alpha = 0.10f),
            keyFace = Color(0xFFF4ECD8), keyFaceDark = Color(0xFFDCD2BA), keyEdge = Color(0xFFA99F88),
            keyText = Color(0xFF1A1A1A), keyLetter = Color(0xFF6B6252),
            ringLight = Color(0xFFF2F2F2), ringDark = Color(0xFF7E8187),
            plate = Color(0xFF2A2A2C), plateDark = Color(0xFF151516), plateDots = Color(0xFF3C3C3F),
            cardPaper = Color(0xFFF4EEDC), cardInk = Color(0xFF1E1E1E), cardFrame = Color(0xFF050505),
            cardCaption = Color(0xFF9A3B2E),
            handset = Color(0xFF151516), handsetShine = Color(0xFF55555B), cradle = Color(0xFF2A2A2D),
        ),
    )
    ThemeChoice.OFFICE -> skinStyle(
        dark = false, page = Color(0xFFE4DAC4), text = Color(0xFF2E2A22), subtle = Color(0xFF6D6555),
        accent = Color(0xFF7A5C2E),
        skin = Skin(
            bodyTop = Color(0xFFE6DCC4), bodyBottom = Color(0xFFC6B898), bodyShine = Color.White.copy(alpha = 0.35f),
            keyFace = Color(0xFFF3F0E8), keyFaceDark = Color(0xFFD9D4C8), keyEdge = Color(0xFF9F988A),
            keyText = Color(0xFF3A3A3A), keyLetter = Color(0xFF7A7468),
            ringLight = Color(0xFFEDEDEA), ringDark = Color(0xFF96948E),
            plate = Color(0xFFBDB096), plateDark = Color(0xFFA2947A), plateDots = Color(0xFFA69878),
            cardPaper = Color(0xFFFBF8EE), cardInk = Color(0xFF222222), cardFrame = Color(0xFF8E8168),
            cardCaption = Color(0xFF2F4F7F),
            handset = Color(0xFFD3C6A8), handsetShine = Color(0xFFF0E8D4), cradle = Color(0xFFA2937A),
        ),
    )
    ThemeChoice.COLOR -> skinStyle(
        dark = true, page = Color(0xFF3A0F0C), text = Color(0xFFFFF3E8), subtle = Color(0xFFF3C9BF),
        accent = Color(0xFFFFB4A8),
        skin = Skin(
            bodyTop = Color(0xFFD8392F), bodyBottom = Color(0xFFA31F17), bodyShine = Color.White.copy(alpha = 0.22f),
            keyFace = Color(0xFFFFFFFF), keyFaceDark = Color(0xFFE6E3DE), keyEdge = Color(0xFFB5ACA2),
            keyText = Color(0xFF2A2A2A), keyLetter = Color(0xFF7C7268),
            ringLight = Color(0xFFF6F6F6), ringDark = Color(0xFF9A9DA3),
            plate = Color(0xFFB92A21), plateDark = Color(0xFF8A1B14), plateDots = Color(0xFFA2241C),
            cardPaper = Color(0xFFFFF9EC), cardInk = Color(0xFF1E1E1E), cardFrame = Color(0xFF6E140F),
            cardCaption = Color(0xFFB3261E),
            handset = Color(0xFFC9302A), handsetShine = Color(0xFFEE6A5F), cradle = Color(0xFF7E1611),
        ),
    )
}

/** Gemeenschappelijke basis voor de telefoon-stijlen; het toestel zelf tekent SkinParts.kt. */
private fun skinStyle(dark: Boolean, page: Color, text: Color, subtle: Color, accent: Color, skin: Skin): DialStyle {
    val base = if (dark) darkColorScheme() else lightColorScheme()
    val cs = base.copy(
        primary = accent, background = page, surface = page, onSurface = text, onBackground = text,
        onSurfaceVariant = subtle, outlineVariant = subtle.copy(alpha = 0.5f),
        surfaceContainerHigh = skin.keyFace,
    )
    return DialStyle(
        colorScheme = cs, isLight = !dark,
        background = page, content = text, subtle = subtle,
        keyFill = skin.keyFace, keyBorder = null, keyShape = RoundedCornerShape(18),
        digitColor = skin.keyText, letterColor = skin.keyLetter,
        fontFamily = FontFamily.Default, digitWeight = FontWeight.SemiBold, digitScale = 0.42f,
        callColor = skin.handset, onCall = text, callShape = RoundedCornerShape(50),
        disc = skin.plate, discDots = skin.plateDots, maxKey = 76.dp,
        skin = skin,
    )
}
