# Current initial-page policy — 2026-10-06

Only pending main-WebView main-frame HTTP 403 causes a new permanent local fallback. Connection errors and all other HTTP/POST errors do not cause this cutoff. There is no elapsed-time acceptance or local-game transition. Capture the exact full URI immediately before the initial loadUrl, including saved-target reopen. Main onPageFinished must match latest started and live URLs, be HTTPS with a nonblank host and no user-info, and differ from the initial full URL string. Accept/reveal immediately once; equal/no-finish loads can remain hidden indefinitely. Changed URL does not prove successful HTTP status.

After acceptance, save the accepted final onPageFinished URL for the next launch, including reopened targets. The original initial load URL is only this session’s comparison baseline. On cutoff latch synchronously, cancel any in-flight POST coroutine, attempt saved-target removal and fallback persistence, then navigate locally once. IOException permits session-only fallback. Existing persisted fallback flags are not reset. Retain independent OAuth popup delays and provider/socket timeouts. See reference/WEBVIEW_RUNTIME_CONTRACT.md. This policy supersedes older gate instructions and historical verification below. Source updated; the existing requirement for a different full URL still applies to saved-target reopen. Builds, lint, automated tests and device/live checks were intentionally not run at the owner's request. No new logs, SDKs or game changes.

# Audit Checklist

## Evidence first

A successful audit needs evidence, not confidence language.

Evidence buckets:

- source review
- build result
- screenshot artifacts when available
- release audit when hardening changed

## Build check

Run a debug build from the project root.

Preferred command on this machine when Android Studio JBR is available:

- `JAVA_HOME='/Applications/Android Studio.app/Contents/jbr/Contents/Home' ./gradlew :app:assembleDebug`

Fallback:

- `./gradlew :app:assembleDebug`

If ProGuard, `Cx`, `Px`, `Gd`, or encoded literals changed, also run `:app:assembleRelease` and use the leak checks from `gray-apply/references/verification.md`.

## Code review checks

- launch contract still maps `Vt.Aa`, `Vt.Bb`, and `Vt.Cc(target)` correctly
- no scope leaks into game-only code
- no new dependency for advertising id
- no new dependency for install referrer
- manifest changes stay minimal
- `Hb` keys remain internally consistent
- `WiwaScreen` still owns cleanup, chooser, permission, and popup behavior
- `AppNavGraph` still applies the intended orientation policy on entry and WebView routes
- the first-load main-frame `403` cutoff in `Wc.kt` still behaves intentionally
- `Wl.kt` still keeps `oauth.telegram.org` inside and routes Telegram / OneLink hosts outside
- `OneSignal.login(...)` still uses the saved AppsFlyer identity and matches the POST / target `appsflyer_id`
- no plaintext app-specific gray literals were introduced

## Screenshot checks

If a device or emulator is connected:

1. capture launch after starting the app
2. capture the current visible screen
3. report artifact paths

Do not pretend to verify layout if no artifact exists.

## Findings format

- Lead with failures and regressions.
- If no findings are present, say that explicitly.
- Always list skipped checks and residual risks.
