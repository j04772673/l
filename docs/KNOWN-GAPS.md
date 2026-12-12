# Known gaps (Phase 1)

- NOT YET COMPILED OR RUN. Written without an Android SDK. First CI build may need small fixes.
- Missions, custom areas, route planner, points, levels, achievements, garage upgrades: Phases 2-3. The Missions tab is a placeholder with no fake buttons.
- Past trips show stats only; no route replay map yet (points are saved in the database).
- Trips interrupted by a crash or force-close stay unfinished in the database and are hidden. Cleanup is not written yet.
- Map tiles need internet. Offline tile download is Phase 4.
- Free OpenFreeMap tiles have no SLA; check their terms before a public release.
- Units are MPH/miles only for now.
- Live route is kept in memory; very long trips (many hours) may get heavy.
- Background location when the app is closed is not requested; recording runs as a foreground service with a notification.
- Battery use not tested.
