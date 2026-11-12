# Cerberus Control — rendered previews

Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC.
Licensed under the Apache License, Version 2.0.

**These are rendered previews, not device screenshots.** Every image is
bannered as such. Palette colors, type (JetBrains Mono, already in the
tree), panel geometry, hazard stripes, barcode algorithm, three-headed
Cerberus paths, and the phone / two-pane / tabletop arrangements are
taken from the shipped Compose source (`Palette.kt`, `CerberusHud.kt`,
`CerberusMark.kt`, `HomeScreen.kt`, `Dashboard.kt`).

Device fields are shown as **`UNAVAILABLE`** because no device was
attached (the same rule the real apps follow). App-tile labels are
placeholder pin names from the recommended GrapheneOS stack, marked
`PREVIEW`. The integrity-scan waveform is empty — we do not invent a
percent or a package count.

## Why not a device screenshot?

A headless Android emulator and Paparazzi/Roborazzi JVM screenshot
tests were both considered on the build box (2026-11-12):

- The box has KVM and an Android 34 `google_apis` x86_64 system image,
  but only ~2.7 GiB of free RAM after the usual host processes, which
  is too tight to boot a 1.5 GiB AVD safely. The leftover `labphone`
  AVD is also not usable (`disk.dataPartition.path = <temp>`, stale
  lock files). The SDK's hardware-profile list has no Pixel Fold
  device, so fold and tabletop postures could not be captured from a
  real AVD in any case.
- Paparazzi / Roborazzi were not wired in, so `assembleDebug` and the
  existing 14 unit tests stay green without a new screenshot plugin
  and its layoutlib / Robolectric stack.

Re-run the previews (requires the JetBrains Mono TTFs already in
`android/core-ui/src/main/res/font/` and the mil stipple drawable):

```sh
python3 design/cerberus-control/screenshots/render_previews.py
```

## File map

36 PNG previews — launcher and companion, each in phone, fold
two-pane, and tabletop, for all six Light/Dark × Ember/Sleek/Mil
combinations — plus three contact-sheet JPEGs.

| Pattern | What |
|---------|------|
| `launcher-phone-{dark,light}-{ember,sleek,mil}.png` | Launcher home, compact / scrolling column |
| `launcher-fold-*.png` | Launcher two-pane (unfolded / EXPANDED) |
| `launcher-tabletop-*.png` | Launcher tabletop (stacked) |
| `companion-phone-*.png` | Companion dashboard, compact |
| `companion-fold-*.png` | Companion two-pane |
| `companion-tabletop-*.png` | Companion tabletop |
| `contact-launcher-phone-6palettes.jpg` | All six launcher palettes |
| `contact-companion-phone-6palettes.jpg` | All six companion palettes |
| `contact-layouts-dark-ember.jpg` | Phone, fold, and tabletop for both apps (dark / ember) |

The three-headed Cerberus (left profile, center facing, right
profile — exactly three heads) is drawn from the same path data as
`CerberusReticleMark`.
