# Gray Integration Rules

## Manifest

Merge only what the gray flow needs:

- `android.permission.ACCESS_NETWORK_STATE`
- `android.permission.POST_NOTIFICATIONS`
- `com.google.android.gms.permission.AD_ID`
- `android.permission.CAMERA`
- `android:windowSoftInputMode="adjustResize"` if the WebView flow needs it
- `android:launchMode="singleTop"` if popup / deep-return behavior expects it
- broad `configChanges` if orientation is controlled per route
- `android:usesCleartextTraffic="false"` only if compatible with the target app

Do not replace the whole manifest.

## Gradle and dependencies

Keep only dependencies needed by the gray flow:

- Firebase Remote Config
- AppsFlyer SDK
- DataStore Preferences
- Ktor client core + OkHttp
- OneSignal
- AndroidX Browser
- ImagePicker if the target still uses that chooser path

Important:

- do not add a new advertising-id dependency
- do not add a new install-referrer dependency
- those two providers stay code-based

## DataStore

- extend the gray vault only with the keys you need
- preserve one launched flag key
- preserve a saved AppsFlyer identity key / slot for OneSignal login
- do not replace existing game progress storage

## DI

- register only the gray repositories and use cases you add or modify
- adapt to the target app's DI framework
- do not migrate the whole project to a new DI framework just for gray

## Navigation and launch

- keep the target game's existing routes intact
- add one WebView route
- keep a three-outcome launch contract:
  - game branch
  - offline branch
  - WebView branch
- prefer the current first-load `403` cutoff unless the user explicitly changes it

## Hardening

- keep app-specific gray literals encoded
- keep fresh, non-reference naming for gray-only additions
- keep release R8 / ProGuard hardening enabled
- when hardening changed, add a release dex audit to verification

## Forbidden shortcuts

- do not delete target launch logic just because the historical reference has its own version
- do not replace the target launch screen wholesale
- do not reintroduce title-based gates unless the user explicitly asks
- do not touch unrelated game code to make the architecture look similar
