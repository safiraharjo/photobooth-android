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

## Printing to the Canon SELPHY CP1500
The app prints through Android's built-in print system, so the phone needs a print service for
the SELPHY: install **Canon Print Service** from the Play Store (or use Mopria Print Service) and
switch it on under Settings -> Bluetooth & device connection -> Printing. The SELPHY and phone must
be on the same Wi-Fi (or the phone joined to the printer's own network). In the print dialog keep the
paper size on **4x6 in** (as in your first test print) and the paper type on postcard.

Each print is two copies of the strip side by side, centred in the area the CP1500 really prints on its
postcard paper (about 98 x 148 mm, between the tear-off perforations), with a hairline of white paper between
the strips: cut along that line for two strips. Each photo is 38 x 46 mm in a black border.

## Tweaks: app/src/main/java/com/photobooth/vintage/Config.kt
Shots per strip, countdown length, black & white vs faded colour, mirrored selfies,
copies per print, cut-line width, photo size, border widths, print position.
