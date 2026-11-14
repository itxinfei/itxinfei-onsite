# -*- coding: utf-8 -*-
"""TabBar 两态配色对照：上排未选中 #8A8A8A，下排选中 #0C6B50，2× 放大。"""
import os
from PIL import Image

ROOT = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(ROOT, "preview", "qa-tabbar-states.png")
SCALE = 2
PAD = 18
NAMES = ["home", "order", "message", "profile", "about"]
cell = 81 * SCALE
W = PAD + len(NAMES) * (cell + PAD)
H = PAD + 2 * (cell + PAD)
sheet = Image.new("RGB", (W, H), (255, 255, 255))
for r, suffix in enumerate(("", "-active")):
    for c, n in enumerate(NAMES):
        im = Image.open(os.path.join(ROOT, "tabbar", "tab-{0}{1}.png".format(n, suffix)))
        im = im.resize((cell, cell), Image.LANCZOS)
        sheet.paste(im, (PAD + c * (cell + PAD), PAD + r * (cell + PAD)), im)
sheet.save(OUT)
print("tabbar states ->", OUT)
