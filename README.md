# DailyP

A tiny Android app that gives you a **new wallpaper every morning**, pulled from the web. It downloads a random photo at 7:00 AM each day and sets it as both your home-screen and lock-screen wallpaper. Two image sources are supported, selectable in Settings: [Picsum](https://picsum.photos) (random photos, photographer name only) and the [Unsplash API](https://unsplash.com/developers) (photographer name and location when provided).

## How it works

- `DailyWallpaperScheduler` enqueues a unique one-time `WorkManager` job delayed until the next scheduled time (default 7:00 AM, configurable in the app). After each run the worker schedules the following day's job, so every run is re-aligned to the wall-clock time rather than drifting by fixed 24 h intervals. WorkManager keeps the schedule across reboots.
- `WallpaperWorker` fetches a random photo from the source selected in Settings — the [Picsum list API](https://picsum.photos/v2/list) or the Unsplash `/photos/random` endpoint — downloads it at your screen resolution, validates it, applies it to both home and lock screen with `WallpaperManager`, and stores the image URL, the photographer's name, and (for Unsplash) the photo's location when provided. Network errors are retried; invalid images and rejected API keys are not.
- The app needs `INTERNET` and `SET_WALLPAPER` permissions, both declared in the manifest.
- The main screen shows the current wallpaper as a full-screen, center-cropped background and adapts text, button, and scrim colors to the wallpaper's average luminance for readability. It shows the photographer's name ("Photo by …"), the photo's location (Unsplash source only, when provided), and the source of the current wallpaper, plus a button to fetch a new one immediately. The **Settings** button opens a screen to change the daily refresh time and the image source (saved to SharedPreferences and re-scheduled immediately).

## Build and install

1. Open this repository in **Android Studio** (or run `./gradlew assembleDebug` with JDK 17+).
2. Build the APK: `Build > Build Bundle(s) / APK(s) > Build APK(s)`, or run `./gradlew assembleDebug` — the APK lands in `app/build/outputs/apk/debug/`.
3. Copy the APK to your phone, enable "install from unknown sources" for the file manager/browser, and install it.
4. Open the app once. That's it — every morning at 7:00 you get a new wallpaper.

## Image sources

- **Picsum** (default): no account or key needed. Shows the photographer's name; Picsum provides no location.
- **Unsplash**: shows the photographer's name and the location when Unsplash provides one. Requires a free Access Key — create an app at [unsplash.com/developers](https://unsplash.com/developers), then in the app go to **Settings**, select **Unsplash**, and paste the Access Key. The key is stored only on the device (SharedPreferences) and is never committed to this repository. Free-tier rate limits apply (about 50 requests/hour), which is ample for a once-daily refresh.

## Customize

- Change the default time in code: edit the defaults in `Prefs.kt` (`refreshHour` / `refreshMinute`).
- Change the image source: pick Picsum or Unsplash in **Settings**, or edit `fetchPicsumPhoto()` / `fetchUnsplashPhoto()` in `WallpaperWorker.kt` to change how each source is queried. Picsum downloads by id (`https://picsum.photos/id/{id}/{width}/{height}`); Unsplash uses the `urls.raw` image URL resized to the screen via Imgix parameters.
