# Current initial-page policy — 2026-10-06

Only pending main-WebView main-frame HTTP 403 causes a new permanent local fallback. Connection errors and all other HTTP/POST errors do not cause this cutoff. There is no elapsed-time acceptance or local-game transition. Capture the exact full URI immediately before the initial loadUrl, including saved-target reopen. Main onPageFinished must match latest started and live URLs, be HTTPS with a nonblank host and no user-info, and differ from the initial full URL string. Accept/reveal immediately once; equal/no-finish loads can remain hidden indefinitely. Changed URL does not prove successful HTTP status.

After acceptance, save the accepted final onPageFinished URL for the next launch, including reopened targets. The original initial load URL is only this session’s comparison baseline. On cutoff latch synchronously, cancel any in-flight POST coroutine, attempt saved-target removal and fallback persistence, then navigate locally once. IOException permits session-only fallback. Existing persisted fallback flags are not reset. Retain independent OAuth popup delays and provider/socket timeouts. See reference/WEBVIEW_RUNTIME_CONTRACT.md. This policy supersedes older gate instructions and historical verification below. Source updated; the existing requirement for a different full URL still applies to saved-target reopen. Builds, lint, automated tests and device/live checks were intentionally not run at the owner's request. No new logs, SDKs or game changes.

---
name: studio-start
description: Start or re-scope a project workflow in this repo. Use when the user describes a new game idea, wants a team-lead style intake flow, needs routing between game and gray phases, or wants the internal project memory updated with missing requirements.
argument-hint: [project idea or requested phase]
context: fork
agent: studio-producer
disable-model-invocation: true
allowed-tools: Read Glob Grep Edit Write Bash(rg *) Bash(sed *) Bash(ls *)
---

# Studio Start

Use `ultrathink`.

This is the producer entrypoint for the repo. Invoke it manually when you want a team-lead style intake that figures out what is missing, updates internal memory, and recommends the next phase.

Examples:

- `/studio-start build me a fast underwater match game for portrait phones`
- `/studio-start new game idea: pirate memory game, then later we add the gray layer`
- `/studio-start continue this project and tell me what info is still missing`

## Workflow

1. Read `.claude/CLAUDE.md`.
2. Read all memory files in `.claude/memory/`.
3. Read `references/orchestration-flow.md`.
4. Read `references/intake-fields.md`.
5. Detect which phase the user is actually asking for:
   - new project or fuzzy idea
   - game planning
   - game build
   - gray planning
   - gray apply
   - gray audit
6. Ask only the missing high-signal questions.
7. Update memory if the user gave stable answers.
8. End with the recommended next command.

## Output rules

- Keep questions grouped and short.
- Prefer fields over broad brainstorming.
- If enough data already exists, skip questions and route directly.

## Required Output

Return these sections:

1. Current phase
2. What is already known
3. What is missing
4. Questions for the user
5. Recommended next command

## References

- `references/orchestration-flow.md`
- `references/intake-fields.md`
