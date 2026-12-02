# WebView Runtime Contract

## Initial acceptance gate

Owner-selected rule, implemented 2026-10-06. This supersedes older gate instructions and example-project parity. The state is one-shot and atomic: `PENDING -> ACCEPTED` or `PENDING -> CUTOFF`.

1. Begin pending with the main WebView hidden, disabled, unfocusable and excluded from accessibility; keep the entry background underneath.
2. Capture `initialUrl` as the exact full URI passed to the initial `loadUrl` for this session, including path, query and fragment. On saved-target reopen, use the actual saved/reopened URI passed to `loadUrl`, not a reconstructed original launch domain. Keep this comparison baseline unchanged across redirects.
3. Remember the latest main-frame URL from `onPageStarted`.
4. Only pending HTTP **403** from the **main WebView, main-frame request** causes permanent cutoff. Ignore subresource/popup errors and errors after acceptance. Remove `-6` and `-8` from cutoff conditions; other network errors, HTTP statuses and POST responses do not cause permanent cutoff. Always cancel SSL errors without converting them into permanent cutoff.
5. Use the main WebView's `onPageFinished(view, url)` URL. Ignore null URLs; require it to equal both the latest started main-frame URL and the live main WebView URL. Require HTTPS, a nonblank host and no user-info before accepting.
6. Compare the **full URL strings**, not hosts/domains and not prefixes. Do not strip paths, queries or fragments or otherwise normalize away differences. If `finishedUrl == initialUrl`, stay pending and continue checking 403. If they differ and the checks above pass, atomically accept, stop checking 403 for this session and reveal/enable the WebView immediately. Popup finishes never accept the main gate.
7. Acceptance is driven only by this finished-URL check. Remove the acceptance path through `onPageCommitVisible` / `postVisualStateCallback`, its navigation-generation counter, 2000 ms reveal grace, timed fallback, timeout terminal state and unused gate constants/jobs. Retain the latest-started/live-URL checks.
8. After acceptance, persist the **accepted final URL from onPageFinished** for both a fresh launch and saved-target reopen; preserve existing storage keys. The initial load URL is only the comparison baseline for the current session. Perform the existing post-acceptance OneSignal login/permission actions once. Do not clear an already-persisted local-fallback flag as part of this rule change.
9. On cutoff, set terminal state synchronously, cancel the POST coroutine, attempt to clear the saved target and persist local fallback, then navigate locally once. Handle storage IOException with a session-local outcome; never claim persistence succeeded on a failed write. Coroutine cancellation does not guarantee immediate interruption of existing blocking HTTP I/O.
10. No automatic timed local fallback remains. Equal-URL, stalled or failed loads may remain hidden indefinitely. A different finished URL is **not proof of a successful HTTP response**, so this rule does not guarantee absence of an error page. Do not silently add a success-status requirement, host-only comparison or timer to change the owner-selected rule.
11. Keep the separate **2000 ms OAuth popup close-and-wake delay** and bounded provider/network timeouts. They are unrelated to the removed acceptance timers.

Verification must cover equal/different full URLs (including same host with different path/query), saved-target reopen, stale/null/non-HTTPS finishes, pending main-frame 403, subresource/popup/later 403, ignored -6/-8, and one-shot acceptance/cutoff. No live identifier egress without explicit authorization.
