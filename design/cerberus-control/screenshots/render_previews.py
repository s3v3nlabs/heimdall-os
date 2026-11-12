#!/usr/bin/env python3
# SPDX-License-Identifier: Apache-2.0
# Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
"""High-fidelity Cerberus Control previews, rendered from the actual
Palette.kt values and the Compose layout in CerberusHud.kt / HomeScreen.kt
/ Dashboard.kt / CerberusMark.kt.

These are RENDERED PREVIEWS, not device screenshots. Every image is
bannered as such. Device fields are shown as UNAVAILABLE (no device
was attached). Pin labels are placeholders.

Re-run:  python3 render_previews.py
"""
from __future__ import annotations

import hashlib
import math
from dataclasses import dataclass
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter, ImageFont

HERE = Path(__file__).resolve().parent
REPO = HERE.parents[2]
FONT_DIR = REPO / "android/core-ui/src/main/res/font"
SPECKLE = REPO / "android/core-ui/src/main/res/drawable-nodpi/speckle_mil.png"

# 1 dp = 3 px, matching a ~480-dpi preview (crisp at Pixel-class density).
S = 3


def d(v: float) -> int:
    return int(round(v * S))


def rgba(value: int) -> tuple[int, int, int, int]:
    """ARGB 0xAARRGGBB or 0xFFRRGGBB (Compose Color longs)."""
    a = (value >> 24) & 0xFF
    r = (value >> 16) & 0xFF
    g = (value >> 8) & 0xFF
    b = value & 0xFF
    return (r, g, b, a)


def with_alpha(c: tuple[int, int, int, int], a: float) -> tuple[int, int, int, int]:
    return (c[0], c[1], c[2], int(round(c[3] * a)))


def serial_of(seed: str) -> str:
    digest = hashlib.sha256(seed.encode("utf-8")).digest()
    return "".join("%02x" % b for b in digest[:4])


def fcn_code(i: int) -> str:
    return "FCN-%02d" % i


def load_font(weight: str, size_dp: float) -> ImageFont.FreeTypeFont:
    names = {
        "light": "jetbrains_mono_light.ttf",
        "regular": "jetbrains_mono_regular.ttf",
        "medium": "jetbrains_mono_medium.ttf",
        "bold": "jetbrains_mono_bold.ttf",
    }
    path = FONT_DIR / names[weight]
    return ImageFont.truetype(str(path), d(size_dp))


# ---------------------------------------------------------------------------
# Palettes — values copied from Palette.kt paletteFor(). No blue.
# ---------------------------------------------------------------------------
@dataclass(frozen=True)
class Palette:
    name: str
    theme_id: str
    accent_id: str
    is_light: bool
    background: tuple
    background_alt: tuple
    surface: tuple
    surface_edge: tuple
    frame_edge: tuple
    panel: tuple
    panel_ink: tuple
    field_ink: tuple
    muted: tuple
    dim: tuple
    faint: tuple
    accent: tuple
    accent_glow: tuple
    hazard_light: tuple
    hazard_dark: tuple
    speckled: bool
    panel_speckled: bool


SURFACE = rgba(0xFF161616)
PANEL_INK = rgba(0xFFECECEC)


def make_palette(theme: str, accent: str) -> Palette:
    light = theme == "light"
    background = rgba(0xFFC5C9CE) if light else rgba(0xFF0B0B0B)
    background_alt = rgba(0xFFB4B8BD) if light else rgba(0xFF101010)
    field_ink = rgba(0xFF1A1A1A) if light else rgba(0xFFECECEC)
    muted = rgba(0xFF4A4A4A) if light else rgba(0xFF9A9A9A)
    faint = rgba(0xFF8A8A8A) if light else rgba(0xFF3A3A3A)
    frame_edge = rgba(0xFF4A4A4A) if light else rgba(0xFF5A5A5A)

    if accent == "ember":
        acc = rgba(0xFFFF4A1C)
        glow = rgba(0x00FF4A1C) if light else rgba(0x66FF4A1C)
        haz_l, haz_d = rgba(0xFFFF4A1C), rgba(0xFF1A1A1A)
        speckled = panel_speckled = False
        panel = SURFACE
    elif accent == "sleek":
        if light:
            acc = rgba(0xFF5C6370)  # gunmetal
            glow = rgba(0x00000000)
            haz_l, haz_d = rgba(0xFF9AA0A8), rgba(0xFF2A2E33)
        else:
            acc = rgba(0xFFE8E8E8)
            glow = rgba(0x55B0B4B8)
            haz_l, haz_d = rgba(0xFFE8E8E8), rgba(0xFF4A4A4A)
        speckled = panel_speckled = False
        panel = SURFACE
    elif accent == "mil":
        acc = rgba(0xFF8B1A1A)
        glow = rgba(0x00000000)  # matte, no glow
        haz_l, haz_d = rgba(0xFF8B1A1A), rgba(0xFF1A0808)
        speckled = panel_speckled = True
        panel = rgba(0xFF4A1515) if light else rgba(0xFF2A1010)
    else:
        raise ValueError(accent)

    return Palette(
        name=f"{theme}-{accent}",
        theme_id=theme,
        accent_id=accent,
        is_light=light,
        background=background,
        background_alt=background_alt,
        surface=SURFACE,
        surface_edge=rgba(0xFF8A8A8A),
        frame_edge=frame_edge,
        panel=panel,
        panel_ink=PANEL_INK,
        field_ink=field_ink,
        muted=muted,
        dim=rgba(0xFF6A6A6A),
        faint=faint,
        accent=acc,
        accent_glow=glow,
        hazard_light=haz_l,
        hazard_dark=haz_d,
        speckled=speckled,
        panel_speckled=panel_speckled,
    )


COMBOS = [
    make_palette(t, a)
    for t in ("dark", "light")
    for a in ("ember", "sleek", "mil")
]


# ---------------------------------------------------------------------------
# Drawing primitives
# ---------------------------------------------------------------------------
_SPECKLE_IMG = None


def speckle_img() -> Image.Image:
    global _SPECKLE_IMG
    if _SPECKLE_IMG is None:
        _SPECKLE_IMG = Image.open(SPECKLE).convert("RGBA")
    return _SPECKLE_IMG


def apply_speckle(base: Image.Image, box: tuple[int, int, int, int], radius: int = 0) -> None:
    x0, y0, x1, y1 = box
    w, h = max(1, x1 - x0), max(1, y1 - y0)
    tile_src = speckle_img()
    sw, sh = tile_src.size
    layer = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    for yy in range(0, h, sh):
        for xx in range(0, w, sw):
            layer.paste(tile_src, (xx, yy))
    r, g, b, a = layer.split()
    a = a.point(lambda v: int(v * 0.88))
    layer = Image.merge("RGBA", (r, g, b, a))
    if radius > 0:
        mask = Image.new("L", (w, h), 0)
        ImageDraw.Draw(mask).rounded_rectangle((0, 0, w - 1, h - 1), radius=radius, fill=255)
        layer.putalpha(ImageChops_and(layer.split()[3], mask))
    tmp = Image.new("RGBA", base.size, (0, 0, 0, 0))
    tmp.paste(layer, (x0, y0), layer)
    composited = Image.alpha_composite(base, tmp)
    base.paste(composited, (0, 0))


