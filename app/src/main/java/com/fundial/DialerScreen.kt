package com.fundial

import androidx.compose.ui.res.stringResource
import android.content.ClipboardManager
import android.content.Context
import android.telephony.PhoneNumberUtils
import android.telephony.TelephonyManager
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val allowedChars = "0123456789*#+,;".toSet()

fun cleanNumber(raw: String) = raw.filter { it in allowedChars }

private fun countryIso(context: Context): String {
    val tm = context.getSystemService(TelephonyManager::class.java)
    val net = tm?.networkCountryIso.orEmpty()
    return (net.ifEmpty { Locale.getDefault().country }).uppercase(Locale.ROOT)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DialerScreen(
    number: String,
    onNumberChange: (String) -> Unit,
    settings: AppSettings,
    style: DialStyle,
    onKeyFeedback: (Char) -> Unit,
    onCall: () -> Unit,
    onVoicemail: () -> Unit,
    onContacts: () -> Unit,
    onRecents: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val context = LocalContext.current
    val iso = remember { countryIso(context) }
    val layout = DialLayouts.byId(settings.layoutId)

    // Het toetsenblok slaat hertekenen over als het niets nieuws ziet; via deze State lezen
    // de toetsen toch altijd het actuele nummer, anders vervangt elke tik het vorige cijfer.
    val current by rememberUpdatedState(number)
    val change by rememberUpdatedState(onNumberChange)

    fun press(c: Char) {
        onKeyFeedback(c)
        change(current + c)
    }

    fun paste() {
        val clip = context.getSystemService(ClipboardManager::class.java)?.primaryClip ?: return
        if (clip.itemCount == 0) return
        val text = cleanNumber(clip.getItemAt(0).coerceToText(context).toString())
        if (text.isNotEmpty()) change(current + text)
    }

    Column(
        Modifier
            .fillMaxSize()
            .then(if (style.skin != null) Modifier.skinBody(style.skin) else Modifier.background(style.background))
            .systemBarsPadding()
            .padding(horizontal = 12.dp),
    ) {
        // Bovenbalk: snel wisselen van layout, en naar de instellingen.
        Row(
            Modifier.fillMaxWidth().height(56.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { settings.layoutId = DialLayouts.next(layout.id, -1).id }) {
                Icon(DialIcons.ChevronLeft, contentDescription = stringResource(R.string.previous_layout), tint = style.subtle)
            }
            Column(
                Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .clickable(onClick = onOpenSettings)
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    layout.title,
                    color = style.content,
                    fontFamily = style.fontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                )
                Text(
                    stringResource(R.string.group, DialLayouts.groupNames[layout.group - 1]),
                    color = style.subtle,
                    fontFamily = style.fontFamily,
                    fontSize = 12.sp,
                )
            }
            IconButton(onClick = { settings.layoutId = DialLayouts.next(layout.id, 1).id }) {
                Icon(DialIcons.ChevronRight, contentDescription = stringResource(R.string.next_layout), tint = style.subtle)
            }
            IconButton(onClick = onOpenSettings) {
                Icon(DialIcons.More, contentDescription = stringResource(R.string.settings), tint = style.subtle)
            }
        }

        // Het nummer. Lang drukken = plakken, wisknop: tik = één teken, lang = alles.
        Box(
            Modifier
                .fillMaxWidth()
                .height(96.dp)
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                    onLongClick = ::paste,
                ),
            contentAlignment = Alignment.Center,
        ) {
            val shown = remember(number, iso) {
                if (number.isEmpty()) "" else PhoneNumberUtils.formatNumber(number, iso) ?: number
            }
            val size = if (shown.length <= 12) 38f else (38f * 12 / shown.length).coerceAtLeast(20f)
            if (style.skin != null) {
                NumberCard(
                    shown, (size * 0.8f).sp, style.skin,
                    Modifier.padding(horizontal = 52.dp).fillMaxWidth().height(76.dp),
                )
            } else {
                Text(
                    shown,
                    color = style.content,
                    fontFamily = style.fontFamily,
                    fontSize = size.sp,
                    maxLines = 1,
                    overflow = TextOverflow.StartEllipsis,
                    modifier = Modifier.padding(horizontal = 52.dp),
                )
            }
            if (number.isNotEmpty()) {
                Box(
                    Modifier
                        .align(Alignment.CenterEnd)
                        .size(48.dp)
                        .clip(CircleShape)
                        .combinedClickable(
                            onClick = { change(current.dropLast(1)) },
                            onLongClick = { change("") },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(DialIcons.Backspace, contentDescription = stringResource(R.string.delete_digit), tint = style.subtle)
                }
            }
        }

        DialPad(
            layout = layout,
            style = style,
            modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 8.dp),
            showLetters = settings.letters,
            onKey = ::press,
            longPressKeys = setOf('0', '1'),
            onLongKey = { c ->
                when (c) {
                    '0' -> { onKeyFeedback('0'); change(current + '+') }
                    '1' -> onVoicemail()
                }
            },
        )

        // * en # staan niet in de oude layouts, maar heb je wel nodig (bijv. voor *#06#).
        val density = LocalDensity.current
        val symbolPx = with(density) { 60.dp.toPx() }
        Row(
            Modifier.fillMaxWidth().height(100.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DialKey('*', symbolPx, style, onClick = { press('*') })
            if (style.skin != null) {
                Handset(style.skin, onCall, Modifier.size(width = 176.dp, height = 76.dp))
            } else Box(
                Modifier
                    .size(width = 76.dp, height = 76.dp)
                    .clip(style.callShape)
                    .background(style.callColor, style.callShape)
                    .clickable(onClick = onCall),
                contentAlignment = Alignment.Center,
            ) {
                Icon(DialIcons.Call, contentDescription = stringResource(R.string.call), tint = style.onCall, modifier = Modifier.size(34.dp))
            }
            DialKey('#', symbolPx, style, onClick = { press('#') })
        }

        Row(
            Modifier.fillMaxWidth().padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            TextButton(onClick = onContacts) {
                Icon(DialIcons.Person, contentDescription = null, tint = style.subtle)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.contacts), color = style.content, fontFamily = style.fontFamily)
            }
            TextButton(onClick = onRecents) {
                Icon(DialIcons.History, contentDescription = null, tint = style.subtle)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.recents), color = style.content, fontFamily = style.fontFamily)
            }
        }
    }
}
