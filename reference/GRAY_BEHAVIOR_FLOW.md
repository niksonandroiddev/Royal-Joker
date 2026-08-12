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
