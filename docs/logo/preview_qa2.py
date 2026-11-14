# -*- coding: utf-8 -*-
"""延展物料质检图：字标 / OG / 小程序 / 启动图 / TabBar / 空状态 / 徽标 / marker。"""
from PIL import Image, ImageDraw
import os

ROOT = os.path.dirname(os.path.abspath(__file__))
PRE = os.path.join(ROOT, "preview")


def load(rel):
    return Image.open(os.path.join(ROOT, rel)).convert("RGBA")


def cell(bg, w, h):
    return Image.new("RGB", (w, h), bg)


# A. 拆分后的字标 / 图形标
sheet = Image.new("RGB", (1010, 560), (238, 238, 238))
y = 16
for rel in ("lockup/lockup-horizontal-color-alpha.png",
            "lockup/lockup-horizontal-white-alpha.png",
            "lockup/wordmark-color-alpha.png",
            "lockup/wordmark-white-alpha.png",
            "lockup/wordmark-deep-alpha.png"):
    im = load(rel)
    im.thumbnail((460, 90), Image.LANCZOS)
    for bgcol, x in (((255, 255, 255), 16), ((8, 75, 57), 516), ((43, 215, 155), 16)):
        if x == 16 and bgcol == (43, 215, 155):
            continue
        c = cell(bgcol, 480, 100)
        c.paste(im, (10, (100 - im.height) // 2), im)
        sheet.paste(c, (x, y))
    y += 106
sheet.save(os.path.join(PRE, "qa-lockup.png"))

# B. OG / 分享 / 启动图
og = load("web/og-1200x630.png").convert("RGB")
ogs = load("web/og-square-1080.png").convert("RGB")
share = load("wechat/share-800x640.png").convert("RGB")
sp = load("app/splash/splash-750x1334.png").convert("RGB")
row = Image.new("RGB", (1240, 760), (240, 240, 240))
row.paste(og.resize((720, 378), Image.LANCZOS), (10, 10))
row.paste(ogs.resize((260, 260), Image.LANCZOS), (750, 10))
row.paste(share.resize((300, 240), Image.LANCZOS), (750, 290))
row.paste(sp.resize((180, 320), Image.LANCZOS), (1060, 290))
row.save(os.path.join(PRE, "qa-marketing.png"))

# C. TabBar：1:1 一行 + 3× 一行（每格独立，不重叠）
tb = Image.new("RGB", (5 * 110 + 20, 420), (250, 250, 250))
d = ImageDraw.Draw(tb)
for i, name in enumerate(("home", "order", "message", "profile", "about")):
    for j, state in enumerate(("", "-active")):
        im = load("tabbar/tab-{0}{1}.png".format(name, state))
        x = 10 + i * 110
        tb.paste(im, (x + 14, 14 + j * 96), im)
        big = im.resize((81 * 2, 81 * 2), Image.NEAREST)
        tb.paste(big, (x, 210 + j * 0), big)
        break
tb.save(os.path.join(PRE, "qa-tabbar.png"))

# D. 空状态 / 徽标 / marker / 头像
grid = Image.new("RGB", (660, 780), (248, 249, 247))
for i, name in enumerate(("empty-order", "empty-address", "empty-message",
                          "empty-search", "empty-network", "empty-generic")):
    im = load("content/{0}.png".format(name)).resize((200, 133), Image.LANCZOS)
    grid.paste(im, (10 + (i % 3) * 214, 10 + (i // 3) * 145), im)
for i, lv in enumerate((1, 2, 3, 4)):
    im = load("content/level-badge-{0}.png".format(lv))
    grid.paste(im, (14 + i * 108, 320), im)
for i, n in enumerate(("default", "active")):
    im = load("content/marker-{0}-64.png".format(n))
    grid.paste(im, (14 + i * 76, 440), im)
for i, s in enumerate((200, 120, 80)):
    im = load("content/default-avatar-{0}.png".format(s))
    grid.paste(im, (200 + i * 150, 430), im)
grid.save(os.path.join(PRE, "qa-content.png"))
print("qa2 sheets ->", PRE)
