---
name: game-build
description: Implement approved game-side work in this repo. Use when the game concept and file-level scope are approved and the builder should add or revise game features without drifting into the gray subsystem.
argument-hint: [approved game scope]
context: fork
agent: game-builder
disable-model-invocation: true
allowed-tools: Read Glob Grep Edit Write Bash(rg *) Bash(sed *) Bash(ls *) Bash(./gradlew *) Bash(bash ./gradlew *)
---

# Game Build

Use `ultrathink`.

Invoke this manually after the game plan is approved.

Examples:

- `/game-build approved scope: menu refresh, level progression, and new game loop`
- `/game-build implement the current approved game profile only`

## Workflow

1. Read `.claude/CLAUDE.md`.
2. Read all memory files in `.claude/memory/`.
3. Read `references/game-file-map.md`.
4. Read `references/game-build-checklist.md`.
5. Restate the approved game scope before editing.
6. Edit only the required game files.
7. Run a debug build.
8. Return a concise implementation report.

## Build rules

- Stop if the game scope is not approved.
- Do not mix in gray-layer work unless explicitly requested.
- Keep the game visually intentional and non-generic.
- Prefer the current architecture over broad refactors.
- Keep changes scoped to the agreed systems and screens.

## Required Output

Return these sections:

1. Scope implemented
2. Files changed
3. Build result
4. Self-critique
5. Residual risks

## References

- `references/game-file-map.md`
- `references/game-build-checklist.md`
