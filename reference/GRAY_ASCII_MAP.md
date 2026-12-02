# Current initial-page policy — 2026-10-06

Only pending main-WebView main-frame HTTP 403 causes a new permanent local fallback. Connection errors and all other HTTP/POST errors do not cause this cutoff. There is no elapsed-time acceptance or local-game transition. Capture the exact full URI immediately before the initial loadUrl, including saved-target reopen. Main onPageFinished must match latest started and live URLs, be HTTPS with a nonblank host and no user-info, and differ from the initial full URL string. Accept/reveal immediately once; equal/no-finish loads can remain hidden indefinitely. Changed URL does not prove successful HTTP status.

After acceptance, save the accepted final onPageFinished URL for the next launch, including reopened targets. The original initial load URL is only this session’s comparison baseline. On cutoff latch synchronously, cancel any in-flight POST coroutine, attempt saved-target removal and fallback persistence, then navigate locally once. IOException permits session-only fallback. Existing persisted fallback flags are not reset. Retain independent OAuth popup delays and provider/socket timeouts. See reference/WEBVIEW_RUNTIME_CONTRACT.md. This policy supersedes older gate instructions and historical verification below. Source updated; the existing requirement for a different full URL still applies to saved-target reopen. Builds, lint, automated tests and device/live checks were intentionally not run at the owner's request. No new logs, SDKs or game changes.

# Gray ASCII Map

This is the short decode map for the active gray flow.

## Core helpers

- `Cx.d(...)`: int arrays -> string
- `Cx.u(...)`: URL-encode
- `Cx.s(...)`: AES/CBC helper where needed

## Active Remote Config

- current key: `joka`
- historical `element1/2/3` keys are not the active IceLuck contract

## Gray vault fields

- saved link
- launched flag
- saved AppsFlyer identity used for OneSignal/login reuse

Do not reintroduce split launch-flag keys.

## URL routing strings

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

## Current parameter names

- `appsflyer_id`
- `adv_id`
- `referrer`

## Provider details

- ad id binder package: `com.google.android.gms`
- ad id action: `com.google.android.gms.ads.identifier.service.START`
- ad id interface token: `com.google.android.gms.ads.identifier.internal.IAdvertisingIdService`
- install referrer fallback: `null`

## Current host routing contract

- keep in WebView:
  - `oauth.telegram.org`
- open outside the WebView:
  - `t.me`
  - `telegram.me`
  - `telegram.dog`
  - `playid.onelink.me`

## AppsFlyer identity contract

- save the AppsFlyer id in the gray vault
- use that saved value for the WebView / notification identity path
