# Current initial-page policy — 2026-10-06

Only pending main-WebView main-frame HTTP 403 causes a new permanent local fallback. Connection errors and all other HTTP/POST errors do not cause this cutoff. There is no elapsed-time acceptance or local-game transition. Capture the exact full URI immediately before the initial loadUrl, including saved-target reopen. Main onPageFinished must match latest started and live URLs, be HTTPS with a nonblank host and no user-info, and differ from the initial full URL string. Accept/reveal immediately once; equal/no-finish loads can remain hidden indefinitely. Changed URL does not prove successful HTTP status.

After acceptance, save the accepted final onPageFinished URL for the next launch, including reopened targets. The original initial load URL is only this session’s comparison baseline. On cutoff latch synchronously, cancel any in-flight POST coroutine, attempt saved-target removal and fallback persistence, then navigate locally once. IOException permits session-only fallback. Existing persisted fallback flags are not reset. Retain independent OAuth popup delays and provider/socket timeouts. See reference/WEBVIEW_RUNTIME_CONTRACT.md. This policy supersedes older gate instructions and historical verification below. Source updated; the existing requirement for a different full URL still applies to saved-target reopen. Builds, lint, automated tests and device/live checks were intentionally not run at the owner's request. No new logs, SDKs or game changes.

# Gray Porting Guide

Important: this large guide is historical background. When it conflicts with `.claude/memory/gray-profile.md`, `AGENTS.md`, or the root `reference/GRAY_*` summary files, prefer the current IceLuck docs. In particular, do not blindly reuse old `element1/2/3`, title-gate, or `LaunchEvent` details without reconciling them against the current `wheel1` / `Vt` / first-load `403` flow.

This file is the single starting point when porting this gray launch-routing + WebView subsystem into a NEW host app, possibly one with a different architecture (no Compose, no Koin, different package, different game). Read this first, then ask the user the questions in section "What to ask before starting" before any edit.

This guide describes the CURRENT shipped layer in PurpleFun (`air.com.HFG.A101Esc`), not the historical `reference/pokie7*` template. The template files are still in `reference/pokie7/` and `reference/pokie7-gray/` for byte-level comparison only.

---

## 1. Behavioral contract

The launch flow is a 4-step decision producing one of three outcomes:

| Outcome           | Sealed case        | UI effect                                                                 |
|-------------------|--------------------|---------------------------------------------------------------------------|
| game branch       | `Step.Direct`      | navigate to host app's normal entry (game menu, home, etc.)               |
| offline branch    | `Step.Halt`        | show "no internet" dialog; user can only exit                             |
| webview branch    | `Step.Forward(url)`| navigate to WebView screen with `url`                                     |

Decision chain (all coroutine-suspending, all CFF state machines):

```
EntryUseCase.entry()      → if prefs.wasLaunched() then Direct else BranchUseCase
BranchUseCase.branch()    → if !net.reachable() then Halt    else RecallUseCase
RecallUseCase.recall()    → if prefs.getTarget() ≠ blank then Forward(saved) else MakeUseCase
MakeUseCase.make()        → pull 3 remote-config values, gather (uid, ad, ref),
                            tidy ref (drop organic utm_source),
                            pack payload (AES-CBC-PKCS7, key=remoteConfig.element2),
                            POST to endpoint=element1, field=element3,
                            on 2xx → save and Forward(element1 + "/" + uid); else Direct
```

Side effects after the WebView is page-ready:
1. mark "launched" sticky flag (so cold-start next time short-circuits to Direct or Forward(saved))
2. request `POST_NOTIFICATIONS` (API 33+)
3. initialize OneSignal: `initWithContext(appId)` then `login(uid)`
4. save target URL on the first blank→nonblank transition only

Gate cutoff (escape hatch out of webview branch back to Direct): if the loaded page's `<title>` contains a configured gate phrase (currently `"Privacy Policy | Plinko Fun"`), the WebView screen closes itself and routes to Direct. This is checked inside `Clients.outerClient.onPageFinished`.

---

## 2. File map (current, shipped)

Distributed across the existing layout — NO separate `gateway/` package, NO `pokie/seven/wi/po/ki/ven/sev/kie` tokens. Names are deliberately bland.

