# Current initial-page policy — 2026-10-06

Only pending main-WebView main-frame HTTP 403 causes a new permanent local fallback. Connection errors and all other HTTP/POST errors do not cause this cutoff. There is no elapsed-time acceptance or local-game transition. Capture the exact full URI immediately before the initial loadUrl, including saved-target reopen. Main onPageFinished must match latest started and live URLs, be HTTPS with a nonblank host and no user-info, and differ from the initial full URL string. Accept/reveal immediately once; equal/no-finish loads can remain hidden indefinitely. Changed URL does not prove successful HTTP status.

After acceptance, save the accepted final onPageFinished URL for the next launch, including reopened targets. The original initial load URL is only this session’s comparison baseline. On cutoff latch synchronously, cancel any in-flight POST coroutine, attempt saved-target removal and fallback persistence, then navigate locally once. IOException permits session-only fallback. Existing persisted fallback flags are not reset. Retain independent OAuth popup delays and provider/socket timeouts. See reference/WEBVIEW_RUNTIME_CONTRACT.md. This policy supersedes older gate instructions and historical verification below. Source updated; the existing requirement for a different full URL still applies to saved-target reopen. Builds, lint, automated tests and device/live checks were intentionally not run at the owner's request. No new logs, SDKs or game changes.

# Game Profile

## Identity

- Game name: Joker's Jewels: Classic Slot (in-app subtitle copy includes "MASQUERADE HEIST")
- Genre: match-3 / jewel-collection with level map, boosters, collection, and daily gift
- UI framework: Jetpack Compose with Navigation-Compose and Koin DI. NO XML layouts, NO ViewBinding, NO Fragments.
- Window policy: single `MainActivity`, `launchMode="singleTask"`, `screenOrientation="portrait"` declared in the manifest
- Orientation: portrait, enforced at the manifest activity level
- Theme: `Theme.ClassicJewels`; jewel/masquerade art styling
- Content restriction: user-visible gambling-style wording restrictions carried over from prior apps still apply to copy review

## Current gameplay / scope

- Game layer appears structurally COMPLETE on arrival (engine, level model, save/progression, audio, DI all present).
- NOT yet explicitly confirmed frozen by the user — do not assume out-of-scope status until confirmed. Treat as "complete, freeze pending confirmation".
- Flow: `SplashScreen` -> `MainMenuScreen` -> `MapScreen` -> gameplay, plus collection / gift+help / profile branches.

## Screens

- `presentation/screens/SplashScreen.kt`
- `presentation/screens/MainMenuScreen.kt`
- `presentation/screens/MapScreen.kt`
- `presentation/screens/CollectionScreens.kt`
- `presentation/screens/GiftAndHelpScreens.kt`
- `presentation/screens/ProfileScreens.kt`
- `presentation/screens/ScreenScaffold.kt` (shared scaffold)
- `presentation/game/**` (gameplay screen layer)
- Routing: `navigation/AppNavHost.kt` (Navigation-Compose). Gray entry/WebView destinations must be added here.

## Code layout

- `game/engine/**`, `game/level/**`, `game/model/**` — match-3 engine and level data
- `data/SaveData.kt`, `data/SaveCodec.kt`, `data/SaveRepository.kt` — game progression persistence
- `domain/**`, `audio/**`, `ui/assets/**`, `ui/components/**`, `ui/theme/**`
- `di/AppModule.kt` — Koin module

## Data

- Game progress store: `data/SaveRepository.kt` with `SaveCodec` encoding
- Gray persistence: implemented in its own DataStore, separate from `SaveRepository`; includes a one-time state-revision migration for the pre-parity stuck terminal flag

## Assets

- Gray launch video: `raw/jok.mp4` (wired as a full-viewport center-cropped `TextureView` background)
- Candidate gray launch logo: `drawable/logo_classic_jewels.png` (UNCONFIRMED)
- Game art: `bg_main_menu.png`, `bg_gameplay.png`, `bg_vault_map.png`, `jewel_*.png`, `special_*.png`, `obstacle_*.png`, `reward_*.png`, `booster_golden_key.png`, `ui_*.png`

## Scope Guard

- Do not modify game engine, screens, save system, or art during gray work unless explicitly asked.
- Do not rewrite the Compose game layer to match any fragment-based reference project.
- Preserve the manifest portrait lock and `singleTask` launch mode when adding gray routes; a gray WebView route that needs flexible orientation must change orientation at runtime, not by editing the game's manifest policy.
