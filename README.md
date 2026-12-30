# Sweep

A Tinder-style cleanup app for the photos, videos, and audio on your phone.
Swipe left to toss, right to keep. Nothing gets removed until you review the
pile and confirm, and even then it goes to a recycle bin you can restore from.
Native Android, Kotlin + Jetpack Compose.

## Opening it in Android Studio

1. Unzip the folder somewhere.
2. In Android Studio: **File > Open**, pick the `Sweep` folder.
3. Let it sync. The Gradle wrapper JAR isn't bundled, so Android Studio sets the
   wrapper up on first sync (Gradle 8.9, listed in
   `gradle/wrapper/gradle-wrapper.properties`).
4. If it offers to upgrade AGP or Gradle to match your Studio version, accept it.
5. Run on a device or emulator (API 26+).

### If the sync fights you

Version drift between the pinned tooling here and your Studio install is the
usual culprit. Reliable fallback:

1. **New Project > Empty Activity (Compose)**, package `com.sweep.app`, minSdk 26.
2. Replace the generated `app/src/main/java/com/sweep/app/` with this project's.
3. Copy this project's `AndroidManifest.xml` and `res/` over.
4. Copy the `dependencies { }` block from this `app/build.gradle.kts` into yours.
5. Sync and run.

## Exporting an APK

- Debug: **Build > Build App Bundle(s) / APK(s) > Build APK(s)**.
- Signed release: **Build > Generate Signed App Bundle / APK**, pick APK, create
  or select a keystore, choose the `release` build type.

## What's inside

Modes:
- **Photos** (default): tap a card for full screen.
- **Videos**: autoplay and loop while the card is up; control bar handles
  play/pause and 10-second skips.
- **Audio**: doesn't autoplay; hit play in the control bar.

Sorting through them:
- **Swipe or tap**: fling the card, or use the round Toss / Keep buttons.
- **Grid view** (grid icon, top right): a thumbnail grid where you tap to
  multi-select and toss a whole group at once — handy for burst shots.
- **Share** (icon on the photo): send the current file to any app first.
- **Undo**: the middle button, or the "Undo" on the pill that slides in up top
  after each toss and clears itself after a couple seconds.
- **Sort & filter** (the tune icon): sort newest, oldest, largest, or smallest
  first; filter by date added (past week / month / year, or over a year old) and
  by size on device (over 1 / 10 / 100 MB). Handy for hunting down big old files.
- **On-card info**: file size and date, plus an "X of Y" counter and a progress
  bar. The next photo preloads underneath so swiping stays smooth.

Seeing your progress:
- **Your stats**: a running tally of files tossed and space cleared, plus what's
  sitting in the bin right now. Lives on the phone; restoring a file takes it
  back off the count. Reset any time.

Getting rid of them safely:
- **Toss pile**: swipe-left files stage here first. Review, drop any you changed
  your mind about, then send the batch off. Shows the space you'll free up.
- **Recently Tossed** (the recycle bin): tossing moves files to Android's system
  trash, not oblivion. The bin is saved on the phone and survives closing the
  app — items stay until you restore them or delete them for good. A **"Delete
  all now"** button at the top clears the bin and reclaims the space. (Android 10
  and below has no system trash, so there it's a permanent delete, with a warning.)

Other screens:
- **Google Photos**: a full walkthrough — download a batch (or your whole
  library via Google Takeout) to swipe here, plus how to delete from the cloud.
  Sweep only touches local files; no app can delete your Google Photos cloud
  copies, so cloud cleanup happens in the Google Photos app itself.
- **Setup guide**: step-by-step for full file access, with a jump-to-settings
  button.
- **Settings**: light/dark (dark uses #121212), replay the intro, open the guide.

## Things worth knowing

- On Android 11+, tossing and deleting both trigger **Android's own confirmation
  dialog** for the batch. That's the OS, not a bug.
- The bin is Sweep's own saved list, so it persists across restarts and only
  clears when you restore or permanently delete items.
- If you granted **only selected** files (Android 13+/14), Sweep sees just those.
  Use the setup guide to switch to "Allow all".
- Tossing removes the **local** copy only. If a photo is also in Google Photos,
  the cloud copy stays (and can sync back down) — clear it in the Google Photos
  app. See the in-app Google Photos screen for the full how-to.
- No Android SDK was available where this was written, so the code is carefully
  reviewed but not compile-tested. Anything the compiler flags will almost
  certainly be a version-drift import, not logic.

## Tech

Kotlin 2.0.21, AGP 8.5.2, Compose BOM 2024.09.00, Media3/ExoPlayer 1.4.1,
Coil 2.7.0. minSdk 26, target/compileSdk 34.
