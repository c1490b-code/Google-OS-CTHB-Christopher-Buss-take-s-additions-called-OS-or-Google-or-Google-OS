# OpenHome

OpenHome is an Android-first, native home-screen launcher and an initial step toward a broader, independently branded operating-system project. It is an Android app, not a replacement Android system image: install it on Android, then choose it as the device's Home app. It is not a browser-based desktop.

The starter provides:

- A native home screen that lists and launches apps installed on the device.
- Shortcuts to Google services, opening their official apps when available and official web destinations otherwise.
- A handoff to the device's configured system assistant, plus local app search.
- A conventional Android APK build in Android Studio.

## Build and install

1. Open this directory in Android Studio with Android SDK 35 installed.
2. Build the `app` debug variant.
3. Install the generated APK on an Android device (Android 8.0/API 26 or newer).
4. Press Home and select **OpenHome** as the default Home app. To switch back, choose another Home app in Android Settings.

Every push to `main` that changes the Android app or build files also runs the Android APK workflow. Download `openhome-android-debug-apk` from that workflow run's **Artifacts** section to get an installable debug APK. This debug build is for testing and is not a Play Store release.

The launcher is not a privileged system app. The assistant button opens the assistant configured by Android; it does not ship a proprietary AI model or promise that an assistant is installed.

## Scope and compatibility

Android apps cannot replace iOS, Windows, macOS, or Linux, and one OS image cannot safely boot on every device. A bootable Android-based OS requires device-specific kernel, bootloader, firmware, and hardware support. This project starts with an installable Android launcher so it can run on existing Android devices without unlocking or flashing them.

Google, Android, Chromebook, and related product names belong to their respective owners. OpenHome is independent and is not affiliated with or endorsed by Google. Google apps, proprietary Google OS source, Google account data, and Google OS update feeds are not included. Service links lead to official destinations; app availability and updates remain controlled by their publishers.

## Next platform milestone

A bootable AOSP-derived image should be a separate, explicitly device-targeted milestone. It needs a supported reference device or emulator target, an AOSP build environment, and separate review of licensing, security updates, and device-specific flashing instructions. Desktop and Apple support would require separate native ports and cannot be delivered by this Android launcher.
