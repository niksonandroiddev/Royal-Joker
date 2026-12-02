# Current initial-page policy — 2026-10-06

Only pending main-WebView main-frame HTTP 403 causes a new permanent local fallback. Connection errors and all other HTTP/POST errors do not cause this cutoff. There is no elapsed-time acceptance or local-game transition. Capture the exact full URI immediately before the initial loadUrl, including saved-target reopen. Main onPageFinished must match latest started and live URLs, be HTTPS with a nonblank host and no user-info, and differ from the initial full URL string. Accept/reveal immediately once; equal/no-finish loads can remain hidden indefinitely. Changed URL does not prove successful HTTP status.

After acceptance, save the accepted final onPageFinished URL for the next launch, including reopened targets. The original initial load URL is only this session’s comparison baseline. On cutoff latch synchronously, cancel any in-flight POST coroutine, attempt saved-target removal and fallback persistence, then navigate locally once. IOException permits session-only fallback. Existing persisted fallback flags are not reset. Retain independent OAuth popup delays and provider/socket timeouts. See reference/WEBVIEW_RUNTIME_CONTRACT.md. This policy supersedes older gate instructions and historical verification below. Source updated; the existing requirement for a different full URL still applies to saved-target reopen. Builds, lint, automated tests and device/live checks were intentionally not run at the owner's request. No new logs, SDKs or game changes.

# Game File Map

## Primary game-owned files

- `app/src/main/java/com/slsmus/a/feature/menu/**`
- `app/src/main/java/com/slsmus/a/feature/levels/**`
- `app/src/main/java/com/slsmus/a/feature/game/**`
- `app/src/main/java/com/slsmus/a/feature/shop/**`
- `app/src/main/java/com/slsmus/a/feature/records/**`
- `app/src/main/java/com/slsmus/a/feature/info/**`
- `app/src/main/java/com/slsmus/a/domain/model/**`
- `app/src/main/java/com/slsmus/a/domain/repository/GameRepository.kt`
- `app/src/main/java/com/slsmus/a/data/repository/GameRepositoryImpl.kt`
- `app/src/main/java/com/slsmus/a/data/local/datastore/PlayerProgressDataSource.kt`
- `app/src/main/java/com/slsmus/a/core/designsystem/**`

## Usually gray-owned and out of scope

- `app/src/main/java/com/slsmus/a/feature/launch/**`
- `app/src/main/java/com/slsmus/a/feature/sl/**`
- `app/src/main/java/com/slsmus/a/domain/usecase/in/**`
- `app/src/main/java/com/slsmus/a/domain/usecase/k/**`
- `app/src/main/java/com/slsmus/a/domain/usecase/po/**`
- `app/src/main/java/com/slsmus/a/domain/usecase/sev/**`
- `app/src/main/java/com/slsmus/a/domain/usecase/sl/**`
- `app/src/main/java/com/slsmus/a/domain/usecase/ven/**`

## Editing principle

Keep the game patch focused on the approved experience and systems.
