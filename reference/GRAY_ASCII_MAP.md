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
