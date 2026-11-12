# Black Aurora — Iceglass Matte references

Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC.
Licensed under the Apache License, Version 2.0.

Style references for an **original** frosted-matte treatment of Black Aurora
(shipped theme name remains **Black Aurora**, not “Iceglass”).

Look: semi-transparent frosted matte-glass squircles; layered see-through
panes; grayscale radial gradients from luminous white to charcoal; a thin
bright rim; a soft white bloom; a floating shadow. Emblems are bold white
with slight gradient shading. Clock, status and search stay JetBrains Mono.
Glass cards and the search bar use the same frosted fill and slight rounding.
Strictly grayscale — zero blue.

Implementation: original vector drawables (gradient fills + alpha). On
Android 12+ (minSdk 31) the glass uses `android.graphics.RenderEffect`
blur. No Iceglass (GPL) files, paths, or bitmaps are bundled.

Mock figures (clock, “VERIFIED”, “PLACEHOLDER DATA”) are fictional.
Shipped UI shows only real device, attestation, or Cerberus audit data.

| File | Use |
|------|-----|
| `home.jpg` | Operator deck: clock + block cursor, frosted status card, frosted search, 4×3 matte tiles |
| `icon-set.jpg` | Sixteen bold-white glyphs on frosted squircles |
