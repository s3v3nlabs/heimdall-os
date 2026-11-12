# Heimdall companion as the GrapheneOS Assistant

Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC.
Licensed under the Apache License, Version 2.0.

Phase 1 stub. Stock GrapheneOS. See `ARCHITECTURE.md` §4.9.

## Why

The Assistant gesture (long-press home, corner swipe, or the Digital
assistant default-app role) should open the **local** Heimdall companion,
not a cloud model. Pointing it at ChatGPT would leak phone context.

## What the companion declares

In `heimdall-companion`:

- A `VoiceInteractionService` with
  `android.permission.BIND_VOICE_INTERACTION`, exported, with
  `@xml/voice_interaction` metadata (session service, no recognition
  service required for a local UI-only assistant).
- A `VoiceInteractionSession` that shows the companion pane
  (integrity, vault-search entry, notes). `AssistStructure` is not
  uploaded. Network stays off unless the Operator already enabled
  opt-in hub sync.
- An activity with `android.intent.action.ASSIST` so the role picker
  and the gesture have a target even if the voice-interaction path is
  unused.

The app does **not** silently take the role. The Operator assigns it.

## Operator steps (stock GrapheneOS)

1. Sideload `heimdall-companion` (see the root `README.md`).
2. Settings → Apps → Default apps → **Digital assistant app** →
   **Heimdall** / Cerberus companion.
3. Trigger the Assistant gesture. The companion should open locally.

## What this is not

- Not a factory default (that is a Phase 2 product overlay).
- Not a cloud assistant, not a speech-to-cloud pipeline.
- Not a way to capture other apps' screen content for exfil.
- Voice / on-device STT is optional later and stays in the same
  sandbox, with the normal microphone permission prompt.
