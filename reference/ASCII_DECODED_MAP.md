# Current initial-page policy — 2026-10-06

Only pending main-WebView main-frame HTTP 403 causes a new permanent local fallback. Connection errors and all other HTTP/POST errors do not cause this cutoff. There is no elapsed-time acceptance or local-game transition. Capture the exact full URI immediately before the initial loadUrl, including saved-target reopen. Main onPageFinished must match latest started and live URLs, be HTTPS with a nonblank host and no user-info, and differ from the initial full URL string. Accept/reveal immediately once; equal/no-finish loads can remain hidden indefinitely. Changed URL does not prove successful HTTP status.

After acceptance, save the accepted final onPageFinished URL for the next launch, including reopened targets. The original initial load URL is only this session’s comparison baseline. On cutoff latch synchronously, cancel any in-flight POST coroutine, attempt saved-target removal and fallback persistence, then navigate locally once. IOException permits session-only fallback. Existing persisted fallback flags are not reset. Retain independent OAuth popup delays and provider/socket timeouts. See reference/WEBVIEW_RUNTIME_CONTRACT.md. This policy supersedes older gate instructions and historical verification below. Source updated; the existing requirement for a different full URL still applies to saved-target reopen. Builds, lint, automated tests and device/live checks were intentionally not run at the owner's request. No new logs, SDKs or game changes.

# ASCII Decoded Map

This file explains the important current values hidden behind `Cx.d(intArrayOf(...))`.

## Core helper

- `Cx.d(...)`: int arrays -> string
- `Cx.u(...)`: URL-encode
- `Cx.s(...)`: AES/CBC helper used where needed

## Active Remote Config

- active key: `card`
- historical `element1/2/3` values belong to the raw Pokie reference only

## Gray vault fields

- saved link
- launched flag
- saved AppsFlyer identity used for OneSignal/login reuse

The exact store name and keys are intentionally encoded in source. Preserve the single launched flag and AppsFlyer identity contract.

## Web route and scheme markers

- `browser_fallback_url`
- `about:blank`
- `http`
- `https`
- `mailto:`
- `tel:`
- `intent://`
- `#Intent;`
- `market://details?id=`
- `https://play.google.com/store/apps/details?id=`

## Current parameter pieces

- `appsflyer_id`
- `adv_id`
- `referrer`

## Provider details

- ad id binder package: `com.google.android.gms`
- ad id action: `com.google.android.gms.ads.identifier.service.START`
- ad id interface token: `com.google.android.gms.ads.identifier.internal.IAdvertisingIdService`
- install-referrer fallback: `null`

## Current host routing contract

- keep in WebView:
  - `oauth.telegram.org`
- open outside the WebView:
  - `t.me`
  - `telegram.me`
  - `telegram.dog`
  - `playid.onelink.me`

## Launch assets to confirm during intake

- live video raw resource: `card`
- entry logo / side art: `logo`
- no rotating bottom caption text unless the new app explicitly wants it
