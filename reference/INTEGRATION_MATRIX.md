# Current initial-page policy — 2026-10-06

Only pending main-WebView main-frame HTTP 403 causes a new permanent local fallback. Connection errors and all other HTTP/POST errors do not cause this cutoff. There is no elapsed-time acceptance or local-game transition. Capture the exact full URI immediately before the initial loadUrl, including saved-target reopen. Main onPageFinished must match latest started and live URLs, be HTTPS with a nonblank host and no user-info, and differ from the initial full URL string. Accept/reveal immediately once; equal/no-finish loads can remain hidden indefinitely. Changed URL does not prove successful HTTP status.

After acceptance, save the accepted final onPageFinished URL for the next launch, including reopened targets. The original initial load URL is only this session’s comparison baseline. On cutoff latch synchronously, cancel any in-flight POST coroutine, attempt saved-target removal and fallback persistence, then navigate locally once. IOException permits session-only fallback. Existing persisted fallback flags are not reset. Retain independent OAuth popup delays and provider/socket timeouts. See reference/WEBVIEW_RUNTIME_CONTRACT.md. This policy supersedes older gate instructions and historical verification below. Source updated; the existing requirement for a different full URL still applies to saved-target reopen. Builds, lint, automated tests and device/live checks were intentionally not run at the owner's request. No new logs, SDKs or game changes.

# Integration Matrix

Use this file when porting the subsystem into another project.

## Manifest inputs from the current app

### Direct permissions

- `android.permission.ACCESS_NETWORK_STATE`
- `android.permission.POST_NOTIFICATIONS`
- `com.google.android.gms.permission.AD_ID`
- `android.permission.CAMERA`

### Application attributes

- `android:name=".RoundSequenceApp"`
- `android:usesCleartextTraffic="false"`
- theme, icons, and backup flags are project-specific and should be merged, not copied blindly

### Main activity attributes

- `android:exported="true"`
- `android:launchMode="singleTop"`
- `android:windowSoftInputMode="adjustResize"`
- `android:configChanges="fontScale|keyboard|keyboardHidden|orientation|screenLayout|screenSize|smallestScreenSize|uiMode"`

## Build / Gradle inputs from the current app

### Build flags

- `isMinifyEnabled = true`
- `isShrinkResources = true`
- `multiDexEnabled = true`
- `vcsInfo.include = false`
- Compose enabled
- Java 11 source / target compatibility

### Plugins

- Android application plugin
- Kotlin Compose plugin
- Kotlin serialization plugin
- Google services plugin

### Libraries used by this subsystem

- Firebase Remote Config
- AppsFlyer SDK
- DataStore Preferences
- Ktor core + OkHttp engine
- OneSignal
- Dhaval2404 ImagePicker
- AndroidX Browser Custom Tabs
- Koin Compose / Android

## DI and startup inputs

- `RoundSequenceApp.kt` starts Koin with:
  - `appModule`
  - `module`
- `di/Module.kt` wires the gray repositories, use cases, `HttpClient`, and `EntryViewModel`

## UI and route inputs

- `Routes.ENTRY`
- `Routes.WIWA`
- `Routes.CRAZ`
- `EntryScreen`
- `WiwaScreen`
- `Or.kt` for per-route orientation
- `EntryContent` + `Vb` for the shared live launch/loading visual

## Hardening inputs

- `Cx.kt` string vault
- `Px.kt` opaque arithmetic helpers
- `Gd.kt` bootstrap / anti-debug layer
- `app/proguard-rules.pro`

## Porting rule

Merge these points into the target project deliberately.
Do not replace target manifest, app theme, icons, package names, startup class names, or route names blindly.
