package com.fundial

import android.content.Context
import android.provider.Settings
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.edit

/** Keuzes van de gebruiker; elke wijziging wordt meteen bewaard en ververst het scherm. */
class AppSettings(context: Context) {
    private val sp = context.getSharedPreferences("fundial", Context.MODE_PRIVATE)

    private val systemTones =
        Settings.System.getInt(context.contentResolver, Settings.System.DTMF_TONE_WHEN_DIALING, 1) == 1

    private val _layout = mutableStateOf(sp.getString("layout", DialLayouts.DEFAULT_ID)!!)
    var layoutId: String
        get() = _layout.value
        set(v) { _layout.value = v; sp.edit { putString("layout", v) } }

    private val _theme = mutableStateOf(
        ThemeChoice.entries.firstOrNull { it.name == sp.getString("theme", null) } ?: ThemeChoice.ONEUI
    )
    var theme: ThemeChoice
        get() = _theme.value
        set(v) { _theme.value = v; sp.edit { putString("theme", v.name) } }

    private val _letters = mutableStateOf(sp.getBoolean("letters", true))
    var letters: Boolean
        get() = _letters.value
        set(v) { _letters.value = v; sp.edit { putBoolean("letters", v) } }

    private val _tones = mutableStateOf(sp.getBoolean("tones", systemTones))
    var tones: Boolean
        get() = _tones.value
        set(v) { _tones.value = v; sp.edit { putBoolean("tones", v) } }

    private val _haptics = mutableStateOf(sp.getBoolean("haptics", true))
    var haptics: Boolean
        get() = _haptics.value
        set(v) { _haptics.value = v; sp.edit { putBoolean("haptics", v) } }

    var lastNumber: String?
        get() = sp.getString("last", null)
        set(v) = sp.edit { putString("last", v) }
}
