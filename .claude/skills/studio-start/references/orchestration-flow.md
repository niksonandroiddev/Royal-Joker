# Orchestration Flow

## Goal

Turn a rough user request into a clean phased workflow.

## Standard production order

1. intake and memory setup
2. game planning
3. game build
4. gray planning
5. gray apply
6. gray audit

## Routing rules

- If the user is still describing the idea, stay in intake.
- If the idea is clear but file scope is not, route to `game-plan`.
- If the game scope is approved, route to `game-build`.
- If the game exists and the gray layer needs analysis, route to `gray-plan`.
- If the gray scope is approved, route to `gray-apply`.
- If code changed, route to `gray-audit` or a game build verification pass.

## Principle

One phase, one owner, one recommended next command.
