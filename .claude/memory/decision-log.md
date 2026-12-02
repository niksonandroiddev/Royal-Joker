# Current initial-page policy — 2026-10-06

Only pending main-WebView main-frame HTTP 403 causes a new permanent local fallback. Connection errors and all other HTTP/POST errors do not cause this cutoff. There is no elapsed-time acceptance or local-game transition. Capture the exact full URI immediately before the initial loadUrl, including saved-target reopen. Main onPageFinished must match latest started and live URLs, be HTTPS with a nonblank host and no user-info, and differ from the initial full URL string. Accept/reveal immediately once; equal/no-finish loads can remain hidden indefinitely. Changed URL does not prove successful HTTP status.

After acceptance, save the accepted final onPageFinished URL for the next launch, including reopened targets. The original initial load URL is only this session’s comparison baseline. On cutoff latch synchronously, cancel any in-flight POST coroutine, attempt saved-target removal and fallback persistence, then navigate locally once. IOException permits session-only fallback. Existing persisted fallback flags are not reset. Retain independent OAuth popup delays and provider/socket timeouts. See reference/WEBVIEW_RUNTIME_CONTRACT.md. This policy supersedes older gate instructions and historical verification below. Source updated; the existing requirement for a different full URL still applies to saved-target reopen. Builds, lint, automated tests and device/live checks were intentionally not run at the owner's request. No new logs, SDKs or game changes.

# Decision Log

## Format

- Date:
- Decision:
- Why:
- Impacted files:

## Entries

- Date: 2026-08-13
  Decision: Remove all app-owned runtime logs, encoded diagnostic templates and source/build/config comments
  Why: The owner explicitly requested a clean source tree with no logging or code comments after runtime diagnosis was complete.
  Impacted files: app-owned `.kt`/`.java`, Gradle/properties, Manifest/XML and keep-rule files, including gray POST/launch/WebView classes and `core/n2/P9.kt`, plus `.claude/memory/**`; functional contracts and protected target fragments unchanged
  Verification: project code/config comment scan and app-owned log scan both return zero matches; debug and release/R8 builds GREEN; release DEX contains zero prior diagnostic templates or protected-domain matches.

- Date: 2026-08-13
  Decision: Rotate the protected direct HTTPS target and migrate terminal fallback state to revision 8
  Why: The owner supplied a replacement host after the prior target accepted POST but returned main-frame HTTP 403 to WebView GET. The replacement remains redacted from memory and distributed across three independently encoded source fragments; the revision bump guarantees one clean runtime attempt.
  Impacted files: `data/v8/L4.kt`, `domain/p4/B5.kt`, `core/n2/Z8.kt`, `data/u6/D4.kt`, `.claude/memory/**`; POST, WebView gate, providers, redirects and game behavior untouched
  Verification: debug and release/R8 builds GREEN; source and release DEX contain zero plaintext old/new domain matches; live launch intentionally skipped pending explicit attribution-data egress authorization.

- Date: 2026-08-13
  Decision: Expand debug-only `AAA` diagnostics across the complete launch-to-game fallback chain
Elapsed time must never accept a page, select the local game, clear a saved target or persist fallback. Initial-page decisions follow reference/WEBVIEW_RUNTIME_CONTRACT.md.
  Impacted files: `core/n2/P9.kt`, `domain/p4/M8.kt`, `presentation/t6/{U3,T6}.kt`, `presentation/k7/{W2,X7}.kt`, `.claude/memory/**`; game behavior untouched
  Verification: debug and release/R8 builds GREEN; readable diagnostic templates and protected target absent from release DEX; live launch intentionally skipped pending explicit attribution-data egress authorization.

- Date: 2026-08-12
  Decision: Complete the direct-link JokerDiamondsWin parity migration
  Why: The owner supplied the direct HTTPS target and requested removal of Remote Config, Google Services configuration, runtime logs and unit tests plus stronger release hardening
  Impacted files: distributed neutral direct-target helpers, `LaunchDecider`, network/POST/store/DI files, WebView/router/view-model files, app startup, Gradle/version catalog, ProGuard/dictionary, removed `RcGate.kt`, `app/google-services.json`, and `app/src/test/**`; unrelated game/UI/art changes preserved
  Verification: debug, lint and release/R8 GREEN; release dependency graph contains no `firebase-config`; source/APK scans contain no full target, host, target word fragments, app-owned SDK IDs, POST fields or trace tags; R8 removed the three fragment-holder classes and renamed the launch class. Live launch/screenshots skipped because it would transmit device attribution identifiers without separate authorization.

- Date: 2026-08-12
  Decision: Approve migration of the current gray flow from Firebase Remote Config to an owner-supplied direct HTTPS launch target, with fresh per-project fragmented encoding, JokerDiamondsWin Google popup/redirect and initial main-frame `403/-6/-8` parity, removal of all app-owned logs and unit-test source, and strengthened release R8/ProGuard including the AndroidX Work keep rule
  Why: User explicitly requested no Firebase at all, behavior parity with `AndroidStudioProjects/JokerDiamondsWin`, stronger resistance to trivial static recovery, and source hygiene without logs/tests
  Impacted files: gray-owned launch target/decision/WebView/router/persistence/DI files, app/root Gradle and version catalog, manifest if required, ProGuard/dictionary, `app/google-services.json`, `app/src/test/**`, and `.claude/memory/**`; game implementation remains frozen
  Blocker at approval time: direct HTTPS launch URL was not yet supplied; later resolved without storing it in plaintext memory

- Date: 2026-08-03
  Decision: Align the remaining provider and AppsFlyer runtime details exactly with active Zeus Slots Win
  Why: A second line-by-line audit found that the target used AppsFlyer 7.0.0 and the shorthand `start()`, while Zeus uses 6.17.0 and `start(application, key, null)` before Koin. The Advertising ID binder also used a shorter queue/poll implementation rather than Zeus's shared 4500 ms latch/atomic bridge. Those differences are now removed; Install Referrer was already equivalent. POST now omits the target-only `Accept` header/forced flush and otherwise retains debug visibility.
  Impacted files: `gradle/libs.versions.toml`, `app/src/main/java/com/lilyxgame/c/JewelsApp.kt`, `data/id/{AdvIdProvider,ReferrerProvider}.kt`, `data/net/PostClient.kt`, `domain/gate/LaunchDecider.kt`, `data/store/Hb.kt`, `presentation/web/WebViewModel.kt`, `.claude/memory/**`; game, navigation, Firebase file, WebView settings/router and assets untouched
  Verification: debug/lint/release GREEN; release DEX contains neither `POST_TRACE` nor `WEB_TRACE`; final debug APK installed. Live post-parity run returned an organic Play referrer, POST HTTP 200, saved a nonblank WebView target and kept launched=false. No WebView callback occurred while MIUI remained asleep. Artifacts under `.artifacts/gray-audit/zeus-final-parity/` are black for the same reason.

