# Current initial-page policy — 2026-10-06

Only pending main-WebView main-frame HTTP 403 causes a new permanent local fallback. Connection errors and all other HTTP/POST errors do not cause this cutoff. There is no elapsed-time acceptance or local-game transition. Capture the exact full URI immediately before the initial loadUrl, including saved-target reopen. Main onPageFinished must match latest started and live URLs, be HTTPS with a nonblank host and no user-info, and differ from the initial full URL string. Accept/reveal immediately once; equal/no-finish loads can remain hidden indefinitely. Changed URL does not prove successful HTTP status.

After acceptance, save the accepted final onPageFinished URL for the next launch, including reopened targets. The original initial load URL is only this session’s comparison baseline. On cutoff latch synchronously, cancel any in-flight POST coroutine, attempt saved-target removal and fallback persistence, then navigate locally once. IOException permits session-only fallback. Existing persisted fallback flags are not reset. Retain independent OAuth popup delays and provider/socket timeouts. See reference/WEBVIEW_RUNTIME_CONTRACT.md. This policy supersedes older gate instructions and historical verification below. Source updated; the existing requirement for a different full URL still applies to saved-target reopen. Builds, lint, automated tests and device/live checks were intentionally not run at the owner's request. No new logs, SDKs or game changes.

# Workflow State

## Status

Initial-page cutoff is pending main-WebView main-frame HTTP 403 only. Connection/resource/popup/later errors do not create permanent fallback. Follow the current initial-page contract.
- Project: Joker's Jewels: Classic Slot.
- Namespace/applicationId: `com.lilyxgame.c`; version `2 / 1.0.3`.
- Game layer: complete and frozen for gray work.
- Gray plan: APPROVED 2026-08-03.
- Gray apply: COMPLETE 2026-08-13 for protected direct-target rotation, exact GreenForestPot POST/launch sequencing, pre-WebView URL persistence and revision-8 fallback migration.
- Gray audit: COMPLETE for source, debug and release/R8 builds plus release DEX diagnostics/domain scan. Live POST/screenshots remain pending explicit attribution-identifier egress authorization.
- Latest referrer/fullscreen-video repair: COMPLETE 2026-08-03.
- Latest stuck-game terminal-state repair: COMPLETE and installed 2026-08-03.
- Runtime logging: DISABLED 2026-08-13 by explicit owner request; all app-owned runtime logs, debug guards and encoded diagnostic templates were removed. App-owned Kotlin/Java and build/config comments were also removed.
- Current blocker: none for APK delivery; live target response after the race fix remains unverified.
- Exact active-Zeus runtime parity: COMPLETE and installed — AppsFlyer 6.17.0/start overload/order, Advertising ID binder, POST write contract and Uri validation aligned.
- Google popup completion and WebView landscape repair: COMPLETE and debug-built 2026-08-18; live Google callback/rotation screenshots remain pending explicit attribution-identifier egress authorization.

## Implemented contract

- Entry decision: revision-8 state migration -> terminal fallback flag -> capability network check -> validated saved link or protected direct-target reconstruction -> mandatory real/persisted AppsFlyer UID -> Advertising ID -> raw Install Referrer -> awaited GreenForestPot-shaped JSON POST to the complete target -> persist UID query URL -> WebView. Blank UID routes local and never sends/opens an incomplete attribution request.
- Identity: one real AppsFlyer UID reused for POST `appsflyer_id`, target query parameter and `OneSignal.login(...)`.
- WebView: Zeus settings, popup deck, chooser/camera bridge, cookies/cleanup, lifecycle pause/resume and focus wake-up.
- Install Referrer: official `InstallReferrerClient`, matching active JokerDiamondsWin connection/cancellation/empty-result behavior.
- Launch/loading background: full-viewport `TextureView` with matrix center crop.
Initial-page cutoff is pending main-WebView main-frame HTTP 403 only. Connection/resource/popup/later errors do not create permanent fallback. Follow the current initial-page contract.
- Redirects: Telegram/OneLink, Diia, Paytm, PhonePe, UPI/Skrill, WhatsApp/Viber/social and intent/store fallbacks remain unchanged; Google stays inside the site-created popup until its HTTP(S) callback settles; ordinary Betify/offer HTTPS remains embedded.
- Orientation remains portrait for launch/game and follows the device only on the WebView route.

## Verification (2026-08-12)