def ImageChops_and(a, b):
    from PIL import ImageChops
    return ImageChops.multiply(a, b)


def rounded_panel(draw: ImageDraw.ImageDraw, img: Image.Image, box, pal: Palette, speckled: bool) -> None:
    r = d(8)
    draw.rounded_rectangle(box, radius=r, fill=pal.panel)
    if speckled:
        apply_speckle(img, box, radius=r)
        # redraw after paste — ImageDraw is bound to original, which we pasted into
        draw = ImageDraw.Draw(img, "RGBA")
    edge = with_alpha(pal.surface_edge, 0.55)
    draw.rounded_rectangle(box, radius=r, outline=edge, width=max(1, d(1)))
    return draw


def hazard_stripes(draw, box, color_a, color_b, stripe_dp: float, clip=None) -> None:
    x0, y0, x1, y1 = box
    h = y1 - y0
    stripe = d(stripe_dp)
    # diagonal bands, same algorithm as DrawScope.drawHazardStripes
    x = x0 - h
    flip = True
    # We'll draw polygons and let PIL clip by intersecting with a mask if needed.
    # Simpler: draw into a temp image and paste with a clip mask.
    # For speed, just compute intersection roughly by drawing only in box via a cropped layer.
    w = x1 - x0
    layer = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    ld = ImageDraw.Draw(layer, "RGBA")
    xx = -h
    f = True
    while xx < w + h:
        # parallelogram: (xx,0)-(xx+stripe,0)-(xx+stripe+h,h)-(xx+h,h)
        poly = [
            (xx, 0),
            (xx + stripe, 0),
            (xx + stripe + h, h),
            (xx + h, h),
        ]
        ld.polygon(poly, fill=color_a if f else color_b)
        f = not f
        xx += stripe
    if clip == "triangle":
        # folded corner: (0,h)-(w,0)-(w,h)
        mask = Image.new("L", (w, h), 0)
        ImageDraw.Draw(mask).polygon([(0, h), (w, 0), (w, h)], fill=255)
        layer.putalpha(mask)
    return layer, (x0, y0)


def paste_layer(base, layer, xy):
    tmp = Image.new("RGBA", base.size, (0, 0, 0, 0))
    tmp.paste(layer, xy, layer)
    comp = Image.alpha_composite(base, tmp)
    base.paste(comp, (0, 0))


def draw_scanlines(img: Image.Image) -> None:
    w, h = img.size
    step = d(4)
    thick = max(1, d(1))
    overlay = Image.new("RGBA", img.size, (0, 0, 0, 0))
    od = ImageDraw.Draw(overlay)
    y = 0
    c = (0, 0, 0, int(255 * 0.06))
    while y < h:
        od.rectangle((0, y, w, y + thick - 1), fill=c)
        y += step
    comp = Image.alpha_composite(img, overlay)
    img.paste(comp, (0, 0))


def draw_radial_rings(img: Image.Image, pal: Palette) -> None:
    w, h = img.size
    cx = int(w * 0.78)
    cy = int(h * 0.38)
    max_r = int(max(w, h) * 0.95)
    alpha = 0.22 if pal.is_light else 0.28
    ring = with_alpha(pal.frame_edge, alpha)
    overlay = Image.new("RGBA", img.size, (0, 0, 0, 0))
    od = ImageDraw.Draw(overlay)
    r = int(max_r * 0.12)
    i = 0
    width = max(1, d(1))
    while r < max_r:
        bbox = (cx - r, cy - r, cx + r, cy + r)
        od.ellipse(bbox, outline=ring, width=width)
        if i % 2 == 0:
            ticks = 24
            for t in range(ticks):
                a = math.pi * 2.0 * t / ticks
                inner = r - d(6)
                x1 = cx + inner * math.cos(a)
                y1 = cy + inner * math.sin(a)
                x2 = cx + r * math.cos(a)
                y2 = cy + r * math.sin(a)
                od.line((x1, y1, x2, y2), fill=ring, width=width)
        r += int(min(w, h) * 0.11)
        i += 1
    comp = Image.alpha_composite(img, overlay)
    img.paste(comp, (0, 0))


def qbez(p0, p1, p2, n=20):
    pts = []
    for i in range(n + 1):
        t = i / n
        u = 1 - t
        x = u * u * p0[0] + 2 * u * t * p1[0] + t * t * p2[0]
        y = u * u * p0[1] + 2 * u * t * p1[1] + t * t * p2[1]
        pts.append((x, y))
    return pts


def path_from_ops(ops) -> list[tuple[float, float]]:
    """ops: list of ('M',x,y) ('L',x,y) ('Q',cx,cy,x,y) ('Z',)."""
    pts: list[tuple[float, float]] = []
    cur = (0.0, 0.0)
    start = (0.0, 0.0)
    for op in ops:
        kind = op[0]
        if kind == "M":
            cur = (op[1], op[2])
            start = cur
            pts.append(cur)
        elif kind == "L":
            cur = (op[1], op[2])
            pts.append(cur)
        elif kind == "Q":
            mid = (op[1], op[2])
            end = (op[3], op[4])
            seg = qbez(cur, mid, end)
            pts.extend(seg[1:])
            cur = end
        elif kind == "Z":
            if pts and pts[-1] != start:
                pts.append(start)
    return pts