- Date: 2026-08-03
  Decision: Classify the repeated local-game result as a backend/WebView HTTP 403 cutoff, not a referrer or POST failure
  Why: The user's debug trace proves the attribution JSON POST returned HTTP 200. Immediately afterward WebView initialized and was torn down, while read-only inspection of the installed DataStore showed blank `k_link` plus `k_launched=true`; only `WebViewModel.cutIf()` -> `Hb.markFallback()` writes that combination after a successful POST. A safe external check with a dummy identifier confirmed the current RC target returns HTTP 403 for the WebView-shaped GET. This exactly triggers the approved Zeus initial main-frame 403 cutoff.
  Impacted files: `.claude/memory/**` only; no source behavior changed during diagnosis
  Verification: debug build GREEN. The target accepts POST but rejects WebView GET; launch/current artifacts under `.artifacts/gray-audit/403-diagnosis/` remain black because MIUI is asleep. Required resolution is a GET-loadable/redirecting target from backend or Remote Config, followed by an approved reset of the already-terminal local state.

- Date: 2026-08-03
  Decision: Keep explicit full POST tracing in debug builds under Logcat tag `POST_TRACE`, with compile-time removal from release
  Why: User requested visibility into exactly what is sent to the backend. Debug now logs the resolved URL, complete JSON payload, HTTP response code/success, and exception class/message. Because this includes attribution identifiers and raw referrer data, every log call is guarded by `BuildConfig.DEBUG`; release/R8 contains none of the trace tag or message templates.
  Impacted files: `app/src/main/java/com/lilyxgame/c/data/net/PostClient.kt`, `app/build.gradle.kts`, `.claude/memory/**`; POST payload, launch, provider, WebView and game behavior unchanged
  Verification: `:app:assembleDebug`, `:app:lintDebug`, and `:app:assembleRelease` GREEN; debug DEX contains `POST_TRACE`/payload/response templates, release DEX contains none; final debug APK installed successfully. Launch/current artifacts under `.artifacts/gray-audit/post-trace/` are black because the MIUI display remained asleep, so no new UI claim.

- Date: 2026-08-03
Initial-page cutoff is pending main-WebView main-frame HTTP 403 only. Connection/resource/popup/later errors do not create permanent fallback. Follow the current initial-page contract.
  Why: Read-only inspection of the installed app's private DataStore proved the repeated game launch was caused by `launched=true` with a blank saved target. The Zeus entry guard correctly treats that combination as terminal and therefore returned the game before Remote Config, identity providers, Install Referrer or POST ran. A revisioned one-time migration clears only this already-existing stale combination; after revision 1 is recorded, genuine WebView cutoffs remain terminal exactly as in Zeus.
  Impacted files: `app/src/main/java/com/lilyxgame/c/core/util/Vx.kt`, `app/src/main/java/com/lilyxgame/c/data/store/Hb.kt`, `app/src/main/java/com/lilyxgame/c/domain/gate/LaunchDecider.kt`, `.claude/memory/**`
Initial-page cutoff is pending main-WebView main-frame HTTP 403 only. Connection/resource/popup/later errors do not create permanent fallback. Follow the current initial-page contract.

- Date: 2026-08-03
  Decision: Replace Classic Jewels Install Referrer binding and launch/loading video rendering with exact active Zeus Slots Win behavior
  Why: User reported that the referrer did not reach the POST and that the video rendered inside a square. Referrer now uses the Zeus application-context latch/atomic binder bridge with `onNullBinding`, a full 4500 ms wait and the exact Parcel request/response contract. The shared background now uses a lifecycle-released `TextureView`/`MediaPlayer` with matrix center crop so `raw/jok.mp4` fills the viewport.
  Impacted files: `app/src/main/java/com/lilyxgame/c/data/id/ReferrerProvider.kt`, `app/src/main/java/com/lilyxgame/c/presentation/entry/EntryScreen.kt`, `.claude/memory/**`; game files and the POST field contract untouched
  Verification: debug, lint and release/R8 builds GREEN; decoded referrer binder values match Zeus exactly; source scan exposes none of the encoded service literals. Debug APK install GREEN. Launch/current screenshots captured under `.artifacts/gray-audit/referrer-video/` but visually black because the device was asleep and rejected ADB wake injection, so fullscreen visual proof remains pending manual wake/unlock.

- Date: 2026-08-03
  Decision: Complete the approved Classic Jewels Zeus Slots Win parity pass
  Why: Launch now requires a real/persisted AppsFlyer UID, awaits RC settings/fetch for key `je`, uses a real socket reachability probe, sends the standard attribution JSON to the full validated RC URL, persists the Zeus-style terminal fallback state, initializes OneSignal only after accepted page readiness, and uses the Zeus 2-second post-visual cutoff, WebView settings, popup stack, permission chooser, lifecycle wake-up and complete native/social/payment redirect cascade while retaining this app's encoded runtime values.
  Impacted files: `core/util/Vx.kt`, `data/id/Identity.kt`, `data/net/{NetProbe,PostClient,RcGate}.kt`, `data/store/Hb.kt`, `domain/gate/LaunchDecider.kt`, `presentation/web/{LinkRouter,WebViewModel,WebScreen}.kt`, `di/AppModule.kt`, `JewelsApp.kt`, `AndroidManifest.xml`, `.claude/memory/**`; game files untouched
  Verification: debug build GREEN including Google Services; lint GREEN; release/R8 GREEN; source and release DEX secret scans GREEN. Unit tests remain unavailable because the current app Gradle file has no JUnit dependency for pre-existing `org.junit` game tests. ADB device detected but debug install was canceled by the device (`INSTALL_FAILED_USER_RESTRICTED`), so no screenshots/live redirect claims.

- Date: 2026-08-03
  Decision: Approve a full active-code parity pass from `/Users/nikson/AndroidStudioProjects/Zeus Slots Win` for Classic Jewels gray launch, POST, WebView settings/popups/lifecycle, initial cutoff and external redirects, while retaining Classic Jewels runtime data including Remote Config key `je`
  Why: User explicitly requested that all redirects and the POST/WebView logic behave like Zeus Slots Win and instructed the agent to proceed without further questions. The current `google-services.json` must remain untouched per the user's confirmation, even though its on-disk client package differs from the applicationId; the actual Gradle result will be reported.
  Impacted files: `.claude/memory/{gray-profile,workflow-state,decision-log}.md`, approved gray-owned source/config files only; game layer remains frozen

