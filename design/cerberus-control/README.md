# Cerberus Control — final visual language

Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC.
Licensed under the Apache License, Version 2.0.

This is the **only** shipped look: a Kuze-*inspired* industrial HUD, recreated
as original art (no Kuze assets, no Iceglass, no Black Aurora monochrome
or frosted-glass theme). Light and dark variants share one style and a
toggle.

Style: FCN-numbered panels, hazard-stripe corners, radial rings, a
reticle around a **three-headed** Cerberus (exactly three heads), a
terminal widget, barcode strips, a CAUTION ribbon, monospace type, and
a red-orange accent `#FF4A1C`. No blue.

| Variant | Palette |
|---------|---------|
| Light (`light.jpg`) | Light gray industrial field, dark `#161616` panels, orange accent, orange Cerberus |
| Dark (`dark.jpg`) | `#0b0b0b` field, `#161616` panels, thin light-gray 1px lines, off-white text, same accent with a faint glow, light-gray Cerberus in an orange reticle |

Figures in the mockups (`2501`, “THREAT_SCAN: NOMINAL”, “PLACEHOLDER DATA”,
sparklines) are fictional. Shipped UI shows only real device, attestation,
or Cerberus audit data. Serials are derived from real identifiers. The
Cerberus mark is original line art with exactly three heads (left profile,
center facing, right profile) — any fourth head in a mock is not followed.

## Launcher home (confirmed)

`home-dark.jpg` is the confirmed main home layout (light uses the same
structure on the light industrial field). Elements:

- `HEIMDALL // CERBERUS` terminal card: real verified-boot and
  bootloader state, or `UNAVAILABLE`
- `FCN-09 INTEGRITY SCAN` widget: real scan progress and waveform, or
  `UNAVAILABLE` / `IDLE` — never a fake percent or file count
- VAULT / AUDIT / COMPUTE / MAP / CERBERUS / COMMS buttons
- Barcode from a real device identifier hash
- 3×3 FCN-numbered app tiles with hazard-stripe corners, plus a
  red-orange X tile
- Side number strip (real timestamp or hash digits), radial rings,
  CAUTION ribbon with original fine print (not third-party copy)

## Accents (six combinations)

Light or Dark, then one of three accents (launcher settings):

1. **Ember** — `#FF4A1C` (the original Cerberus Control accent). Faint
   glow on dark only.
2. **Sleek** — white progress bar, white X, white/grey hazard stripes
   and a faint cool-grey glow on dark; gunmetal/silver on light.
3. **Mil** — deep oxblood `#8B1A1A`, stippled spray-paint texture on
   accent fills, the X tile, and the CAUTION ribbon (matte, no glow).
   The integrity-scan card and app tiles also get a dark-red speckled
   fill. Texture is an original tileable noise drawable, not a
   third-party asset.

References: `accents/dark-white.jpg`, `accents/dark-red.jpg`,
`accents/light-white.jpg`, `accents/light-red.jpg`. Fine print is our
own; mock figures remain fictional.

## Rendered previews

`screenshots/` holds high-fidelity rendered previews of the launcher
and companion in all six palettes and the phone / fold / tabletop
layouts. They are **not** device screenshots — see
`screenshots/README.md`. Re-run with
`python3 design/cerberus-control/screenshots/render_previews.py`.
