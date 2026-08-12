# Reference Gray Context

Use this reference set when the goal is to add or port only the gray launch-routing and WebView part into another app.

## Source-of-truth order

1. `.claude/memory/gray-profile.md`
2. `AGENTS.md` / `.claude/CLAUDE.md`
3. the root reference docs in `reference/*.md`
4. raw comparison files under `reference/pokie7/` and `reference/pokie7-gray/`

If the historical Pokie files disagree with the current IceLuck docs, prefer the current IceLuck docs.

## Allowed raw comparison files

- `reference/pokie7-gray/app/build.gradle.kts`
- `reference/pokie7-gray/app/proguard-rules.pro`
- `reference/pokie7-gray/app/src/main/AndroidManifest.xml`
- `reference/pokie7-gray/app/src/main/java/com/Knight/Gran/**`
- `reference/pokie7-gray/gradle/libs.versions.toml`
- `reference/pokie7/app/build.gradle.kts`
- `reference/pokie7/app/proguard-rules.pro`
- `reference/pokie7/app/src/main/AndroidManifest.xml`
- `reference/pokie7/app/src/main/java/com/Knight/Gran/**`
- `reference/pokie7/gradle/libs.versions.toml`

## Required current-doc set

- `reference/GRAY_TRANSFER_SCOPE.md`
- `reference/GRAY_BEHAVIOR_FLOW.md`
- `reference/GRAY_INTEGRATION_RULES.md`
- `reference/INTEGRATION_MATRIX.md`
- `reference/WEBVIEW_LINK_SCOPE.md`
- `reference/GRAY_ASCII_MAP.md`

## Strict rule

Use the Pokie files for behavior comparison and dependency mapping only.
Do not copy package names, `LaunchEvent`, `SevenGate`, `element1/2/3`, or title-based gates back into the target app.
