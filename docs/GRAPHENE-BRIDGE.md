# GrapheneBridge — Command Hub module (stock GrapheneOS)

Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC.
Licensed under the Apache License, Version 2.0.

Phase 1. Host-side tools + opt-in on the phone. See `ARCHITECTURE.md` §4.11.
Does **not** expose an unattended remote shell. No root.

GrapheneBridge is the name for pairing a GrapheneOS Pixel with Command
Hub using three Operator-initiated paths. It sits next to the existing
PWA device bridge (`/companion`, `docs/COMPANION_BRIDGE.md` in the hub
tree) and the Termux companion.

## 1. scrcpy mirroring

On the workstation (USB or an `adb` TCP session the Operator starts):

```bash
# Phone: Settings → System → Developer options → USB debugging, then
# authorize this workstation when prompted (GrapheneOS will ask).
adb devices
scrcpy --prefer-text --stay-awake
```

The hub may launch this as an external process or embed a viewer.
The phone is never silently enrolled. TCP adb (`adb tcpip`) is
opt-in and should be turned back off after the session.

## 2. Verified APK push

Push only APKs the Operator chose, after a local digest check.

```bash
# expected.sha256 is a file YOU wrote, from an official channel.
sha256sum --check expected.sha256
# optional: apksigner verify --print-certs app.apk
# optional: GrapheneOS AppVerifier on the device after install
adb install -r app.apk
```

Refuse the install if the hash does not match. Do not download from
unofficial mirrors. Accrescent, Obtainium (pinned upstream),
AppVerifier, the GrapheneOS App Store, and trusted F-Droid repos are
the supply chain (`APP-STACK.md`).

A hub action for this should show the digest and require an Operator
confirm. There is no "push any APK from the internet" button.

## 3. Opt-in camera feed to the CCTV wall

Reuse the existing PWA companion camera path:

- On the phone: open `https://<hub>/companion` (HTTPS), pair with the
  hub token, **explicitly start** the bodycam.
- On the hub: `/companion/hub-view` (or the CCTV wall tile that
  already consumes that session).

Default is **off**. No background camera, no silent microphone, no
feed that survives a reboot without the Operator starting it again.
The GrapheneOS permission prompt is the access control; do not try
to bypass it.

## Out of scope

Unattended remote shells, ladder-gated offensive tools, and anything
that weakens GrapheneOS USB-debugging or permission prompts.