```
app/src/main/AndroidManifest.xml                     # 4 permissions + activity attrs (see §5)
app/src/main/java/.../app/BalloonApp.kt              # Application: anti-debug guard + Koin startKoin
app/src/main/java/.../MainActivity.kt                # single Activity hosting NavGraph
app/src/main/java/.../app/di/AppModule.kt            # appModules = [data, domain, game, extra]
app/src/main/java/.../app/di/DataModule.kt           # PrefsRepository, NetRepository, MarkRepository,
                                                     # RefRepository, UidRepository, SyncRepository, ApiRepository
app/src/main/java/.../app/di/DomainModule.kt         # Entry/Branch/Recall/Make/Fetch/Form use cases
app/src/main/java/.../app/di/ExtraModule.kt          # Ktor HttpClient(OkHttp) + StartViewModel
app/src/main/java/.../app/di/GameModule.kt           # game-only — leave alone when porting

app/src/main/java/.../core/util/Codec.kt             # s(IntArray) string decode, urlEnc, seal (AES-CBC), caption picker
app/src/main/java/.../core/util/Trick.kt             # opaque predicates: zero/one/keep/bump (CFF helpers)
app/src/main/java/.../core/util/Frame.kt             # @Composable Frame(orientation) — locks activity orientation per route
app/src/main/java/.../core/util/VideoBg.kt           # @Composable VideoBg(rawResId) — TextureView+MediaPlayer, center-crop, looping, muted

app/src/main/java/.../core/navigation/NavGraph.kt    # routes: start, menu, info, records, game, extra/{target}
app/src/main/java/.../core/navigation/Screen.kt      # route constants

app/src/main/java/.../domain/model/Step.kt           # sealed class Direct | Halt | Forward(target)
app/src/main/java/.../domain/repository/PrefsRepository.kt
app/src/main/java/.../domain/repository/NetRepository.kt
app/src/main/java/.../domain/repository/MarkRepository.kt           # advertising id
app/src/main/java/.../domain/repository/RefRepository.kt            # install referrer
app/src/main/java/.../domain/repository/UidRepository.kt            # 18-digit numeric from UUID
app/src/main/java/.../domain/repository/SyncRepository.kt           # OneSignal init+login
app/src/main/java/.../domain/repository/ApiRepository.kt            # form-urlencoded POST

app/src/main/java/.../domain/usecase/EntryUseCase{,Impl}.kt
app/src/main/java/.../domain/usecase/BranchUseCase{,Impl}.kt
app/src/main/java/.../domain/usecase/RecallUseCase{,Impl}.kt
app/src/main/java/.../domain/usecase/MakeUseCase{,Impl}.kt          # the big one: remote config + identifiers + AES + POST
app/src/main/java/.../domain/usecase/FetchUseCase{,Impl}.kt         # Triple(uid, ad, referrer)
app/src/main/java/.../domain/usecase/FormUseCase{,Impl}.kt          # tidy(ref), pack(...) → seal(...)

app/src/main/java/.../data/local/datastore/PrefsStoreImpl.kt        # DataStore<Preferences>, 3 encoded keys
app/src/main/java/.../data/repository/NetRepositoryImpl.kt          # InetAddress.getByName("google.com").isReachable(5000)
app/src/main/java/.../data/repository/UidRepositoryImpl.kt          # format("%d", UUID.randomUUID().mostSig & MAX)
app/src/main/java/.../data/repository/SyncRepositoryImpl.kt         # OneSignal direct init (NOT reflection)
app/src/main/java/.../data/repository/ApiRepositoryImpl.kt          # Ktor HttpClient.post(endpoint) {ContentType.FormUrlEncoded; body = k=v&k=v}
app/src/main/java/.../data/repository/MarkRepositoryImpl.kt         # wraps Binder.fetch — advertising id
app/src/main/java/.../data/repository/RefRepositoryImpl.kt          # uses Conduit AIDL — install referrer
app/src/main/java/.../data/repository/binder/Binder.kt              # Kotlin AIDL binder to com.google.android.gms IAdvertisingIdService
app/src/main/java/.../data/repository/conn/Conduit.java             # install-referrer client (abstract base)
app/src/main/java/.../data/repository/conn/ConduitImpl.java         # binds com.android.vending IGetInstallReferrerService
app/src/main/java/.../data/repository/conn/Channel.java             # AIDL .Stub.asInterface wrapper
app/src/main/java/.../data/repository/conn/Snapshot.java            # Bundle → installReferrer string
app/src/main/java/.../data/repository/conn/Watcher.java             # InstallReferrerStateListener-equivalent

app/src/main/java/.../feature/start/StartScreen.kt        # video bg + floating logo + spinner + rotating caption + no-internet dialog
app/src/main/java/.../feature/start/StartViewModel.kt     # runs EntryUseCase, emits Step via SharedFlow(replay=1)

app/src/main/java/.../feature/extra/ExtraScreen.kt        # WebView host: main view + popup mask + photo sheet + permission flow
app/src/main/java/.../feature/extra/PhotoSheet.kt         # gallery/camera bottom sheet for onShowFileChooser
app/src/main/java/.../feature/extra/internal/Tuner.kt     # WebSettings.apply(view): JS, cookies, file/content access, no zoom UI, UA cleanup
app/src/main/java/.../feature/extra/internal/Filter.kt    # URL escape/keep decisions — the touchy file
app/src/main/java/.../feature/extra/internal/Clients.kt   # WebViewClient (outer/inner) + WebChromeClient (popups, chooser, permission)

app/src/main/res/raw/bg.mp4                               # looping video background — see §10
app/google-services.json                                  # Firebase Remote Config — populated by user, real values
```

