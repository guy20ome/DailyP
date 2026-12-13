# DailyP

A tiny Android app that gives you a **new wallpaper every morning**, pulled from anywhere on the web. It downloads a random photo from [Picsum](https://picsum.photos) (free random images from Unsplash) at 7:00 AM each day and sets it as both your home-screen and lock-screen wallpaper.

## How it works

- `DailyWallpaperScheduler` enqueues a `WorkManager` periodic job (every 24 h) whose first run is at the next 7:00 AM. WorkManager keeps the schedule across reboots.
- `WallpaperWorker` downloads a random image at your screen resolution (with a cache-busting parameter so every run fetches a different photo) and applies it with `WallpaperManager`.
- The app needs `INTERNET` and `SET_WALLPAPER` permissions, both declared in the manifest.
- There is one button to fetch a new wallpaper immediately.

## Build and install

1. Open this repository in **Android Studio** (or run `./gradlew assembleDebug` with JDK 17+).
2. Build the APK: `Build > Build Bundle(s) / APK(s) > Build APK(s)`, or run `./gradlew assembleDebug` — the APK lands in `app/build/outputs/apk/debug/`.
3. Copy the APK to your phone, enable "install from unknown sources" for the file manager/browser, and install it.
4. Open the app once. That's it — every morning at 7:00 you get a new wallpaper.

## Customize

- Change the time: edit `HOUR_OF_DAY` / `MINUTE` in `DailyWallpaperScheduler.kt`.
- Change the image source: edit the URL in `WallpaperWorker.kt` (any direct image URL works, e.g. `https://picsum.photos/seed/picsum/1080/1920` for a fixed daily seed, or a themed source like `https://loremflickr.com/1080/1920/nature`).
