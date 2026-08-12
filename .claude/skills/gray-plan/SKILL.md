---
name: gray-plan
description: Plan or review gray launch-routing and WebView work for IceLuck or another Android target app. Use when you need a safe pre-edit file map, a transfer plan from the Pokie references, a list of DataStore/manifest/Gradle deltas, or a risk review before touching code.
argument-hint: [goal or target-app summary]
context: fork
agent: gray-planner
disable-model-invocation: true
allowed-tools: Read Glob Grep Bash(rg *) Bash(sed *) Bash(ls *)
---

# Gray Plan

Use `ultrathink`.

This skill is the read-only planning gate for gray work. Invoke it manually with `/gray-plan ...` before applying launch, WebView, provider, manifest, or dependency changes.

Examples:

- `/gray-plan port the current gray subsystem into another Compose game app`
- `/gray-plan compare IceLuck gray flow with reference/pokie7-gray and list safe deltas`
- `/gray-plan tighten the current WebView scope without touching game screens`

## Workflow

1. Read `.claude/CLAUDE.md`.
2. Read `.claude/memory/gray-profile.md`.
3. Read `.claude/memory/workflow-state.md`.
4. Read `references/current-gray-map.md`.
5. Read `references/porting-checklist.md`.
6. If the task involves transfer from the Pokie references, read only the relevant root docs:
   - `REFERENCE_GRAY_CONTEXT.md`
   - `reference/GRAY_TRANSFER_SCOPE.md`
   - `reference/GRAY_BEHAVIOR_FLOW.md`
   - `reference/GRAY_INTEGRATION_RULES.md`
   - `reference/INTEGRATION_MATRIX.md`
   - `reference/WEBVIEW_LINK_SCOPE.md`
   - `reference/ASCII_DECODED_MAP.md`
7. Read only the target files required for the plan.
8. Build a minimal file-level delta.
9. Critique your own plan before returning it.

## Plan Rules

- Do not write code from this skill.
- Prefer extending IceLuck over mirroring Pokie structure.
- Do not touch unrelated game files.
- Do not replace the existing DataStore; extend only what is necessary.
- Do not propose a new advertising-id library or a new install-referrer library.
- Preserve the current `Vt` contract and `Routes.ENTRY/WIWA/CRAZ` flow.
- Preserve the first-load `403` cutoff unless the user explicitly changes the rule.
- If Firebase keys, POST fields, OneSignal id, or launch assets are missing, surface them as required unknowns instead of guessing.
- If a dependency, file touch, or branch looks optional, say so instead of treating it as required.

## Required Output

Return exactly these sections:

1. Goal
2. Existing files to inspect
3. Files to add or modify
4. DataStore additions
5. Manifest additions
6. Gradle additions
7. Risks and unknowns
8. What must not be touched

## References

- `references/current-gray-map.md`
- `references/porting-checklist.md`
