# Clean-clone rebuild runbook

Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC.
Licensed under the Apache License, Version 2.0.

Phase 1. Stock official GrapheneOS. See `ARCHITECTURE.md` §4.13.

Use this when a GrapheneOS handset is compromised, lost, or physically
broken, and you want a **sibling** device that does not inherit
identity risk from the old one.

## 1. Hardware

- A Pixel on the current GrapheneOS supported list (`ARCHITECTURE.md` §2.2).
- Unlocked bootloader on **new** hardware (carrier-locked US units may
  not allow this). For a device you already own, follow GrapheneOS
  install docs; do not skip the verified-install steps.

## 2. Flash current official GrapheneOS

- Follow https://grapheneos.org/install — current tag, official
  images, official signing keys.
- Do **not** flash a stale or unofficial fork "just this once."
- Relock the bootloader when the installer says to.

## 3. Fresh profiles

- Set up a new owner user. Do **not** image-copy a possibly
  compromised userdata partition.
- Create GhostShell as a **new** secondary user
  (`docs/scripts/ghostshell-setup.sh`, `GHOSTSHELL-PROFILES.md`).
- Do not reuse old work-profile identifiers.

## 4. Restore only from trusted backups

- **Seedvault** from a backup you took *before* the incident, or that
  you made on a device you still trust.
- And/or a **known-good** encrypted USB vault (for example a T7 you
  already consider clean).
- Do **not** restore from the incident handset, a suspect SIM-linked
  cloud, or an unverified archive.

## 5. New line identity if the old one is in play

- If the incident involved the SIM / eSIM / carrier account, provision
  a **new** eSIM or a new line. Do not treat a suspect SIM as the
  sole identity of the new phone.
- Carrier and lawful diagnostics only; this runbook is not a
  telephony-hook or provisioning exploit.

## 6. App stack and this project

- Reinstall `docs/APP-STACK.md` from official channels.
- Verify APKs (AppVerifier; optional GrapheneBridge hash-checked push).
- Sideload the Cerberus Control launcher and Heimdall companion.
- Re-pair Command Hub with a **new** token (retire the old one).
- Take a fresh GrapheneOS Auditor attestation and keep it as the
  baseline for this device.

## 7. Before you trust the node

- Bootloader locked.
- Auditor (and the companion's own attestation view) agree on
  verified-boot state and the OS patch level.
- Assistant gesture pointed at the local companion only if you want
  that (`ASSISTANT-ROLE.md`).
- Hub camera / scrcpy paths remain opt-in and off by default.

## What this runbook is not

It is not an excuse to unlock a daily driver and leave it unlocked,
not a factory reset that still restores a dirty Seedvault, and not a
place to bake device identifiers into a fork.
