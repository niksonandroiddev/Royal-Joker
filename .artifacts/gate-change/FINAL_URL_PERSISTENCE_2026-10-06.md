# Final URL persistence — owner correction 2026-10-06

Persist the exact accepted final onPageFinished URL after acceptance, for fresh and reopened sessions. Keep the exact initial loadUrl string only as this session’s comparison baseline. No persistence before acceptance. Store errors do not route an accepted page to the game. Pending main-frame HTTP 403 clears the saved URL and writes fallback before local navigation, with session-only fallback on IOException.

No build, lint, automated test, harness or live/device run was performed for this correction. Earlier APKs and verification reports predate the final-URL edit.
