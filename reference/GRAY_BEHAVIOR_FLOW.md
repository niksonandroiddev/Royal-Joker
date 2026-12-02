# Current initial-page policy — 2026-10-06

Only pending main-WebView main-frame HTTP 403 causes a new permanent local fallback. Connection errors and all other HTTP/POST errors do not cause this cutoff. There is no elapsed-time acceptance or local-game transition. Capture the exact full URI immediately before the initial loadUrl, including saved-target reopen. Main onPageFinished must match latest started and live URLs, be HTTPS with a nonblank host and no user-info, and differ from the initial full URL string. Accept/reveal immediately once; equal/no-finish loads can remain hidden indefinitely. Changed URL does not prove successful HTTP status.

After acceptance, save the accepted final onPageFinished URL for the next launch, including reopened targets. The original initial load URL is only this session’s comparison baseline. On cutoff latch synchronously, cancel any in-flight POST coroutine, attempt saved-target removal and fallback persistence, then navigate locally once. IOException permits session-only fallback. Existing persisted fallback flags are not reset. Retain independent OAuth popup delays and provider/socket timeouts. See reference/WEBVIEW_RUNTIME_CONTRACT.md. This policy supersedes older gate instructions and historical verification below. Source updated; the existing requirement for a different full URL still applies to saved-target reopen. Builds, lint, automated tests and device/live checks were intentionally not run at the owner's request. No new logs, SDKs or game changes.

# Gray Behavior Flow

This file explains the current IceLuck gray flow in plain language.

## Launch flow

1. App starts on `Routes.ENTRY` and shows `EntryScreen`.
2. `EntryViewModel` asks the gray decision chain for a `Vt`.
3. If the launched flag is already true, go straight to the local game branch.
4. If there is no reachable network, stay on the entry flow and show the offline dialog.
5. If a saved link already exists, open the WebView route immediately.
6. Otherwise fetch `card`, gather the advertising id, install referrer, and the saved identity used as `appsflyer_id`.
7. POST JSON to the `card` URL using `appsflyer_id`, `adv_id`, and `referrer`.
8. Open the WebView route at the `card` URL with `appsflyer_id=...`.
9. Reuse that same saved identity value for `OneSignal.login(...)`.
10. If the first main-frame load returns HTTP `403`, mark launched and fall back to the game branch.

## WebView flow

- `WiwaScreen` loads the final URL.
- It shows the shared `EntryContent` loading visual until page-ready finishes.
- That loading visual now uses only the top logo and the progress bar; the old rotating bottom text is gone.
- It supports popup windows with a second temporary `WebView`.
- It supports chooser flow and camera permission.
- It saves the first resolved URL through the callback chain.
- It requests notification permission after the page is considered ready.
- It initializes OneSignal after page-ready and logs in with the saved AppsFlyer identity.
- It flushes cookies on stop and destroys WebViews on dispose.

## URL handling flow

- `about:blank` stays inside.
- `oauth.telegram.org` stays inside the main `WebView`.
- `t.me`, `telegram.me`, and `telegram.dog` escape toward Telegram.
- `playid.onelink.me` escapes via plain `ACTION_VIEW`.
- social/payment/messenger-like URLs can escape to Custom Tabs or external apps.
- `intent://`, `mailto:`, and `tel:` are handled outside the `WebView`.

## Persistence points

- saved link
- launched flag
- saved AppsFlyer identity for login reuse

## Obsolete behavior

- The old title-based cutoff is retired.
- The old `element1/2/3` and `wheel1/2/3` remote-config contracts are retired in the active app.
