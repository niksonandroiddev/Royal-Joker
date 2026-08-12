# Apply Checklist

## Before editing

- Restate the approved scope.
- Read `.claude/CLAUDE.md`, `.claude/memory/gray-profile.md`, `.claude/memory/workflow-state.md`.
- Read `references/file-map.md`, `references/string-encoder.md`, `references/verification.md`.
- Confirm which files are in scope and which are explicitly out of scope.
- If any runtime values below are missing, stop and ask before writing code:
  - namespace / `applicationId`
  - Firebase client status and Remote Config keys/defaults
  - backend POST field names / payload format
  - OneSignal App ID
  - launch-video raw resource path
  - launch logo or side-art asset path
  - first-load cutoff rule
  - external host exceptions

## Naming and uniqueness policy

- Keep existing stable names unless the approved scope requires a rename.
- For new gray-only helpers, prefer short or neutral names that do not mirror reference naming.
- Never reuse reference tokens such as `pokie`, `seven`, `LaunchEvent`, `SevenGate`, `Knight`, `Gran`, or `slsmus`.
- Do not introduce a separate `gray/`-style package just to group this subsystem.

## During editing

- Keep edits local and small.
- Prefer adaptation over copy-paste from the reference projects.
- Preserve the current launch contract:
  - `Vt.Aa` -> game branch
  - `Vt.Bb` -> offline dialog
  - `Vt.Cc(target)` -> WebView
- Preserve `Routes.ENTRY`, `Routes.WIWA`, and `Routes.CRAZ` unless the approved scope changes them.
- Preserve the first-load main-frame `403` cutoff in `Wc.kt` unless the approved scope changes the gate rule.
- Preserve `Hb` as the gray vault with a single launched flag and a saved AppsFlyer identity slot.
- Preserve `OneSignal.login(vault.r3())`, where `vault.r3()` matches the `appsflyer_id` used in the POST / target URL.
- Keep code-based ad-id and install-referrer providers; do not add new advertising-id or install-referrer dependencies.
- Keep app-specific gray literals behind `Cx.d(intArrayOf(...))`.
- If the user wants stronger hardening, keep manual control-flow flattening and opaque predicates inside narrow gray paths rather than spreading them through the game layer or broad Compose UI.
- If the video or logo asset path is unknown, ask before wiring a placeholder.
- If a hidden dependency expands scope, stop and surface it explicitly.

## Current-implementation guardrails

- `NwImpl.kt` currently owns the reachability check; do not swap its strategy casually during unrelated work.
- `TxImpl.kt` currently posts JSON; do not silently flip payload format unless the backend contract changed.
- `EntryContent` currently uses `Vb` with `R.raw.wh`; do not replace it with `VideoView`.
- `EntryContent` no longer shows rotating bottom captions; keep the entry/loading surface to top logo + progress bar unless the approved scope changes it.
- Telegram routing stays:
  - `oauth.telegram.org` inside the WebView
  - `t.me`, `telegram.me`, `telegram.dog` outside the WebView
  - `playid.onelink.me` outside via plain `ACTION_VIEW`

## Before finishing

- Read every changed file once more as a reviewer.
- Verify the first-load `403` cutoff is still main-frame-only and initial-load-only.
- Verify the URL-routing order in `Wl.kt` still matches the current contract.
- Verify no plaintext Firebase keys, OneSignal ids, endpoint hosts, DataStore keys, or POST field names were introduced.
- Run a debug build.
- If ProGuard, hardening, encoded literals, or gray bootstrap files changed, run a release build and the dex audit from `verification.md`.
- Report the exact files changed.

## Red flags

- creating a separate `gray/` folder
- copying `LaunchEvent` / `SevenGate` / reference package names back into the app
- silently changing payload format, cutoff rule, or AppsFlyer identity contract
- using plaintext app-specific gray literals
- replacing the launch video with `VideoView`
- touching mini-games, wheel flow, or unrelated game storage
- adding new ad-id or install-referrer dependencies
- reintroducing split DataStore keys for the launched flag
