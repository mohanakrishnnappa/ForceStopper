# Force Stopper

Native Android app that force-stops the apps you pick, using an AccessibilityService
to press "Force stop" and "OK" on the system App info screen.

## Get the APK (no Android Studio needed)

1. Create a new GitHub repository and upload everything in this folder (keep the `.github` folder).
2. Open the **Actions** tab, then **Build APK**, then the latest run (or click "Run workflow").
3. Download the **ForceStopper-apk** artifact at the bottom, unzip it, and install `app-debug.apk`.

Or with Android Studio: open this folder, then Build, then Build APK(s).

## Use

1. Open the app, tap **Enable accessibility service**, then Continue, then turn on **Force Stopper**.
   If the switch is greyed out: phone Settings, Apps, Force Stopper, three-dot menu, **Allow restricted settings**.
2. Tick the apps, tap **Force stop selected**. It opens each App info screen and taps the buttons itself.

## Notes

- Button matching uses the English label "Force stop". Set the phone to English if it does not click.
- Apps that are not running (greyed-out button) are skipped.
- Each step times out after 8 seconds and moves to the next app.