- 2026-08-18 Google/landscape repair: source review confirms Google popup retention, delayed callback closure, opener wake-up and scoped orientation restoration; `:app:assembleDebug` GREEN. Live launch/screenshots skipped pending explicit authorization for identifier/referrer transmission.
- 2026-08-13 log/comment cleanup: scans find zero comments across app-owned Kotlin/Java and build/config files and zero app-owned `Log`/print/debug-trace calls; debug and release/R8 builds GREEN; release DEX contains zero prior diagnostic templates or protected-domain matches.
- 2026-08-13 protected target rotation: `:app:assembleDebug` and `:app:assembleRelease` GREEN; source and release DEX scans have zero plaintext old/new target-domain matches. Live launch/screenshots skipped pending explicit authorization for attribution-data egress to the replacement host.
- 2026-08-13 expanded fallback diagnostics: `:app:assembleDebug` and `:app:assembleRelease` GREEN; source and release DEX scans contain no readable new `ENTRY/GATE/NAV` templates or protected target domain. Live launch/screenshots skipped because they would retransmit attribution identifiers without separate authorization.
- 2026-08-13 POST-before-WebView repair: `:app:assembleDebug` and `:app:assembleRelease` GREEN; known non-fatal AppsFlyer R8 companion warning only. Source ordering proves the POST suspension completes before `C9.Cc(...)`; release DEX contains no debug trace templates or protected target domain. Corrected debug APK install over the physical device succeeded. A repeated live launch/screenshot was blocked pending explicit permission to retransmit attribution identifiers/referrer.
- 2026-08-13 GreenForestPot exact-request pass: debug and release/R8 GREEN; source scan finds no plaintext target, POST field/method/header/content type or AAA/POST/WEB diagnostic templates in app-owned gray code. Release DEX has zero target/domain and diagnostic-template hits. The sole `AAA` substring is inside a third-party FCM hash, not the app trace tag.

- `:app:assembleDebug`, `:app:lintDebug`, and `:app:assembleRelease`: GREEN; only the known non-fatal AppsFlyer R8 companion warning.
- Release DEX: zero direct-target domain/full-URL matches; zero old app-owned gray class/package names; app-owned gray classes are removed/inlined or renamed by R8. Remaining InstallReferrerProvider/remote-config/google-services strings were traced to AppsFlyer/OneSignal third-party SDK internals, not app-owned Remote Config code.
- Source scan: no app-owned Firebase Remote Config, Google Services config, old gray class names, runtime logs or plaintext direct target. Unit-test source count is zero.
- Live launch/screenshots remain intentionally skipped pending explicit authorization for identifier/referrer transmission.

## Historical verification (2026-08-03)

- `:app:assembleDebug`: GREEN, including Google Services.
- `:app:lintDebug`: GREEN (warnings only).
- `:app:assembleRelease`: GREEN with R8/resource shrinking; known non-fatal AppsFlyer missing-companion warning only.
- Source and release DEX scans: no active app-owned AppsFlyer key, OneSignal id, DataStore name, Telegram/OneLink/Paytm/Diia literals.
- `:app:testDebugUnitTest`: unavailable because current `app/build.gradle.kts` has no JUnit dependency while pre-existing game tests import `org.junit`; gray pass did not alter game/test Gradle scope.
- Latest debug APK installed successfully over wireless ADB. Launch/current artifacts were captured, but both are black because the MIUI device was asleep (`mWakefulness=Asleep`) and rejected ADB wake injection with `INJECT_EVENTS` security denial; no visual-layout claim.
- Installed-state diagnosis found the previous root cause: a legacy `launched=true` plus blank-link terminal state bypassed RC/referrer/POST and immediately opened the game. Revision-1 migration cleared that stale state once.
Initial-page cutoff is pending main-WebView main-frame HTTP 403 only. Connection/resource/popup/later errors do not create permanent fallback. Follow the current initial-page contract.
- Final verification after log removal: `:app:assembleDebug`, `:app:lintDebug`, and `:app:assembleRelease` GREEN; known AppsFlyer R8 companion warning remains non-fatal.
- Latest screenshot attempt: `.artifacts/gray-audit/terminal-migration/launch-20260803-181250.png` and `current-20260803-181304.png`; both black because the device remained asleep.
- POST trace audit: debug DEX contains the `POST_TRACE` URL/payload/response messages; release DEX contains none. Debug/lint/release GREEN and debug APK installed. Latest black-screen artifacts are under `.artifacts/gray-audit/post-trace/`.
- 403 diagnosis: user trace shows POST HTTP 200; post-run DataStore is revision 1 + real identity + blank link + launched true. A dummy-identity GET to the same RC target returns HTTP 403, proving the WebView cutoff cause. No app source was changed; control debug build GREEN. Artifacts: `.artifacts/gray-audit/403-diagnosis/` (black due sleeping MIUI).
- Final Zeus-parity run: current Play service returned organic referrer, POST HTTP 200, revision 3 state has a nonblank saved WebView link and launched=false. Screen remained asleep, so WebView did not produce `WEB_TRACE` or visual callbacks. Debug/lint/release GREEN; release diagnostic-string audit GREEN; final APK installed. Artifacts: `.artifacts/gray-audit/zeus-final-parity/` (black).

## Next action

- Optional: explicitly authorize a live device run, then verify Google popup completion, portrait/landscape rotation, popup/back behavior, external redirects and screenshots. Without that authorization, no further work is required.
