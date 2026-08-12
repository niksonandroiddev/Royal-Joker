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
