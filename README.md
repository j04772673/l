# REALWORLD (Phase 1)

Real-world GPS game for Android. Phase 1 = map, live GPS, speed/distance, vehicle choice, saved trips.

## Get an APK
No Android SDK is needed locally. Push this folder to a GitHub repo (branch `main`).
GitHub Actions builds `app-debug.apk`: Actions tab -> latest run -> Artifacts -> REALWORLD-debug-apk.
Copy it to your phone and install (allow "install unknown apps").

## Or build in Android Studio
Open the folder, let Gradle sync, press Run. Needs JDK 17.

## Map
Uses MapLibre with free OpenFreeMap tiles. No API key required. See docs/KNOWN-GAPS.md.

## Testing on a phone (Phase 1 checklist)
1. Open app, tap Quick Start, read the location explanation, allow location.
2. Map shows your blue dot. Walk around: distance, speed and the teal route line update.
3. Pause/Resume works. Finish -> Save. Trip appears on Home and Profile.
4. Lock the screen for a minute while recording; notification stays; distance keeps counting.
5. Delete a trip from Profile.
