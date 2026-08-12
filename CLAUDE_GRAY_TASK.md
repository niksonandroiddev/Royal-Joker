# Claude Gray Task

Work inside the target Android project.

## Goal

Add or update only the gray launch-routing and WebView subsystem in the target app.

The target app should keep its own game architecture.
You are not rebuilding the app around the historical reference.

## Read order

1. Read the target project's launch flow, navigation, DataStore, DI, manifest, and module Gradle file.
2. Read `REFERENCE_GRAY_CONTEXT.md`.
3. Read `reference/GRAY_TRANSFER_SCOPE.md`.
4. Read `reference/GRAY_BEHAVIOR_FLOW.md`.
5. Read `reference/GRAY_INTEGRATION_RULES.md`.
6. Read `reference/INTEGRATION_MATRIX.md`.
7. Read `reference/WEBVIEW_LINK_SCOPE.md`.
8. Read `reference/GRAY_ASCII_MAP.md`.
9. Read `reference/GRAY_PORTING_GUIDE.md` only for historical background that does not conflict with the current summary docs.
10. Read only the allowed raw files from `REFERENCE_GRAY_CONTEXT.md`.

Do not scan the whole repo.

## Ask first if missing

Before planning file edits, collect only the missing values:

- namespace / `applicationId`
- Firebase client status and Remote Config keys/defaults
- backend POST field names / payload format
- OneSignal App ID
- launch-video raw resource path
- launch logo or side-art asset path
- first-load cutoff rule
- external host exceptions

## Scope

Do only this:

- add or update the gray launch-routing use cases
- add or update the WebView screen and its helpers
- add the code-based advertising id provider if missing
- add the code-based install referrer provider if missing
- add only the missing DataStore fields / methods
- add only the missing manifest and Gradle pieces
- add only the minimal launch and navigation wiring needed to reach the WebView route
- keep gray hardening local to this subsystem

## Do not do this

- do not touch unrelated game files
- do not replace the target launch screen wholesale
- do not replace the target navigation graph wholesale
- do not replace the target DataStore
- do not invent a new architecture because the target app looks different
- do not replace code-based ad id / referrer with new dependencies
- do not reintroduce old `LaunchEvent`, `SevenGate`, or title-based gate rules unless the user explicitly asks

## Required behavior

- the app still starts through its launch flow
- launch logic can choose game, offline branch, or WebView route
- WebView logic keeps popup, chooser, camera permission, notification permission, and cleanup behavior
- `oauth.telegram.org` stays inside WebView
- `t.me`, `telegram.me`, `telegram.dog`, and `playid.onelink.me` do not
- the saved AppsFlyer id remains the value used by the WebView / notification identity path
- the target game's existing logic remains untouched

## Required response format before code

Reply with exactly:

1. Gray files to add
2. Existing target files to modify
3. DataStore additions
4. Manifest additions
5. Gradle additions
6. Risks and unknowns

Do not write code until approved.
