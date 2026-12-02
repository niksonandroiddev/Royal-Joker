# Current initial-page policy — 2026-10-06

Only pending main-WebView main-frame HTTP 403 causes a new permanent local fallback. Connection errors and all other HTTP/POST errors do not cause this cutoff. There is no elapsed-time acceptance or local-game transition. Capture the exact full URI immediately before the initial loadUrl, including saved-target reopen. Main onPageFinished must match latest started and live URLs, be HTTPS with a nonblank host and no user-info, and differ from the initial full URL string. Accept/reveal immediately once; equal/no-finish loads can remain hidden indefinitely. Changed URL does not prove successful HTTP status.

After acceptance, save the accepted final onPageFinished URL for the next launch, including reopened targets. The original initial load URL is only this session’s comparison baseline. On cutoff latch synchronously, cancel any in-flight POST coroutine, attempt saved-target removal and fallback persistence, then navigate locally once. IOException permits session-only fallback. Existing persisted fallback flags are not reset. Retain independent OAuth popup delays and provider/socket timeouts. See reference/WEBVIEW_RUNTIME_CONTRACT.md. This policy supersedes older gate instructions and historical verification below. Source updated; the existing requirement for a different full URL still applies to saved-target reopen. Builds, lint, automated tests and device/live checks were intentionally not run at the owner's request. No new logs, SDKs or game changes.

# Gray File Map

## Current architecture rule

Keep gray logic distributed across the existing app structure. Do not create a separate `gray/` folder and do not drag the app back toward the old `com.slsmus.a` or `pokie7` package shape.

## Primary files safe to edit

### Entry, decision chain, and navigation

- `app/src/main/java/com/raventurn/realcoa/presentation/screen/entry/EntryScreen.kt`
- `app/src/main/java/com/raventurn/realcoa/presentation/screen/entry/EntryViewModel.kt`
- `app/src/main/java/com/raventurn/realcoa/domain/model/Vt.kt`
- `app/src/main/java/com/raventurn/realcoa/domain/usecase/cn/**`
- `app/src/main/java/com/raventurn/realcoa/presentation/navigation/Routes.kt`
- `app/src/main/java/com/raventurn/realcoa/presentation/navigation/AppNavGraph.kt`
- `app/src/main/java/com/raventurn/realcoa/core/util/Or.kt`

### Persistence, providers, and hardening helpers

- `app/src/main/java/com/raventurn/realcoa/core/util/Cx.kt`
- `app/src/main/java/com/raventurn/realcoa/core/util/Gd.kt`
- `app/src/main/java/com/raventurn/realcoa/core/util/Px.kt`
- `app/src/main/java/com/raventurn/realcoa/core/util/Vb.kt`
- `app/src/main/java/com/raventurn/realcoa/data/local/datastore/Hb.kt`
- `app/src/main/java/com/raventurn/realcoa/data/local/datastore/HbImpl.kt`
- `app/src/main/java/com/raventurn/realcoa/data/repository/Ad*.kt`
- `app/src/main/java/com/raventurn/realcoa/data/repository/Nw*.kt`
- `app/src/main/java/com/raventurn/realcoa/data/repository/Rf*.kt`
- `app/src/main/java/com/raventurn/realcoa/data/repository/Sn*.kt`
- `app/src/main/java/com/raventurn/realcoa/data/repository/Tx*.kt`
- `app/src/main/java/com/raventurn/realcoa/data/repository/Uq*.kt`
- `app/src/main/java/com/raventurn/realcoa/data/repository/binder/Bd.kt`
- `app/src/main/java/com/raventurn/realcoa/data/repository/re/**`

### WebView UI

- `app/src/main/java/com/raventurn/realcoa/presentation/screen/wiwa/WiwaScreen.kt`
- `app/src/main/java/com/raventurn/realcoa/presentation/screen/wiwa/Wc.kt`
- `app/src/main/java/com/raventurn/realcoa/presentation/screen/wiwa/Wl.kt`
- `app/src/main/java/com/raventurn/realcoa/presentation/screen/wiwa/Ws.kt`
- `app/src/main/java/com/raventurn/realcoa/presentation/component/PhotoSheet.kt`

Important current subparts:

- `EntryContent` owns the shared loading visual and current live-video background
- `EntryContent` now renders top logo + progress bar only; rotating bottom captions are retired
- `Wc.kt` owns the page-ready logic and first-load `403` cutoff
- `Wl.kt` owns the stay-inside vs escape-outside URL contract
- `Ws.kt` owns the WebView settings

### Wiring and platform files

- `app/src/main/java/com/raventurn/realcoa/di/Module.kt`
- `app/src/main/java/com/raventurn/realcoa/RoundSequenceApp.kt`
- `app/src/main/AndroidManifest.xml`
- `app/build.gradle.kts`
- `app/proguard-rules.pro`

## Default no-touch list

- mini-game screens
- wheel/menu/shop/records/info flows
- `GameRepositoryImpl.kt`
- `PlayerProgressDataSource.kt`
- unrelated theme files
- unrelated art, sound, and game assets

## Mandatory runtime values before gray apply

If any of these are missing from memory or the current request, ask before coding:

- namespace / `applicationId`
- Firebase client status and Remote Config keys/defaults
- backend POST field names and payload format
- OneSignal App ID
- launch-video raw resource path
- launch logo or side-art asset path
- first-load cutoff rule
- external host exceptions

## Naming and hardening direction

- Existing stable file names like `EntryScreen`, `WiwaScreen`, and `Vt` stay unless the approved scope says otherwise.
- New gray-only helpers should use fresh, non-reference naming and avoid obvious purpose words when practical.
- Do not reuse `LaunchEvent`, `SevenGate`, `pokie`, `slsmus`, `Knight`, `Gran`, or similar retired reference tokens.
- App-specific literals belong behind `Cx.d(intArrayOf(...))`.

## Order of edits

1. confirm the approved scope and missing runtime values
2. update contracts / DataStore / providers as needed
3. update the decision chain
4. update entry, navigation, and WebView files
5. update DI / manifest / Gradle / ProGuard only if required
6. run a debug build
7. if hardening or encoded literals changed, run a release build and the dex audit from `verification.md`
