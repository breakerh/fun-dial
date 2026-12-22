# Fun Dial

An Android dial pad with the 18 push-button layouts Bell Labs tested around 1960, before the keypad we know today became the standard. Pick a circle, a cross, a diagonal or a triangle, and make real calls with it.

The idea came from a comment on a Reddit post about why phone keys are numbered the other way around from a calculator: phones start with 1-2-3 at the top, calculators with 7-8-9.

<p>
  <img src="docs/screenshots/bakelite.png" width="24%" alt="Black bakelite style with a horseshoe layout">
  <img src="docs/screenshots/office.png" width="24%" alt="Beige office phone style with the standard layout">
  <img src="docs/screenshots/red.png" width="24%" alt="Red plastic style with a ring layout and 0 in the middle">
  <img src="docs/screenshots/retro.png" width="24%" alt="Retro 1960 style with a diagonal layout">
</p>

## Features

- **18 layouts** in six groups, with the study's marks for faster keying (\*), fewer errors (†) and preference (‡).
- **Six styles:** Material You, One UI look, Retro 1960, black bakelite, beige office phone and red plastic. The last three have 3D keys, a metal ring, a number card and a handset as the call button.
- **Real calls** through Android's own phone system, with your normal in-call screen.
- **Key tones, vibration and letters** under the digits, each of which you can turn off.
- **Seven languages:** see below.
- **Long press:** 0 for +, 1 for voicemail, the number to paste, backspace to clear.

<p>
  <img src="docs/screenshots/oneui.png" width="24%" alt="One UI style">
  <img src="docs/screenshots/system.png" width="24%" alt="Material You style with a triangle layout">
  <img src="docs/screenshots/layouts.png" width="30%" alt="The layout picker with all 18 layouts">
</p>

The screenshots are rendered from the app's code; fonts and colours differ a little per phone.

## Languages

The app follows your phone's language:

- English
- Dutch (Nederlands)
- German (Deutsch)
- French (Français)
- Spanish (Español)
- Italian (Italiano)
- Portuguese (Português)

Any other language falls back to English. Spotted a clumsy translation? The texts are in [`app/src/main/res`](app/src/main/res), in one `strings.xml` per language, and corrections are welcome.

## Install

1. Download the APK from the [latest release](https://github.com/breakerh/fun-dial/releases/latest).
2. Open it on your phone and allow installing from this source.
3. Optional: put Fun Dial in your dock in place of the Phone icon.

Needs Android 8.0 or newer. Tested on a Samsung Galaxy S25.

## Good to know

- Fun Dial replaces the dial pad, not your phone app. Incoming calls, the in-call screen, contacts and call history stay with the apps you already have.
- Phone numbers you tap in other apps will usually still open your default phone app.
- The only permission it asks for is making calls. Without it, the number is handed to your normal phone app. The app has no internet permission.

## Build

You need JDK 17 or newer and the Android SDK with platform 37.

```bash
./gradlew :app:assembleDebug
```

The layouts are plain data in [`DialLayouts.kt`](app/src/main/java/com/fundial/DialLayouts.kt), and the styles are in [`DialStyle.kt`](app/src/main/java/com/fundial/DialStyle.kt), so adding your own is a small change.

## License

[MIT](LICENSE). Not affiliated with Bell Labs, Samsung or Google.
