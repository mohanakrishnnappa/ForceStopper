# Force Stopper

Native Android app that force-stops the apps you pick, using an AccessibilityService
to press "Force stop" and "OK" on the system App info screen.

## Get the APK (no Android Studio needed)

1. Create a new GitHub repository and upload everything in this folder (keep the `.github` folder).
2. Open the **Actions** tab, then **Build APK**, then the latest run (or click "Run workflow").
3. Download the **ForceStopper-apk** artifact at the bottom, unzip it, and install `app-debug.apk`.

Or with Android Studio: open this folder, then Build, then Build APK(s).

## Use

1. Open the app. On **Home**, tap the red **Service is OFF** chip, then Continue, then turn on **Force Stopper**.
   If the switch is greyed out: phone Settings, Apps, Force Stopper, three-dot menu, **Allow restricted settings**.
2. The big hexagon shows how many running apps will be killed. Tap **KILL** (bottom right).
   It opens each App info screen and taps the buttons itself.

### Home screen

- **Filter icon (top right)**: choose *User apps*, *System apps* or both. Only the chosen kinds are
  counted, listed and killed. Choose both to kill system apps too (asks for confirmation).
- **App manager**: every app. Protected apps have a *Protected* badge. Tap an app (or its shield) to protect it.

**Settings** has the theme (light by default) and the accent color (green by default).
- **White-list**: only protected apps. Tap the shield to remove protection (asks first).
- **Running apps**: the running apps for the current filter. Protected ones are greyed out and skipped.

Protected apps are never killed.

## Notes

- Button matching uses the English label "Force stop". Set the phone to English if it does not click.
- Apps that are not running (greyed-out button) are skipped.
- Each step times out after 8 seconds and moves to the next app.
