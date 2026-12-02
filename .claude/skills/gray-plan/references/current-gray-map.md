# Current initial-page policy — 2026-10-06

Only pending main-WebView main-frame HTTP 403 causes a new permanent local fallback. Connection errors and all other HTTP/POST errors do not cause this cutoff. There is no elapsed-time acceptance or local-game transition. Capture the exact full URI immediately before the initial loadUrl, including saved-target reopen. Main onPageFinished must match latest started and live URLs, be HTTPS with a nonblank host and no user-info, and differ from the initial full URL string. Accept/reveal immediately once; equal/no-finish loads can remain hidden indefinitely. Changed URL does not prove successful HTTP status.

After acceptance, save the accepted final onPageFinished URL for the next launch, including reopened targets. The original initial load URL is only this session’s comparison baseline. On cutoff latch synchronously, cancel any in-flight POST coroutine, attempt saved-target removal and fallback persistence, then navigate locally once. IOException permits session-only fallback. Existing persisted fallback flags are not reset. Retain independent OAuth popup delays and provider/socket timeouts. See reference/WEBVIEW_RUNTIME_CONTRACT.md. This policy supersedes older gate instructions and historical verification below. Source updated; the existing requirement for a different full URL still applies to saved-target reopen. Builds, lint, automated tests and device/live checks were intentionally not run at the owner's request. No new logs, SDKs or game changes.

# Current Gray Map

## Overview

IceLuck already contains a working adapted gray subsystem under `com.raventurn.realcoa`. Treat this repo as the current target shape, not as a blank app and not as a direct mirror of `reference/pokie7-gray`.

## Launch chain

- `app/src/main/java/com/raventurn/realcoa/presentation/screen/entry/EntryScreen.kt`
- `app/src/main/java/com/raventurn/realcoa/presentation/screen/entry/EntryViewModel.kt`
- `app/src/main/java/com/raventurn/realcoa/domain/model/Vt.kt`
- `app/src/main/java/com/raventurn/realcoa/domain/usecase/cn/{Az,By,Cw,Dv,Eu,Ft}*.kt`
- `app/src/main/java/com/raventurn/realcoa/presentation/navigation/{Routes,AppNavGraph}.kt`

Behavior:

- `Routes.ENTRY` is the start destination.
- `EntryScreen` collects `Vt`.
- `Vt.Aa` opens the game branch through `Routes.CRAZ`.
- `Vt.Bb` shows the offline dialog on the entry flow.
- `Vt.Cc(target)` opens `${Routes.WIWA}/{target}`.

## Navigation and orientation

- `app/src/main/java/com/raventurn/realcoa/core/util/Or.kt`
- `app/src/main/java/com/raventurn/realcoa/presentation/navigation/Routes.kt`
- `app/src/main/java/com/raventurn/realcoa/presentation/navigation/AppNavGraph.kt`

Notes:

- `AppNavGraph` forces portrait on `Routes.ENTRY`.
- `AppNavGraph` restores unspecified orientation on the `WIWA` route.
- Closing the WebView returns the user to `Routes.CRAZ`.

## WebView layer

- `app/src/main/java/com/raventurn/realcoa/presentation/screen/wiwa/WiwaScreen.kt`
- `app/src/main/java/com/raventurn/realcoa/presentation/screen/wiwa/Wc.kt`
- `app/src/main/java/com/raventurn/realcoa/presentation/screen/wiwa/Wl.kt`
- `app/src/main/java/com/raventurn/realcoa/presentation/screen/wiwa/Ws.kt`
- `app/src/main/java/com/raventurn/realcoa/presentation/component/PhotoSheet.kt`

Behavior:

- shared loading overlay via `EntryContent`
- top logo + progress bar only; rotating bottom captions are retired
- popup `WebView` support
- chooser flow and camera permission
- page-ready via `postVisualStateCallback`
- first successful URL save
- first main-frame `403` cutoff on the initial load only
- notification permission request after page-ready
- cookie flush and cleanup on dispose

Portability note:

- The old `SevenGate` title escape no longer exists in the active app.
- Do not reintroduce a title-based gate unless the user explicitly changes the product rule.

## Persistence and providers

- `app/src/main/java/com/raventurn/realcoa/data/local/datastore/Hb.kt`
- `app/src/main/java/com/raventurn/realcoa/data/local/datastore/HbImpl.kt`
- `app/src/main/java/com/raventurn/realcoa/data/repository/AdImpl.kt`
- `app/src/main/java/com/raventurn/realcoa/data/repository/NwImpl.kt`
- `app/src/main/java/com/raventurn/realcoa/data/repository/RfImpl.kt`
- `app/src/main/java/com/raventurn/realcoa/data/repository/SnImpl.kt`
- `app/src/main/java/com/raventurn/realcoa/data/repository/TxImpl.kt`
- `app/src/main/java/com/raventurn/realcoa/data/repository/UqImpl.kt`
- `app/src/main/java/com/raventurn/realcoa/data/repository/binder/Bd.kt`
- `app/src/main/java/com/raventurn/realcoa/data/repository/re/**`

Stored values:

- saved link
- launched flag
- saved AppsFlyer identity for push/login reuse

Important:

- The launched flag uses one consistent key in this repo.
- `Hb.r3()` stores the AppsFlyer identity that must back `OneSignal.login(...)`.
- Current backend fields are `appsflyer_id`, `adv_id`, and `referrer`.

## App wiring

- `app/src/main/java/com/raventurn/realcoa/di/Module.kt`
- `app/src/main/java/com/raventurn/realcoa/RoundSequenceApp.kt`
- `app/src/main/AndroidManifest.xml`
- `app/build.gradle.kts`
- `app/proguard-rules.pro`

Dependencies already present for gray flow:

- Firebase Remote Config
- AppsFlyer SDK
- DataStore Preferences
- Ktor core + OkHttp
- OneSignal
- Dhaval2404 ImagePicker
- AndroidX Browser
- Koin Compose

## Required intake before major gray changes

Ask only for the missing values:

- namespace / `applicationId`
- Firebase client status and Remote Config keys/defaults
- POST field names / payload format
- OneSignal App ID
- launch-video raw resource path
- launch logo or side-art asset path
- first-load cutoff rule
- external host handling exceptions

## Scope guard

Do not treat the whole app as gray-owned. The mini-games, wheel flow, shop, records, and most game storage remain outside this subsystem.
