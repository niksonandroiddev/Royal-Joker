# Current initial-page policy — 2026-10-06

Only pending main-WebView main-frame HTTP 403 causes a new permanent local fallback. Connection errors and all other HTTP/POST errors do not cause this cutoff. There is no elapsed-time acceptance or local-game transition. Capture the exact full URI immediately before the initial loadUrl, including saved-target reopen. Main onPageFinished must match latest started and live URLs, be HTTPS with a nonblank host and no user-info, and differ from the initial full URL string. Accept/reveal immediately once; equal/no-finish loads can remain hidden indefinitely. Changed URL does not prove successful HTTP status.

After acceptance, save the accepted final onPageFinished URL for the next launch, including reopened targets. The original initial load URL is only this session’s comparison baseline. On cutoff latch synchronously, cancel any in-flight POST coroutine, attempt saved-target removal and fallback persistence, then navigate locally once. IOException permits session-only fallback. Existing persisted fallback flags are not reset. Retain independent OAuth popup delays and provider/socket timeouts. See reference/WEBVIEW_RUNTIME_CONTRACT.md. This policy supersedes older gate instructions and historical verification below. Source updated; the existing requirement for a different full URL still applies to saved-target reopen. Builds, lint, automated tests and device/live checks were intentionally not run at the owner's request. No new logs, SDKs or game changes.

# IceLuck

## Current target override (2026-07-22)

- The active project in this workspace is now `Royal Joker`, superseding the previous `Joke and Juice` / `Joker and Fruits` (`com.xq.archero` / `com.rvappstudios.jigsaw.pu`) target. That target is retired.
- App label / game name: `Royal Joker`.
- Current namespace: `com.gaimstudio.knigh`.
- Current applicationId: `com.vizta.wef`.
- Release keystore committed: `com.vizta.wef.jks`.
- Current game layer is XML/ViewBinding + Navigation Fragment + Koin, no Compose; game scope is COMPLETE and final: `PreviewScreenFragment` -> `GameScreenFragment` (two screens).
- `MainActivity` uses AndroidX `enableEdgeToEdge()` with transparent system bars; game roots apply system-bar/display-cutout insets so backgrounds extend behind the bars without controls being obscured.
- Gray subsystem is implemented and distributed through the existing architecture (no obvious `gray/**` source package). Neutral Navigation entry points are `K4Fragment` (launch) and `P7Fragment` (WebView); gray-owned data/provider/use-case helpers live under short neutral subpackages in `core`, `data`, `domain`, `di`, and `utils`.
- `app/google-services.json` present and matches `com.vizta.wef`.
- Confirmed gray runtime profile values gathered ahead of `/gray-plan`:
  - Remote Config key: `loyal`
  - Launch video resource: `app/src/main/res/raw/royal.mp4` (wired into launch and WebView loading surfaces)
  - OneSignal App ID: `97341bd4-0e0b-432c-bc7a-c0fdda3016cc`
  - AppsFlyer dev key: `jAvZCoygo69rthjUr3jsJg`
  - POST field contract: reuse established standard — JSON `appsflyer_id` / `adv_id` / `referrer`; the saved `appsflyer_id` identity slot is reused for the WebView target query parameter and `OneSignal.login(...)`
Initial-page cutoff is pending main-WebView main-frame HTTP 403 only. Connection/resource/popup/later errors do not create permanent fallback. Follow the current initial-page contract.
  - External host handling: standard Telegram/OneLink rules, no known app-specific exceptions
  - Launch/loading top logo: `drawable/main_tv.webp`; target/POST URL comes from Remote Config; Min/Target SDK: 24/36
- Historical `com.raventurn.realcoa`, `com.brainsoft.survive99days.fore`, `EntryScreen`, `WiwaScreen`, `Routes`, `Hb`, `Q0Fragment`, `R8Fragment`, and all other prior-app-specific references below are stale unless a future task explicitly restores that project shape. The gray-owned/out-of-scope file lists below describe the retired `com.raventurn.realcoa` project shape and do not apply to the current Royal Joker bundle; they will be replaced once gray-plan/gray-apply run for Royal Joker.

