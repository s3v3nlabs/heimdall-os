# Recommended app stack — stock GrapheneOS

Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC.
Licensed under the Apache License, Version 2.0.

See `ARCHITECTURE.md` §4.12. Official or verified channels only.

| Role | App | Notes |
|------|-----|-------|
| Browser | Vanadium | GrapheneOS default. Keep it. Do not swap for theming. |
| Attestation | GrapheneOS Auditor | Real hardware attestation. Companion deep-links here. |
| App store | GrapheneOS App Store | First party. |
| App store | Accrescent | Verified app distribution. |
| App store | Obtainium | Pin upstream release URLs; do not point at random mirrors. |
| Verifier | AppVerifier | Check signing certs after sideload. |
| F-Droid client | F-Droid or Droid-ify | Enable only explicit trusted repos (official, optionally Calyx **repo** — not CalyxOS). |
| Backup | Seedvault | GrapheneOS default; used by the clean-clone runbook. |
| Passwords | KeePassDX | Or the Operator's existing hardened store. |
| Keyboard | OpenBoard | Or the GrapheneOS default. |
| Notes | Official Obsidian | Official build only. Plugins on official builds. No unofficial APKs. |
| VPN | Proton VPN | Official app; optional CLI inside GhostShell. |
| Firewall / DNS | RethinkDNS | Per-app. |
| Terminal | Termux + Termux:API / Widget / Float | Prefer the GhostShell user (`GHOSTSHELL-PROFILES.md`). |
| Play | Sandboxed Google Play or none | Operator choice. Heimdall is Play-free. |
| This project | Cerberus Control launcher, Heimdall companion | Sideload; set as home / assistant only if you want. |

**Do not install:** unofficial APK mirrors, random Obsidian builds,
NetHunter, Magisk, LSPosed, or anything that requires unlocking and
leaving Verified Boot off. DivestOS / Mull are discontinued and are
not sources.

Calyx's F-Droid **repository** is an optional app source. It is not
a recommendation to switch the phone to CalyxOS.
