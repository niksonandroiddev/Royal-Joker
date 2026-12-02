# Current initial-page policy — 2026-10-06

Only pending main-WebView main-frame HTTP 403 causes a new permanent local fallback. Connection errors and all other HTTP/POST errors do not cause this cutoff. There is no elapsed-time acceptance or local-game transition. Capture the exact full URI immediately before the initial loadUrl, including saved-target reopen. Main onPageFinished must match latest started and live URLs, be HTTPS with a nonblank host and no user-info, and differ from the initial full URL string. Accept/reveal immediately once; equal/no-finish loads can remain hidden indefinitely. Changed URL does not prove successful HTTP status.

After acceptance, save the accepted final onPageFinished URL for the next launch, including reopened targets. The original initial load URL is only this session’s comparison baseline. On cutoff latch synchronously, cancel any in-flight POST coroutine, attempt saved-target removal and fallback persistence, then navigate locally once. IOException permits session-only fallback. Existing persisted fallback flags are not reset. Retain independent OAuth popup delays and provider/socket timeouts. See reference/WEBVIEW_RUNTIME_CONTRACT.md. This policy supersedes older gate instructions and historical verification below. Source updated; the existing requirement for a different full URL still applies to saved-target reopen. Builds, lint, automated tests and device/live checks were intentionally not run at the owner's request. No new logs, SDKs or game changes.

# IceLuck

## Current target override (2026-07-31)

- The active app in this workspace is currently `Joker's Jewels: Classic Slot`, NOT the older `Royal Joker` / `com.vizta.wef`, `Joker and Fruits`, or `com.raventurn.realcoa` projects described in historical notes below.
- Current namespace: `com.lilyxgame.c`.
- Current applicationId: `com.lilyxgame.c` (namespace and applicationId are identical).
- Release keystore committed: `com.lilyxgame.c.jks`.
- Current game layer is **Jetpack Compose + Navigation-Compose + Koin** under `app/src/main/java/com/lilyxgame/c/**`. It is NOT XML/ViewBinding + Navigation Fragment. Application class `JewelsApp`, single activity `MainActivity` (`singleTask`, portrait). Game flow: `SplashScreen` -> `MainMenuScreen` -> `MapScreen`/gameplay + collection/gift/profile branches; screens live in `presentation/screens/**` and `presentation/game/**`, routing in `navigation/AppNavHost.kt`.
- Gray subsystem status: **NOT STARTED.** No gray source files, no gray dependencies, no gray routes, no `INTERNET` permission yet.
- Because this app is Compose, the gray launch entry and WebView must be built as **Compose destinations in `navigation/AppNavHost.kt`**, not fragments in a `nav_graph.xml`. Any fragment/XML-layout gray instructions elsewhere in this file are historical and do not apply to this bundle.
- Confirmed gray runtime values (2026-07-31): Remote Config key `je`; launch video `app/src/main/res/raw/jok.mp4`; OneSignal App ID `2045d31d-7bf8-4ff0-85f5-fe47a7794cf3`.
- STILL MISSING before `/gray-plan`: correct `google-services.json` (committed file is for the WRONG package `com.monopoly.dream.idle.king`, not `com.lilyxgame.c`), AppsFlyer dev key (or a "skip AppsFlyer" decision), POST field contract, launch logo asset (candidate `drawable/logo_classic_jewels.png`), first-load cutoff rule, external-host routing matrix, and explicit game-frozen confirmation.
- `com.google.gms.google-services` plugin is NOT yet applied; Firebase/OneSignal/AppsFlyer/WebView deps are NOT yet in `gradle/libs.versions.toml`.
- `isMinifyEnabled` is not yet configured for a gray build; there is no `app/proguard-rules.pro` gray keep set yet.
- Historical `com.gaimstudio.knigh`/`com.vizta.wef`, `com.raventurn.realcoa`, `com.brainsoft.survive99days.fore`, `PreviewScreenFragment`, `GameScreenFragment`, `GrayLaunchFragment`, `GrayWebViewFragment`, `EntryScreen`, `WiwaScreen`, `Routes`, `Hb`, `K4Fragment`, `P7Fragment`, `Q0Fragment`, `R8Fragment`, and `q9/**` / `gray/**` references below are stale unless a future task explicitly restores that project shape.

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
