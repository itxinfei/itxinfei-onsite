# -*- coding: utf-8 -*-
"""README 头图候选：三种底色方案，1200×400，白/深墨绿字标居中。"""
import os
from PIL import Image

ROOT = os.path.dirname(os.path.abspath(__file__))
DEEP = (8, 75, 57)
MINT = (39, 196, 117)   # #27C475 真机主绿（09 v1.15）
GOLD = (201, 162, 39)
W, H = 1200, 400

WHITE_LOCK = Image.open(os.path.join(ROOT, "组合标", "lockup-horizontal-white-alpha.png")).convert("RGBA")
DEEP_WORD = Image.open(os.path.join(ROOT, "组合标", "wordmark-deep-alpha.png")).convert("RGBA")
WHITE_WORD = Image.open(os.path.join(ROOT, "组合标", "wordmark-white-alpha.png")).convert("RGBA")
WHITE_DISC = Image.open(os.path.join(ROOT, "图形标", "symbol-alpha-disc-white-1024.png")).convert("RGBA")


def scaled(im, height):
    r = height / im.height
    return im.resize((int(im.width * r), height), Image.LANCZOS)


def comp(bg, mark, height, dy=0):
    sheet = Image.new("RGBA", (W, H), bg + (255,))
    mk = scaled(mark, height)
    sheet.alpha_composite(mk, ((W - mk.width) // 2, (H - mk.height) // 2 + dy))
    return sheet.convert("RGB")


variants = {
    "a": comp(DEEP, WHITE_LOCK, 190),
    "b": comp(MINT, DEEP_WORD, 150),
    "c": comp(DEEP, WHITE_WORD, 130, dy=-40),
}
# c 方案：字标 + 分隔细线 + 薄荷短句块
sheet = variants["c"].convert("RGBA")
from PIL import ImageDraw
d = ImageDraw.Draw(sheet)
d.line([(W // 2 - 120, 260), (W // 2 + 120, 260)], fill=MINT + (255,), width=3)
variants["c"] = sheet.convert("RGB")

for k, im in variants.items():
    im.save(os.path.join(ROOT, "预览质检", "readme-hero-{0}.png".format(k)))
# 定稿：深绿底 + 白组合标，作为仓库头图与官网 banner 通用件
variants["a"].save(os.path.join(ROOT, "网页", "logo-banner-1200x400.png"))
print("heroes ready")
