# -*- coding: utf-8 -*-
"""等级徽标三套对照：标准 / 阶梯 / 全金，96px 原件 3× 放大。"""
import os
from PIL import Image

ROOT = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(ROOT, "preview", "qa-badges.png")
SCALE = 3
PAD = 16
SETS = [("level-badge", "标准"), ("level-badge-tier", "阶梯"), ("level-badge-gold", "全金")]

cell = 96 * SCALE
W = PAD + 4 * (cell + PAD)
H = PAD + 3 * (cell + PAD)
sheet = Image.new("RGB", (W, H), (246, 248, 247))
strip = Image.new("RGB", (W, H - PAD), (255, 255, 255))
sheet.paste(strip, (0, 0))
for r, (prefix, _) in enumerate(SETS):
    for c in range(4):
        im = Image.open(os.path.join(ROOT, "content", "{0}-{1}.png".format(prefix, c + 1)))
        im = im.resize((cell, cell), Image.LANCZOS)
        sheet.paste(im, (PAD + c * (cell + PAD), PAD + r * (cell + PAD)), im)
sheet.save(OUT)
print("badges sheet ->", OUT)
