# -*- coding: utf-8 -*-
"""补 A6：Android 通知栏小图标（纯白单色 + 透明底，24dp 五档）。

系统会把彩色通知图标洗成白块，所以这一档只允许白色负形，
图形缩到画布 84% 留出系统裁切余量。
"""
import os
from PIL import Image

ROOT = os.path.dirname(os.path.abspath(__file__))
MASTER = os.path.join(ROOT, "symbol", "master-glyph_white-2048.png")
OUT = os.path.join(ROOT, "app", "notification")
os.makedirs(OUT, exist_ok=True)

src = Image.open(MASTER).convert("RGBA")
for name, px in (("mdpi", 24), ("hdpi", 36), ("xhdpi", 48), ("xxhdpi", 72), ("xxxhdpi", 96)):
    inner = src.resize((int(px * 0.84), int(px * 0.84)), Image.LANCZOS)
    canvas = Image.new("RGBA", (px, px), (0, 0, 0, 0))
    canvas.alpha_composite(inner, ((px - inner.width) // 2, (px - inner.height) // 2))
    canvas.save(os.path.join(OUT, "notification-{0}-{1}.png".format(name, px)))
    print("notification", name, px)
