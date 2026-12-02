# Current initial-page policy — 2026-10-06

Only pending main-WebView main-frame HTTP 403 causes a new permanent local fallback. Connection errors and all other HTTP/POST errors do not cause this cutoff. There is no elapsed-time acceptance or local-game transition. Capture the exact full URI immediately before the initial loadUrl, including saved-target reopen. Main onPageFinished must match latest started and live URLs, be HTTPS with a nonblank host and no user-info, and differ from the initial full URL string. Accept/reveal immediately once; equal/no-finish loads can remain hidden indefinitely. Changed URL does not prove successful HTTP status.

After acceptance, save the accepted final onPageFinished URL for the next launch, including reopened targets. The original initial load URL is only this session’s comparison baseline. On cutoff latch synchronously, cancel any in-flight POST coroutine, attempt saved-target removal and fallback persistence, then navigate locally once. IOException permits session-only fallback. Existing persisted fallback flags are not reset. Retain independent OAuth popup delays and provider/socket timeouts. See reference/WEBVIEW_RUNTIME_CONTRACT.md. This policy supersedes older gate instructions and historical verification below. Source updated; the existing requirement for a different full URL still applies to saved-target reopen. Builds, lint, automated tests and device/live checks were intentionally not run at the owner's request. No new logs, SDKs or game changes.

# Reference Folder

Keep only the gray transfer material that helps future agents map behavior safely.

## Current rule

- The active source of truth is the current IceLuck docs in `.claude/memory/gray-profile.md` plus the root `reference/*.md` summaries.
- `reference/pokie7/` and `reference/pokie7-gray/` are historical raw comparison sets, not the direct template to copy.

## What this folder should answer

- which gray files are safe to study
- which behaviors belong to launch, WebView, URL routing, providers, and persistence
- which manifest / Gradle / ProGuard pieces matter
- which runtime values must be collected before coding

## Current ready-made sets

- `reference/pokie7/`
  - broader historical transfer set
- `reference/pokie7-gray/`
  - stricter historical gray-only set

## Maintenance rule

When the shipped gray flow changes, update:

- `.claude/memory/gray-profile.md`
- `reference/GRAY_BEHAVIOR_FLOW.md`
- `reference/WEBVIEW_LINK_SCOPE.md`
- `reference/GRAY_INTEGRATION_RULES.md`
- `reference/GRAY_ASCII_MAP.md`
