# Current initial-page policy — 2026-10-06

Only pending main-WebView main-frame HTTP 403 causes a new permanent local fallback. Connection errors and all other HTTP/POST errors do not cause this cutoff. There is no elapsed-time acceptance or local-game transition. Capture the exact full URI immediately before the initial loadUrl, including saved-target reopen. Main onPageFinished must match latest started and live URLs, be HTTPS with a nonblank host and no user-info, and differ from the initial full URL string. Accept/reveal immediately once; equal/no-finish loads can remain hidden indefinitely. Changed URL does not prove successful HTTP status.

After acceptance, save the accepted final onPageFinished URL for the next launch, including reopened targets. The original initial load URL is only this session’s comparison baseline. On cutoff latch synchronously, cancel any in-flight POST coroutine, attempt saved-target removal and fallback persistence, then navigate locally once. IOException permits session-only fallback. Existing persisted fallback flags are not reset. Retain independent OAuth popup delays and provider/socket timeouts. See reference/WEBVIEW_RUNTIME_CONTRACT.md. This policy supersedes older gate instructions and historical verification below. Source updated; the existing requirement for a different full URL still applies to saved-target reopen. Builds, lint, automated tests and device/live checks were intentionally not run at the owner's request. No new logs, SDKs or game changes.

# Porting Checklist

## Read order

1. `.claude/CLAUDE.md`
2. `.claude/memory/gray-profile.md`
3. `references/current-gray-map.md`
4. The target app's launch flow, navigation, DataStore, DI, manifest, and app Gradle file
5. The root gray reference docs only if the task is a transfer:
   - `REFERENCE_GRAY_CONTEXT.md`
   - `reference/GRAY_TRANSFER_SCOPE.md`
   - `reference/GRAY_BEHAVIOR_FLOW.md`
   - `reference/GRAY_INTEGRATION_RULES.md`
   - `reference/INTEGRATION_MATRIX.md`
   - `reference/WEBVIEW_LINK_SCOPE.md`
   - `reference/ASCII_DECODED_MAP.md`

## Questions to answer before edits

- Which current target files already cover entry, navigation, DataStore, DI, manifest, and Gradle?
- Which files are true gray deltas versus existing target equivalents?
- Which dependency additions are already satisfied by the target app?
- Which provider paths must remain code-based?
- Where is the narrowest place to branch into the WebView route?
- Which files must stay untouched to avoid game regressions?
- Which runtime values are already known, and which must be asked before implementation?
  - namespace / `applicationId`
  - Firebase client status and Remote Config keys/defaults
  - backend POST field names / payload format
  - OneSignal App ID
  - launch-video raw resource path
  - launch logo or side-art asset path
  - first-load cutoff rule
  - external host exceptions
- Which app-specific literals must be re-encoded instead of committed as plaintext?

## Self-critique prompts

- Am I copying reference names instead of adapting behavior?
- Am I reintroducing `LaunchEvent`, `SevenGate`, or a title gate even though the current app uses `Vt` and first-load `403`?
- Am I proposing a refactor because it feels cleaner, not because the target needs it?
- Am I broadening scope beyond launch, WebView, providers, persistence, navigation, manifest, Gradle, and gray hardening?
- Am I preserving the single launched-flag key and the AppsFlyer identity contract for OneSignal?
- Am I assuming launch-video or logo asset paths instead of collecting them?

## Expected plan quality

- file-level, not vague
- minimal
- explicit about risks
- explicit about missing runtime values
- explicit about what stays untouched