- This repository contains two layers:
  - the playable memory game
  - the gray launch-routing and WebView subsystem
- Use the studio workflow in this order for new project work:
  1. `/studio-start` for intake and routing
  2. `/memory-sync` after stable requirements or decisions change
  3. `/game-plan` before game implementation
  4. `/game-build` after the game scope is approved
  5. `/gray-plan` before gray integration
  6. `/gray-apply` after the gray scope is approved
  7. `/gray-audit` for build, scope review, and screenshot proof
- Use the gray workflow in this order when the task touches launch, WebView, gray persistence, gray providers, or gray hardening:
  1. `/gray-plan` for scope mapping and risk review
  2. `/gray-apply` after the plan or file list is approved
  3. `/gray-audit` for build, scope review, release-audit checks, and screenshot artifacts
- Internal memory lives in:
  - `.claude/memory/project-brief.md`
  - `.claude/memory/game-profile.md`
  - `.claude/memory/gray-profile.md`
  - `.claude/memory/decision-log.md`
  - `.claude/memory/workflow-state.md`
- Before major planning or implementation work, read the memory files first.
- After stable decisions, update memory before continuing to the next phase.
- Keep gray changes surgical. Do not rewrite the game architecture to match `reference/pokie7` or `reference/pokie7-gray`.
- The current gray source of truth is:
  - `.claude/memory/gray-profile.md`
  - `reference/GRAY_BEHAVIOR_FLOW.md`
  - `reference/WEBVIEW_LINK_SCOPE.md`
  - `reference/GRAY_INTEGRATION_RULES.md`
- Treat these files and directories as gray-owned in the current app:
  - `app/src/main/java/com/raventurn/realcoa/core/util/Cx.kt`
  - `app/src/main/java/com/raventurn/realcoa/core/util/Gd.kt`
  - `app/src/main/java/com/raventurn/realcoa/core/util/Or.kt`
  - `app/src/main/java/com/raventurn/realcoa/core/util/Px.kt`
  - `app/src/main/java/com/raventurn/realcoa/core/util/Vb.kt`
  - `app/src/main/java/com/raventurn/realcoa/domain/model/Vt.kt`
  - `app/src/main/java/com/raventurn/realcoa/domain/usecase/cn/**`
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
  - `app/src/main/java/com/raventurn/realcoa/presentation/screen/entry/**`
  - `app/src/main/java/com/raventurn/realcoa/presentation/screen/wiwa/**`
  - `app/src/main/java/com/raventurn/realcoa/presentation/component/PhotoSheet.kt`
  - `app/src/main/java/com/raventurn/realcoa/presentation/navigation/**`
  - `app/src/main/java/com/raventurn/realcoa/di/Module.kt`
  - `app/src/main/java/com/raventurn/realcoa/RoundSequenceApp.kt`
  - `app/src/main/AndroidManifest.xml`
  - `app/build.gradle.kts`
  - `app/proguard-rules.pro`
  - gray-specific launch assets such as `app/src/main/res/raw/wh.mp4` and the entry logo used by `EntryScreen`
