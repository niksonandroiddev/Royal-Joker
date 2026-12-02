# Initial-page behavior change — 2026-10-06

Applied the owner-selected main-frame HTTP-403-only/full-URL onPageFinished contract. Removed timed game fallback, visual readiness acceptance, initial reveal grace, navigation-generation gate counters and connection-error cutoff. Initial URL captured directly before loadUrl. Terminal decision is synchronous and one-shot. The accepted final URL is saved after acceptance, including saved-target reopen; cutoff persistence is attempted before local navigation, with IOException allowing a session-local outcome. Existing stored fallback flags, original identity/configuration/storage keys and local game were preserved. Independent popup/provider/socket timeouts remain.

Equal-URL or missing-finish loads can remain hidden indefinitely. A different finished URL does not guarantee HTTP success. Existing pre-WebView local decisions and previously stored fallback still apply. POST coroutine cancellation does not guarantee interruption of blocking HTTP I/O.

No builds, lint, automated tests, harnesses, device runs or live traffic were performed for this change, explicitly requested by the owner. Source was reviewed manually; no claim of compilation/runtime verification. Existing APKs are from earlier source and do not contain this change.

Classic-specific: removed preacceptance target persistence from M8; the awaited POST completes before WebView creation, so no in-flight POST remains for this gate to cancel. Existing revision migration was preserved.

## Edited runtime files

- app/src/main/java/com/lilyxgame/c/presentation/k7/W2.kt
- app/src/main/java/com/lilyxgame/c/presentation/k7/X7.kt
- app/src/main/java/com/lilyxgame/c/domain/p4/M8.kt

Final persistence correction: save the accepted final onPageFinished URL after acceptance on fresh and reopened sessions. Preserve the initial load URI only as the comparison baseline. Existing different-URL acceptance rule remains in place; a saved final URL that opens unchanged remains hidden. Owner clarification about accepting unchanged saved-target reopen is pending.

## Final runtime file scope

- app/src/main/java/com/lilyxgame/c/presentation/k7/W2.kt
- app/src/main/java/com/lilyxgame/c/presentation/k7/X7.kt
- app/src/main/java/com/lilyxgame/c/domain/p4/M8.kt
