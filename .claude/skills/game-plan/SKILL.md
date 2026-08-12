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