Game-only paths to LEAVE ALONE when porting:
`feature/game/**`, `feature/menu/**`, `feature/records/**`, `feature/info/**`, `feature/game/engine/**`, `domain/model/{Balloon,BalloonType,GameSession,GameState,RecordEntry}.kt`, `domain/repository/RecordsRepository.kt`, `domain/usecase/{GetRecordsUseCase,SaveSessionUseCase}.kt`, `data/repository/RecordsRepositoryImpl.kt`, `data/local/datastore/Records*.kt`, `app/di/GameModule.kt`, `ui/theme/**`.

---

## 3. Data files & persisted state (DataStore)

One `DataStore<Preferences>` for the gray layer, independent of the host game's storage.

| Logical name      | Plaintext value             | Encoded int array (key K = P XOR Q, see §8) |
|-------------------|-----------------------------|---------------------------------------------|
| store filename    | `purple_prefs`              | `[71, 212, 44, 180, 253, 39, 220, 89, 197, 8, 105, 171]` |
| saved target key  | `link_key`                  | `[91, 200, 48, 175, 206, 41, 230, 80]` |
| launched flag key | `game_was_launched`         | `[80, 192, 51, 161, 206, 53, 226, 90, 232, 1, 110, 173, 60, 84, 201, 59, 160]` |
| uid key           | `uuid`                      | `[66, 212, 55, 160]` |

Critical: when porting, do NOT preserve the historical `reference/pokie7` bug (split keys `game_was_laaucnched` vs `gayme_was_launched`). The fix is to use ONE consistent key for both save and read; the encoded constant above is the canonical one.

The host app's existing DataStore (scores, settings) MUST NOT be replaced. Gray code uses its own `bag` store with the filename above, leaving the host's store untouched.

---

## 4. Identifier providers (code-based, not library-based)

These two providers MUST stay code-based — do not swap them for `com.google.android.gms:play-services-ads-identifier` or `com.android.installreferrer:installreferrer`. The whole point of the AIDL approach is that no `play-services-*` or `installreferrer-*` artifact appears in the dex.

### Advertising ID — `data/repository/binder/Binder.kt`

Binds Google Play Services AIDL directly via `Parcel.writeInterfaceToken` + `service.transact(1, …)`. Three encoded constants (`A`, `B`, `C` in the file):
- package: `com.google.android.gms`
- bind action: `com.google.android.gms.ads.identifier.service.START`
- interface token: `com.google.android.gms.ads.identifier.internal.IAdvertisingIdService`

Returns null silently on any failure (rooted device, no Play Services, etc.). The decision chain treats null/blank ad id as a non-blocker (gets skipped in `FormUseCase.pack`).

Manifest must include `<uses-permission android:name="com.google.android.gms.permission.AD_ID" />`.

### Install Referrer — `data/repository/conn/*.java`

Java AIDL client to Play Store's `com.android.vending` `IGetInstallReferrerService`. This is a hand-ported clone of `com.android.installreferrer.api.InstallReferrerClient` so the dep doesn't appear in dex. Decoded constants:
- package: `com.android.vending`
- service: `com.google.android.finsky.externalreferrer.GetInstallReferrerService`
- service action: `com.google.android.finsky.BIND_GET_INSTALL_REFERRER_SERVICE`
- min Play Store version: 80837300

`RefRepositoryImpl` wraps that with a 4500 ms timeout; on timeout or failure returns the encoded fallback `"null"` (the literal four-character string), which `FormUseCase.tidy` then converts to blank.

`FormUseCase.tidy` also drops referrers containing `utm_source=google-play&utm_medium=organic` — those are treated as "no referral".

### UID — `data/repository/UidRepositoryImpl.kt`

`String.format("%d", UUID.randomUUID().mostSignificantBits and Long.MAX_VALUE)` → 18-digit positive decimal. Saved to DataStore on first run, reused thereafter.

