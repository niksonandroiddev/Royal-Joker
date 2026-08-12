# Gray Transfer Scope

This is the strict reference set for moving only the gray launch-routing and WebView part into another app.

## Move only this

- launch routing logic
- entry-screen branching logic
- WebView screen and helpers
- popup WebView behavior
- chooser and permission handling
- saved link / launched flag / AppsFlyer identity state
- external URL routing
- Remote Config + AppsFlyer / advertising id / install referrer route assembly
- post-page-ready side effects
- gray-only hardening tied to this flow

## Do not touch these areas in the target app

- game screens
- game view models
- scoring logic
- game models
- unrelated assets, sounds, and animations
- unrelated theme or design code
- unrelated navigation destinations

## Important integration style

- add the gray part into the existing target architecture
- do not rewrite the target app to look like Pokie7
- do not replace the target DataStore; extend it only where necessary
- do not replace the target launch screen wholesale; add the missing launch-routing behavior
- do not replace the whole navigation graph; add only the WebView route and branch points you need

## Code-based providers that must stay code-based

- advertising id via local binder code
- install referrer via local AIDL-style code

Do not swap these parts for new dependencies just because the target app structure is different.

## Required intake before coding

Ask only for the missing values:

- namespace / `applicationId`
- Firebase client status and Remote Config keys/defaults
- backend POST field names / payload format
- OneSignal App ID
- launch-video raw resource path
- launch logo or side-art asset path
- first-load cutoff rule
- external host exceptions

## Output expectation for the agent

The result should be a small added subsystem, not a project-wide refactor.