def draw_three_heads(draw, img, c, r, fill, ink):
    """Exactly three heads: left profile, right profile, center facing. From CerberusMark.kt."""
    cx, cy = c

    def P(x, y):
        return (cx + x, cy + y)

    left_ops = [
        ("M", *P(-r * 0.15, -r * 0.05)),
        ("L", *P(-r * 0.28, -r * 0.85)),
        ("L", *P(-r * 0.42, -r * 0.20)),
        ("Q", *P(-r * 1.05, -r * 0.10), *P(-r * 1.05, r * 0.20)),
        ("Q", *P(-r * 0.90, r * 0.42), *P(-r * 0.55, r * 0.45)),
        ("Q", *P(-r * 0.30, r * 0.55), *P(-r * 0.12, r * 0.25)),
        ("Z",),
    ]
    right_ops = [
        ("M", *P(r * 0.15, -r * 0.05)),
        ("L", *P(r * 0.28, -r * 0.85)),
        ("L", *P(r * 0.42, -r * 0.20)),
        ("Q", *P(r * 1.05, -r * 0.10), *P(r * 1.05, r * 0.20)),
        ("Q", *P(r * 0.90, r * 0.42), *P(r * 0.55, r * 0.45)),
        ("Q", *P(r * 0.30, r * 0.55), *P(r * 0.12, r * 0.25)),
        ("Z",),
    ]
    center_ops = [
        ("M", *P(-r * 0.38, -r * 0.15)),
        ("L", *P(-r * 0.32, -r * 0.95)),
        ("L", *P(-r * 0.08, -r * 0.45)),
        ("L", *P(r * 0.08, -r * 0.45)),
        ("L", *P(r * 0.32, -r * 0.95)),
        ("L", *P(r * 0.38, -r * 0.15)),
        ("Q", *P(r * 0.55, r * 0.10), *P(r * 0.40, r * 0.55)),
        ("Q", *P(0, r * 0.95), *P(-r * 0.40, r * 0.55)),
        ("Q", *P(-r * 0.55, r * 0.10), *P(-r * 0.38, -r * 0.15)),
        ("Z",),
    ]
    sw = max(1, int(r * 0.035))
    for ops in (left_ops, right_ops, center_ops):
        pts = path_from_ops(ops)
        draw.polygon(pts, fill=fill, outline=ink)
        # outline with stroke width: draw a slightly thicker line along the path
        draw.line(pts + [pts[0]], fill=ink, width=sw, joint="curve")
    # eyes: center two, profiles one each
    def circ(xy, rad):
        x, y = xy
        draw.ellipse((x - rad, y - rad, x + rad, y + rad), fill=ink)

    circ(P(-r * 0.16, -r * 0.02), r * 0.045)
    circ(P(r * 0.16, -r * 0.02), r * 0.045)
    circ(P(-r * 0.72, r * 0.02), r * 0.035)
    circ(P(r * 0.72, r * 0.02), r * 0.035)


