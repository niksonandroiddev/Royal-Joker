# Project Brief

## Project

- Project name: Joker's Jewels: Classic Slot
- App label: `Joker's Jewels: Classic Slot` (`strings.xml` `app_name`); `settings.gradle.kts` `rootProject.name` = `Joker's Jewels Classic Slot`
- Namespace: `com.lilyxgame.c`
- Application ID: `com.monopoly.dream.idle.king` (changed independently before the Zeus parity pass; namespace remains `com.lilyxgame.c`)
- Release keystore committed: `com.lilyxgame.c.jks`
- Core: Jetpack Compose match-3 / jewel-collection game plus implemented gray launch/WebView subsystem
- Platform: Android, Kotlin, Jetpack Compose, Navigation-Compose, Koin DI
- Min/Target SDK: 24 / 36
- Application class: `com.lilyxgame.c.JewelsApp`; single activity `com.lilyxgame.c.MainActivity` (`singleTask`, `screenOrientation="portrait"`)
- `app/google-services.json` is PRESENT and matches the active applicationId `com.monopoly.dream.idle.king`; both debug and release `processGoogleServices` tasks are GREEN.
- Manifest includes the gray network/notification/camera/AD_ID permissions, FileProvider and external-handler queries.
- Firebase Remote Config, OneSignal, AppsFlyer, DataStore and AndroidX Browser are wired; advertising id and install referrer remain code-based binders with no replacement dependencies.
- Gray launch video asset: `app/src/main/res/raw/jok.mp4` (confirmed by user 2026-07-31)
- Launch logo: `app/src/main/res/drawable/logo_classic_jewels.png`

## Current phase

- Phase: exact active-Zeus provider/AppsFlyer/POST parity complete; campaign-referrer validation requires a genuine attributed Play install
- Active goal: verify the backend/WebView decision using a non-organic Play Install Referrer rather than an ADB-updated install
- Next command: manually wake/unlock the phone and test a genuine attributed Play install while filtering `POST_TRACE` and `WEB_TRACE`

## Notes

- This project fully supersedes the previous active target (`Royal Joker` / `com.gaimstudio.knigh` / `com.vizta.wef`) and, before that, `Joker and Fruits` and `com.raventurn.realcoa`. All memory content for those targets has been replaced.
- ARCHITECTURE CHANGE vs. every prior target: this app is **Jetpack Compose + Navigation-Compose**, not XML/ViewBinding + Navigation Fragment. Gray entry and WebView must be built as Compose destinations in `navigation/AppNavHost.kt`, not as fragments in a `nav_graph.xml`. Any CLAUDE.md or historical memory text that assumes fragments is stale for this bundle.
- Gray subsystem status: COMPLETE with Zeus Slots Win behavioral parity, including the one-time migration out of a legacy stuck terminal-fallback state; see `gray-profile.md` and `decision-log.md`.
- Confirmed gray runtime values so far: Remote Config key `je`, launch video `app/src/main/res/raw/jok.mp4`, OneSignal App ID `2045d31d-7bf8-4ff0-85f5-fe47a7794cf3`.
- Runtime tracing verified the Zeus-aligned app saves a WebView target and keeps terminal fallback false after POST. The current ADB-installed test returns an organic Play referrer, so it cannot validate campaign/referrer routing. An earlier attributed referrer run reached POST 200 and then WebView 403. Visible UI proof remains unavailable because the connected MIUI device stays asleep during ADB capture.
