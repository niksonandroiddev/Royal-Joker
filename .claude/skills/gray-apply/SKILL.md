# Current initial-page policy — 2026-10-06

Only pending main-WebView main-frame HTTP 403 causes a new permanent local fallback. Connection errors and all other HTTP/POST errors do not cause this cutoff. There is no elapsed-time acceptance or local-game transition. Capture the exact full URI immediately before the initial loadUrl, including saved-target reopen. Main onPageFinished must match latest started and live URLs, be HTTPS with a nonblank host and no user-info, and differ from the initial full URL string. Accept/reveal immediately once; equal/no-finish loads can remain hidden indefinitely. Changed URL does not prove successful HTTP status.

After acceptance, save the accepted final onPageFinished URL for the next launch, including reopened targets. The original initial load URL is only this session’s comparison baseline. On cutoff latch synchronously, cancel any in-flight POST coroutine, attempt saved-target removal and fallback persistence, then navigate locally once. IOException permits session-only fallback. Existing persisted fallback flags are not reset. Retain independent OAuth popup delays and provider/socket timeouts. See reference/WEBVIEW_RUNTIME_CONTRACT.md. This policy supersedes older gate instructions and historical verification below. Source updated; the existing requirement for a different full URL still applies to saved-target reopen. Builds, lint, automated tests and device/live checks were intentionally not run at the owner's request. No new logs, SDKs or game changes.

---
name: gray-apply
description: Apply an approved gray launch-routing and WebView plan in IceLuck with the smallest safe code delta. Use when the file list or approach is already approved and you need to implement gray changes without touching unrelated game code.
argument-hint: [approved scope or file list]
context: fork
agent: gray-integrator
disable-model-invocation: true
allowed-tools: Read Glob Grep Edit Write Bash(rg *) Bash(sed *) Bash(ls *) Bash(./gradlew *) Bash(bash ./gradlew *)
---

# Gray Apply

Use `ultrathink`.

This skill is the implementation phase of the gray workflow. Invoke it manually after `/gray-plan` or after the user explicitly approves a tight file list.

Examples:

- `/gray-apply approved scope: EntryScreen, EntryViewModel, AppNavGraph, app/build.gradle.kts`
- `/gray-apply implement the approved gray transfer only, no game edits`

## Workflow

1. Read `.claude/CLAUDE.md`.
2. Read `.claude/memory/gray-profile.md`.
3. Read `.claude/memory/workflow-state.md`.
4. Read `references/file-map.md`.
5. Read `references/apply-checklist.md`.
6. Restate the approved scope before editing.
7. Edit only files that are necessary for the approved scope.
8. Run a debug build at the end.
9. Critique your own patch before returning the result.

## Implementation Rules

- Stop if there is no approved scope.
- Keep the current IceLuck architecture.
- Do not rewrite game screens, game view models, game storage, or unrelated navigation.
- Do not replace the current gray vault (`Hb` / `HbImpl`); add only what is required.
- Preserve `Po.kt` and `slR/kie/**` as code-based providers.
- Do not add a new advertising-id dependency.
- Do not add a new install-referrer dependency.
- Preserve the current `Vt` contract and first-load `403` WebView cutoff unless the approved scope explicitly changes them.
- If Firebase keys, POST fields, OneSignal id, or launch assets are missing, stop and ask instead of guessing.
- Prefer small local edits over broad renames or package moves.
- If you discover a hidden dependency that expands scope, stop and surface it explicitly.

## Required Output

Return these sections:

1. Scope you implemented
2. Files changed
3. Build result
4. Self-critique
5. Residual risks

## References

- `references/file-map.md`
- `references/apply-checklist.md`
