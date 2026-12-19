# Liquid Glass Launcher

An installable Android launcher concept for the Vivo Y33s / Android 13. It provides an iOS-inspired Home Screen, app library, glass dock, and a custom Settings interface.

## Glass rendering

The interface is drawn with native Android `Canvas` on hardware-accelerated views. Each glass panel samples the wallpaper pixels behind it and applies a subtle native bitmap-mesh warp for refraction, then layers alpha transmission, specular reflections, double edge highlights, and fine surface grain. It does **not** use CSS or a CSS blur filter.

This is a native refraction-style rendering of liquid glass, not a physical glass display layer or a full optical simulation of every live app surface.

## Platform boundary

This is a launcher app, not a replacement Android operating system. It can replace the Home Screen after you choose it as the default Home app. Its Settings screen links to Android's real Wi-Fi, Bluetooth, display, sound, notification, and security screens. A regular app cannot replace Vivo's firmware, lock screen, notification shade, or the system Settings app. That would require a device-specific custom ROM and bootloader-level work.

## Build an APK

The repository includes a GitHub Actions workflow at `.github/workflows/build-apk.yml`.

1. Extract this project ZIP. The files inside (`settings.gradle`, `app/`, `.github/`, and so on) must be placed at the **root** of your GitHub repository. Do not leave them inside an extra `LiquidGlassOS/` folder, or GitHub will not detect the workflow.
2. Commit and push the project to the repository's `main` or `master` branch.
3. Open the repository's **Actions** tab. The workflow named **Build Liquid Glass APK** runs automatically after the push. You can also choose **Run workflow**.
4. Open the completed run and download the `liquid-glass-debug-apk` artifact. Inside it is `app-debug.apk`.
5. Install the APK on your Vivo Y33s. Allow installation from the browser or file manager when Android prompts you.

## Set it as your Home app

1. Press the phone's Home button after installation.
2. Select **Liquid Glass** and choose **Always**. Alternatively, use Android Settings → Apps → Default apps → Home app.
3. To return to the Vivo launcher, change the Default Home app back to the Vivo/System launcher.

## Target

- Minimum Android: 8.0 (API 26)
- Target SDK: 35
- Java 17
- No third-party libraries, account access, root, or special permissions.
