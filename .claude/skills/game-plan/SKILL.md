# Current initial-page policy — 2026-10-06

Only pending main-WebView main-frame HTTP 403 causes a new permanent local fallback. Connection errors and all other HTTP/POST errors do not cause this cutoff. There is no elapsed-time acceptance or local-game transition. Capture the exact full URI immediately before the initial loadUrl, including saved-target reopen. Main onPageFinished must match latest started and live URLs, be HTTPS with a nonblank host and no user-info, and differ from the initial full URL string. Accept/reveal immediately once; equal/no-finish loads can remain hidden indefinitely. Changed URL does not prove successful HTTP status.

After acceptance, save the accepted final onPageFinished URL for the next launch, including reopened targets. The original initial load URL is only this session’s comparison baseline. On cutoff latch synchronously, cancel any in-flight POST coroutine, attempt saved-target removal and fallback persistence, then navigate locally once. IOException permits session-only fallback. Existing persisted fallback flags are not reset. Retain independent OAuth popup delays and provider/socket timeouts. See reference/WEBVIEW_RUNTIME_CONTRACT.md. This policy supersedes older gate instructions and historical verification below. Source updated; the existing requirement for a different full URL still applies to saved-target reopen. Builds, lint, automated tests and device/live checks were intentionally not run at the owner's request. No new logs, SDKs or game changes.

---
name: game-plan
description: Plan the game layer for this repo before coding. Use when the user has a game idea or profile and needs a clear mechanic, screen map, data model, progression plan, and file-level implementation scope that stays separate from the gray subsystem.
argument-hint: [game concept or approved brief]
context: fork
agent: game-planner
disable-model-invocation: true
allowed-tools: Read Glob Grep Bash(rg *) Bash(sed *) Bash(ls *)
---

# Game Plan

Use `ultrathink`.

Invoke this manually after the project brief is clear enough to define the game layer.

Examples:

- `/game-plan build the first version of the current game profile`
- `/game-plan refine the mechanic and feature scope before implementation`

## Workflow

1. Read `.claude/CLAUDE.md`.
2. Read all memory files in `.claude/memory/`.
3. Read `references/current-game-map.md`.
4. Read `references/game-plan-checklist.md`.
5. Read only the relevant game files needed for planning.
6. Turn the current game profile into a concrete build plan.
7. Critique generic or weak ideas before returning.

## Planning rules

- Do not edit code from this skill.
- Keep the game and gray layers separate.
- Push the concept toward a clear hook, not a generic clone.
- Name the game systems, screens, and progression explicitly.
- If the idea is still fuzzy, ask only the missing game questions.

## Required Output

Return these sections:

1. Game hook
2. Core loop
3. Screen map
4. Systems and data
5. Files to add or modify
6. Risks and open questions
7. Recommended next command

## References

- `references/current-game-map.md`
- `references/game-plan-checklist.md`
