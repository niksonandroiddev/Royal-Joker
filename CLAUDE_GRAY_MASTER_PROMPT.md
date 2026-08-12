# Claude Gray Master Prompt

Paste this into Claude inside the new target project after copying the gray reference set there.

```text
Follow CLAUDE_GRAY_TASK.md exactly.
Use REFERENCE_GRAY_CONTEXT.md as the allowed raw-reference list.
Use .claude/memory/gray-profile.md if it exists in the target project.
Use reference/GRAY_TRANSFER_SCOPE.md, reference/GRAY_BEHAVIOR_FLOW.md, reference/GRAY_INTEGRATION_RULES.md, reference/INTEGRATION_MATRIX.md, reference/WEBVIEW_LINK_SCOPE.md, and reference/GRAY_ASCII_MAP.md as the current semantic guides.
Treat reference/GRAY_PORTING_GUIDE.md as historical background only when it agrees with the current summary docs.

Task:
Add or update only the gray launch-routing and WebView subsystem in this target Android project.

Hard rules:
- do not touch unrelated game files
- do not rewrite the target app architecture to match the historical reference
- do not replace the target launch screen wholesale
- do not replace the target navigation graph wholesale
- do not replace the target DataStore wholesale; extend only what is needed
- do not add a new advertising-id dependency
- do not add a new install-referrer dependency
- advertising id must stay code-based through local binder code
- install referrer must stay code-based through local AIDL-style code
- preserve a three-outcome launch contract: game, offline, or WebView
- prefer the first-load main-frame `403` cutoff unless the user explicitly changes it
- keep `oauth.telegram.org` inside the WebView
- route `t.me`, `telegram.me`, `telegram.dog`, and `playid.onelink.me` outside the WebView; Telegram hosts should prefer the Telegram app
- keep the saved AppsFlyer id as the value for OneSignal login, matching the `appsflyer_id` used in the POST / target URL
- ask only for the missing runtime values before planning file edits:
  - namespace / `applicationId`
  - Firebase client status and Remote Config keys/defaults
  - backend POST field names / payload format
  - OneSignal App ID
  - launch-video raw resource path
  - launch logo or side-art asset path
  - first-load cutoff rule
  - external host exceptions
- read the target project first
- then read only the allowed reference files
- do not scan the whole repository
- do not write code yet

Reply with exactly:
1. Gray files to add
2. Existing target files to modify
3. DataStore additions
4. Manifest additions
5. Gradle additions
6. Risks and unknowns
```
