# DailyP

A tiny Android app that gives you a **new wallpaper every morning**, pulled from anywhere on the web. It downloads a random photo from [Picsum](https://picsum.photos) (free random images from Unsplash) at 7:00 AM each day and sets it as both your home-screen and lock-screen wallpaper.

## How it works

- `DailyWallpaperScheduler` enqueues a unique one-time `WorkManager` job delayed until the next scheduled time (default 7:00 AM, configurable in the app). After each run the worker schedules the following day's job, so every run is re-aligned to the wall-clock time rather than drifting by fixed 24 h intervals. WorkManager keeps the schedule across reboots.
- `WallpaperWorker` picks a random photo via the [Picsum list API](https://picsum.photos/v2/list), downloads it at your screen resolution, validates it, applies it to both home and lock screen with `WallpaperManager`, and stores the image URL and the photographer's name. Network errors are retried; invalid images are not saved.
- The app needs `INTERNET` and `SET_WALLPAPER` permissions, both declared in the manifest.
- The main screen uses the current wallpaper image as its own background, shows the photographer's name ("Photo by …") and the source of the current wallpaper, a button to fetch a new one immediately, and a **Settings** button that opens a screen with a time picker to change the daily refresh time (saved to SharedPreferences and re-scheduled immediately).

## Build and install

1. Open this repository in **Android Studio** (or run `./gradlew assembleDebug` with JDK 17+).
2. Build the APK: `Build > Build Bundle(s) / APK(s) > Build APK(s)`, or run `./gradlew assembleDebug` — the APK lands in `app/build/outputs/apk/debug/`.
3. Copy the APK to your phone, enable "install from unknown sources" for the file manager/browser, and install it.
4. Open the app once. That's it — every morning at 7:00 you get a new wallpaper.

## Customize

- Change the default time in code: edit the defaults in `Prefs.kt` (`refreshHour` / `refreshMinute`).
- Change the image source: edit `fetchRandomPhotoInfo()` and the download URL in `WallpaperWorker.kt`. The app currently picks a random entry from the Picsum list API and downloads it by id (`https://picsum.photos/id/{id}/{width}/{height}`). The photographer name comes from the Picsum metadata, so a different image source would need its own metadata lookup.
