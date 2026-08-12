---
name: gray-audit
description: Audit the IceLuck gray subsystem after implementation. Use when you need a findings-first review, a build verification pass, scope-leak detection, and Android screenshot artifacts for launch or WebView changes.
argument-hint: [changed files or audit target]
context: fork
agent: gray-reviewer
disable-model-invocation: true
allowed-tools: Read Glob Grep Bash(rg *) Bash(sed *) Bash(ls *) Bash(./gradlew *) Bash(bash ./gradlew *) Bash(adb *) Bash(/Users/nikson/Library/Android/sdk/platform-tools/adb *) Bash(.claude/skills/gray-audit/scripts/capture_android_screen.sh *)
---

# Gray Audit

Use `ultrathink`.

This skill is the verification and evidence phase of the gray workflow. Invoke it manually after `/gray-apply` or after any change to gray launch, navigation, persistence, providers, manifest, or WebView behavior.

Examples:

- `/gray-audit latest gray launch changes`
- `/gray-audit review EntryScreen, AppNavGraph, WiwaScreen, and manifest`

## Workflow

1. Read `.claude/CLAUDE.md`.
2. Read `.claude/memory/gray-profile.md`.
3. Read `.claude/memory/workflow-state.md`.
4. Read `references/audit-checklist.md`.
5. Run a debug build.
6. Review the requested files or the full gray-owned scope if no narrower scope is provided.
7. If `adb` sees a connected device or emulator, run:
   - `.claude/skills/gray-audit/scripts/capture_android_screen.sh launch`
   - `.claude/skills/gray-audit/scripts/capture_android_screen.sh current`
8. If screenshots were captured and the environment supports image inspection, inspect them. Otherwise report the artifact paths and state that visual review remains manual.
9. Return a findings-first report.

## Audit Rules

- Do not claim success without evidence.
- If the build failed, lead with that.
- If no device or emulator is connected, say the screenshot check was skipped.
- Treat scope leaks into game code as high-risk findings.
- Treat launch-routing drift, manifest drift, DataStore key drift, and provider changes as primary regression risks.
- If no findings are discovered, still report residual risks and skipped checks.

## Required Output

Return these sections:

1. Findings
2. Build result
3. Screenshot artifacts
4. Skipped checks
5. Residual risks

## References

- `references/audit-checklist.md`
