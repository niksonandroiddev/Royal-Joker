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