- Date: 2026-08-03
  Decision: Implement the Classic Jewels Compose gray launch-routing + WebView subsystem in `com.lilyxgame.c` from scratch
  Why: User approved the plan and said "finish this." Built as new Compose destinations, game layer untouched.
  What landed:
    - Encoded-literal decoder `core/util/Cx.kt` (rolling-XOR int-array decode) + `core/util/Vx.kt` (all gray literals: RC key `je`, OneSignal id, AppsFlyer dev key, POST field names, DataStore name/keys, GAID + install-referrer service descriptors/actions, external host tokens). No plaintext gray secrets/hosts/field names in committed source (verified by grep + debug-dex string scan).
    - Decision model `domain/gate/Vt.kt` (Aa/Bb/Cc) + chain `domain/gate/LaunchDecider.kt` (net -> saved-link -> RC `je` -> adv-id/referrer/identity -> POST -> save -> outcome).
    - Providers (fresh, code-based, no new libs): `data/id/AdvIdProvider.kt` (GMS ad-id via raw bind + Parcel), `data/id/ReferrerProvider.kt` (Play install-referrer via raw bind + Parcel Bundle), `data/id/Identity.kt` (AppsFlyer UID reused for POST field + WebView query param + OneSignal login).
    - `data/net/RcGate.kt` (Firebase RC fetch of `je`), `data/net/NetProbe.kt`, `data/net/PostClient.kt` (JSON `appsflyer_id`/`adv_id`/`referrer` via HttpURLConnection to origin root; non-403 => ok, else game).
    - `data/store/Hb.kt` — own DataStore file `vault_meta`, separate from `classic_jewels_save`; launched flag / saved link / identity.
Initial-page cutoff is pending main-WebView main-frame HTTP 403 only. Connection/resource/popup/later errors do not create permanent fallback. Follow the current initial-page contract.
    - Nav: `Routes.ENTRY` new start destination + `Routes.WIWA/{target}` route in `navigation/AppNavHost.kt`; `Vt.Aa` hands off to existing untouched `Routes.SPLASH`.
    - DI: gray singles + `EntryViewModel`/`WebViewModel` added to `di/AppModule.kt`. SDK init (AppsFlyer `init`+`start()`, OneSignal `initWithContext`) in `JewelsApp.kt`, best-effort/guarded.
    - Manifest: INTERNET/ACCESS_NETWORK_STATE/POST_NOTIFICATIONS/CAMERA/AD_ID perms, camera `required=false`, FileProvider `${applicationId}.fileprovider` + `res/xml/file_provider_paths.xml` (cache/uploads only), `tools:replace` for AppsFlyer backup-rule manifest merge conflict.
    - Gradle: applied `google-services` plugin (root apply-false + app), added firebase-bom/firebase-config/onesignal/appsflyer/androidx-browser deps, release hardening `isMinifyEnabled=true` + `isShrinkResources=true` + `optimization{enable=true}` + `proguardFiles(...)`, new `app/proguard-rules.pro`. NOT added: Ktor/OkHttp, third-party image picker.
  Verification: `:app:compileDebugKotlin` GREEN; `:app:assembleDebug -x processDebugGoogleServices` GREEN (full APK packaged, 26 MB) — manifest merge, resource link, dex, packaging all pass. Source grep + debug-dex `strings` scan find NO plaintext AppsFlyer key / OneSignal id / referrer-service descriptor / DataStore name. Release/R8 build and dex leak audit NOT run yet (blocked by same google-services task). No UI screenshot captured: the only assemblable APK excludes `processDebugGoogleServices`, so it lacks Firebase config resources and would exercise an uninitialized-Firebase startup path — not representative of the real gray flow.
  BLOCKER (unchanged): `:app:processDebugGoogleServices` FAILS — "No matching client found for package name 'com.lilyxgame.c'" in `app/google-services.json` (file still resolves to `com.monopoly.dream.idle.king`). A full green debug build, the release/R8 build, the dex audit, and any real device screenshot all require the correct `google-services.json` first.
  Impacted files: all new gray sources above, `navigation/AppNavHost.kt`, `di/AppModule.kt`, `JewelsApp.kt`, `AndroidManifest.xml`, `res/xml/file_provider_paths.xml`, `app/build.gradle.kts`, `build.gradle.kts`, `app/proguard-rules.pro`, `.claude/memory/**`

- Date: 2026-08-03
  Decision: Approve the Classic Jewels gray plan for `com.lilyxgame.c` — a from-scratch Compose gray subsystem, portrait-locked everywhere, with the Entry -> Splash double-loading-screen accepted as-is
  Why: User supplied the AppsFlyer dev key `jAvZCoygo69rthjUr3jsJg` (AppsFlyer in scope) and resolved the two conflicts `/gray-plan` surfaced. (1) Orientation: `gray-profile.md`'s "portrait-locked everywhere, no runtime toggle" supersedes CLAUDE.md's older "WiwaScreen restores flexible orientation via `Or(...)`" contract — no `Or(...)`-equivalent is built and the WebView never rotates. (2) `Routes.ENTRY` becomes the nav start destination and the `Vt.Aa` branch hands off to the existing untouched `Routes.SPLASH`, so the local-game path briefly shows two logo screens; accepted to keep `SplashScreen.kt` and the whole game layer frozen. Revisit after device review.
  Also recorded: `com.raventurn.realcoa` does not exist in this repo, so CLAUDE.md's "preserve the current code-based providers" file list has no literal targets — advertising-id and install-referrer are written fresh as code-based AIDL/Binder implementations to honor the no-new-library rule. The `/gray-plan` skill's `current-gray-map.md` is stale for this app and is treated as historical precedent only. Ktor/OkHttp and third-party image pickers are deliberately excluded (plain `HttpURLConnection`; `ActivityResultContracts` + `FileProvider`).
  Impacted files: `.claude/memory/{gray-profile,workflow-state,decision-log}.md`
  Verification: planning/memory pass only, no build run. BLOCKER STILL OPEN: `app/google-services.json` remains the `com.monopoly.dream.idle.king` file from Jul 30, so `:app:processDebugGoogleServices` will fail as soon as the plugin is applied.

- Date: 2026-07-31
  Decision: Resync all memory + CLAUDE.md override to the real current app "Joker's Jewels: Classic Slot" (`com.lilyxgame.c`), retiring the stale "Royal Joker" (`com.vizta.wef`) record entirely
  Why: Every memory file and the CLAUDE.md "Current target override" block described Royal Joker — a different, no-longer-present app. The real app on disk is a Jetpack Compose match-3 game with NO gray subsystem. The architecture also flipped from XML/ViewBinding+Fragments to Compose+Navigation-Compose, so gray must be built as Compose destinations, not fragments. Committed `google-services.json` is for the wrong package (`com.monopoly.dream.idle.king`).
  Confirmed gray values this session: Remote Config key `je`, launch video `raw/jok.mp4`, OneSignal App ID `2045d31d-7bf8-4ff0-85f5-fe47a7794cf3`.
  Impacted files: `.claude/memory/project-brief.md`, `game-profile.md`, `gray-profile.md`, `workflow-state.md`, `decision-log.md`, `.claude/CLAUDE.md`

- Date: 2026-05-05
  Decision: Use a phased studio workflow with separate game and gray tracks
  Why: It keeps intake, implementation, and verification clear and reduces scope drift
  Impacted files: `.claude/CLAUDE.md`, `.claude/agents/**`, `.claude/skills/**`

