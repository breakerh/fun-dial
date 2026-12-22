package com.fundial

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.Bundle
import android.provider.CallLog
import android.provider.ContactsContract
import android.telecom.TelecomManager
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {

    private lateinit var settings: AppSettings
    private val number = mutableStateOf("")
    private var pendingCall: String? = null
    private var toneGenerator: ToneGenerator? = null

    private val callPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val n = pendingCall ?: return@registerForActivityResult
        pendingCall = null
        if (granted) placeCall(n) else openInPhoneApp(n)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        settings = AppSettings(this)
        savedInstanceState?.getString("number")?.let { number.value = it }
        handleIntent(intent)

        setContent {
            val dark = isSystemInDarkTheme()
            val context = LocalContext.current
            val style = remember(settings.theme, dark) { dialStyle(settings.theme, dark, context) }
            var showSettings by rememberSaveable { mutableStateOf(false) }

            LaunchedEffect(style.isLight) {
                val bars = if (style.isLight) {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
            }

            MaterialTheme(colorScheme = style.colorScheme) {
                Surface(color = style.background, contentColor = style.content) {
                    if (showSettings) {
                        SettingsScreen(settings, style, onBack = { showSettings = false })
                    } else {
                        DialerScreen(
                            number = number.value,
                            onNumberChange = { number.value = it },
                            settings = settings,
                            style = style,
                            onKeyFeedback = ::feedback,
                            onCall = ::onCallPressed,
                            onVoicemail = ::callVoicemail,
                            onContacts = ::openContacts,
                            onRecents = ::openRecents,
                            onOpenSettings = { showSettings = true },
                        )
                    }
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("number", number.value)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    override fun onDestroy() {
        toneGenerator?.release()
        toneGenerator = null
        super.onDestroy()
    }

    /** Een tel:-link of "nummer invoeren" van een andere app: nummer alvast invullen. */
    private fun handleIntent(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == "tel") number.value = cleanNumber(Uri.decode(data.schemeSpecificPart.orEmpty()))
    }

    // ---- Feedback ----

    private fun feedback(c: Char) {
        if (settings.haptics) window.decorView.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        if (settings.tones) playTone(c)
    }

    private fun playTone(c: Char) {
        val audio = getSystemService(AudioManager::class.java)
        if (audio?.ringerMode != AudioManager.RINGER_MODE_NORMAL) return // stil of trillen: geen tonen
        val tone = when (c) {
            in '0'..'9' -> ToneGenerator.TONE_DTMF_0 + (c - '0')
            '*' -> ToneGenerator.TONE_DTMF_S
            '#' -> ToneGenerator.TONE_DTMF_P
            else -> return
        }
        val gen = toneGenerator ?: try {
            ToneGenerator(AudioManager.STREAM_DTMF, 70).also { toneGenerator = it }
        } catch (_: RuntimeException) {
            return
        }
        gen.startTone(tone, 120)
    }

    // ---- Bellen ----

    private fun onCallPressed() {
        val n = number.value
        if (n.isBlank()) {
            // Zoals de gewone app: lege belknop vult het laatst gekozen nummer in.
            settings.lastNumber?.let { number.value = it }
            return
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
            placeCall(n)
        } else {
            pendingCall = n
            callPermission.launch(Manifest.permission.CALL_PHONE)
        }
    }

    private fun placeCall(n: String) {
        if (startTelecomCall(Uri.fromParts("tel", n, null))) {
            settings.lastNumber = n
            number.value = ""
        } else {
            openInPhoneApp(n)
        }
    }

    /**
     * Geeft het gesprek direct aan het belsysteem van Android (simkaart, Samsung-gespreksscherm).
     * Een gewone ACTION_CALL laat Android vragen welke app moet bellen zodra er ook een
     * VoIP-app als 3CX is geïnstalleerd; placeCall slaat die keuze over.
     */
    private fun startTelecomCall(uri: Uri): Boolean {
        val telecom = getSystemService(TelecomManager::class.java) ?: return false
        return try {
            telecom.placeCall(uri, Bundle())
            true
        } catch (_: SecurityException) {
            false
        }
    }

    private fun callVoicemail() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            toast("Geef eerst toestemming om te bellen (tik op de belknop)")
            return
        }
        if (!startTelecomCall(Uri.fromParts("voicemail", "", null))) toast("Geen voicemail ingesteld")
    }

    private fun phoneAppPackage(): String? = getSystemService(TelecomManager::class.java)?.defaultDialerPackage

    /** Zonder beltoestemming: het nummer doorgeven aan de gewone Telefoon-app. */
    private fun openInPhoneApp(n: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", n, null))
        phoneAppPackage()?.let { intent.setPackage(it) }
        safeStart(intent)
    }

    // ---- Naar de gewone apps ----

    private fun openContacts() {
        safeStart(Intent(Intent.ACTION_VIEW, ContactsContract.Contacts.CONTENT_URI))
    }

    private fun openRecents() {
        val intent = Intent(Intent.ACTION_VIEW).setType(CallLog.Calls.CONTENT_TYPE)
        phoneAppPackage()?.let { intent.setPackage(it) }
        if (!safeStart(intent, quiet = true)) {
            // Terugvaller: gewoon de Telefoon-app openen.
            phoneAppPackage()?.let { pkg -> packageManager.getLaunchIntentForPackage(pkg)?.let { safeStart(it) } }
        }
    }

    private fun safeStart(intent: Intent, quiet: Boolean = false): Boolean = try {
        startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        if (!quiet) toast("Geen app gevonden om dit te openen")
        false
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
