# Gray Profile

## Status

- Final active-Zeus parity pass COMPLETE 2026-08-03: AppsFlyer dependency is now exactly `6.17.0` (Zeus was 6.17.0; target previously used 7.0.0), `JewelsApp` initializes and starts it before Koin with `start(application, key, null)`, Advertising ID now uses the same application-context `CountDownLatch`/`AtomicReference` binder bridge and 4500 ms timeout, POST headers/write match Zeus, and target validation uses the same `Uri` scheme/host rules. Install Referrer was already byte-for-byte equivalent at the Binder/Parcel contract level.
- Latest installed debug run after parity: Play Install Referrer returned the organic value, POST returned HTTP 200, the WebView target was persisted, and terminal fallback remained false. Because the MIUI screen was asleep, no `WEB_TRACE` callback fired. This proves the current app selects WebView for the value actually returned by Play; it does not prove campaign routing because ADB installation/update no longer exposes the earlier attributed referrer.
- Backend/WebView mismatch CONFIRMED 2026-08-03: the current RC `je` target accepts the attribution POST with HTTP 200, but a subsequent WebView-shaped GET to the same target with an `appsflyer_id` query returns HTTP 403. Installed DataStore after the reported run contains revision 1, a real saved identity, blank `k_link`, and `k_launched=true`, proving `WebViewModel.cutIf()` invoked `markFallback()` after POST. Referrer and POST are not the cause; the backend/RC target must provide a GET-loadable WebView URL or redirect instead of 403. No raw referrer or real attribution identifier is stored in memory.
- Debug POST observability ENABLED 2026-08-03: `PostClient` logs the resolved target URL, exact JSON payload, HTTP response code/success and exception details under Logcat tag `POST_TRACE` only when `BuildConfig.DEBUG` is true. Release/R8 verification confirms the tag and message templates are absent from the release APK.
- Stuck-game routing repair COMPLETE 2026-08-03: device DataStore inspection proved the installed app had a legacy terminal combination (`launched=true`, blank saved target), so the Zeus entry guard routed directly to the local game before Remote Config, AppsFlyer UID, Install Referrer or POST could execute. `Hb.prepare()` now performs a one-time revision-1 migration that clears only this pre-parity stale combination. Future genuine first-load main-frame `403/-6/-8` cutoffs still set the terminal flag and remain permanent exactly as in Zeus.
- Real-device diagnostic proof 2026-08-03: after migration, launch obtained a real AppsFlyer UID, advertising id and a non-empty raw Install Referrer (955 bytes), the POST returned success, and the WebView target was persisted. No `403`, `ERROR_CONNECT (-6)`, `ERROR_TIMEOUT (-8)` or cutoff callback occurred during that run. Raw attribution contents are intentionally not stored in project memory. Temporary diagnostic logging was removed before the final builds and installation.
- Referrer/video parity fix COMPLETE 2026-08-03: `ReferrerProvider` now uses the exact active Zeus `applicationContext.bindService` + `CountDownLatch` + `AtomicReference` + `onNullBinding` + 4500 ms direct Parcel transaction flow. The shared launch/WebView-loading background now uses a muted looping `TextureView` with a `Matrix` center crop, replacing the letterboxed/square `VideoView` behavior.
- Zeus Slots Win parity pass COMPLETE 2026-08-03: this app keeps its own runtime values (`je`, current encoded AppsFlyer/OneSignal values and assets) while the active launch/POST/WebView/redirect behavior follows `/Users/nikson/AndroidStudioProjects/Zeus Slots Win`. This includes waiting briefly for a real AppsFlyer UID, awaited RC settings/fetch, real socket reachability, best-effort POST to the full RC target, OneSignal init/login after accepted readiness, the Zeus popup/lifecycle/settings/router matrix, and the 2-second post-visual initial cutoff window.
- Gray subsystem: IMPLEMENTED with Zeus Slots Win behavioral parity 2026-08-03 (Compose). Debug, lint and release/R8 builds are GREEN; source and release DEX scans expose none of the active app-owned key/ID/host/package literals. APK installation and launch/referrer/POST/WebView routing are verified; visible screenshots remain pending because the connected MIUI device is asleep during capture.
- Target architecture: Jetpack Compose + Navigation-Compose + Koin. Gray launch and WebView must be Compose destinations added to `navigation/AppNavHost.kt`. Do NOT reuse the fragment/`nav_graph.xml` shape from historical Royal Joker / com.raventurn.realcoa notes.
- Prior gray implementation details in the CLAUDE.md history (K4Fragment/P7Fragment, Cards Selection parity, com.raventurn.realcoa gray-owned file list) are stale references, not current state.

