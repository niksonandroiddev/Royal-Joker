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
