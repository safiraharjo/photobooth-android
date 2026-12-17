# Photobooth (Android)

Vintage photobooth app (3 portrait photos per 2x6" strip) for a OnePlus 5T (OxygenOS 9.0.4 = Android 9). Works on Android 8.0+.

**Flow:** START -> 3-2-1 countdown -> white "flash" + photo (x3) -> black-bordered photo strip
saved to Gallery (Pictures/Photobooth) -> REDO or PRINT -> back to START.
The screen stays on while the app is open.

## Get the APK (no installs needed): GitHub builds it for you

1. Make a free account at github.com and create a new empty repository (private is fine).
2. Upload everything in this folder to it. Make sure the hidden `.github` folder goes up too
   (easiest is `git add . && git commit -m init && git push`).
3. Open the repo's **Actions** tab -> **Build APK** -> wait ~4 minutes for the green tick.
   (If it didn't start by itself: Run workflow.)
4. Open the finished run, download the **photobooth-apk** artifact, unzip it -> `app-debug.apk`.
5. Send it to the phone (cable, Drive, email...), tap it, and allow "install unknown apps" if asked.

### Updating to a newer build
Replace the files in your repo with the new ones (upload the whole unzipped folder, including `app`),
wait for the green tick in Actions, and download the artifact from the **latest** run.
The version number is shown at the bottom of the start screen so you can confirm you're on the new one.
If the phone says "App not installed", uninstall the old Photobooth first (your gallery photos are safe).
This is only needed once: from v2.0 on, every build is signed with the same key, so updates install over each other.

### Or build on your own computer
Install Android Studio (or JDK 17 + Gradle 8.9 + the Android SDK), open this folder, and run
`gradle assembleDebug`. The APK ends up in `app/build/outputs/apk/debug/app-debug.apk`.

## Printing to the Canon SELPHY
The app prints through Android's built-in print system, so the phone needs a print service for
the SELPHY: install **Canon Print Service** from the Play Store (or use Mopria Print Service) and
switch it on under Settings -> Bluetooth & device connection -> Printing. The SELPHY and phone must
be on the same Wi-Fi (or the phone joined to the printer's own network). The first time, pick the
SELPHY and the postcard / 4x6 paper size in the print dialog, then tap the print button.

Each print is two copies of the strip side by side, filling one 4x6" SELPHY postcard exactly;
cut along the thin white line down the middle for two 2x6" strips.

The strip carries a small caption in its bottom-right border (text, size and colour are in Config.kt).

## Tweaks: app/src/main/java/com/photobooth/vintage/Config.kt
Shots per strip, countdown length, black & white vs faded colour, mirrored selfies,
two-up printing, strip size / border width.