- Treat these areas as out of scope unless the user explicitly asks:
  - `app/src/main/java/com/raventurn/realcoa/presentation/screen/SequencePredictorScreen.kt`
  - `app/src/main/java/com/raventurn/realcoa/presentation/screen/CatchRushScreen.kt`
  - `app/src/main/java/com/raventurn/realcoa/presentation/screen/MemoryFlashScreen.kt`
  - `app/src/main/java/com/raventurn/realcoa/presentation/screen/DodgeStormScreen.kt`
  - `app/src/main/java/com/raventurn/realcoa/presentation/screen/TreasureTrailScreen.kt`
  - `app/src/main/java/com/raventurn/realcoa/presentation/screen/WheelScreen.kt`
  - `app/src/main/java/com/raventurn/realcoa/presentation/screen/MenuScreen.kt`
  - `app/src/main/java/com/raventurn/realcoa/presentation/screen/ShopScreen.kt`
  - `app/src/main/java/com/raventurn/realcoa/presentation/screen/RecordsScreen.kt`
  - `app/src/main/java/com/raventurn/realcoa/presentation/screen/InfoScreen.kt`
  - `app/src/main/java/com/raventurn/realcoa/data/repository/GameRepositoryImpl.kt`
  - `app/src/main/java/com/raventurn/realcoa/data/local/datastore/PlayerProgressDataSource.kt`
  - game models, sounds, and unrelated art assets
- Launch behavior contract in this repo:
  - `Routes.ENTRY` is the start destination
  - `Vt.Aa` opens the local game branch through `Routes.CRAZ`
  - `Vt.Bb` keeps the user on the entry flow and shows the no-internet dialog
  - `Vt.Cc(target)` opens the WebView route `${Routes.WIWA}/{target}`
- Gray UI behavior contract in this repo:
  - `EntryScreen` forces portrait orientation through `Or(...)`
  - `WiwaScreen` restores flexible orientation through `Or(...)`
  - `EntryContent` is the shared loading visual for launch and pre-page-ready WebView loading
  - launch visuals now use only the top logo plus a progress bar; the old rotating bottom text is retired
  - the WebView cutoff is the first main-frame HTTP `403` on the initial load; title-based gates are obsolete and must not be reintroduced
- `../PurpleFun` is the source-of-truth sibling app for the latest Telegram OAuth and `playid.onelink.me` routing behavior.
- Keep `oauth.telegram.org` inside the WebView so Telegram auth can post back to the opener.
- Route `t.me`, `telegram.me`, `telegram.dog`, and `playid.onelink.me` outside the WebView; Telegram hosts should prefer `org.telegram.messenger` instead of Custom Tabs.
- Treat `Hb.r3()` as the saved AppsFlyer identity slot for push/login wiring. `OneSignal.login(...)` must use the same `appsflyer_id` value that is sent in the gray POST and appended to the WebView target.
- Preserve the current code-based providers:
  - advertising id via `app/src/main/java/com/raventurn/realcoa/data/repository/AdImpl.kt` and `binder/Bd.kt`
  - install referrer via `app/src/main/java/com/raventurn/realcoa/data/repository/RfImpl.kt` and `data/repository/re/**`
- Prefer local consistency over reference naming. Keep the current `com.raventurn.realcoa` package structure, Koin setup, and navigation model.
- For new gray work, default to uniqueness and hardening rules unless the user explicitly relaxes them:
  - fresh, non-reference naming for gray-only additions
  - app-specific literals encoded through `Cx.d(intArrayOf(...))`
  - no plaintext Firebase keys, endpoint hosts, OneSignal ids, DataStore names, or POST field names in committed source
  - release hardening through R8/ProGuard remains enabled
  - manual control-flow flattening and opaque predicates stay confined to narrow gray paths, not the broader game layer
- Before `/gray-plan` or `/gray-apply`, ask only for the missing runtime profile values:
  - `applicationId` and namespace
  - Firebase project/client status and whether `app/google-services.json` must be replaced
  - Remote Config key names and defaults
  - POST field names and backend contract
  - OneSignal App ID
  - live launch-video resource path
  - launch logo or side-art asset path
  - whether the first-load cutoff is still `403` or changed
  - external host handling exceptions
- When a task changes gray launch, WebView, providers, persistence, or hardening behavior:
  - finish with a debug build
  - if ProGuard, encoded literals, or release hardening changed, also run a release build and a dex leak audit
  - if `adb` sees a device or emulator, capture at least one launch screenshot and one current-screen screenshot
  - never claim UI verification unless artifacts were actually produced, or explicitly state that the visual check could not run
