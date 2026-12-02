# Current initial-page policy — 2026-10-06

Only pending main-WebView main-frame HTTP 403 causes a new permanent local fallback. Connection errors and all other HTTP/POST errors do not cause this cutoff. There is no elapsed-time acceptance or local-game transition. Capture the exact full URI immediately before the initial loadUrl, including saved-target reopen. Main onPageFinished must match latest started and live URLs, be HTTPS with a nonblank host and no user-info, and differ from the initial full URL string. Accept/reveal immediately once; equal/no-finish loads can remain hidden indefinitely. Changed URL does not prove successful HTTP status.

After acceptance, save the accepted final onPageFinished URL for the next launch, including reopened targets. The original initial load URL is only this session’s comparison baseline. On cutoff latch synchronously, cancel any in-flight POST coroutine, attempt saved-target removal and fallback persistence, then navigate locally once. IOException permits session-only fallback. Existing persisted fallback flags are not reset. Retain independent OAuth popup delays and provider/socket timeouts. See reference/WEBVIEW_RUNTIME_CONTRACT.md. This policy supersedes older gate instructions and historical verification below. Source updated; the existing requirement for a different full URL still applies to saved-target reopen. Builds, lint, automated tests and device/live checks were intentionally not run at the owner's request. No new logs, SDKs or game changes.

# Orchestration Flow

## Goal

Turn a rough user request into a clean phased workflow.

## Standard production order

1. intake and memory setup
2. game planning
3. game build
4. gray planning
5. gray apply
6. gray audit

## Routing rules

- If the user is still describing the idea, stay in intake.
- If the idea is clear but file scope is not, route to `game-plan`.
- If the game scope is approved, route to `game-build`.
- If the game exists and the gray layer needs analysis, route to `gray-plan`.
- If the gray scope is approved, route to `gray-apply`.
- If code changed, route to `gray-audit` or a game build verification pass.

## Principle

One phase, one owner, one recommended next command.
