# Current initial-page policy — 2026-10-06

Only pending main-WebView main-frame HTTP 403 causes a new permanent local fallback. Connection errors and all other HTTP/POST errors do not cause this cutoff. There is no elapsed-time acceptance or local-game transition. Capture the exact full URI immediately before the initial loadUrl, including saved-target reopen. Main onPageFinished must match latest started and live URLs, be HTTPS with a nonblank host and no user-info, and differ from the initial full URL string. Accept/reveal immediately once; equal/no-finish loads can remain hidden indefinitely. Changed URL does not prove successful HTTP status.

After acceptance, save the accepted final onPageFinished URL for the next launch, including reopened targets. The original initial load URL is only this session’s comparison baseline. On cutoff latch synchronously, cancel any in-flight POST coroutine, attempt saved-target removal and fallback persistence, then navigate locally once. IOException permits session-only fallback. Existing persisted fallback flags are not reset. Retain independent OAuth popup delays and provider/socket timeouts. See reference/WEBVIEW_RUNTIME_CONTRACT.md. This policy supersedes older gate instructions and historical verification below. Source updated; the existing requirement for a different full URL still applies to saved-target reopen. Builds, lint, automated tests and device/live checks were intentionally not run at the owner's request. No new logs, SDKs or game changes.

# Project Brief

## Project

- Project name: Joker's Jewels: Classic Slot
- App label: `Joker's Jewels: Classic Slot` (`strings.xml` `app_name`); `settings.gradle.kts` `rootProject.name` = `Joker's Jewels Classic Slot`
- Namespace: `com.lilyxgame.c`
- Application ID: `com.lilyxgame.c` (confirmed from the active app Gradle configuration 2026-08-13)
- Release keystore committed: `com.lilyxgame.c.jks`
- Core: Jetpack Compose match-3 / jewel-collection game plus implemented gray launch/WebView subsystem
- Platform: Android, Kotlin, Jetpack Compose, Navigation-Compose, Koin DI
- Min/Target SDK: 24 / 36
- Application class: `com.lilyxgame.c.JewelsApp`; single activity `com.lilyxgame.c.MainActivity` (`singleTask`, `screenOrientation="portrait"`)
- `app/google-services.json`, the Google Services plugin and Firebase Remote Config are removed; the protected direct HTTPS target is reconstructed only inside the launch decision path.
- Manifest includes the gray network/notification/camera/AD_ID permissions, FileProvider and external-handler queries.
- OneSignal, AppsFlyer, DataStore and AndroidX Browser are wired; advertising id and install referrer remain code-based binders. OneSignal retains its transitive FCM transport, but no Remote Config dependency or runtime target fetch exists.
- Gray launch video asset: `app/src/main/res/raw/jok.mp4` (confirmed by user 2026-07-31)
- Launch logo: `app/src/main/res/drawable/logo_classic_jewels.png`

## Current phase

- Phase: Google popup completion and WebView landscape repair implemented and debug-built; app-owned logs and code comments remain removed
- Active goal: optional owner-run Google callback/rotation verification against the replacement host without app-owned trace logs
- Next command: `/gray-audit` live runtime only after explicit authorization for attribution-identifier egress

## Notes

- This project fully supersedes the previous active target (`Royal Joker` / `com.gaimstudio.knigh` / `com.vizta.wef`) and, before that, `Joker and Fruits` and `com.raventurn.realcoa`. All memory content for those targets has been replaced.
- ARCHITECTURE CHANGE vs. every prior target: this app is **Jetpack Compose + Navigation-Compose**, not XML/ViewBinding + Navigation Fragment. Gray entry and WebView must be built as Compose destinations in `navigation/AppNavHost.kt`, not as fragments in a `nav_graph.xml`. Any CLAUDE.md or historical memory text that assumes fragments is stale for this bundle.
- Gray subsystem status: COMPLETE with active JokerDiamondsWin direct-target, redirect, WebView and acceptance-gate parity; see `gray-profile.md` and `decision-log.md`.
- Confirmed gray runtime values: protected direct target (redacted), launch video `app/src/main/res/raw/jok.mp4`, and the encoded OneSignal/Appsflyer configuration.
- Runtime tracing verified the Zeus-aligned app saves a WebView target and keeps terminal fallback false after POST. The current ADB-installed test returns an organic Play referrer, so it cannot validate campaign/referrer routing. An earlier attributed referrer run reached POST 200 and then WebView 403. Visible UI proof remains unavailable because the connected MIUI device stays asleep during ADB capture.
