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
