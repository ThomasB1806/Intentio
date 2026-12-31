# Intentio

Intentio is an Android app built with Kotlin, Jetpack Compose, and Room. This guide explains how to install a debug build or a signed release build on a physical Android device.

## Requirements

- Android Studio with the Android SDK and a compatible JDK. Android Studio's bundled JBR is sufficient.
- The Android SDK platform required by the project (API 37) and Android SDK Platform-Tools.
- A physical Android device running Android 13 (API 33) or later.
- A USB data cable for USB installation. A charge-only cable will not work.

Open the project root in Android Studio and let Gradle sync. If Android Studio asks to install a missing SDK component, install it and sync again.

## Install a Debug Build Over USB

1. On the phone, open **Settings > About phone** and tap **Build number** seven times. Confirm the prompt to enable developer options. The exact menu names can vary by manufacturer.
2. Open **Settings > System > Developer options** and enable **USB debugging**.
3. Connect the unlocked phone to the computer with a USB data cable. If the phone asks what to do with the USB connection, choose a data-capable mode. File transfer is not required for ADB.
4. Accept the phone's prompt to allow USB debugging from this computer. Only authorize computers you trust.
5. In Android Studio, select the phone from the device menu and press **Run**. Android Studio builds, installs, and launches the debug app.

Alternatively, build and install from a terminal at the project root:

```sh
./gradlew :app:installDebug
```

On Windows, use `gradlew.bat :app:installDebug`. To build the APK without installing it, run `./gradlew :app:assembleDebug` (or `gradlew.bat :app:assembleDebug`). The debug APK is created at `app/build/outputs/apk/debug/app-debug.apk`.

If using ADB directly, check that the phone is listed as `device` (not `unauthorized`):

```sh
adb devices
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

If `adb` is not on `PATH`, run it from the Android SDK's `platform-tools` directory or use Android Studio's Run action. To install an APK copied to the phone, open it from the phone's file manager and allow that file manager to install unknown apps if Android asks. Prefer USB/ADB when available.

## Build and Install a Signed Release APK

A release APK must be signed before Android will install it. The project's release build enables optimization, but the project does not contain a release signing configuration. Create and protect a signing key, then use Android Studio's signing wizard:

1. In Android Studio, choose **Build > Generate Signed Bundle / APK**.
2. Select **APK** to install directly on a device, then continue.
3. Choose **Create new** to make a keystore, or select an existing keystore. Store the keystore and its passwords somewhere secure and backed up. Do not commit them to Git or share them. Losing the key can prevent you from updating this installed app.
4. Select the `release` build variant, choose the signature versions offered by Android Studio, and finish the wizard.
5. Use the wizard's **Locate** link or its output path to find the signed APK. Connect and authorize the phone as described above, then install the APK:

```sh
adb install -r /path/to/your/signed-release.apk
```

You can also copy the signed APK to the phone and open it there. Keep using the same signing key for future updates, and increase `versionCode` in `app/build.gradle.kts` before publishing a new version. If Android reports a signature mismatch, the installed app was signed with a different key; uninstalling it may erase its local data.

Choose **Android App Bundle (AAB)** in the signing wizard only when preparing a Play Store upload. An AAB is not directly installable by tapping it on a phone; use a signed APK for direct device installation.

## Run Tests Before Release

Run JVM unit tests with:

```sh
./gradlew :app:testDebugUnitTest
```

Connected Android tests require a running emulator or an authorized device with USB debugging enabled:

```sh
./gradlew :app:connectedDebugAndroidTest
```

On Windows, use `gradlew.bat` in place of `./gradlew`.