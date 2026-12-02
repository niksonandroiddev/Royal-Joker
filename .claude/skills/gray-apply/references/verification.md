# Current initial-page policy — 2026-10-06

Only pending main-WebView main-frame HTTP 403 causes a new permanent local fallback. Connection errors and all other HTTP/POST errors do not cause this cutoff. There is no elapsed-time acceptance or local-game transition. Capture the exact full URI immediately before the initial loadUrl, including saved-target reopen. Main onPageFinished must match latest started and live URLs, be HTTPS with a nonblank host and no user-info, and differ from the initial full URL string. Accept/reveal immediately once; equal/no-finish loads can remain hidden indefinitely. Changed URL does not prove successful HTTP status.

After acceptance, save the accepted final onPageFinished URL for the next launch, including reopened targets. The original initial load URL is only this session’s comparison baseline. On cutoff latch synchronously, cancel any in-flight POST coroutine, attempt saved-target removal and fallback persistence, then navigate locally once. IOException permits session-only fallback. Existing persisted fallback flags are not reset. Retain independent OAuth popup delays and provider/socket timeouts. See reference/WEBVIEW_RUNTIME_CONTRACT.md. This policy supersedes older gate instructions and historical verification below. Source updated; the existing requirement for a different full URL still applies to saved-target reopen. Builds, lint, automated tests and device/live checks were intentionally not run at the owner's request. No new logs, SDKs or game changes.

# Verification

Use this when gray launch, WebView, encoded literals, ProGuard, or hardening changed.

## 1. Debug build

Always run:

```bash
./gradlew :app:assembleDebug
```

If Firebase client mismatch blocks Google Services tasks, state that plainly and capture the exact failing task.

## 2. Release build when hardening changed

If you touched ProGuard, `Cx`, `Px`, `Gd`, encoded literals, gray bootstrap, or new gray-only files, also run:

```bash
./gradlew :app:assembleRelease
```

## 3. Dex leak audit

Extract `classes.dex` from the release APK:

```bash
unzip -p app/build/outputs/apk/release/app-release-unsigned.apk classes.dex > /tmp/cls.dex
```

Check for obvious gray leaks. Substitute the current project's real values when they changed:

```python
python3 << 'EOF'
data = open('/tmp/cls.dex', 'rb').read()
NEEDLES = [
    b'a1c2ba34',                     # OneSignal id prefix
    b'wheel1', b'wheel2', b'wheel3',
    b'appsflyer_id', b'adv_id', b'referrer',
    b'oauth.telegram.org', b'playid.onelink.me',
    b't.me', b'telegram.me', b'telegram.dog',
    b'com.google.android.gms.ads.identifier.service.START',
    b'IAdvertisingIdService',
    b'BIND_GET_INSTALL_REFERRER_SERVICE',
    b'IGetInstallReferrerService',
]
for n in NEEDLES:
    print(f"{n.decode():55s} {'LEAK' if n in data else 'hidden'}")
EOF
```

Acceptable result: app-specific gray values are hidden unless the current approved scope intentionally leaves one user-visible string in resources.

## 4. Visible class-name scan

```bash
strings /tmp/cls.dex | grep -oE "Lcom/raventurn/realcoa/[a-zA-Z0-9_/]*;" | sort -u
```

Acceptable visible names:

- `RoundSequenceApp`
- `MainActivity`
- the local AIDL stack under `data/repository/re/**`

If additional gray-only helper names remain visible, call them out.

## 5. Screenshot proof

Per `.claude/CLAUDE.md`:

- after the debug build, if `adb` sees a device or emulator, capture launch + current-screen screenshots
- if there is no device/emulator, state that screenshot verification was skipped
- do not claim a visual pass without real artifacts
