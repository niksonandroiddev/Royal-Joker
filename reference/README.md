# Reference Folder

Keep only the gray transfer material that helps future agents map behavior safely.

## Current rule

- The active source of truth is the current IceLuck docs in `.claude/memory/gray-profile.md` plus the root `reference/*.md` summaries.
- `reference/pokie7/` and `reference/pokie7-gray/` are historical raw comparison sets, not the direct template to copy.

## What this folder should answer

- which gray files are safe to study
- which behaviors belong to launch, WebView, URL routing, providers, and persistence
- which manifest / Gradle / ProGuard pieces matter
- which runtime values must be collected before coding

## Current ready-made sets

- `reference/pokie7/`
  - broader historical transfer set
- `reference/pokie7-gray/`
  - stricter historical gray-only set

## Maintenance rule

When the shipped gray flow changes, update:

- `.claude/memory/gray-profile.md`
- `reference/GRAY_BEHAVIOR_FLOW.md`
- `reference/WEBVIEW_LINK_SCOPE.md`
- `reference/GRAY_INTEGRATION_RULES.md`
- `reference/GRAY_ASCII_MAP.md`
