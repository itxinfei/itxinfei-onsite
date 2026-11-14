# -*- coding: utf-8 -*-
"""质检拼图：三色底 + 平台尺寸 + 极小尺寸放大。"""
from PIL import Image, ImageDraw
import os

ROOT = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(ROOT, "预览质检")
os.makedirs(OUT, exist_ok=True)

BGS = [(255, 255, 255), (8, 75, 57), (43, 215, 155)]
SHOW = [
    "图形标/master-disc_mint-2048.png",
    "图形标/master-disc_white-2048.png",
    "图形标/master-glyph_mint-2048.png",
    "图形标/master-glyph_white-2048.png",
    "图形标/master-flat-2048.png",
    "应用图标/苹果/app-icon-1024.png",
    "应用图标/安卓/app-icon-192.png",
    "应用图标/自适应/app-icon-foreground-432.png",
    "网页/pwa-maskable-512.png",
    "网页/apple-touch-icon-180.png",
]
CELL = 200
GAP = 10
sheet = Image.new("RGB", (len(BGS) * (CELL + GAP) + GAP, len(SHOW) * (CELL + GAP) + GAP), (232, 232, 232))
for ri, rel in enumerate(SHOW):
    p = os.path.join(ROOT, rel)
    im = Image.open(p).convert("RGBA")
    im.thumbnail((CELL, CELL), Image.LANCZOS)
    for ci, col in enumerate(BGS):
        cell = Image.new("RGB", (CELL, CELL), col)
        cell.paste(im, ((CELL - im.width) // 2, (CELL - im.height) // 2), im)
        sheet.paste(cell, (GAP + ci * (CELL + GAP), GAP + ri * (CELL + GAP)))
sheet.save(os.path.join(OUT, "qa-3bg.png"))

# 极小尺寸：16/24/32/48/64 各放大 6 倍
small_files = [("16", 16), ("24", 24), ("32", 32), ("48", 48), ("64", 64)]
W = sum(s * 6 + 14 for _, s in small_files) + 14
H = 64 * 6 + 30
strip = Image.new("RGB", (W, H), (250, 250, 250))
d = ImageDraw.Draw(strip)
x = 14
for name, s in small_files:
    im = Image.open(os.path.join(ROOT, "网页", "favicon-{0}.png".format(name))).convert("RGBA")
    big = im.resize((s * 6, s * 6), Image.NEAREST)
    strip.paste(big, (x, 10), big)
    d.text((x, H - 18), "{0}px".format(name), fill=(60, 60, 60))
    x += s * 6 + 14
strip.save(os.path.join(OUT, "qa-small.png"))

# 实机尺寸 1:1 预览条（不放大，看真实观感）
real = Image.new("RGB", (760, 120), (246, 247, 245))
d2 = ImageDraw.Draw(real)
x = 12
for rel, s in [("应用图标/苹果/app-icon-120.png", 120), ("应用图标/安卓/app-icon-96.png", 96),
               ("网页/favicon-48.png", 48), ("网页/favicon-32.png", 32), ("网页/favicon-16.png", 16)]:
    im = Image.open(os.path.join(ROOT, rel)).convert("RGBA")
    real.paste(im, (x, (120 - s) // 2), im)
    x += s + 18
real.save(os.path.join(OUT, "qa-real-size.png"))
print("qa sheets ->", OUT)
