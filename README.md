# DailyP

A tiny Android app that gives you a **new wallpaper every morning**, pulled from anywhere on the web. It downloads a random photo from [Picsum](https://picsum.photos) (free random images from Unsplash) at 7:00 AM each day and sets it as both your home-screen and lock-screen wallpaper.

## How it works

- `DailyWallpaperScheduler` enqueues a unique one-time `WorkManager` job delayed until the next scheduled time (default 7:00 AM, configurable in the app). After each run the worker schedules the following day's job, so every run is re-aligned to the wall-clock time rather than drifting by fixed 24 h intervals. WorkManager keeps the schedule across reboots.
- `WallpaperWorker` downloads a random image at your screen resolution (with a cache-busting parameter so every run fetches a different photo), validates it, applies it to both home and lock screen with `WallpaperManager`, and stores the image URL as the current wallpaper source. Network errors are retried; invalid images are not saved.
- The app needs `INTERNET` and `SET_WALLPAPER` permissions, both declared in the manifest.
- The main screen uses the current wallpaper image as its own background, shows the source of the current wallpaper, a button to fetch a new one immediately, and a **Settings** button that opens a screen with a time picker to change the daily refresh time (saved to SharedPreferences and re-scheduled immediately).

## Build and install

1. Open this repository in **Android Studio** (or run `./gradlew assembleDebug` with JDK 17+).
2. Build the APK: `Build > Build Bundle(s) / APK(s) > Build APK(s)`, or run `./gradlew assembleDebug` — the APK lands in `app/build/outputs/apk/debug/`.
3. Copy the APK to your phone, enable "install from unknown sources" for the file manager/browser, and install it.
4. Open the app once. That's it — every morning at 7:00 you get a new wallpaper.

## Customize

- Change the default time in code: edit the defaults in `Prefs.kt` (`refreshHour` / `refreshMinute`).
- Change the image source: edit the URL in `WallpaperWorker.kt` (any direct image URL works, e.g. `https://picsum.photos/seed/picsum/1080/1920` for a fixed daily seed, or a themed source like `https://loremflickr.com/1080/1920/nature`).
