# Current initial-page policy — 2026-10-06

Only pending main-WebView main-frame HTTP 403 causes a new permanent local fallback. Connection errors and all other HTTP/POST errors do not cause this cutoff. There is no elapsed-time acceptance or local-game transition. Capture the exact full URI immediately before the initial loadUrl, including saved-target reopen. Main onPageFinished must match latest started and live URLs, be HTTPS with a nonblank host and no user-info, and differ from the initial full URL string. Accept/reveal immediately once; equal/no-finish loads can remain hidden indefinitely. Changed URL does not prove successful HTTP status.

After acceptance, save the accepted final onPageFinished URL for the next launch, including reopened targets. The original initial load URL is only this session’s comparison baseline. On cutoff latch synchronously, cancel any in-flight POST coroutine, attempt saved-target removal and fallback persistence, then navigate locally once. IOException permits session-only fallback. Existing persisted fallback flags are not reset. Retain independent OAuth popup delays and provider/socket timeouts. See reference/WEBVIEW_RUNTIME_CONTRACT.md. This policy supersedes older gate instructions and historical verification below. Source updated; the existing requirement for a different full URL still applies to saved-target reopen. Builds, lint, automated tests and device/live checks were intentionally not run at the owner's request. No new logs, SDKs or game changes.

# WebView Link Scope

This folder is a migration kit for the launch-routing and embedded WebView subsystem.

## Behavioral core in the current app

- `Q0Fragment` starts the gray decision chain in the current XML app.
- `R8Fragment` owns the main `WebView`, popup `WebView`, chooser flow, lifecycle cleanup, and loading gate.
- `R8Fragment` owns page-ready handling and the first-load main-frame `403` cutoff.
- `Wr4.kt` decides whether a URL stays inside the `WebView` or escapes to another app/browser/store.
- `Lx9.kt` builds the launch target from Remote Config plus the current identifier providers.

## Current stay-inside rules

- `about:blank`
- `oauth.telegram.org`

## Current escape-outside rules

- `t.me`
- `telegram.me`
- `telegram.dog`
- `playid.onelink.me`
- `mailto:`
- `tel:`
- `intent://`
- known social/payment-style hosts and tokens handled by `Wl.kt`

## App Link rule: WebView is not a browser

A `WebView` never hands an `https` URL to a native app the way Chrome does. When a page opens a
native app's own domain (`https://diia.app/...`, bank deep links, `https://vc.wechat.com/...`),
the `WebView` loads that URL itself, the site sees "a browser", and it serves a Play Store
fallback redirect. The deep-link payload is lost.

Observed on the Diia (Дія) OAuth flow: the site called
`window.open('https://diia.app/acquirers/branch/offer/offer-request/<UUID>')` — no `diia://` scheme
at all. The router caught the resulting `play.google.com/store/apps/details?id=ua.gov.diia.app`
redirect, pulled the package name out of it, and started the app with
`getLaunchIntentForPackage(...)`. Diia opened on its home screen, the request `UUID` was gone, and
the confirmation button never appeared on the site.

Required handling:

- Keep a host to package whitelist for domains that must be opened by a native app.
- Intercept those hosts in `shouldOverrideUrlLoading`, before the `WebView` loads them.
- Launch with `Intent(ACTION_VIEW, uri).setPackage(pkg)`, never a launcher intent. A launcher
  intent drops the deep-link data.
- Cascade the fallback: URI intent, then launcher intent, then Play Store. Jumping straight to the
  store when the URI intent fails breaks installed apps that have no intent-filter for that URL.
- Do not call `stopLoading()` after an external launch. It kills the polling XHR the page uses to
  wait for the auth result.
- Dispatch `visibilitychange` and `focus` in JS on `onResume` so pages polling a backend wake up
  when the user returns from the external app.

Diagnosis method: log every URL, redirect, and parsed intent in the `WebViewClient`, plus
`WebChromeClient.onConsoleMessage`, then run the live scenario.

Current implementation in this app: `N7.kt` holds the host to package map and the cascade,
`P7Fragment.kt` holds the resume pulse. `diia.app`, `id.gov.ua`, and `diia.gov.ua` map to
`ua.gov.diia.app`.

## Safe reuse rule

Use the historical raw files for behavior and dependency mapping.
Do not ask the agent to copy old package names, `LaunchEvent`, `SevenGate`, `element1/2/3`, or title-based gates blindly.
