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
