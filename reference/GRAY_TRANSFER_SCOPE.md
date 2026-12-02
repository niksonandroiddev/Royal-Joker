# Current initial-page policy — 2026-10-06

Only pending main-WebView main-frame HTTP 403 causes a new permanent local fallback. Connection errors and all other HTTP/POST errors do not cause this cutoff. There is no elapsed-time acceptance or local-game transition. Capture the exact full URI immediately before the initial loadUrl, including saved-target reopen. Main onPageFinished must match latest started and live URLs, be HTTPS with a nonblank host and no user-info, and differ from the initial full URL string. Accept/reveal immediately once; equal/no-finish loads can remain hidden indefinitely. Changed URL does not prove successful HTTP status.

After acceptance, save the accepted final onPageFinished URL for the next launch, including reopened targets. The original initial load URL is only this session’s comparison baseline. On cutoff latch synchronously, cancel any in-flight POST coroutine, attempt saved-target removal and fallback persistence, then navigate locally once. IOException permits session-only fallback. Existing persisted fallback flags are not reset. Retain independent OAuth popup delays and provider/socket timeouts. See reference/WEBVIEW_RUNTIME_CONTRACT.md. This policy supersedes older gate instructions and historical verification below. Source updated; the existing requirement for a different full URL still applies to saved-target reopen. Builds, lint, automated tests and device/live checks were intentionally not run at the owner's request. No new logs, SDKs or game changes.

# Gray Transfer Scope

This is the strict reference set for moving only the gray launch-routing and WebView part into another app.

## Move only this

- launch routing logic
- entry-screen branching logic
- WebView screen and helpers
- popup WebView behavior
- chooser and permission handling
- saved link / launched flag / AppsFlyer identity state
- external URL routing
- Remote Config + AppsFlyer / advertising id / install referrer route assembly
- post-page-ready side effects
- gray-only hardening tied to this flow

## Do not touch these areas in the target app

- game screens
- game view models
- scoring logic
- game models
- unrelated assets, sounds, and animations
- unrelated theme or design code
- unrelated navigation destinations

## Important integration style

- add the gray part into the existing target architecture
- do not rewrite the target app to look like Pokie7
- do not replace the target DataStore; extend it only where necessary
- do not replace the target launch screen wholesale; add the missing launch-routing behavior
- do not replace the whole navigation graph; add only the WebView route and branch points you need

## Code-based providers that must stay code-based

- advertising id via local binder code
- install referrer via local AIDL-style code

Do not swap these parts for new dependencies just because the target app structure is different.

## Required intake before coding

Ask only for the missing values:

- namespace / `applicationId`
- Firebase client status and Remote Config keys/defaults
- backend POST field names / payload format
- OneSignal App ID
- launch-video raw resource path
- launch logo or side-art asset path
- first-load cutoff rule
- external host exceptions

## Output expectation for the agent

The result should be a small added subsystem, not a project-wide refactor.
