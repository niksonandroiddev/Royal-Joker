# Current initial-page policy — 2026-10-06

Only pending main-WebView main-frame HTTP 403 causes a new permanent local fallback. Connection errors and all other HTTP/POST errors do not cause this cutoff. There is no elapsed-time acceptance or local-game transition. Capture the exact full URI immediately before the initial loadUrl, including saved-target reopen. Main onPageFinished must match latest started and live URLs, be HTTPS with a nonblank host and no user-info, and differ from the initial full URL string. Accept/reveal immediately once; equal/no-finish loads can remain hidden indefinitely. Changed URL does not prove successful HTTP status.

After acceptance, save the accepted final onPageFinished URL for the next launch, including reopened targets. The original initial load URL is only this session’s comparison baseline. On cutoff latch synchronously, cancel any in-flight POST coroutine, attempt saved-target removal and fallback persistence, then navigate locally once. IOException permits session-only fallback. Existing persisted fallback flags are not reset. Retain independent OAuth popup delays and provider/socket timeouts. See reference/WEBVIEW_RUNTIME_CONTRACT.md. This policy supersedes older gate instructions and historical verification below. Source updated; the existing requirement for a different full URL still applies to saved-target reopen. Builds, lint, automated tests and device/live checks were intentionally not run at the owner's request. No new logs, SDKs or game changes.

---
name: memory-sync
description: Update the internal project memory files in .claude after requirements or workflow state changed. Use when the user answers intake questions, approves a plan, changes the game concept, changes gray profile values, or when the current phase must be recorded clearly for later work.
argument-hint: [new facts or current phase]
context: fork
agent: memory-keeper
disable-model-invocation: true
allowed-tools: Read Glob Grep Edit Write
---

# Memory Sync

Use `ultrathink`.

Invoke this manually whenever requirements or approved state changed and the internal memory should become the new source of truth.

Examples:

- `/memory-sync user confirmed namespace=com.raventurn.realcoa, remote-config key=wheel1, cutoff=403`
- `/memory-sync game plan approved, gray plan pending`

## Workflow

1. Read `.claude/CLAUDE.md`.
2. Read all files in `.claude/memory/`.
3. Read `references/memory-rules.md`.
4. Normalize the new facts into the right memory files.
5. Keep facts short and stable.

## Rules

- Update facts, not temporary guesses.
- If a value is unknown, leave it blank.
- Keep `decision-log.md` append-only.
- Update `workflow-state.md` whenever phase status changes.

## Required Output

Return these sections:

1. Memory files updated
2. Facts recorded
3. Remaining unknowns
4. Recommended next command

## References

- `references/memory-rules.md`