def draw_reticle(img: Image.Image, pal: Palette, box) -> None:
    x0, y0, x1, y1 = box
    w, h = x1 - x0, y1 - y0
    side = min(w, h)
    cx = x0 + w / 2
    cy = y0 + h / 2
    r = side * 0.42
    wolf = pal.accent if pal.is_light else pal.panel_ink
    reticle = pal.accent
    glow = pal.accent_glow
    overlay = Image.new("RGBA", img.size, (0, 0, 0, 0))
    od = ImageDraw.Draw(overlay, "RGBA")
    if (not pal.is_light) and glow[3] > 0:
        # faint glow rings
        def glow_circle(radius, width):
            # soft ring: draw several decreasing-alpha strokes
            for k in range(4, 0, -1):
                rr = radius + k * width * 0.15
                col = (glow[0], glow[1], glow[2], max(8, glow[3] // (5 - k)))
                od.ellipse((cx - rr, cy - rr, cx + rr, cy + rr), outline=col, width=max(1, int(width * 0.5)))

        glow_circle(r * 1.12, d(22))
        glow_circle(r * 0.92, d(10))
    od.ellipse((cx - r, cy - r, cx + r, cy + r), outline=reticle, width=max(2, d(4)))
    od.ellipse((cx - r * 0.78, cy - r * 0.78, cx + r * 0.78, cy + r * 0.78), outline=reticle, width=max(1, int(d(2.5))))
    arm = r * 1.22
    gap = r * 0.18
    sw = max(2, d(5))
    # crosshair ticks (gap at the circle)
    od.line((cx, cy - arm, cx, cy - r + gap * 0.2), fill=reticle, width=sw)
    od.line((cx, cy + r - gap * 0.2, cx, cy + arm), fill=reticle, width=sw)
    od.line((cx - arm, cy, cx - r + gap * 0.2, cy), fill=reticle, width=sw)
    od.line((cx + r - gap * 0.2, cy, cx + arm, cy), fill=reticle, width=sw)
    comp = Image.alpha_composite(img, overlay)
    img.paste(comp, (0, 0))
    draw = ImageDraw.Draw(img, "RGBA")
    draw_three_heads(draw, img, (cx, cy), r * 0.62, wolf, (0x14, 0x14, 0x14, 255))


def text(draw, xy, s, font, fill, anchor="lt"):
    draw.text(xy, s, font=font, fill=fill, anchor=anchor)


def barcode(draw, box, payload, pal: Palette):
    x0, y0, x1, y1 = box
    digest = payload.encode("utf-8")
    if not digest:
        return
    width = x1 - x0
    height = y1 - y0
    unit = max(1.2 * S / 3 * S, width / (len(digest) * 8.0))  # coerceAtLeast(1.2f) in px
    unit = max(d(1.2) / 1.0, width / (len(digest) * 8.0))
    x = 0.0
    i = 0
    while x < width:
        b = digest[i % len(digest)]
        bit = (b >> (i % 8)) & 1
        wide = ((b >> ((i + 3) % 8)) & 1) == 1
        w = unit * (2.2 if wide else 1.0)
        if bit == 1:
            draw.rectangle((x0 + x, y0, x0 + x + w, y0 + height), fill=pal.panel_ink)
        x += w + unit * 0.6
        i += 1


def folder_tab(draw, box, code, label, pal: Palette, fonts):
    x0, y0, x1, y1 = box
    # rounded topStart 6, topEnd 10, bottom 2
    # approximate with rounded_rectangle radius 4
    shape_fill = rgba(0xFF1C1C1C)
    edge = with_alpha(pal.surface_edge, 0.5)
    draw.rounded_rectangle(box, radius=d(4), fill=shape_fill, outline=edge, width=max(1, d(1)))
    text(draw, (x0 + d(8), y0 + d(6)), code, fonts["tiny"], pal.dim, "lt")
    text(draw, (x0 + d(8), y0 + d(16)), label.upper(), fonts["btn"], pal.panel_ink, "lt")


def caution_ribbon(img, draw, box, pal: Palette, fonts, fine_print: str):
    x0, y0, x1, y1 = box
    # 28.dp tall ribbon
    rh = d(28)
    rib = (x0, y0, x1, y0 + rh)
    draw.rectangle(rib, fill=pal.accent)
    if pal.speckled:
        apply_speckle(img, rib)
        draw = ImageDraw.Draw(img, "RGBA")
    band = int((x1 - x0) * 0.18)
    layer, xy = hazard_stripes(draw, (x0, y0, x0 + band, y0 + rh), pal.hazard_dark, pal.hazard_light, 8)
    paste_layer(img, layer, xy)
    layer, xy = hazard_stripes(draw, (x1 - band, y0, x1, y0 + rh), pal.hazard_dark, pal.hazard_light, 8)
    paste_layer(img, layer, xy)
    draw = ImageDraw.Draw(img, "RGBA")
    cx = (x0 + x1) / 2
    cy = y0 + rh / 2
    text(draw, (cx, cy), "▲  CAUTION  ▲", fonts["caution"], (0x1A, 0x1A, 0x1A, 255), "mm")
    # fine print
    fp_box_top = y0 + rh + d(6)
    # wrap
    max_w = (x1 - x0) - d(32)
    words = fine_print.split()
    lines, cur = [], ""
    for w in words:
        trial = (cur + " " + w).strip()
        if draw.textlength(trial, font=fonts["fine"]) <= max_w:
            cur = trial
        else:
            if cur:
                lines.append(cur)
            cur = w
    if cur:
        lines.append(cur)
    y = fp_box_top
    for ln in lines:
        text(draw, ((x0 + x1) / 2, y), ln, fonts["fine"], pal.muted, "mt")
        y += d(10)
    return y, draw


def side_strip(draw, box, digits, pal, fonts):
    x0, y0, x1, y1 = box
    n = max(1, len(digits))
    usable = (y1 - y0) - d(16)
    if n == 1:
        ys = [(y0 + y1) / 2]
    else:
        ys = [y0 + d(8) + usable * i / (n - 1) for i in range(n)]
    cx = (x0 + x1) / 2
    for ch, y in zip(digits, ys):
        text(draw, (cx, y), ch, fonts["strip"], pal.dim, "mm")


def hazard_corner(img, box, pal, folded=False):
    layer, xy = hazard_stripes(
        None, box, pal.hazard_light, pal.hazard_dark, 6 if not folded else 5,
        clip="triangle" if folded else None,
    )
    paste_layer(img, layer, xy)


def terminal_card(img, draw, box, pal, fonts, verified, bootloader, hash_bits) -> ImageDraw.ImageDraw:
    x0, y0, x1, y1 = box
    draw = rounded_panel(draw, img, box, pal, pal.panel_speckled)
    # hazard corner top-right 36x16 dp
    hazard_corner(img, (x1 - d(36), y0, x1, y0 + d(16)), pal, folded=False)
    draw = ImageDraw.Draw(img, "RGBA")
    pad = d(10)
    text(draw, (x0 + pad, y0 + pad), "HEIMDALL // CERBERUS", fonts["label"], pal.panel_ink, "lt")
    # Three-line menu mark (JetBrains Mono has no ☰). Clears the 36.dp hazard corner.
    hx = x1 - d(10 + 28)
    hy = y0 + pad + d(4)
    hw, hgap, ht = d(14), d(4), max(2, d(1.5))
    for i in range(3):
        yy = hy + i * hgap
        draw.line((hx - hw, yy, hx, yy), fill=pal.panel_ink, width=ht)
    y = y0 + pad + d(18)
    y += d(6)
    text(draw, (x0 + pad, y), f"VERIFIED BOOT: {verified}", fonts["body"], pal.panel_ink, "lt")
    y += d(16)
    text(draw, (x0 + pad, y), f"BOOTLOADER: {bootloader}", fonts["body"], pal.panel_ink, "lt")
    if hash_bits:
        y += d(16)
        text(draw, (x0 + pad, y), hash_bits, fonts["tiny8"], pal.dim, "lt")
    return draw


def integrity_card(img, draw, box, pal, fonts, serial, barcode_payload) -> ImageDraw.ImageDraw:
    x0, y0, x1, y1 = box
    draw = rounded_panel(draw, img, box, pal, pal.panel_speckled)
    hazard_corner(img, (x1 - d(36), y0, x1, y0 + d(16)), pal, folded=False)
    draw = ImageDraw.Draw(img, "RGBA")
    pad = d(10)
    text(draw, (x0 + pad, y0 + pad), "FCN-09", fonts["label"], pal.panel_ink, "lt")
    text(draw, (x0 + pad, y0 + pad + d(12)), serial, fonts["tiny8"], pal.accent, "lt")
    text(draw, (x0 + pad, y0 + pad + d(24)), "INTEGRITY SCAN", fonts["title"], pal.panel_ink, "lt")
    y = y0 + pad + d(46)
    text(draw, (x0 + pad, y), "UNAVAILABLE", fonts["tiny"], pal.muted, "lt")
    text(draw, (x1 - pad, y), "UNAVAILABLE", fonts["label"], pal.panel_ink, "rt")
    y += d(14)
    # progress track, empty (fraction is null)
    track = (x0 + pad, y, x1 - pad, y + d(5))
    draw.rounded_rectangle(track, radius=d(1), fill=rgba(0xFF2A2A2A))
    y += d(5) + d(8)
    # waveform grid, empty (no fabricated waveform)
    grid = (x0 + pad, y, x1 - pad, y + d(64))
    draw.rectangle(grid, outline=pal.faint, width=max(1, d(1)))
    gw, gh = grid[2] - grid[0], grid[3] - grid[1]
    for i in range(1, 4):
        yy = grid[1] + gh * i / 4
        draw.line((grid[0], yy, grid[2], yy), fill=pal.faint, width=max(1, d(1)))
    for i in range(1, 6):
        xx = grid[0] + gw * i / 6
        draw.line((xx, grid[1], xx, grid[3]), fill=pal.faint, width=max(1, d(1)))
    y = grid[3] + d(8)
    buttons = ["VAULT", "AUDIT", "COMPUTE", "MAP", "CERBERUS", "COMMS"]
    codes = [fcn_code(i) for i in range(1, 7)]
    gap = d(6)
    inner_w = (x1 - x0) - 2 * pad
    bw = (inner_w - gap) / 2
    bh = d(40)
    for ri in range(3):
        for ci in range(2):
            idx = ri * 2 + ci
            bx = x0 + pad + ci * (bw + gap)
            by = y + ri * (bh + gap)
            folder_tab(draw, (bx, by, bx + bw, by + bh), codes[idx], buttons[idx], pal, fonts)
    y = y + 3 * (bh + gap)
    barcode(draw, (x0 + pad, y, x1 - pad, y + d(28)), barcode_payload, pal)
    return draw


def app_tile(img, draw, box, pal, fonts, fcn, serial, label, painter_letter=None) -> ImageDraw.ImageDraw:
    x0, y0, x1, y1 = box
    draw = rounded_panel(draw, img, box, pal, pal.panel_speckled)
    # folded hazard corner bottom-end 22x14 dp
    hazard_corner(img, (x1 - d(22), y1 - d(14), x1, y1), pal, folded=True)
    draw = ImageDraw.Draw(img, "RGBA")
    pad = d(8)
    text(draw, (x0 + pad, y0 + pad), fcn, fonts["tiny8"], pal.panel_ink, "lt")
    text(draw, (x0 + pad, y0 + pad + d(11)), serial, fonts["tiny7"], pal.accent, "lt")
    # placeholder glyph (real launcher uses the installed app icon)
    cx = (x0 + x1) / 2
    cy = (y0 + y1) / 2 + d(2)
    if painter_letter:
        # simple bracketed monogram, original, not a third-party glyph
        r = d(14)
        draw.rounded_rectangle((cx - r, cy - r, cx + r, cy + r), radius=d(3), outline=pal.panel_ink, width=max(1, d(1)))
        text(draw, (cx, cy), painter_letter, fonts["btn"], pal.panel_ink, "mm")
    text(draw, (cx, y1 - d(16)), label.upper(), fonts["tiny8"], pal.panel_ink, "mt")
    return draw


def abort_tile(img, draw, box, pal) -> ImageDraw.ImageDraw:
    x0, y0, x1, y1 = box
    r = d(8)
    draw.rounded_rectangle(box, radius=r, fill=pal.panel)
    if pal.speckled:
        apply_speckle(img, box, radius=r)
        draw = ImageDraw.Draw(img, "RGBA")
    # corner brackets + X, padded 10.dp, from AbortTile
    pad = d(10)
    ix0, iy0, ix1, iy1 = x0 + pad, y0 + pad, x1 - pad, y1 - pad
    s = d(10)
    st = max(2, d(2))
    c = pal.panel_ink
    # four corners
    segs = [
        ((ix0, iy0 + s), (ix0, iy0), (ix0 + s, iy0)),
        ((ix1 - s, iy0), (ix1, iy0), (ix1, iy0 + s)),
        ((ix1, iy1 - s), (ix1, iy1), (ix1 - s, iy1)),
        ((ix0 + s, iy1), (ix0, iy1), (ix0, iy1 - s)),
    ]
    for a, b, c2 in segs:
        draw.line([a, b, c2], fill=c, width=st)
    inset = min(ix1 - ix0, iy1 - iy0) * 0.28
    xs = max(3, d(7))
    draw.line((ix0 + inset, iy0 + inset, ix1 - inset, iy1 - inset), fill=pal.accent, width=xs)
    draw.line((ix1 - inset, iy0 + inset, ix0 + inset, iy1 - inset), fill=pal.accent, width=xs)
    return draw


def fcn_agent_panel(img, draw, box, pal, fonts, fcn, serial, title, headline, body, extra=None):
    x0, y0, x1, y1 = box
    draw = rounded_panel(draw, img, box, pal, pal.panel_speckled)
    hazard_corner(img, (x1 - d(36), y0, x1, y0 + d(16)), pal, folded=False)
    draw = ImageDraw.Draw(img, "RGBA")
    pad = d(10)
    text(draw, (x0 + pad, y0 + pad), fcn, fonts["label"], pal.panel_ink, "lt")
    text(draw, (x0 + pad, y0 + pad + d(12)), serial, fonts["tiny8"], pal.accent, "lt")
    text(draw, (x0 + pad, y0 + pad + d(24)), title, fonts["title"], pal.panel_ink, "lt")
    y = y0 + pad + d(24) + d(18)
    text(draw, (x0 + pad, y), headline, fonts["body12"], pal.panel_ink, "lt")
    y += d(16)
    max_w = (x1 - x0) - 2 * pad
    for para in body.split("\n"):
        words = para.split()
        cur = ""
        for w in words:
            trial = (cur + " " + w).strip()
            if draw.textlength(trial, font=fonts["tiny"]) <= max_w:
                cur = trial
            else:
                if cur:
                    text(draw, (x0 + pad, y), cur, fonts["tiny"], pal.muted, "lt")
                    y += d(12)
                cur = w
        if cur:
            text(draw, (x0 + pad, y), cur, fonts["tiny"], pal.muted, "lt")
            y += d(12)
    if extra:
        text(draw, (x0 + pad, y + d(4)), extra, fonts["tiny"], pal.accent, "lt")
    return draw


def preview_banner(img, pal, fonts, layout: str, app: str):
    """Visible, honest label. Always on. Not optional."""
    w, h = img.size
    bar_h = d(28)
    # bottom bar so the HUD itself is unobscured
    overlay = Image.new("RGBA", img.size, (0, 0, 0, 0))
    od = ImageDraw.Draw(overlay, "RGBA")
    bg = (0x1A, 0x1A, 0x1A, 230) if pal.is_light else (0xEC, 0xEC, 0xEC, 230)
    fg = (0xEC, 0xEC, 0xEC, 255) if pal.is_light else (0x1A, 0x1A, 0x1A, 255)
    od.rectangle((0, h - bar_h, w, h), fill=bg)
    msg = (
        f"RENDERED PREVIEW — not a device screenshot  ·  {app}  ·  {layout}  ·  "
        f"{pal.theme_id.upper()} / {pal.accent_id.upper()}  ·  values UNAVAILABLE  ·  "
        "palette & layout from Cerberus Control source"
    )
    # shrink if needed
    font = fonts["fine"]
    while od.textlength(msg, font=font) > w - d(16) and font.size > 8:
        try:
            font = ImageFont.truetype(str(FONT_DIR / "jetbrains_mono_medium.ttf"), font.size - 1)
        except Exception:
            break
    od.text((w / 2, h - bar_h / 2), msg, font=font, fill=fg, anchor="mm")
    # thin top hairline tag
    tag = "RENDERED PREVIEW"
    tw = od.textlength(tag, font=fonts["tiny7"]) + d(12)
    od.rectangle((d(16), 0, d(16) + tw, d(12)), fill=pal.accent)
    od.text((d(16) + tw / 2, d(6)), tag, font=fonts["tiny7"], fill=(0x1A, 0x1A, 0x1A, 255), anchor="mm")
    comp = Image.alpha_composite(img, overlay)
    img.paste(comp, (0, 0))



def crop_and_banner(img, pal, fonts, layout, app, content_bottom):
    """Trim leftover field below the last widget, then stamp the honest banner."""
    banner_h = d(28)
    pad = d(20)
    new_h = min(img.height, content_bottom + pad + banner_h)
    # keep full width; crop height
    if new_h < img.height:
        cropped = img.crop((0, 0, img.width, content_bottom + pad))
        out = Image.new("RGBA", (img.width, new_h), pal.background)
        out.paste(cropped, (0, 0))
        img = out
    preview_banner(img, pal, fonts, layout, app)
    return img


def make_fonts():
    return {
        "label": load_font("medium", 11),
        "title": load_font("bold", 15),
        "body": load_font("regular", 13),
        "body12": load_font("medium", 12),
        "btn": load_font("medium", 11),
        "tiny": load_font("regular", 9),
        "tiny8": load_font("regular", 8),
        "tiny7": load_font("regular", 7),
        "fine": load_font("regular", 8),
        "caution": load_font("bold", 13),
        "strip": load_font("regular", 8),
        "menu": load_font("regular", 16),
        "apps": load_font("medium", 12),
        "posture": load_font("regular", 9),
    }


CAUTION_COPY = (
    "This is a launcher skin on stock GrapheneOS. It does not replace Verified "
    "Boot or the system lock. Hazard stripes are decorative. You choose the default home app."
)

# Placeholder pin labels (recommended Graphene stack names). Bannered as preview.
PREVIEW_PINS = [
    ("VANADIUM", "V"),
    ("AUDITOR", "A"),
    ("ACCRESCENT", "C"),
    ("OBTAINIUM", "O"),
    ("SEEDVAULT", "S"),
    ("KEEPASSDX", "K"),
    ("OPENBOARD", "B"),
    ("TERMUX", "T"),
]


def new_canvas(w_dp, h_dp, pal: Palette) -> Image.Image:
    # extra d(28) for the bottom banner
    img = Image.new("RGBA", (d(w_dp), d(h_dp) + d(28)), pal.background)
    return img


def layout_phone_launcher(pal: Palette, fonts) -> Image.Image:
    # Full home content (on-device this column scrolls). ~411 x 1180 dp + banner.
    W, H = 411, 1200
    img = new_canvas(W, H, pal)
    draw_radial_rings(img, pal)
    draw = ImageDraw.Draw(img, "RGBA")
    # side strip 16.dp
    digits = serial_of("PREVIEW-STRIP") + serial_of("PREVIEW-STRIP-2")
    side_strip(draw, (d(0), d(8), d(16), d(H) - d(8)), digits, pal, fonts)
    x = d(16 + 4)
    right = d(W) - d(12)
    y = d(8)
    # terminal
    term_h = d(110)
    terminal_card(
        img, draw, (x, y, right, y + term_h), pal, fonts,
        "UNAVAILABLE", "UNAVAILABLE",
        "SRC UNAVAILABLE  PATCH UNAVAILABLE",
    )
    y += term_h + d(10)
    # integrity — compute height: header ~50 + track + 64 waveform + 3*46 buttons + 28 barcode + pads
    scan_h = d(50 + 20 + 64 + 8 + 3 * 46 + 28 + 16)
    integrity_card(img, draw, (x, y, right, y + scan_h), pal, fonts, serial_of("PREVIEW-SCAN"), "PREVIEW-DEVICE")
    y += scan_h + d(10)
    # 3x3 app grid (8 pins + X)
    gap = d(8)
    inner = right - x
    tile = (inner - 2 * gap) // 3
    pins = PREVIEW_PINS
    items = list(enumerate(pins)) + [(len(pins), None)]
    rows = [items[i:i + 3] for i in range(0, len(items), 3)]
    for row in rows:
        for ci, (i, pin) in enumerate(row):
            bx = x + ci * (tile + gap)
            box = (bx, y, bx + tile, y + tile)
            if pin is None:
                abort_tile(img, draw, box, pal)
            else:
                label, letter = pin
                app_tile(img, draw, box, pal, fonts, fcn_code(i + 11), "PREVIEW", label, letter)
        y += tile + gap
    draw = ImageDraw.Draw(img, "RGBA")
    text(draw, (right, y), "APPS →", fonts["apps"], pal.accent, "rt")
    y += d(22)
    y2, draw = caution_ribbon(img, draw, (x, y, right, y + d(28)), pal, fonts, CAUTION_COPY)
    draw_scanlines(img)
    return crop_and_banner(img, pal, fonts, "PHONE (scroll)", "BLACKFRAME LAUNCHER", y2)


def layout_fold_launcher(pal: Palette, fonts) -> Image.Image:
    # Two-pane (useTwoPane / EXPANDED). ~890 x 1000 dp.
    W, H = 890, 1000
    img = new_canvas(W, H, pal)
    draw_radial_rings(img, pal)
    draw = ImageDraw.Draw(img, "RGBA")
    digits = serial_of("PREVIEW-STRIP") + serial_of("PREVIEW-STRIP-2")
    side_strip(draw, (d(0), d(8), d(16), d(H) - d(8)), digits, pal, fonts)
    mid = d(16) + (d(W) - d(16)) // 2
    left_x = d(16 + 6)
    left_r = mid - d(6)
    right_x = mid + d(6)
    right_r = d(W) - d(10)
    y = d(8)
    bottom = d(H) - d(16)
    # left: TopDeck + caution
    term_h = d(110)
    terminal_card(
        img, draw, (left_x, y, left_r, y + term_h), pal, fonts,
        "UNAVAILABLE", "UNAVAILABLE",
        "SRC UNAVAILABLE  PATCH UNAVAILABLE",
    )
    y2 = y + term_h + d(10)
    # remaining for scan + caution
    caution_space = d(70)
    scan_box = (left_x, y2, left_r, bottom - caution_space)
    integrity_card(img, draw, scan_box, pal, fonts, serial_of("PREVIEW-SCAN"), "PREVIEW-DEVICE")
    caution_ribbon(img, ImageDraw.Draw(img, "RGBA"), (left_x, bottom - caution_space + d(8), left_r, bottom - caution_space + d(36)), pal, fonts, CAUTION_COPY)
    # right: reticle + posture + grid
    draw = ImageDraw.Draw(img, "RGBA")
    ret_h = d(96)
    ret_w = int((right_r - right_x) * 0.5)
    rcx = (right_x + right_r) // 2
    draw_reticle(img, pal, (rcx - ret_w // 2, y, rcx + ret_w // 2, y + ret_h))
    draw = ImageDraw.Draw(img, "RGBA")
    text(draw, (right_x, y + ret_h + d(4)), "UNFOLDED", fonts["posture"], pal.muted, "lt")
    gy = y + ret_h + d(22)
    gap = d(8)
    inner = right_r - right_x
    tile = (inner - 2 * gap) // 3
    items = list(enumerate(PREVIEW_PINS)) + [(len(PREVIEW_PINS), None)]
    rows = [items[i:i + 3] for i in range(0, len(items), 3)]
    for row in rows:
        for ci, (i, pin) in enumerate(row):
            bx = right_x + ci * (tile + gap)
            box = (bx, gy, bx + tile, gy + tile)
            if pin is None:
                abort_tile(img, ImageDraw.Draw(img, "RGBA"), box, pal)
            else:
                label, letter = pin
                app_tile(img, ImageDraw.Draw(img, "RGBA"), box, pal, fonts, fcn_code(i + 11), "PREVIEW", label, letter)
        gy += tile + gap
    draw = ImageDraw.Draw(img, "RGBA")
    text(draw, (right_r, gy), "APPS →", fonts["apps"], pal.accent, "rt")
    draw_scanlines(img)
    content_bottom = max(d(H) - d(16), gy + d(22))
    return crop_and_banner(img, pal, fonts, "FOLD TWO-PANE", "BLACKFRAME LAUNCHER", content_bottom)


def layout_tabletop_launcher(pal: Palette, fonts) -> Image.Image:
    # Stacked: TopDeck on top, grid on bottom, caution at end. 890 x 1100.
    W, H = 890, 1100
    img = new_canvas(W, H, pal)
    draw_radial_rings(img, pal)
    draw = ImageDraw.Draw(img, "RGBA")
    digits = serial_of("PREVIEW-STRIP") + serial_of("PREVIEW-STRIP-2")
    side_strip(draw, (d(0), d(8), d(16), d(H) - d(8)), digits, pal, fonts)
    x = d(16 + 4)
    right = d(W) - d(10)
    y = d(8)
    # top half: terminal + scan side by side-ish? Code is Column weight 1 TopDeck, then grid, then caution.
    # TopDeck is terminal + scan stacked, taking weight 1.
    term_h = d(110)
    terminal_card(
        img, draw, (x, y, right, y + term_h), pal, fonts,
        "UNAVAILABLE", "UNAVAILABLE",
        "SRC UNAVAILABLE  PATCH UNAVAILABLE",
    )
    y += term_h + d(10)
    scan_h = d(360)
    integrity_card(img, draw, (x, y, right, y + scan_h), pal, fonts, serial_of("PREVIEW-SCAN"), "PREVIEW-DEVICE")
    y += scan_h + d(8)
    # grid
    gap = d(8)
    inner = right - x
    tile = (inner - 2 * gap) // 3
    # keep tiles a bit shorter so they fit — still square
    tile = min(tile, d(140))
    items = list(enumerate(PREVIEW_PINS)) + [(len(PREVIEW_PINS), None)]
    rows = [items[i:i + 3] for i in range(0, len(items), 3)]
    # center the 3-col grid
    grid_w = 3 * tile + 2 * gap
    gx0 = x + (inner - grid_w) // 2
    for row in rows:
        for ci, (i, pin) in enumerate(row):
            bx = gx0 + ci * (tile + gap)
            box = (bx, y, bx + tile, y + tile)
            if pin is None:
                abort_tile(img, ImageDraw.Draw(img, "RGBA"), box, pal)
            else:
                label, letter = pin
                app_tile(img, ImageDraw.Draw(img, "RGBA"), box, pal, fonts, fcn_code(i + 11), "PREVIEW", label, letter)
        y += tile + gap
    draw = ImageDraw.Draw(img, "RGBA")
    text(draw, (right, y), "APPS →", fonts["apps"], pal.accent, "rt")
    y += d(22)
    y2, _ = caution_ribbon(img, draw, (x, y, right, y + d(28)), pal, fonts, CAUTION_COPY)
    draw_scanlines(img)
    return crop_and_banner(img, pal, fonts, "TABLETOP", "BLACKFRAME LAUNCHER", y2)


def agent_grid(img, draw, box, pal, fonts):
    x0, y0, x1, y1 = box
    gap = d(8)
    inner_w = x1 - x0
    inner_h = y1 - y0
    pw = (inner_w - gap) // 2
    ph = (inner_h - gap) // 2
    # last panel (attestation) is slightly taller in code (140 vs 120) — keep even for preview
    panels = [
        ("FCN-01", serial_of("inventory"), "INVENTORY", "UNAVAILABLE", "UNAVAILABLE"),
        ("FCN-02", serial_of("permissions"), "PERMISSIONS", "UNAVAILABLE",
         "Unprivileged watch: package set only.\nOpen system settings for grants."),
        ("FCN-03", serial_of("network"), "NETWORK", "UNAVAILABLE", "UNAVAILABLE"),
        ("FCN-04", serial_of("attestation"), "ATTESTATION", "BOOT UNAVAILABLE",
         "LOADER UNAVAILABLE\nAVB UNAVAILABLE\nPATCH UNAVAILABLE"),
    ]
    extras = [None, None, None, "OPEN AUDITOR →"]
    for i, (fcn, ser, title, head, body) in enumerate(panels):
        ri, ci = divmod(i, 2)
        bx = x0 + ci * (pw + gap)
        by = y0 + ri * (ph + gap)
        fcn_agent_panel(img, ImageDraw.Draw(img, "RGBA"), (bx, by, bx + pw, by + ph), pal, fonts,
                        fcn, ser, title, head, body, extras[i])


def layout_phone_companion(pal: Palette, fonts) -> Image.Image:
    W, H = 411, 1100
    img = new_canvas(W, H, pal)
    draw_radial_rings(img, pal)
    draw = ImageDraw.Draw(img, "RGBA")
    digits = serial_of("UNAVAILABLEUNAVAILABLE")
    side_strip(draw, (d(0), d(8), d(16), d(H) - d(8)), digits, pal, fonts)
    x = d(16 + 4)
    right = d(W) - d(12)
    y = d(8)
    term_h = d(130)
    terminal_card(
        img, draw, (x, y, right, y + term_h), pal, fonts,
        "UNAVAILABLE", "UNAVAILABLE",
        "SRC UNAVAILABLE  LVL UNAVAILABLE  PATCH UNAVAILABLE",
    )
    y += term_h + d(10)
    ret_h = d(160)
    draw_reticle(img, pal, (x, y, right, y + ret_h))
    y += ret_h + d(10)
    grid_h = d(280)
    agent_grid(img, draw, (x, y, right, y + grid_h), pal, fonts)
    y += grid_h + d(10)
    y2, _ = caution_ribbon(img, ImageDraw.Draw(img, "RGBA"), (x, y, right, y + d(28)), pal, fonts, CAUTION_COPY)
    draw_scanlines(img)
    return crop_and_banner(img, pal, fonts, "PHONE (scroll)", "HEIMDALL COMPANION", y2)


def layout_fold_companion(pal: Palette, fonts) -> Image.Image:
    W, H = 890, 1000
    img = new_canvas(W, H, pal)
    draw_radial_rings(img, pal)
    draw = ImageDraw.Draw(img, "RGBA")
    digits = serial_of("UNAVAILABLEUNAVAILABLE")
    side_strip(draw, (d(0), d(8), d(16), d(H) - d(8)), digits, pal, fonts)
    mid = d(16) + (d(W) - d(16)) // 2
    left_x, left_r = d(16 + 8), mid - d(8)
    right_x, right_r = mid + d(8), d(W) - d(8)
    # left: agent grid + caution
    caution_space = d(70)
    agent_grid(img, draw, (left_x, d(8), left_r, d(H) - caution_space), pal, fonts)
    cy, _ = caution_ribbon(img, ImageDraw.Draw(img, "RGBA"),
                   (left_x, d(H) - caution_space + d(8), left_r, d(H) - caution_space + d(36)),
                   pal, fonts, CAUTION_COPY)
    # right: posture, reticle, terminal
    draw = ImageDraw.Draw(img, "RGBA")
    text(draw, ((right_x + right_r) / 2, d(16)), "UNFOLDED", fonts["posture"], pal.muted, "mt")
    ret_top = d(32)
    ret_bot = d(H) - d(160)
    draw_reticle(img, pal, (right_x + d(12), ret_top, right_r - d(12), ret_bot))
    terminal_card(
        img, ImageDraw.Draw(img, "RGBA"),
        (right_x, ret_bot + d(8), right_r, d(H) - d(16)),
        pal, fonts, "UNAVAILABLE", "UNAVAILABLE",
        "SRC UNAVAILABLE  LVL UNAVAILABLE  PATCH UNAVAILABLE",
    )
    draw_scanlines(img)
    return crop_and_banner(img, pal, fonts, "FOLD TWO-PANE", "HEIMDALL COMPANION", max(cy, d(H) - d(16)))


def layout_tabletop_companion(pal: Palette, fonts) -> Image.Image:
    W, H = 890, 1100
    img = new_canvas(W, H, pal)
    draw_radial_rings(img, pal)
    draw = ImageDraw.Draw(img, "RGBA")
    digits = serial_of("UNAVAILABLEUNAVAILABLE")
    side_strip(draw, (d(0), d(8), d(16), d(H) - d(8)), digits, pal, fonts)
    x, right = d(16 + 8), d(W) - d(8)
    # top: reticle + terminal
    ret_h = d(200)
    rcx = (x + right) // 2
    rw = int((right - x) * 0.6)
    draw_reticle(img, pal, (rcx - rw // 2, d(8), rcx + rw // 2, d(8) + ret_h))
    y = d(8) + ret_h + d(8)
    term_h = d(120)
    terminal_card(
        img, ImageDraw.Draw(img, "RGBA"), (x, y, right, y + term_h), pal, fonts,
        "UNAVAILABLE", "UNAVAILABLE",
        "SRC UNAVAILABLE  LVL UNAVAILABLE  PATCH UNAVAILABLE",
    )
    y += term_h + d(10)
    grid_h = d(320)
    agent_grid(img, draw, (x, y, right, y + grid_h), pal, fonts)
    y += grid_h + d(10)
    y2, _ = caution_ribbon(img, ImageDraw.Draw(img, "RGBA"), (x, y, right, y + d(28)), pal, fonts, CAUTION_COPY)
    draw_scanlines(img)
    return crop_and_banner(img, pal, fonts, "TABLETOP", "HEIMDALL COMPANION", y2)


def contact_sheet(images: list[tuple[str, Image.Image]], pal_for_bg: Palette, fonts, title: str, path: Path):
    # 3x2 or similar
    n = len(images)
    cols = 3
    rows = math.ceil(n / cols)
    # scale each to a common thumb width
    tw = 540
    thumbs = []
    for label, im in images:
        scale = tw / im.width
        th = int(im.height * scale)
        thumbs.append((label, im.resize((tw, th), Image.Resampling.LANCZOS)))
    gap = 24
    label_h = 36
    max_h = max(t.height for _, t in thumbs)
    W = cols * tw + (cols + 1) * gap
    H = rows * (max_h + label_h) + (rows + 1) * gap + 48
    sheet = Image.new("RGBA", (W, H), (0x10, 0x10, 0x10, 255))
    draw = ImageDraw.Draw(sheet, "RGBA")
    title_font = load_font("bold", 14)
    # title_font is sized in dp*3 already; for the sheet use a fixed px font
    tf = ImageFont.truetype(str(FONT_DIR / "jetbrains_mono_bold.ttf"), 28)
    lf = ImageFont.truetype(str(FONT_DIR / "jetbrains_mono_medium.ttf"), 16)
    ff = ImageFont.truetype(str(FONT_DIR / "jetbrains_mono_regular.ttf"), 13)
    draw.text((W / 2, 28), title, font=tf, fill=(0xEC, 0xEC, 0xEC, 255), anchor="mt")
    for i, (label, th) in enumerate(thumbs):
        r, c = divmod(i, cols)
        x = gap + c * (tw + gap)
        y = 48 + gap + r * (max_h + label_h + gap)
        # letterbox
        sheet.paste(th, (x, y + (max_h - th.height)), th)
        draw = ImageDraw.Draw(sheet, "RGBA")
        draw.text((x + tw / 2, y + max_h + 8), label, font=lf, fill=(0xFF, 0x4A, 0x1C, 255), anchor="mt")
    note = "RENDERED PREVIEWS — not device screenshots. Palette and layout from Cerberus Control source."
    draw.text((W / 2, H - 16), note, font=ff, fill=(0x9A, 0x9A, 0x9A, 255), anchor="mb")
    sheet.convert("RGB").save(path, "JPEG", quality=92, optimize=True)
    print("wrote", path, sheet.size)


def save(img: Image.Image, path: Path):
    path.parent.mkdir(parents=True, exist_ok=True)
    # JPEG for smaller repo weight? PNG is lossless and better for HUD lines.
    # Use PNG; they're design assets.
    rgb = Image.new("RGB", img.size, (0, 0, 0))
    rgb.paste(img, mask=img.split()[-1])
    img.save(path, "PNG", optimize=True)
    print("wrote", path.name, img.size, f"{path.stat().st_size/1024:.0f} KiB")


def main():
    fonts = make_fonts()
    out = HERE
    launchers_phone = []
    companions_phone = []
    for pal in COMBOS:
        tag = pal.name  # dark-ember etc.
        img = layout_phone_launcher(pal, fonts)
        p = out / f"launcher-phone-{tag}.png"
        save(img, p)
        launchers_phone.append((f"LAUNCHER  {tag.upper()}", img))

        img = layout_phone_companion(pal, fonts)
        p = out / f"companion-phone-{tag}.png"
        save(img, p)
        companions_phone.append((f"COMPANION  {tag.upper()}", img))

    # fold + tabletop: all 6 palettes as well
    for pal in COMBOS:
        tag = pal.name
        save(layout_fold_launcher(pal, fonts), out / f"launcher-fold-{tag}.png")
        save(layout_tabletop_launcher(pal, fonts), out / f"launcher-tabletop-{tag}.png")
        save(layout_fold_companion(pal, fonts), out / f"companion-fold-{tag}.png")
        save(layout_tabletop_companion(pal, fonts), out / f"companion-tabletop-{tag}.png")

    contact_sheet(
        launchers_phone, COMBOS[0], fonts,
        "CERBERUS CONTROL  ·  LAUNCHER  ·  6 PALETTES  ·  RENDERED PREVIEWS",
        out / "contact-launcher-phone-6palettes.jpg",
    )
    contact_sheet(
        companions_phone, COMBOS[0], fonts,
        "CERBERUS CONTROL  ·  COMPANION  ·  6 PALETTES  ·  RENDERED PREVIEWS",
        out / "contact-companion-phone-6palettes.jpg",
    )
    # layout comparison on dark-ember
    pal = COMBOS[0]
    contact_sheet(
        [
            ("LAUNCHER PHONE", layout_phone_launcher(pal, fonts)),
            ("LAUNCHER FOLD", layout_fold_launcher(pal, fonts)),
            ("LAUNCHER TABLETOP", layout_tabletop_launcher(pal, fonts)),
            ("COMPANION PHONE", layout_phone_companion(pal, fonts)),
            ("COMPANION FOLD", layout_fold_companion(pal, fonts)),
            ("COMPANION TABLETOP", layout_tabletop_companion(pal, fonts)),
        ],
        pal, fonts,
        "CERBERUS CONTROL  ·  DARK / EMBER  ·  PHONE · FOLD · TABLETOP  ·  RENDERED PREVIEWS",
        out / "contact-layouts-dark-ember.jpg",
    )
    print("done")


if __name__ == "__main__":
    main()
