# String Encoder Helper

Current gray code stores app-specific literals behind `Cx.d(intArrayOf(...))`. When adding or changing gray-only strings, encode them before committing the source.

## Intake-first rule

Do not encode guessed values.
Collect the missing runtime profile values first:

- namespace / `applicationId`
- Remote Config keys/defaults
- backend hosts and POST field names
- OneSignal App ID
- launch-video / launch-art asset names
- any new URL-routing hosts, packages, or tokens

## What must be encoded

- Remote Config keys and defaults
- backend hosts and query / POST field names
- OneSignal App ID
- DataStore store names and keys
- URL-routing hosts, package names, schemes, and payment/social tokens
- launch-only strings that still remain after removing the rotating caption behavior

## Current vault rule

- Keep using `Cx.d(intArrayOf(...))` for runtime decode
- Do not add helper APIs that expose plaintext literals permanently
- If you change the XOR mask in `Cx.kt`, re-encode every gray literal that depends on it

## Suggested workflow

1. collect the final string list from the approved scope
2. encode them with a temporary local helper against the current `Cx` mask
3. paste the arrays directly into the affected files
4. round-trip one sample per category to confirm the decode is correct

## Minimum categories to review during gray apply

- Firebase Remote Config keys/defaults
- backend field names: `appsflyer_id`, `adv_id`, `referrer` or their replacements
- Telegram / OneLink routing hosts
- DataStore names and keys
- OneSignal App ID
- remaining launch-only strings plus store / fallback URLs
