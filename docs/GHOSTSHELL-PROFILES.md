# GhostShell — GrapheneOS multi-user / Termux profile

Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC.
Licensed under the Apache License, Version 2.0.

Phase 1. Stock GrapheneOS. User-space `adb` only. No root, no Magisk,
no NetHunter, no kernel hooks. See `ARCHITECTURE.md` §4.10.

**GhostShell** is the Operator's historical name for a dedicated
Linux/Termux user that runs *alongside* the daily-driver profile.

## What GrapheneOS already gives you

Multiple users (Settings → System → Multiple users). Each user has
its own apps and data. Termux installed in GhostShell cannot read the
owner profile's private files.

A **work profile** (`pm create-user --profileOf 0`) may require a
device-policy controller we do not ship. The setup script tries it,
and if GrapheneOS refuses, it falls back to a secondary user and says
so.

## Script

From a workstation with `adb` authorized on the phone:

```bash
chmod +x docs/scripts/ghostshell-setup.sh
# Dry run (prints commands, creates nothing):
./docs/scripts/ghostshell-setup.sh --dry-run

# Create the GhostShell secondary user:
./docs/scripts/ghostshell-setup.sh

# Also install Termux APKs you already verified (paths are local files):
./docs/scripts/ghostshell-setup.sh \
  --termux /path/to/termux-app.apk \
  --termux-api /path/to/termux-api.apk
```

The script never downloads APKs. You supply verified files (Accrescent,
Obtainium, F-Droid, or GitHub releases you checked). See `APP-STACK.md`.

## Manual equivalent

```bash
# Secondary user (preferred Phase 1 path)
adb shell pm create-user GhostShell
# Note the user id N printed by the command.
adb shell pm list users
adb shell am start-user N
# Optional: switch the foreground user
# adb shell am switch-user N

# Install a verified Termux APK into that user only
adb --user N install /path/to/termux-app.apk
adb --user N install /path/to/termux-api.apk
```

Work-profile attempt (may fail without a DPC):

```bash
adb shell pm create-user --profileOf 0 GhostShellWork
```

## After setup

- Switch users from Settings → System → Multiple users, or
  `am switch-user`.
- Inside GhostShell: Termux field kit (Termux:API, Widget, Float,
  optional `proot-distro`). Heavy LLMs stay on a workstation; the
  phone talks to Command Hub's existing Termux companion contract.
- Proton VPN and RethinkDNS can be installed in this profile the
  same way (verified APKs, `--user N`).
- A factory-precreated GhostShell user is Phase 2.

## What the script will not do

Root, ADB root, remount, Magisk, NetHunter, disabling dm-verity,
or writing to `/system`. If those are what you wanted, this is the
wrong project — GrapheneOS denying them is a feature.
