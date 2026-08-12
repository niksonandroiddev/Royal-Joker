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