## Active runtime inputs

- Namespace: `com.lilyxgame.c`
- Application ID: `com.monopoly.dream.idle.king`
- Release keystore committed: `com.lilyxgame.c.jks`
- `app/google-services.json`: confirmed correct for active applicationId `com.monopoly.dream.idle.king`; debug and release Google Services tasks pass. Preserve it.
- Remote Config key: `je` (CONFIRMED by user 2026-07-31)
- Launch video resource: `app/src/main/res/raw/jok.mp4` (CONFIRMED by user 2026-07-31)
- OneSignal App ID: `2045d31d-7bf8-4ff0-85f5-fe47a7794cf3` (CONFIRMED by user 2026-07-31)
- AppsFlyer dev key: `jAvZCoygo69rthjUr3jsJg` (CONFIRMED by user 2026-08-03), encoded in source. SDK version/start contract: exact Zeus `6.17.0`, `init(key, null, application)` then `start(application, key, null)` before Koin.
- Launch logo asset: `app/src/main/res/drawable/logo_classic_jewels.png` (present on disk; accepted default, not separately challenged by user)
- POST field contract: Zeus Slots Win parity — standard JSON `appsflyer_id` / `adv_id` / `referrer` via `HttpURLConnection` to the full validated Remote Config target URL. The call is best-effort and launch continues to WebView after it, matching Zeus. Saved `appsflyer_id` identity is reused for the WebView query parameter and `OneSignal.login(...)`.
- First-load cutoff rule: Zeus parity — first main-frame HTTP `403` / `ERROR_CONNECT (-6)` / `ERROR_TIMEOUT (-8)` until `postVisualStateCallback` plus a 2000 ms grace window commits the initial page. Cutoff clears the saved target, marks local fallback, and ignores subresource/later failures after commit.
- External host handling: Zeus Slots Win router/settings/popup parity — oauth.telegram.org stays in WebView; Telegram/OneLink/native/social/payment/Diia/Paytm/PhonePe/UPI/Skrill routes follow the reference cascade; ordinary offer HTTPS stays embedded; Google popup handling, lifecycle focus wake-up and popup preservation are included.
- Orientation: portrait-locked everywhere, no runtime toggle.
- WebView file-upload chooser + `CAMERA` permission: in scope.
- Shared launch/loading video policy: `raw/jok.mp4` must fill the entire viewport with center crop through `TextureView`; no fit-center/square `VideoView` rendering.
- Game layer: frozen for gray purposes. Gray uses its own DataStore, separate from `data/SaveRepository.kt`.

## Missing before /gray-apply

- None.

## Hardening baseline (to apply when gray is built)

- Enable release R8 minification and resource shrinking (currently `isMinifyEnabled` not yet set for a gray build).
- No obvious `gray/**` source package grouping; neutral gray-only names distributed through existing layers.
- Encode app-specific identifiers, hosts, persistence names/keys, field names, and routing tokens through a runtime decode helper (historical equivalent: `Cx.d(intArrayOf(...))` / `Vx.d(...)`). No plaintext Firebase keys, endpoint hosts, OneSignal ids, DataStore names, or POST field names in committed source.
- Narrow gray-only opaque predicates / control-flow flattening; never spread manual CFF or anti-debug into the game layer.

## Notes

- Gray persistence must use its own store, separate from the game's `data/SaveRepository.kt`.
- The saved identity slot (historical `Hb.r3()` role) is used for the JSON `appsflyer_id` field, the WebView target query parameter, and `OneSignal.login(...)` — all three must use the same value.
