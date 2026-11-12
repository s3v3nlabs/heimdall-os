# SELinux notes for `heimdalld` (Phase 2)

Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC.

Phase 1 ships **no** system service and **no** SELinux policy. This page is a
draft so a future GrapheneOS-based product image does not invent policy under
pressure.

## Domain

- New domain `heimdalld`, started from `init` via a vendor/product `.rc`.
- Never run as `unconfined`, `su`, or `shell`. Never `setenforce 0`. Never
  ship `userdebug` as a daily driver.
- The AIDL interface is a Binder service registered under a name such as
  `llc.singularitydefense.heimdall.daemon`. Only the launcher, the companion,
  and (optionally) a Settings slice may bind, via an explicit `allow` and a
  permission such as `llc.singularitydefense.heimdall.BIND_DAEMON`.

## What the domain may do

- Read Verified Boot / AVB state, Keystore attestation, and other
  already-exposed integrity properties.
- Write an audit log under its own `heimdalld_data_file` file type.
- Talk to the companion over Binder only.

## What it must not do

- Load kernel modules, remap executable memory of other processes, or
  hook syscalls. Those are rootkit techniques and are refused.
- Disable dm-verity, Magisk, NetHunter, or any unlocked-boot path.
- Grant itself `global` or `permissive` SELinux.
- Expose a shell endpoint.

## Policy hygiene

- Rebase onto GrapheneOS tags; do not fork policy and leave it stale.
- New `allow` rules get a comment and a test. Never `allow heimdalld * * *`.
- `neverallow` stays intact. A build that violates GrapheneOS `neverallow`
  does not ship.

The Phase 1 companion implements the same *ideas* (inventory, attestation
view, audit log) as an unprivileged app, and treats a missing daemon as
`UNAVAILABLE`.
