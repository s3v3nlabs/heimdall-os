# Heimdall OS — Phase 1

Sideloadable **BlackFrame launcher** and **Heimdall companion** for **stock
GrapheneOS** on every officially supported Pixel. No reflash, no root, no
kernel hooks, no NetHunter, no Magisk.

This is a distinct project. It is **not GrapheneOS** and is not affiliated
with, endorsed by, or a partner of the GrapheneOS project or Motorola.

**Credit:** Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC

Licensed under the Apache License, Version 2.0. See `LICENSE` and `NOTICE`.

## What you get

| APK | Application ID | Role |
|-----|----------------|------|
| `dist/blackframe-launcher-debug.apk` | `llc.singularitydefense.heimdall.launcher` | Optional default HOME launcher (Cerberus Control HUD), debug-signed |
| `dist/blackframe-launcher-release.apk` | same | Same app, signed with the local release keystore |
| `dist/heimdall-companion-debug.apk` | `llc.singularitydefense.heimdall.companion` | Local Cerberus supervisor + optional Digital assistant app, debug-signed |
| `dist/heimdall-companion-release.apk` | same | Same app, signed with the local release keystore |

Both are `1.0.0-phase1`, `minSdk 31`, `targetSdk 36`. SHA-256 sums are
in `dist/SHA256SUMS.txt`. The release APKs are signed with a
**local-only** key (`CN=Heimdall OS local release, O=Singular/ty Defense
Solutions LLC`); the keystore is gitignored and is not a Play/production
upload key. See “Signed release” below. The local key’s certificate
SHA-256 is `16622bc3f22598a0f76cf3b8378d02f12284627e0d44971b7685b97c13906d7d`.

## Honesty

The HUD shows **only real device, attestation, or inventory data**. If a
value cannot be read it is **`UNAVAILABLE`** (or `IDLE` / `SCANNING` when
that is the actual state). The UI will never invent a health score, a
percentage, a file count, a “GREEN” grade, a fake event log, or a fake
IP address.

GrapheneOS hardware attestation is typically **SelfSigned**, not a
color-coded pass/fail. The companion deep-links to official **GrapheneOS
Auditor** (`app.attestation.auditor`) for a real hardware check; it does
not replace Auditor.

## Sideload (stock GrapheneOS)

On the Pixel, already running current official GrapheneOS, with USB
debugging authorized for your workstation:

```sh
adb install -r dist/blackframe-launcher-debug.apk
adb install -r dist/heimdall-companion-debug.apk
```

Or copy the APKs to the device and install via
Settings → Apps → Special app access → Install unknown apps (Vanadium,
Files, or your preferred installer).

Then, if you want them as defaults:

1. **Home:** Settings → Apps → Default apps → Home app → **BlackFrame**.
2. **Assistant gesture:** Settings → Apps → Default apps → Digital
   assistant app → **Heimdall Companion**. See `docs/ASSISTANT-ROLE.md`.
   The app never takes the role silently.
3. Open the companion once so the local supervisor can start (notifications
   may need to be allowed for the foreground service).

Set a Command Hub URL (HTTPS only) in either app’s settings if you want the
VAULT / AUDIT / COMPUTE / MAP / COMMS tiles to open the hub PWA. Leave it
empty and those tiles stay closed. Hub sync in the companion is **off**
until you opt in; the bearer, if any, is stored in the Android Keystore
via EncryptedSharedPreferences.

## Device matrix

Official GrapheneOS production devices as of 2026-11-12 (see
`ARCHITECTURE.md` §2.2). Phase 1 is unprivileged apps, so any of these
running current GrapheneOS can sideload it:

| Device | Codename |
|--------|----------|
| Pixel 10 Pro Fold | rango |
| Pixel 10 Pro XL | mustang |
| Pixel 10 Pro | blazer |
| Pixel 10 | frankel |
| Pixel 9a | tegu |
| Pixel 9 Pro Fold | comet |
| Pixel 9 Pro XL | komodo |
| Pixel 9 Pro | caiman |
| Pixel 9 | tokay |
| Pixel 8a | akita |
| Pixel 8 Pro | husky |
| Pixel 8 | shiba |
| Pixel Fold (original) | felix |
| Pixel Tablet | tangorpro |
| Pixel 7a | lynx |
| Pixel 7 Pro | cheetah |
| Pixel 7 | panther |
| Pixel 6a | bluejay |
| Pixel 6 Pro | raven |
| Pixel 6 | oriole |

Foldable layouts (two-pane, tabletop, hinge) are implemented for the
Pixel Fold, Pixel 9 Pro Fold, and Pixel 10 Pro Fold inner screens, and
for the Pixel Tablet.

## Look

**Cerberus Control**, light or dark, then one of three accents:
**Ember** (`#FF4A1C`), **Sleek** (white/grey or gunmetal), **Mil**
(oxblood `#8B1A1A`, original stipple, matte). Six combinations, no blue.
Original line art. The CAUTION ribbon fine print is ours; we do not
bundle third-party KLWP or Iceglass (GPL) assets.

## Build from a clean checkout

JDK 17 and an Android SDK with `platforms;android-36` and
`build-tools;36.0.0` (or 35) are required.

```sh
cd android
# write local.properties with sdk.dir=/path/to/sdk  (gitignored)
export JAVA_HOME=/path/to/jdk17
./gradlew test assembleDebug assembleRelease
# APKs land in */build/outputs/apk/{debug,release}/ — copy to ../dist/
```

### Signed release

`./gradlew assembleRelease` signs with a PKCS12 keystore at
`android/keystore/heimdall-release.jks` when
`android/keystore.properties` is present. Both files are gitignored
(`*.jks`, `android/keystore/`, `android/keystore.properties`). A
filled-in template is `android/keystore.properties.example`. If those
files are missing, the release build falls back to the Android debug
keystore so the task still succeeds.

This is a local/dev signing key, generated on the build machine. It is
**not** a Play Store or production upload key. Do not commit it. To
mint your own:

```sh
# from android/
mkdir -p keystore
keytool -genkeypair -keystore keystore/heimdall-release.jks -storetype PKCS12 \
  -alias heimdall -keyalg RSA -keysize 3072 -validity 10000 \
  -dname 'CN=Heimdall OS local release, OU=Heimdall, O=Singular/ty Defense Solutions LLC, C=US'
# then copy keystore.properties.example to keystore.properties and fill in
```

### Rendered previews

`design/cerberus-control/screenshots/` has high-fidelity rendered
previews of the launcher and companion in all six palettes and the
phone, fold two-pane, and tabletop layouts. They are **not** device
screenshots — every image is bannered, and values are `UNAVAILABLE`.
See `design/cerberus-control/screenshots/README.md` for why an
emulator / Paparazzi capture was not feasible on the build box, and
how to re-render from the Compose palette and layout source.

A full clean-clone of a *device* (new GrapheneOS flash, new profiles,
Seedvault, new Auditor baseline) is documented in `docs/CLEAN-CLONE.md`.
Recommended GrapheneOS app stack: `docs/APP-STACK.md`. Profile setup:
`docs/GHOSTSHELL-PROFILES.md`. Hub/scrcpy/APK-push contract:
`docs/GRAPHENE-BRIDGE.md`. Architecture: `ARCHITECTURE.md`.

## Phase 2 (not in these APKs)

`heimdalld` AIDL under `:heimdalld-aidl` is a compile-time draft. The
apps run without a daemon and treat its absence as `UNAVAILABLE`.
SELinux notes: `docs/SELINUX-HEIMDALLD.md`.
