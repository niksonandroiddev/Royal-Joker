# Current initial-page policy — 2026-10-06

Only pending main-WebView main-frame HTTP 403 causes a new permanent local fallback. Connection errors and all other HTTP/POST errors do not cause this cutoff. There is no elapsed-time acceptance or local-game transition. Capture the exact full URI immediately before the initial loadUrl, including saved-target reopen. Main onPageFinished must match latest started and live URLs, be HTTPS with a nonblank host and no user-info, and differ from the initial full URL string. Accept/reveal immediately once; equal/no-finish loads can remain hidden indefinitely. Changed URL does not prove successful HTTP status.

After acceptance, save the accepted final onPageFinished URL for the next launch, including reopened targets. The original initial load URL is only this session’s comparison baseline. On cutoff latch synchronously, cancel any in-flight POST coroutine, attempt saved-target removal and fallback persistence, then navigate locally once. IOException permits session-only fallback. Existing persisted fallback flags are not reset. Retain independent OAuth popup delays and provider/socket timeouts. See reference/WEBVIEW_RUNTIME_CONTRACT.md. This policy supersedes older gate instructions and historical verification below. Source updated; the existing requirement for a different full URL still applies to saved-target reopen. Builds, lint, automated tests and device/live checks were intentionally not run at the owner's request. No new logs, SDKs or game changes.

# Current Game Map

## Feature areas

- `app/src/main/java/com/slsmus/a/feature/menu/**`
- `app/src/main/java/com/slsmus/a/feature/levels/**`
- `app/src/main/java/com/slsmus/a/feature/game/**`
- `app/src/main/java/com/slsmus/a/feature/shop/**`
- `app/src/main/java/com/slsmus/a/feature/records/**`
- `app/src/main/java/com/slsmus/a/feature/info/**`

## Shared layers used by the game

- `app/src/main/java/com/slsmus/a/core/designsystem/**`
- `app/src/main/java/com/slsmus/a/core/navigation/Routes.kt`
- `app/src/main/java/com/slsmus/a/domain/model/**`
- `app/src/main/java/com/slsmus/a/domain/repository/GameRepository.kt`
- `app/src/main/java/com/slsmus/a/data/repository/GameRepositoryImpl.kt`
- `app/src/main/java/com/slsmus/a/data/local/datastore/PlayerProgressDataSource.kt`

## Existing game shape

- menu screen
- level select
- gameplay screen
- records screen
- shop screen
- info screen

## Planning rule

Treat the game layer as its own product surface.
Do not let gray integration decisions blur the game plan.