---

## 5. Manifest contract

Required permissions (added, not replacing host's set):
- `android.permission.ACCESS_NETWORK_STATE`
- `android.permission.POST_NOTIFICATIONS`
- `com.google.android.gms.permission.AD_ID`
- `android.permission.CAMERA`

Application:
- `android:name=".app.BalloonApp"` — must inherit `Application`, run `guard()` then `startKoin`
- `android:allowBackup="false"` — recommended; prevents the launched-flag from surviving a restore that would mis-trigger Direct branch
- `android:usesCleartextTraffic="false"` — recommended

Main activity:
- `android:exported="true"` + LAUNCHER intent-filter
- `android:launchMode="singleTop"`
- `android:windowSoftInputMode="adjustResize"` — required so the WebView keyboard doesn't break popup auth
- `android:configChanges="fontScale|keyboard|keyboardHidden|orientation|screenLayout|screenSize|smallestScreenSize|uiMode"`

Per-route orientation is enforced from Compose by `Frame(orientation)`:
- start, menu, info, records, game → `SCREEN_ORIENTATION_PORTRAIT`
- extra (WebView) → `SCREEN_ORIENTATION_UNSPECIFIED` (lets the page choose)

---

## 6. SDKs / "chips" used

Module-level Gradle deps that the gray layer pulls in (the rest are game-only):

| Dep                                       | Used by                                       |
|-------------------------------------------|-----------------------------------------------|
| `androidx.datastore:datastore-preferences`| `PrefsStoreImpl`                              |
| `io.ktor:ktor-client-core` + `…-okhttp`   | `ExtraModule.HttpClient` → `ApiRepositoryImpl`|
| `androidx.browser:browser`                | `Filter.openInTabs` (Chrome Custom Tabs)      |
| Firebase BoM + `firebase-config`          | `MakeUseCaseImpl` (Remote Config)             |
| `com.onesignal:OneSignal`                 | `SyncRepositoryImpl`                          |
| `com.github.dhaval2404:imagepicker`       | `PhotoSheet` (gallery/camera chooser)         |
| `io.insert-koin:koin-android` + `…-compose` | DI for everything                           |
| `androidx.navigation:navigation-compose`  | `NavGraph`                                    |

Plugins: `com.android.application`, `org.jetbrains.kotlin.plugin.compose`, `com.google.gms.google-services`.

If porting to a non-Compose / non-Koin host, **do not migrate the host to Koin**. Re-wire the same singletons + factories in whatever DI the host uses (Hilt, Dagger, manual). Replace `viewModel { StartViewModel(...) }` with the host's VM mechanism. The use-case interfaces have no Compose dependency and port as-is. `StartScreen` and `ExtraScreen` will need to be rewritten in the host's UI framework — but they're thin shells around the use cases + WebView + caption rotation.

---

## 7. Remote Config + payload assembly

`MakeUseCaseImpl` pulls 3 string keys from Firebase Remote Config:

| Logical role           | Key      | Default (encoded in Codec) | Plaintext default     |
|------------------------|----------|----------------------------|-----------------------|
| endpoint base URL      | element1 | `[95,213,42,180,226,120,172,6,208,2,96,191,62,82,143,61,171,252]` | `https://google.com` |
| AES key + sentinel     | element2 | `[15,153,102,252,169]`     | `88888`               |
| POST field name        | element3 | `[70,212,55,167,250]`      | `quick`               |

Keys themselves are encoded too: `element1` = `[82,205,59,169,244,44,247,24]`, `element2` = `[82,205,59,169,244,44,247,27]`, `element3` = `[82,205,59,169,244,44,247,26]`.

Remote-config settings: `minimumFetchIntervalInSeconds = 60`, `fetchTimeoutInSeconds = 4`.

Payload (`FormUseCase.pack`):
1. build pieces, conditionally appending only non-blank:
   - `{element3}_g={ad_id}`
   - `{element3}_u={uid}`
   - `{element3}_r={referrer_urlencoded}`
2. join with `&`
3. AES/CBC/PKCS7 encrypt with `element2.toByteArray()` as the key, random 16-byte IV, output is URL-safe Base64 no-wrap of `IV ‖ ciphertext`.

POST (`ApiRepositoryImpl.send`): `application/x-www-form-urlencoded`, body `{element3}={sealed}`, target URL `element1` (the same value also becomes the WebView target as `element1 + "/" + uid`).

Success rule: `Step.Forward(element1 + "/" + uid)` is only emitted when `tidy(referrer)` is non-blank AND the POST is `.status.isSuccess()`. Anything else → `Step.Direct` (game branch).

---

## 8. String hardening (the `Codec` scheme)

Every gray literal is stored as `intArrayOf(asciiCode XOR K[i mod 13])`, decoded at runtime with `Codec.s(IntArray)`.

Key derivation (in `core/util/Codec.kt`):
```
P = intArrayOf(0x12,0xC8,0x77,0xE3,0xAA,0x65,0xB6,0x14,0x82,0x58,0x3E,0xED,0x47)
Q = intArrayOf(0x25,0x69,0x29,0x27,0x3B,0x27,0x35,0x3D,0x35,0x35,0x31,0x35,0x15)
K[i] = P[i] XOR Q[i]
     = [0x37,0xA1,0x5E,0xC4,0x91,0x42,0x83,0x29,0xB7,0x6D,0x0F,0xD8,0x52]
     = [ 55, 161,  94, 196, 145,  66, 131,  41, 183, 109,  15, 216,  82]
```

To encode a new string in Python:
```python
K = [55,161,94,196,145,66,131,41,183,109,15,216,82]
encode = lambda s: [ord(c) ^ K[i % 13] for i,c in enumerate(s)]
encode("oauth.telegram.org")
# [88, 192, 43, 176, 249, 108, 247, 76, 219, 8, 104, 170, 51, 90, 143, 49, 182, 246]
```

Other helpers in `Codec`:
- `urlEnc(s)` — `URLEncoder.encode(s, UTF-8)`
- `seal(plain, key)` — AES/CBC/PKCS7, IV ‖ ciphertext, URL-safe Base64
- `caption()` — picks one of 8 encoded loading captions at random; rotated every 3 seconds on Start/Extra screens

Decoded reference values for current `Filter.kt` (so you can spot regressions):

`knownHosts` (open externally / Custom Tabs):
`t.me`, `telegram.me`, `telegram.dog`, `wa.me`, `api.whatsapp.com`, `invite.viber.com`, `diia.app`, `www.facebook.com`, `m.facebook.com`, `instagram.com`, `www.instagram.com`, `www.tiktok.com`, `google.com`

`stayHosts` (force-keep inside WebView, checked FIRST):
`oauth.telegram.org`

`directOpenHosts` (open outside the WebView instead of Custom Tabs):
`t.me`, `telegram.me`, `telegram.dog`, `playid.onelink.me`

Telegram hosts should prefer the Telegram app intent; `playid.onelink.me` should be handed to plain `ACTION_VIEW`.

`tokens` (substring match anywhere in host+path+query+fragment, lower-cased):
`cashier`, `checkout`, `deposit`, `payment`, `googlepay`, `gpay`, `wallet`, `telegram`, `whatsapp`, `viber`, `diia`

`packageNameFor` map:
`diia → ua.gov.diia.app`, `whatsapp → com.whatsapp`, `telegram/t.me/tg: → org.telegram.messenger`, `viber → com.viber.voip`, `facebook → com.facebook.katana`, `instagram → com.instagram.android`, `tiktok → com.zhiliaoapp.musically`.

Gate title (cutoff phrase, `Clients.outerClient.onPageFinished`):
`Privacy Policy | Plinko Fun`

---

## 9. Control-flow flattening (`Trick`)

Four use cases are written as `while(true) when(state)` state machines with arithmetic opaque predicates:
`EntryUseCaseImpl`, `BranchUseCaseImpl`, `RecallUseCaseImpl`, `MakeUseCaseImpl`. The anti-debug `guard()` in `BalloonApp` also uses the same pattern.

`Trick` identities:
- `zero(seed) = seed² − seed − seed·(seed−1)` ≡ 0 (decompiler can't constant-fold without symbolic eval)
- `one(seed) = 1 − ((seed²+seed)/2)·2 + seed·(seed+1)` ≡ 1
- `keep(seed, v) = v + zero(seed)` ≡ v
- `bump(seed, v) = v + one(seed) − 1 + (1 + zero(seed))` ≡ v + 1

R8 must NOT simplify these — proguard rule `-optimizations !code/simplification/arithmetic` is what keeps them. Removing that proguard line will let R8 collapse the state machine.

When adding a new use case to the gray chain, keep this style: each meaningful step is a `state` case, transitions go through `Trick.keep` / `Trick.bump`, terminal state is `99 → return ret`.

---

## 10. Video background ("signal for video")

`core/util/VideoBg.kt` is used by both `StartScreen` and `ExtraScreen` (while `!pageReady`):

- factory: `TextureView` + `MediaPlayer`, `isOpaque = true`, muted (`setVolume(0f, 0f)`), `isLooping = true`.
- source: `Context.resources.openRawResourceFd(R.raw.bg)` — the asset MUST exist at `app/src/main/res/raw/bg.mp4` (or whatever id is passed). H.264/AAC mp4 plays everywhere; webm has android-version-specific support.
- center-crop scaling: `refit()` computes view/video aspect and sets a scale matrix so the video fills without letterbox.
- lifecycle: starts on `onSurfaceTextureAvailable`, refits on size change, releases on `onSurfaceTextureDestroyed` AND on Compose `DisposableEffect.onDispose`.
- silent failure: `MediaPlayer.setOnErrorListener { _, _, _ -> true }` swallows all media errors (returning true = handled, no propagation).

Overlay layout on Start: floating logo (animateFloat `−6f..6f`, 2200ms LinearEasing Reverse, top 48 dp, 75% width, 200 dp height); bottom column with white `CircularProgressIndicator` (strokeWidth 4 dp), 24 dp spacer, white 22sp SemiBold caption with a black shadow (offset 0,2; blur 6).

On Extra (`ExtraScreen.kt`): same overlay shown while `!pageReady`, fades out via `AnimatedVisibility(fadeIn/fadeOut)` once `WebView.postVisualStateCallback` fires `onComplete`. The WebView itself fades in (`graphicsLayer(alpha = if (pageReady) 1f else 0f)`).

Caption rotation: `LaunchedEffect { while(isActive) { delay(3000); caption = Codec.caption() } }` — 8 captions, all encoded in `Codec.caption()`.

When porting to a host with a different UI framework, the equivalent must:
1. Decode and loop the same mp4 from raw res
2. Render the floating logo + spinner + rotating caption on top
3. Have the WebView fade in at page-ready, not pop in
4. Drop the video on stop/destroy (no memory leaks; `MediaPlayer.release()`)

---

## 11. WebView behavior contract (`feature/extra/*`)

`Tuner.apply(view)`:
- `javaScriptEnabled = true`, `domStorageEnabled = true`
- `allowFileAccess = true`, `allowContentAccess = true`
- `setSupportMultipleWindows(true)`, `javaScriptCanOpenWindowsAutomatically = true` — required for popup OAuth
- `mediaPlaybackRequiresUserGesture = false`
- `mixedContentMode = MIXED_CONTENT_ALWAYS_ALLOW`
- `useWideViewPort = true`, `loadWithOverviewMode = true`, `cacheMode = LOAD_DEFAULT`
- third-party cookies enabled
- UA cleaned: `WebSettings.getDefaultUserAgent(context).replace("; wv", "")` — makes the WebView look like a regular Chrome browser to oauth providers
- `setLayerType(LAYER_TYPE_HARDWARE, null)`
- `importantForAutofill = IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS` (Oreo+)
- pre-Oreo: `saveFormData = true`; pre-R: `allowFileAccessFromFileURLs = false`
- zoom: built-in on, controls hidden

`Clients.chrome(...)` (`WebChromeClient`):
- `onShowFileChooser` → invokes `chooser` lambda which stashes `ValueCallback` in `Filter.slot` and opens `PhotoSheet`
- `onPermissionRequest` → invokes `permission` lambda which checks CAMERA, requests if missing
- `onCreateWindow` → builds a popup `WebView`, `Tuner.apply` + inner client + same chrome client, hands it to `WebViewTransport.webView`, calls `place(popup)`. This is the path that handles `window.open` popups (Telegram OAuth, Google Sign-In, etc.).
- `onCloseWindow` → calls `drop(window)`

`Clients.outerClient` (`WebViewClient` for the primary view):
- `onPageFinished` — only on top-level URL, not iframe; if `title contains gateTitle` → `onDirect()` (this is the cutoff back to the game branch); else `onSeen(url)` then `postVisualStateCallback` → `onReady()`
- `shouldOverrideUrlLoading` → `Filter.accept(url, host)`
- `onReceivedError` → noop (swallow render errors silently)

`Clients.innerClient` (for popups):
- `onPageStarted` and `shouldOverrideUrlLoading` — both call `Filter.accept`; if handled externally, stop the popup and drop it (`lastBypass` token de-duplicates the two callbacks for the same URL)

`Filter.accept(url, host)` decision matrix (current, after Telegram-auth fix on 2026-05-11):

| URL form                                     | Action                                                                                     |
|----------------------------------------------|--------------------------------------------------------------------------------------------|
| `about:blank`                                | stay (return false)                                                                        |
| `http(s)://oauth.telegram.org/…` (stayHosts) | stay — required so Telegram Login Widget can `postMessage` back to opener                  |
| `http(s)://t.me/…`, `telegram.me`, `telegram.dog` | open via `Intent(ACTION_VIEW, uri).apply { package = "org.telegram.messenger" }` to launch the Telegram app; fall back to plain ACTION_VIEW |
| `http(s)://playid.onelink.me/…`                 | open via plain `Intent(ACTION_VIEW, uri)` so Android can resolve the AppsFlyer / Play handoff outside the WebView |
| `http(s)://` with host in `knownHosts`       | Chrome Custom Tabs                                                                         |
| `http(s)://` with token substring match      | Chrome Custom Tabs                                                                         |
| any other `http(s)://`                       | stay in WebView                                                                            |
| `mailto:…`                                   | `Intent(ACTION_SENDTO)`                                                                    |
| `tel:…`                                      | `Intent(ACTION_DIAL)`                                                                      |
| `intent://…` or contains `#Intent;`          | `Intent.parseUri(URI_INTENT_SCHEME)`, scrub component/selector, add CATEGORY_BROWSABLE; on failure try `browser_fallback_url` extra; on still-failure → Play Store with the intent's `package` |
| any other scheme (`tg://`, `whatsapp://`, …) | `Intent(ACTION_VIEW)`; on failure → Play Store for the mapped package (see `packageNameFor`) |

Store fallback chain: `market://details?id={pkg}` → on `ActivityNotFoundException` → `https://play.google.com/store/apps/details?id={pkg}`.

---

## 12. R8 / proguard contract

Release config in `app/build.gradle.kts`:
- `isMinifyEnabled = true`
- `isShrinkResources = true`
- `multiDexEnabled = true`
- `vcsInfo.include = false`

Required proguard lines (`app/proguard-rules.pro`):
- `-overloadaggressively`
- `-renamesourcefileattribute SourceFile`
- `-allowaccessmodification`
- `-repackageclasses ''`
- `-mergeinterfacesaggressively`
- `-optimizationpasses 5`
- `-optimizations !code/simplification/arithmetic,!code/simplification/cast,!field/*,!class/merging/*,code/allocation/variable`
  — the `!arithmetic` bit is what preserves `Trick`'s opaque predicates; do not drop it.
- `-keepattributes Signature, InnerClasses, EnclosingMethod, *Annotation*`
- `-assumenosideeffects class android.util.Log { v/d/i/w/e(...); }` — strips log calls

Keep rules (limited intentionally — anything else may leak class names):
- `BalloonApp`, `MainActivity` (manifest-referenced)
- `data/repository/conn/**` (AIDL Stub identity, must keep names)
- Ktor engines, Firebase remote-config classes
- OneSignal SDK (kept by its consumer rules)

Acceptable residual plaintext in release dex (cleared in last audit):
- `BalloonApp`, `MainActivity` (manifest forces them)
- AIDL classes under `data/repository/conn/`
- `ExtraScreen$place`, `ExtraScreen$drop` (Compose synthetic local-function names)
- `initWithContext` inside the OneSignal SDK code (kept by SDK rules)
- `google.com` in OkHttp/Ktor cert constants

Anything else surfacing as plaintext means a regression — re-audit.

---

## 13. Anti-debug

`BalloonApp.guard()` runs only when the build is non-debuggable. Checks `Debug.isDebuggerConnected()` and `Debug.waitingForDebugger()`; on hit calls `Process.killProcess(myPid())`. Wrapped in the same `Trick` state machine. The release pipeline does the right thing automatically because the `debug` build type has `FLAG_DEBUGGABLE` set and the `release` build type does not — no per-build configuration needed.

---

## 14. OneSignal ("signal")

`SyncRepositoryImpl.run()` does, in order:
1. `OneSignal.initWithContext(context, appId)` — the App ID is the only OneSignal secret in this app, encoded as an int array in the file
2. `OneSignal.login(prefs.getUid())` — binds the external user id to the gray UID, NOT a Firebase or device id
3. `OneSignal.Debug.logLevel = LogLevel.NONE` — kills logspam

This is invoked from `NavGraph` only after the WebView reports `pageReady` AND notification permission has been resolved (granted or denied — either way `onSync()` runs).

Current shipped App ID: `2e3841ed-8d37-4799-9f01-3e89003a6f7e` (encoded in `SyncRepositoryImpl`). For a new app, the user must supply the OneSignal App ID upfront — this is the single most porting-blocking piece of input.

Earlier hardening used reflection (`Class.forName("com.onesignal.OneSignal")` + `getMethod("initWithContext")`); it was abandoned because R8 + the SDK's own keep rules caused init to silently no-op at runtime. Direct call is the shipped version.

---

## 15. What to ask BEFORE starting a port

Most of these can't be inferred from the new host repo; ask the user upfront and write the answers into the new project's memory before any edit.

**Identity & branding**
1. New app's package / applicationId (manifest), namespace (gradle).
2. New app's display name and launcher icons (do not copy our icons).
3. Theme — keep host theme; do NOT replace.

**Gray secrets**
4. OneSignal App ID for the new app. (No App ID = no port; OneSignal init silently no-ops.)
5. Firebase project for Remote Config — host should provide `google-services.json` with valid `element1/element2/element3` keys (or accept the defaults `https://google.com / 88888 / quick`).
6. Gate title cutoff phrase (default current: `Privacy Policy | Plinko Fun`).
7. Endpoint base / AES key / POST field name — if NOT served via Remote Config defaults.

**Behavioral knobs**
8. What is the "Direct" branch in the new host? (game menu? home screen? something else?) — affects `NavGraph`'s `onDirect` lambda.
9. What is the "Halt" branch? (current: AlertDialog → kill process). If the host wants a different offline behavior, change `StartScreen`.
10. Should the launched flag survive backup/restore? — `allowBackup="false"` is the safe default.
11. Orientation policy on the WebView route — current is `UNSPECIFIED` (page-driven). Some hosts want forced portrait there.

**WebView allowlist**
12. Any new payment processor or OAuth provider whose host needs to be in `stayHosts` (don't escape) — e.g. if the offer page uses Stripe Checkout in a popup, `checkout.stripe.com` may need to stay in-view.
13. Any new social/messenger app whose deep-links must route to its installed app — extend `packageNameFor` and `knownHosts`/`telegramHosts`.
14. Any extra tokens the WebView should treat as external (e.g. `cashier` is in the list; another vertical might want `lobby` or `cabinet`).

**Architecture mismatches**
15. Host DI: Koin / Hilt / Dagger / manual — gray code is Koin today; replicate the wiring shape, do not migrate the host.
16. Host UI framework: Compose / Views / mixed — `StartScreen` and `ExtraScreen` need rewriting if non-Compose, but the use cases / repositories / Filter / Tuner are framework-agnostic.
17. Host's existing DataStore / SharedPreferences — DO NOT replace. Add `purple_prefs` (or rename per app, doesn't matter — it's encoded) alongside.
18. Host's existing launch screen — DO NOT replace wholesale. Either splice the decision call into the host's splash, or insert StartScreen as a thin pre-step.

**Hardening posture**
19. Should `Trick` CFF be preserved? Default yes; only drop if the host has a stricter performance budget on the use-case chain (no measured impact today).
20. Anti-debug behavior in release? Default kills process; some publishers prefer a silent no-op.
21. R8 keep-rule allowlist — confirm the host doesn't already keep something that would leak our class names by association.

**Verification**
22. Do they want a release dex audit (the `strings | grep` pass that confirms no plaintext OneSignal ID / gate title / element keys / class names)?
23. Do they want screenshots (launch + post-page-ready)? Requires a connected device or emulator with `adb` on PATH.

---

## 16. Anti-patterns to refuse

Reject these even if the user (or a sub-agent) suggests them:
- Replacing the host's launch screen, navigation graph, or DataStore wholesale.
- Adding `play-services-ads-identifier` or `installreferrer` as Gradle deps — defeats the AIDL hiding.
- Storing the OneSignal App ID, gate title, or remote-config keys as plaintext literals (string resources, BuildConfig fields, plain Kotlin strings).
- Reverting `-optimizations !code/simplification/arithmetic` — kills `Trick` CFF.
- Putting `oauth.telegram.org` back into `knownHosts` or removing the `stayHosts` check — re-breaks Telegram OAuth.
- Letting `playid.onelink.me` stay inside the WebView or forcing it through Custom Tabs — re-breaks the Play / OneLink handoff.
- Reintroducing split keys for the launched flag (`gayme_was_launched` vs `game_was_laaucnched`) — that was a `reference/pokie7` bug.
- Renaming gray code into a `gateway/` package or any token containing `pokie/seven/wi/po/ki/ven/sev/kie/launchEvent/gateway` — breaks the "looks like ordinary game code" policy.
- Bundling our `BalloonApp` / `MainActivity` / icons / theme into the new app. Adapt; don't replace.