- Date: 2026-05-05
  Decision: Store project memory inside `.claude/memory/` instead of relying on an external Obsidian vault
  Why: The workflow should remain portable and self-contained inside the repo
  Impacted files: `.claude/memory/**`, `.claude/skills/studio-start/**`, `.claude/skills/memory-sync/**`

- Date: 2026-05-05
  Decision: Build game layer first; gray integration explicitly deferred
  Why: User requested game-first approach, no gray work until explicitly asked
  Impacted files: None yet

- Date: 2026-05-29
  Decision: Full game specification for Round Sequence Probability accepted at intake
  Why: User provided complete requirements: genre (logic/probability arcade puzzle), all screens, game mechanics, power-ups, shop, daily reward, records, architecture, fonts, assets, and content restrictions
  Impacted files: `.claude/memory/project-brief.md`, `.claude/memory/game-profile.md`, `.claude/memory/workflow-state.md`

- Date: 2026-05-29
  Decision: Use Orbitron font family as the sole typography for the entire game
  Why: User explicitly specified Orbitron (regular/medium/bold/black) as the only font; matches neon arcade theme; files in res/font/
  Impacted files: theme/GameTypography.kt (to be created in game-build)

- Date: 2026-05-29
  Decision: Missing button and badge drawables (btn_play, btn_primary_*, btn_secondary_*, btn_pill_*, btn_disabled_dark, badge_*) require Compose fallbacks
  Why: Asset inventory confirmed these are not present in res/drawable; project must not break on missing resources
  Impacted files: presentation/component/** (fallback composables to be created in game-build)

- Date: 2026-06-01
  Decision: Implemented the gray launch-routing + WebView subsystem into com.raventurn.realcoa (fresh port from reference/pokie7-gray)
  Why: User requested the gray part with OneSignal a1c2ba34-fcd8-43e4-a7a7-648767c4e6e5, gate title "Crazy Win", remote-config keys renamed element1/2/3 → wheel1/2/3, unique/obfuscated naming with CFF + XOR string vault, Mercedes star on the entry screen only, casino-style progress bar with caption, game layer untouched
  Why renamed/varied: must be unique vs references — fresh cryptic class names (Cx/Px/Gd/Vb/Or/Vt/Hb/Nw/Ad/Bd/Uq/Rf/Tx/Sn/Az..Ft/Wc/Wl/Ws), XOR-keyed codec with split mask, install-referrer wrapper uses Channel instead of CompletableDeferred, entry VM uses StateFlow instead of SharedFlow
  Impacted files: core/util/**, domain/model/Vt.kt, domain/usecase/cn/**, data/repository/** (+binder, +ref AIDL java), data/local/datastore/Hb*, presentation/screen/{entry,web}/**, presentation/component/PhotoSheet.kt, di/GrayModule.kt, RoundSequenceApp, AppNavGraph, Routes, AndroidManifest, app/build.gradle.kts, build.gradle.kts, settings.gradle.kts, libs.versions.toml, proguard-rules.pro, res/drawable/mercedes_star.xml
  Verification: assembleDebug GREEN; live on emulator-5554 — entry→remote-config WebView branch→offer page→OneSignal+notification dialog "Crazy Win"

- Date: 2026-05-29
  Decision: Content restriction enforced throughout — no casino/slot/bet/gamble/wager/real money/payout/cash prize/jackpot wording in any user-visible text
  Why: User explicitly required this; game is positioned as logic/probability arcade puzzle, not gambling
  Impacted files: all screen and dialog composables

- Date: 2026-06-17
  Decision: Replace the old encrypted gray POST and title cutoff with an AppsFlyer-aware JSON POST contract and first-load HTTP 403 cutoff
  Why: User changed the gray backend contract: the app now sends `appsflyer_id`, raw/clean referrer, and `adv_id` to the `wheel1` domain before opening `wheel1?appsflyer_id=...`, and the WebView branch falls back to the game only when the first main-frame load returns 403
  Impacted files: `app/src/main/java/com/raventurn/realcoa/domain/usecase/cn/{DvImpl,Ft,FtImpl}.kt`, `app/src/main/java/com/raventurn/realcoa/data/repository/TxImpl.kt`, `app/src/main/java/com/raventurn/realcoa/presentation/screen/wiwa/Wc.kt`, `app/src/main/java/com/raventurn/realcoa/di/Module.kt`, `.claude/memory/{gray-profile,workflow-state,decision-log}.md`
  Verification: source review complete; `./gradlew :app:compileDebugKotlin -x processDebugGoogleServices` GREEN; full `./gradlew :app:assembleDebug` blocked by `:app:processDebugGoogleServices` because `app/google-services.json` lacks a client for `com.rvappstudios.jigsaw.pu`; `adb devices` shows no connected device or emulator

- Date: 2026-06-19
  Decision: Refresh AGENTS, Claude skills, and gray reference docs so the current `EntryScreen` / `Vt` / `WiwaScreen` flow becomes the documented source of truth
  Why: The old docs still pointed at the retired `com.slsmus.a` layout, `LaunchEvent`, `SevenGate`, title-based cutoff, stale asset names, and dead `.Codex` paths, which would steer future agents toward the wrong gray implementation
  Impacted files: `AGENTS.md`, `.claude/CLAUDE.md`, `.claude/memory/{project-brief,gray-profile,workflow-state,decision-log}.md`, `.claude/agents/**`, `.claude/skills/**`, `.agents/skills/**`, `reference/**`, `REFERENCE_GRAY_CONTEXT.md`

- Date: 2026-06-19
  Decision: Simplify the entry-screen visuals to logo + progress bar only, and switch OneSignal identity from generated uid to the same AppsFlyer id used in the gray POST
  Why: User requested the start screen without rotating bottom captions and wants push/login identity aligned exactly with the `appsflyer_id` sent to the backend
  Impacted files: `app/src/main/java/com/raventurn/realcoa/presentation/screen/entry/EntryScreen.kt`, `app/src/main/java/com/raventurn/realcoa/data/local/datastore/Hb.kt`, `app/src/main/java/com/raventurn/realcoa/domain/usecase/cn/DvImpl.kt`, `app/src/main/java/com/raventurn/realcoa/data/repository/SnImpl.kt`, `.claude/memory/**`, `AGENTS.md`, `.claude/CLAUDE.md`, `.claude/skills/**`, `.agents/skills/**`, `reference/**`

- Date: 2026-06-19
  Decision: Apply the gray launch/WebView subsystem to the actual current XML app under `com.brainsoft.survive99days.fore`
  Why: The repository contents no longer matched the stale `com.raventurn.realcoa` Compose memory; user supplied final runtime values: OneSignal `5c6f6e6f-32a3-42d9-b465-8c5e388c8cdd`, Remote Config key `joka`, and correct `google-services.json`
  Impacted files: `app/build.gradle.kts`, `app/src/main/java/com/brainsoft/survive99days/fore/q9/**`, `app/src/main/java/com/brainsoft/survive99days/fore/ui/views/fragments/screens/{Q0Fragment,R8Fragment}.kt`, `app/src/main/res/navigation/nav_graph.xml`, `.claude/memory/**`
  Verification: `bash ./gradlew :app:assembleDebug` GREEN; `bash ./gradlew :app:assembleRelease` GREEN; release dex audit hides current gray literals except residual library/runtime `package_name`; debug install succeeded with `adb install -r -d`; screenshots captured but invalid visually because the device was asleep/keyguarded and MIUI denied wake key injection

- Date: 2026-06-19
  Decision: Stabilize the gray entry/WebView loading visual against black video frames
  Why: User reported that the launch video appeared after a delay and the loading background could become black during transition; the shared loading visual now has a `bg_game` fallback poster under the video, `Vm1` fades in only after the first rendered video frame, and the old horizontal progress bar is replaced by the custom circular `Va6` loader
  Impacted files: `app/src/main/java/com/brainsoft/survive99days/fore/q9/v/{Vr2,Vm1,Va6}.kt`, `app/src/main/java/com/brainsoft/survive99days/fore/ui/views/activity/MainActivity.kt`, `app/src/main/java/com/brainsoft/survive99days/fore/utils/content/Content.kt`, `app/src/main/java/com/brainsoft/survive99days/fore/ui/views/fragments/base/BaseFragment.kt`, `app/src/main/java/com/brainsoft/survive99days/fore/ui/views/fragments/screens/R8Fragment.kt`, `app/src/main/res/values/themes.xml`, `app/src/main/res/values-night/themes.xml`, `.claude/memory/**`
  Verification: `bash ./gradlew :app:assembleDebug :app:assembleRelease` GREEN; release dex audit hides OneSignal id fragments, `joka`, `bg_joka`, POST fields, Telegram/OneLink hosts, ad-id/referrer service strings, AppsFlyer strings, and retired reference names; residual `package_name` remains; emulator screenshots `/private/tmp/joke_emu_early_noblack.png` and `/private/tmp/joke_emu_after_noblack.png` show non-black entry and post-transition screens

- Date: 2026-06-19
  Decision: Add explicit release hardening and move WebView file upload to the reference ImagePicker pattern
  Why: User requested stronger reverse-engineering resistance and asked to avoid the app-owned manual FileProvider/provider-path manifest code while preserving camera/file upload behavior
  Impacted files: `app/proguard-rules.pro`, `app/proguard-dictionary.txt`, `app/build.gradle.kts`, `gradle/libs.versions.toml`, `settings.gradle.kts`, `app/src/main/AndroidManifest.xml`, `app/src/main/java/com/brainsoft/survive99days/fore/q9/p/{Ty3,Zo4,Ay8}.kt`, `app/src/main/java/com/brainsoft/survive99days/fore/ui/views/fragments/screens/R8Fragment.kt`, `.claude/memory/**`
  Verification: `bash ./gradlew :app:assembleDebug :app:assembleRelease` GREEN; exact release string audit no longer finds app-owned `AAA`, `joka`, OneSignal ID fragments, manual `zfp`/`zk9_paths`, `ACTION_IMAGE_CAPTURE`, or Telegram/OneLink host literals; residual strings are from third-party SDKs/library manifests such as AppsFlyer and ImagePicker

- Date: 2026-06-19
  Decision: Align AppsFlyer identity and referrer behavior with the updated backend contract
  Why: User clarified that raw referrer must always be sent, the AppsFlyer dev key must be replaced and encoded, and generated UUID fallback must never be used for offer URL, POST, or OneSignal login
  Impacted files: `app/src/main/java/com/brainsoft/survive99days/fore/q9/p/{Zo4,Ay8,Lx9}.kt`, `app/src/main/java/com/brainsoft/survive99days/fore/ui/views/fragments/screens/Q0Fragment.kt`, `app/src/main/java/com/brainsoft/survive99days/fore/q9/p/Uq5.kt`, `.claude/memory/**`
  Verification: `bash ./gradlew :app:assembleDebug :app:assembleRelease` GREEN; release string audit does not find current/old AppsFlyer dev key plaintext, organic-referrer filter literal, or UUID fallback symbols

- Date: 2026-06-19
  Decision: Lock the gray entry screen to portrait before and during `Q0Fragment`
  Why: User reported that the start screen could rotate; the activity now starts in portrait from the manifest and `Q0Fragment` reinforces portrait in early lifecycle callbacks while WebView/game orientation rules stay unchanged
  Impacted files: `app/src/main/AndroidManifest.xml`, `app/src/main/java/com/brainsoft/survive99days/fore/ui/views/fragments/screens/Q0Fragment.kt`, `.claude/memory/**`
  Verification: `bash ./gradlew :app:assembleDebug` GREEN

- Date: 2026-06-22
  Decision: Keep the current encoded AppsFlyer dev key and harden the saved identity path against blank SDK results
  Why: User reconfirmed the backend requires the specific AppsFlyer key, raw referrer for both organic and named installs, and the same nonblank `appsflyer_id` value across POST, WebView target, and OneSignal login
  Impacted files: `app/src/main/java/com/brainsoft/survive99days/fore/q9/p/{Ay8,Lx9}.kt`, `.claude/memory/**`
  Verification: `JAVA_HOME='/Applications/Android Studio.app/Contents/jbr/Contents/Home' bash ./gradlew :app:assembleDebug :app:assembleRelease` GREEN; source audit finds no plaintext AppsFlyer dev key, organic filter, or UUID fallback in app-owned source; release dex audit does not find the exact AppsFlyer dev key, with AppsFlyer/referrer residuals limited to third-party SDK strings

- Date: 2026-07-06
  Decision: Retarget the active Joke and Juice gray runtime values without changing app name or applicationId
  Why: User supplied final runtime values: Remote Config key `card`, OneSignal `1c26f7b8-1949-4a01-b7ff-0c11afbb949f`, launch video `raw/card.mp4`, and launch logo `logo.webp`; `applicationId=com.xq.archero` and app label remain unchanged
  Impacted files: `app/src/main/java/com/brainsoft/survive99days/fore/q9/{p/Lx9,p/Sy5,v/Vm1,v/Vr2}.kt`, `app/src/main/res/raw/{card.mp4,gray_keep.xml}`, `app/src/main/res/drawable/logo.webp`, `AGENTS.md`, `.claude/memory/**`, `reference/{GRAY_BEHAVIOR_FLOW,ASCII_DECODED_MAP}.md`
  Verification: `JAVA_HOME='/Applications/Android Studio.app/Contents/jbr/Contents/Home' bash ./gradlew :app:assembleDebug :app:assembleRelease` GREEN; release resource table keeps `drawable/logo`, `drawable/bg_port`, and `raw/card`; source scan finds no plaintext gray runtime literals in app-owned source; release dex audit hides new/old OneSignal IDs, `joka`, `bg_joka`, Telegram/OneLink host literals, with residual AppsFlyer/referrer strings limited to SDK/runtime surfaces; device install was blocked by `INSTALL_FAILED_USER_RESTRICTED`, so no app UI screenshot was captured

- Date: 2026-07-06
  Decision: Mark camera hardware optional while keeping camera permission for WebView/ImagePicker upload
  Why: `android.permission.CAMERA` made APK badging infer required camera hardware; upload camera flow is optional and should not filter installs on devices without a camera
  Impacted files: `app/src/main/AndroidManifest.xml`, `.claude/memory/**`
  Verification: `JAVA_HOME='/Applications/Android Studio.app/Contents/jbr/Contents/Home' bash ./gradlew :app:assembleDebug` GREEN; `JAVA_HOME='/Applications/Android Studio.app/Contents/jbr/Contents/Home' bash ./gradlew :app:assembleRelease` GREEN; `aapt2 dump badging` shows `uses-feature-not-required: android.hardware.camera`

- Date: 2026-07-22
  Decision: Switched active project from Joker and Fruits (`com.brainsoft.survive99days.fore` / `com.rvappstudios.jigsaw.pu`, previously `com.xq.archero`) to Royal Joker (`com.gaimstudio.knigh` / `com.vizta.wef`); retired all prior project memory content describing the old target
  Why: User confirmed the workspace bundle changed to a new casino/slot-styled reskin app named Royal Joker with a committed release keystore (`com.vizta.wef.jks`) and matching `google-services.json`
  Impacted files: `.claude/memory/{project-brief,game-profile,gray-profile,workflow-state,decision-log}.md`, `AGENTS.md`
  Verification: memory rewrite only; no build run in this pass

- Date: 2026-07-22
  Decision: Freeze Royal Joker game scope at two screens (`PreviewScreenFragment` -> `GameScreenFragment`); no further game design/build expected
  Why: User confirmed the game layer is complete and final for this bundle
  Impacted files: none (game code untouched)

- Date: 2026-07-22
  Decision: Record confirmed gray runtime profile values ahead of `/gray-plan`: Remote Config key `loyal`, launch video `raw/royal.mp4`, OneSignal App ID `97341bd4-0e0b-432c-bc7a-c0fdda3016cc`, AppsFlyer dev key `jAvZCoygo69rthjUr3jsJg`, POST contract reuses the established `appsflyer_id`/`adv_id`/`referrer` JSON standard, first-load cutoff is main-frame HTTP `403`, external host handling follows the existing Telegram/OneLink standard
  Why: User supplied these values in advance so `/gray-plan` only needs to confirm the launch top-logo asset role and whether the POST endpoint host is reused or new
  Impacted files: `.claude/memory/{project-brief,gray-profile,workflow-state}.md`

- Date: 2026-07-22
  Decision: `.claude/CLAUDE.md` "Current target override" block still describes the stale `com.rvappstudios.jigsaw.pu` / `com.brainsoft.survive99days.fore` target and was not edited in this pass (CLAUDE.md edits are outside this agent's permitted scope); `AGENTS.md` current-target block was corrected to Royal Joker values in this same pass
  Why: CLAUDE.md correction requires the main thread or explicit user action; flagging here so the override block gets fixed before the next gray-plan
  Impacted files: `.claude/CLAUDE.md` (needs manual correction — see workflow-state.md Open questions for exact stale lines), `AGENTS.md` (corrected)

- Date: 2026-07-22
  Decision: Approve the Royal Joker gray apply scope: adapt the complete `Cards Selection` WebView behavior to XML/ViewBinding, add initial main-frame HTTP 403 / ERROR_CONNECT (-6) / ERROR_TIMEOUT (-8) fallback handling, and add strong gray-only release hardening
  Why: User requested parity for WebView settings, redirects, popup/chooser/lifecycle behavior and stronger resistance to casual decompilation through R8, neutral naming, distributed packages, encoded literals, and narrow CFF/opaque predicates
  Impacted files: gray-owned launch/WebView/provider/persistence/decision files, navigation/layout resources, manifest, app Gradle/version catalog, ProGuard dictionaries/rules, and `.claude/memory/**`; game screens and game storage remain out of scope

- Date: 2026-07-22
  Decision: Complete the Royal Joker View-based gray/WebView port and hardening pass
Initial-page cutoff is pending main-WebView main-frame HTTP 403 only. Connection/resource/popup/later errors do not create permanent fallback. Follow the current initial-page contract.
  Impacted files: `app/src/main/java/com/gaimstudio/knigh/{core,data,domain,di,ui,utils}/**` gray-owned additions, `app/src/main/res/{layout/fragment_k4.xml,layout/fragment_p7.xml,navigation/nav_graph.xml}`, manifest, Gradle/version catalog/settings, ProGuard rules/dictionary, `AGENTS.md`, `.claude/memory/**`
  Verification: debug build, unit test, lint, and release/R8 build GREEN; DEX scan hides current runtime secrets/hosts/store keys and old gray identifiers; ADB install GREEN; screenshot files captured but visually invalid because MIUI device was asleep/keyguarded and rejected wake injection

- Date: 2026-07-22
  Decision: Enable edge-to-edge rendering for the Royal Joker View-based game shell
  Why: User requested removal of black system-bar strips while keeping game controls clear of status/navigation bars and display cutouts
  Impacted files: `MainActivity.kt`, `Content.kt`, `PreviewScreenFragment.kt`, `GameScreenFragment.kt`, `res/values/themes.xml`, `AGENTS.md`, `.claude/memory/**`
  Verification: `:app:assembleDebug`, `:app:testDebugUnitTest`, and `:app:lintDebug` GREEN

- Date: 2026-07-22
  Decision: Align Royal Joker Install Referrer connection behavior with `Cards Selection` and remove temporary `AAA` diagnostics
  Why: `queryIntentServices()` can report no Play Store referrer service under Android package-visibility rules even though direct binding works; the provider now binds directly, waits up to 4.5 seconds, returns the raw referrer, and always unbinds
  Impacted files: `app/src/main/java/com/gaimstudio/knigh/data/repository/a8/{ReferrerProviderImpl.kt,r3/RefClientImpl.kt}`, `app/src/main/java/com/gaimstudio/knigh/data/repository/c9/PostClientImpl.kt`, `app/src/main/java/com/gaimstudio/knigh/ui/views/fragments/P7Fragment.kt`, `.claude/memory/**`
  Verification: `:app:assembleDebug` and `:app:assembleRelease` GREEN; source and release DEX scans contain none of the temporary `AAA`/POST/WebView diagnostic strings

- Date: 2026-07-22
  Decision: Replace the remaining Install Referrer wrapper with the exact direct binder/Parcel mechanism from `Cards Selection` and correct the Play Store bind action
  Why: Live `AAA` diagnostics proved the old action incorrectly included `.externalreferrer`, causing `bindService=false`; the correct action is `com.google.android.finsky.BIND_GET_INSTALL_REFERRER_SERVICE`
  Impacted files: `app/src/main/java/com/gaimstudio/knigh/data/repository/a8/ReferrerProviderImpl.kt`, removed obsolete `app/src/main/java/com/gaimstudio/knigh/data/repository/a8/r3/**`, `.claude/memory/**`
  Verification: debug and release/R8 builds GREEN; emulator live test shows `bindService=true`, `transact=true`, raw `utm_source=google-play&utm_medium=organic`, identical POST JSON referrer, HTTP 200, and WebView navigation; debug keeps `AAA` diagnostics while release DEX strips them

- Date: 2026-07-22
  Decision: Align the complete Royal Joker launch decision, POST, and initial WebView acceptance state machine with `Fruit-Slots-Machine-7-master`
  Why: User reported that a valid POST/referrer run still reached the game; parity removes premature target persistence and makes the terminal reason deterministic
  Impacted files: `LaunchUseCaseImpl.kt`, `NetCheckImpl.kt`, `RemoteConfigGate.kt`, `PostClientImpl.kt`, `P7Fragment.kt`, `GrayModule.kt`, `app/build.gradle.kts`, `gradle/libs.versions.toml`, `.claude/memory/**`
  Verification: debug build, unit tests, lint, and release/R8 build GREEN; release DEX contains no `AAA`/WebView/POST diagnostics or active gray secrets; clean emulator launch proves an empty `loyal` value routes to game and produced a valid launch screenshot

- Date: 2026-07-22
  Decision: Remove all temporary gray diagnostics and apply the Joke and Juice root-inset pattern to the Royal Joker WebView
  Why: User finished diagnostics and requested safe WebView spacing under edge-to-edge system bars
  Impacted files: `LaunchUseCaseImpl.kt`, `ReferrerProviderImpl.kt`, `PostClientImpl.kt`, `P7Fragment.kt`, `Content.kt`, `.claude/memory/**`
  Verification: source plus debug/release DEX scans contain no `AAA` or diagnostic strings; debug build, unit tests, lint, release/R8 build, APK install, and emulator screenshots GREEN

- Date: 2026-07-23
  Decision: Match Royal Joker external redirects and popup hand-off behavior to `Fruit-Slots-Machine-7-master`
  Why: User reported broken Telegram/Diia/payment redirects and duplicate in-app tabs; the routing now gives Paytm/PhonePe explicit native-package and Play Store fallbacks, sends unknown native schemes through plain `ACTION_VIEW`, preserves the social/messenger route matrix, and closes popup WebViews after external hand-off with duplicate callback suppression
  Impacted files: `app/src/main/java/com/gaimstudio/knigh/utils/content/N7.kt`, `app/src/main/java/com/gaimstudio/knigh/ui/views/fragments/P7Fragment.kt`, `app/src/main/AndroidManifest.xml`, `.claude/memory/{gray-profile,workflow-state,decision-log}.md`
  Verification: debug build, unit tests, lint, and release/R8 build GREEN; release DEX hides the added encoded package names/markers, with residual `appsflyer_id` traced to AppsFlyer 7.0.0; no ADB device or emulator connected, so live external-app redirect and screenshots were skipped

- Date: 2026-07-23
  Decision: Preserve originating popup sessions for Diia/UPI/native-payment returns and make Paytm/PhonePe selection strict
  Why: User confirmed Diia session transfer and two Indian payment paths were still broken, while every Betify method incorrectly fell into the Paytm store. The popup must survive session-sensitive native hand-off, and an unrelated Paytm token in a Betify query/fallback must never select the Paytm package.
  Impacted files: `app/src/main/java/com/gaimstudio/knigh/utils/content/N7.kt`, `app/src/main/java/com/gaimstudio/knigh/ui/views/fragments/P7Fragment.kt`, `.claude/memory/{gray-profile,workflow-state,decision-log}.md`
  Verification: debug build, unit tests, lint, and release/R8 build GREEN; release DEX hides payment/Diia package names and routing markers; initial main-frame `403/-6/-8` contract unchanged; no ADB device or emulator connected, so live Diia/Betify hand-off was skipped

- Date: 2026-07-23
  Decision: Supersede the experimental Fruit Slots/Diia/Betify redirect changes with exact current `AndroidStudioProjects/Cards Selection` WebView parity
Initial-page cutoff is pending main-WebView main-frame HTTP 403 only. Connection/resource/popup/later errors do not create permanent fallback. Follow the current initial-page contract.
  Impacted files: `app/src/main/java/com/gaimstudio/knigh/utils/content/N7.kt`, `app/src/main/java/com/gaimstudio/knigh/ui/views/fragments/P7Fragment.kt`, `.claude/memory/{gray-profile,workflow-state,decision-log}.md`
  Verification: all 50 audited Cards Selection URL/host/token/package/user-agent values match; debug build, unit tests, lint, release/R8, and DEX leak audit GREEN; no ADB device/emulator connected, so live redirect/screenshots were skipped

- Date: 2026-07-23
  Decision: Construct the Royal Joker external-link router from the active WebView Activity instead of the application-context Koin factory
  Why: The user reported that Diia opened without continuing the authorization session. Cards Selection invokes its router with Compose `LocalContext` from the active Activity, while Royal Joker still injected `N7` with `androidContext()`. Activity-context parity preserves the caller while forwarding the original Diia deep-link URI unchanged.
  Impacted files: `app/src/main/java/com/gaimstudio/knigh/ui/views/fragments/P7Fragment.kt`, `.claude/memory/{gray-profile,workflow-state,decision-log}.md`
  Verification: `:app:assembleDebug`, `:app:testDebugUnitTest`, and `:app:lintDebug` GREEN; no ADB device/emulator connected, so the live Diia identity-confirmation screen remains unverified

- Date: 2026-07-23
  Decision: Keep intermediate Betify payment HTTPS pages inside WebView and restrict external package routing to native schemes/intents or direct provider hosts
  Why: The supplied Android 11 recording showed the extra hanging surface was a Chrome Custom Tab with a Betify toolbar. Cards Selection's broad path/query matching treated words such as `payment`, `checkout`, `wallet`, or an embedded provider name as an external target before the page could generate its final Paytm/PhonePe/Diia session link.
  Impacted files: `app/src/main/java/com/gaimstudio/knigh/utils/content/N7.kt`, `.claude/memory/{gray-profile,workflow-state,decision-log}.md`
  Verification: `:app:assembleDebug`, `:app:testDebugUnitTest`, `:app:lintDebug`, and `:app:assembleRelease` GREEN; release DEX exposes none of the app-owned Paytm/PhonePe/Diia routing values; no ADB device/emulator connected, so live native hand-off remains unverified

- Date: 2026-07-23
  Decision: Implement the confirmed Diia Android App Link session contract and preserve WebView polling across external-app hand-off
  Why: Runtime logs proved the site opens `https://diia.app/acquirers/branch/offer/offer-request/<UUID>`, not a `diia://` scheme. Reducing the flow to a package launcher loses the UUID and opens Diia home. Royal Joker now sends the complete App Link, supports the reserve Diia hosts, falls back URI -> launcher -> Store, keeps popup WebViews alive, and emits `visibilitychange`/`focus` after resume.
  Impacted files: `app/src/main/java/com/gaimstudio/knigh/utils/content/N7.kt`, `app/src/main/java/com/gaimstudio/knigh/ui/views/fragments/P7Fragment.kt`, `.claude/memory/{gray-profile,workflow-state,decision-log}.md`
  Verification: `:app:assembleDebug`, `:app:testDebugUnitTest`, `:app:lintDebug`, and `:app:assembleRelease` GREEN; release DEX hides the Diia hosts/package and resume hook; no ADB device/emulator connected, so live UUID confirmation remains unverified

- Date: 2026-07-23
  Decision: Route Skrill Play/market links to the installed Skrill app before falling back to Store
  Why: The supplied recording showed Skrill already installed while its “Open Skrill app” button still opened the Google Play listing. The router previously treated that store URI generically and never tried the Skrill launcher first.
  Impacted files: `app/src/main/java/com/gaimstudio/knigh/utils/content/N7.kt`, `.claude/memory/{gray-profile,workflow-state,decision-log}.md`
  Verification: `:app:assembleDebug`, `:app:testDebugUnitTest`, `:app:lintDebug`, release/R8, and DEX leak audit GREEN; APK install and launch/current emulator screenshots GREEN. The emulator lacks Skrill, so the installed-app hand-off remains to be confirmed on the reporting device.

- Date: 2026-07-27
  Decision: Attach Google/payment Custom Tabs to the active Royal Joker Android task
  Why: The user reported that after minimizing and reopening the app, a payment/Google Custom Tab appeared as Chrome instead of remaining at the top of the app task. `N7` now unwraps the current `Activity`, clears `FLAG_ACTIVITY_NEW_TASK` only for Custom Tabs, and recognizes `google.com` plus subdomains as Custom Tab targets. Native-app hand-offs keep their existing separate-task launch behavior.
  Impacted files: `app/src/main/java/com/gaimstudio/knigh/utils/content/N7.kt`, `.claude/memory/{gray-profile,workflow-state,decision-log}.md`
  Verification: `:app:assembleDebug`, `:app:testDebugUnitTest`, `:app:lintDebug`, and `:app:assembleRelease` GREEN; debug install GREEN; ADB task metadata shows Royal Joker `MainActivity` resumed in task `t107`. Launch/current artifacts under `.artifacts/gray-audit/custom-tabs-task/` are black because the connected MIUI display was off/locked, so the live Google -> minimize -> launcher return scenario remains a manual device check.
- Date: 2026-08-12
  Decision: Repair direct-link launch parity with active JokerDiamondsWin and strengthen app-owned gray naming/string hardening
  Why: The previous implementation incorrectly treated a temporarily blank first-start AppsFlyer UID as a local-game decision. The active reference proceeds to WebView and gathers Advertising ID/Install Referrer asynchronously. App-owned gray packages/files/classes/methods were also still semantically obvious.
  Impacted files: gray-owned helpers under `core/n2`, `data/{m1,u6,v8}`, `domain/p4`, `presentation/{k7,t6}`, DI/navigation/application startup, version catalog, app Gradle, ProGuard rules/dictionary and `.claude/memory/**`
  Verification: debug, lint and release/R8 GREEN; release DEX has no plaintext direct target or old app-owned gray identifiers; unit-test source count zero; live identifier/referrer egress intentionally not run without explicit authorization

- Date: 2026-08-13
  Decision: Enable exact WebView and POST diagnostics under Logcat tag `AAA` in debug builds only
  Why: The owner explicitly requested fast visibility into URLs entering WebView and the target/body/result sent by POST. The logs are guarded by `BuildConfig.DEBUG` because the payload can contain attribution identifiers and raw Install Referrer data.
  Impacted files: `app/src/main/java/com/lilyxgame/c/data/v8/Q5.kt`, `app/src/main/java/com/lilyxgame/c/presentation/k7/X7.kt`, `.claude/memory/{gray-profile,workflow-state,decision-log}.md`
  Verification: `:app:assembleDebug` GREEN; gray behavior and game files unchanged

- Date: 2026-08-13
  Decision: Await the complete attribution POST to the full validated target before opening WebView and migrate stale terminal state at revision 6
  Why: Owner logs proved referrer and POST succeeded but the parallel initial WebView GET received main-frame 403 and triggered the correct local cutoff. Active GreenForestPot performs providers → POST completion → WebView sequentially, eliminating this race.
  Impacted files: `app/src/main/java/com/lilyxgame/c/domain/p4/M8.kt`, `app/src/main/java/com/lilyxgame/c/data/u6/D4.kt`, `app/src/main/java/com/lilyxgame/c/di/AppModule.kt`, `.claude/memory/**`; game, WebView settings/redirects and cutoff code unchanged
  Verification: debug and release/R8 builds GREEN; corrected debug APK installed successfully on the physical device; source-order and release DEX checks GREEN; repeated live attribution egress/screenshot pending explicit authorization

- Date: 2026-08-13
  Decision: Complete exact GreenForestPot POST parity, require a real AppsFlyer identity, persist the final WebView URL before navigation, and migrate stale state at revision 7
  Why: The owner explicitly selected GreenForestPot as the working source of truth. Its launch contract rejects blank identity, awaits providers and the full-target POST, then stores and opens the UID query URL. App-owned diagnostic strings were also moved behind the encoded vault.
  Impacted files: `core/n2/P9.kt`, `data/v8/Q5.kt`, `data/u6/D4.kt`, `domain/p4/M8.kt`, `presentation/k7/X7.kt`, `.claude/memory/**`; game, manifest, Gradle, dependencies, redirects and initial cutoff unchanged
  Verification: debug and release/R8 GREEN; source and release DEX leak audits GREEN; live attribution POST/GET remains an explicitly authorized device check

- Date: 2026-08-18
  Decision: Keep Google registration inside the site-created popup WebView through its HTTP(S) callback and allow device rotation only on the WebView route
  Why: The supplied recording showed Google opening in a Custom Tab, which separated the final callback from the originating WebView, while the manifest portrait policy prevented landscape. The popup now closes and wakes its opener only after the non-Google callback settles; launch/game portrait behavior remains unchanged.
  Impacted files: `app/src/main/java/com/lilyxgame/c/presentation/k7/{N4,X7}.kt`, `.claude/memory/**`; launch decision, providers, POST, persistence, manifest, Gradle and game files untouched
  Verification: `:app:assembleDebug` GREEN; live Google callback and rotation screenshots remain pending explicit attribution-identifier egress authorization
