# Workflow State

## Status

- Project: Joker's Jewels: Classic Slot.
- Namespace: `com.lilyxgame.c`; applicationId: `com.monopoly.dream.idle.king`; version `2 / 1.0.3`.
- Game layer: complete and frozen for gray work.
- Gray plan: APPROVED 2026-08-03.
- Gray apply: COMPLETE 2026-08-03 with active `Zeus Slots Win` parity and this app's RC key `je`/encoded runtime values.
- Gray audit: COMPLETE for source, debug, lint, release/R8, DEX and live launch/referrer/POST routing; visible device UI portion pending manual wake.
- Latest referrer/fullscreen-video repair: COMPLETE 2026-08-03.
- Latest stuck-game terminal-state repair: COMPLETE and installed 2026-08-03.
- Debug POST logging: ENABLED and installed 2026-08-03 under tag `POST_TRACE`; compile-time absent from release.
- Current blocker: backend/RC target returns HTTP 403 to the post-POST WebView GET, so the intended Zeus cutoff correctly marks terminal fallback and opens the game.
- Exact active-Zeus runtime parity: COMPLETE and installed — AppsFlyer 6.17.0/start overload/order, Advertising ID binder, POST write contract and Uri validation aligned.

## Implemented contract

- Entry decision: one-time legacy-state migration -> terminal fallback flag -> network probe -> saved link -> awaited RC `je` -> real/persisted AppsFlyer UID -> GAID/referrer -> best-effort JSON POST to full RC URL -> saved WebView target.
- Identity: one real AppsFlyer UID reused for POST `appsflyer_id`, target query parameter and `OneSignal.login(...)`.
- WebView: Zeus settings, popup deck, chooser/camera bridge, cookies/cleanup, lifecycle pause/resume and focus wake-up.
- Install Referrer: exact Zeus application-context binder bridge with 4500 ms latch wait and raw `install_referrer` response.
- Launch/loading background: full-viewport `TextureView` with matrix center crop.
- Initial cutoff: main-frame `403`, `ERROR_CONNECT (-6)` or `ERROR_TIMEOUT (-8)` until visual callback plus 2000 ms grace; cutoff clears link and permanently routes local.
- Redirects: Telegram/OneLink, Google Custom Tabs, Diia, Paytm, PhonePe, UPI/Skrill, WhatsApp/Viber/social, intent/store fallbacks aligned with Zeus behavior; ordinary Betify/offer HTTPS remains embedded.
- Orientation remains portrait-locked everywhere.

## Verification (2026-08-03)

- `:app:assembleDebug`: GREEN, including Google Services.
- `:app:lintDebug`: GREEN (warnings only).
- `:app:assembleRelease`: GREEN with R8/resource shrinking; known non-fatal AppsFlyer missing-companion warning only.
- Source and release DEX scans: no active app-owned AppsFlyer key, OneSignal id, DataStore name, Telegram/OneLink/Paytm/Diia literals.
- `:app:testDebugUnitTest`: unavailable because current `app/build.gradle.kts` has no JUnit dependency while pre-existing game tests import `org.junit`; gray pass did not alter game/test Gradle scope.
- Latest debug APK installed successfully over wireless ADB. Launch/current artifacts were captured, but both are black because the MIUI device was asleep (`mWakefulness=Asleep`) and rejected ADB wake injection with `INJECT_EVENTS` security denial; no visual-layout claim.
- Installed-state diagnosis found the previous root cause: a legacy `launched=true` plus blank-link terminal state bypassed RC/referrer/POST and immediately opened the game. Revision-1 migration cleared that stale state once.
- Post-migration live trace: real AppsFlyer UID present, advertising id present, raw referrer non-empty (955 bytes), POST successful, WebView target persisted; no `403/-6/-8` cutoff occurred. Temporary logs were removed before final build/install.
- Final verification after log removal: `:app:assembleDebug`, `:app:lintDebug`, and `:app:assembleRelease` GREEN; known AppsFlyer R8 companion warning remains non-fatal.
- Latest screenshot attempt: `.artifacts/gray-audit/terminal-migration/launch-20260803-181250.png` and `current-20260803-181304.png`; both black because the device remained asleep.
- POST trace audit: debug DEX contains the `POST_TRACE` URL/payload/response messages; release DEX contains none. Debug/lint/release GREEN and debug APK installed. Latest black-screen artifacts are under `.artifacts/gray-audit/post-trace/`.
- 403 diagnosis: user trace shows POST HTTP 200; post-run DataStore is revision 1 + real identity + blank link + launched true. A dummy-identity GET to the same RC target returns HTTP 403, proving the WebView cutoff cause. No app source was changed; control debug build GREEN. Artifacts: `.artifacts/gray-audit/403-diagnosis/` (black due sleeping MIUI).
- Final Zeus-parity run: current Play service returned organic referrer, POST HTTP 200, revision 3 state has a nonblank saved WebView link and launched=false. Screen remained asleep, so WebView did not produce `WEB_TRACE` or visual callbacks. Debug/lint/release GREEN; release diagnostic-string audit GREEN; final APK installed. Artifacts: `.artifacts/gray-audit/zeus-final-parity/` (black).

## Next action

- Manually wake/unlock the phone: the currently installed state already points to WebView with launched=false. For a meaningful campaign decision, reinstall through the real attributed Play path; ADB update currently yields an organic referrer. Filter `POST_TRACE` and `WEB_TRACE`. If an attributed run again receives main-frame 403, backend/RC must provide a GET-loadable/redirecting WebView target; the app is already aligned with Zeus.
