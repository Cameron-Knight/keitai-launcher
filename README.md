# Keitai Launcher (CAT S22 Flip + Pixel / GrapheneOS)

A home-screen replacement that makes the S22 feel like a 2000s docomo FOMA phone. It has a standby screen with a big clock, a 3×4 main menu you open with the centre key, numbered sub-menus, and keypad shortcuts everywhere.
The phone's UI stays in English. Only the outer screen is in Japanese.

No libraries. It uses plain Android views, which keeps RAM use low on Android Go.

## Build and install

1. Open this folder in **Android Studio** (any recent version). Let it sync; it will download Gradle 8.14.3 and AGP 8.5.2.
2. Turn on USB debugging on the S22: Settings → About phone → tap *Build number* 7 times, then Settings → System → Developer options → USB debugging.
3. Plug it in and press **Run**. You can also run `Build → Build APK(s)` and then `adb install app-debug.apk`.
4. Press the Home key and choose **Keitai → Always**. If it doesn't ask, go to Settings → Apps → Default apps → Home app.

## Keys

**Standby screen**

| Key | Does |
|---|---|
| Centre / OK | Main menu |
| ↑ | Mail (SMS app) |
| ↓ | Phonebook |
| ← | Call log |
| → | Camera |
| 0–9, *, # | Opens the dialer with that digit typed in |
| Left soft key | Mail |
| Right soft key | Contacts |

**Main menu**: arrows move the orange cursor, OK opens the item, and a number key jumps straight to that item, just like a FOMA menu.

```
 1 Mail      2 Web       3 Camera
 4 Phonebook 5 Data BOX  6 Music
 7 LifeKit   8 Tools     9 Settings
 * Apps      0 Call Log  # Alarm
```

The full app list is tucked behind `*` on purpose, so getting to an app takes an extra step.

**Sub-menus**: keys 1–9 and 0 jump to the matching row.

## Menu colours

Settings → *Menu Color* cycles through **Silver White**, **Navy Blue** (the default) and **Turquoise**, based on the docomo colourways.

## The outer screen (Japanese)

The outer screen always shows Japanese, whatever the system language is:

```
 ▼▮▮▮▮   圏外        ▭▭▭
        20:51
     11月29日(日)
      マナーモード
```

It shows the time, the date with a kanji weekday (Sunday in red, Saturday in blue), and a status line. The status line shows one of: マナーモード (manner mode, when silent or vibrate), 充電中 (charging), ライト点灯中 (light on), 電池残量わずか (battery low), or 電池 NN% (battery level).

**Important caveat:** CAT doesn't document how apps can use the 1.44" outer panel. The launcher draws on it through Android's standard secondary-display API (`Presentation`). This works only if the S22 exposes the panel to Android.

To check on your phone, go to **Menu → 9 Settings → Outer Screen Check**. That screen:
- lists every display Android exposes, and says FOUND or NOT FOUND for the outer screen
- shows a live preview of the Japanese outer screen
- shows the key code of any key you press, so you can remap keys if a soft key doesn't respond

If it says NOT FOUND, CAT's firmware is drawing the outer screen itself. No normal app can replace it then, and changing it would need root or firmware work.

## On a touch phone (Pixel 8 / GrapheneOS)

The same APK works here and adjusts itself to the phone:
- **Standby:** a bigger clock. Swipe up or tap **MENU** to open the menu. The right soft key becomes **Dial**.
- **Menu:** you tap the icons. On a tall screen the 3×4 grid keeps the same shape as on the flip phone and sits in the middle of the screen.
- **Lock screen clock:** whenever you lock the phone, the Japanese idle screen goes up over the lock screen (the same face as the S22's outer screen, scaled up). Tap it to get the normal PIN or fingerprint prompt. Alarms and incoming calls still show on top of it. The clock drifts slightly every minute so the OLED doesn't burn in.
  - It's on by default on phones without an outer screen. Turn it on or off in **Menu → 9 Settings → Lock Screen Clock**.
  - It can't replace the Always-on Display (screen fully off). No app can.
  - It only works while Keitai is your Home app.

## Customising

- Menu items, labels, colours and sub-menus: `Menus.java`
- What each item opens: `Actions.java`
- Standby key shortcuts: `MainActivity.onKeyDown`
- Outer-screen text and layout: `OuterScreenView.java`
- Theme colours: `Palette.java`

If a soft key does nothing on your unit, open Outer Screen Check, press the key, note the code it shows, and add it to `KeitaiActivity.dispatchKeyEvent`.
