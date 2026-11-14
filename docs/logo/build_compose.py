# -*- coding: utf-8 -*-
"""第四阶段：字标拆分（图形 / 文字）+ 组合版物料（OG、小程序分享、启动图）。

上一版把"图形标"和"含图形的整条字标"叠在一起导致重复，这里改成
先拆分出独立字标，再按版式自由组合，避免两个圆盘并列。
"""
import os
import math
from PIL import Image, ImageDraw, ImageFont

import build_assets as B
from build_extras import dewhite, deblack_to_white, recolor, trim, scale_w, font, text_center

ROOT = os.path.dirname(os.path.abspath(__file__))
MINT, DEEP, WHITE = B.MINT, B.DEEP, B.WHITE

lock = Image.open(os.path.join(ROOT, "lockup", "lockup-horizontal-color-alpha.png")).convert("RGBA")
lock_w = Image.open(os.path.join(ROOT, "lockup", "lockup-horizontal-white-alpha.png")).convert("RGBA")

# 找图形与文字之间的空白列，切出纯字标
alpha = lock.getchannel("A")
w, h = lock.size
gap_start = None
run = 0
for x in range(w):
    col_has = any(alpha.getpixel((x, y)) > 8 for y in range(0, h, 4))
    if not col_has:
        run += 1
        if run >= 8 and gap_start is None and x > 300:
            gap_start = x - run + 1
    else:
        if run >= 8 and gap_start is not None:
            break
        run = 0
split = gap_start if gap_start else int(w * 0.36)
print("wordmark split at", split, "of", w)

word_color = trim(lock.crop((split, 0, w, h)), 1)
word_white = trim(lock_w.crop((split, 0, w, h)), 1)
word_deep = recolor(word_color, DEEP)
for name, im in (("wordmark-color-alpha", word_color), ("wordmark-white-alpha", word_white),
                 ("wordmark-deep-alpha", word_deep)):
    im.save(os.path.join(ROOT, "lockup", name + ".png"))
    print(" ", name, im.size)


def paste_c(canvas, im, cx, cy):
    canvas.alpha_composite(im, (int(cx - im.width / 2), int(cy - im.height / 2)))


def card(size, bg, parts, out, gradient=False):
    if gradient:
        inner = tuple(min(255, c + 14) for c in bg)
        canvas = Image.new("RGB", size, bg)
        px = canvas.load()
        maxd = math.hypot(*size) * 0.9
        for y in range(size[1]):
            for x in range(size[0]):
                d = math.hypot(x - size[0] * 0.32, y - size[1] * 0.28) / maxd
                t = min(1.0, d)
                px[x, y] = (int(inner[0] + (bg[0] - inner[0]) * t),
                            int(inner[1] + (bg[1] - inner[1]) * t),
                            int(inner[2] + (bg[2] - inner[2]) * t))
        canvas = canvas.convert("RGBA")
    else:
        canvas = Image.new("RGBA", size, bg + (255,))
    for im, xy in parts:
        paste_c(canvas, im, xy[0], xy[1])
    canvas.convert("RGB").save(os.path.join(ROOT, out))
    print("wrote", out)


# ---------- 官网 OG ----------
og_parts = [(scale_w(lock_w, 780), (600, 240))]
card((1200, 630), DEEP, og_parts, "web/og-1200x630.png", gradient=True)
ogc = Image.open(os.path.join(ROOT, "web/og-1200x630.png")).convert("RGBA")
d = ImageDraw.Draw(ogc)
text_center(d, (600, 402), "上门推拿 · 康养调理 · 30 分钟到家", font(42), (155, 231, 203))
text_center(d, (600, 472), "专业技师 · 全程可追溯 · 就近派单", font(26), (118, 205, 180))
ogc.convert("RGB").save(os.path.join(ROOT, "web/og-1200x630.png"))

og_sq_parts = [(scale_w(lock_w, 700), (540, 430))]
card((1080, 1080), DEEP, og_sq_parts, "web/og-square-1080.png", gradient=True)
ogs = Image.open(os.path.join(ROOT, "web/og-square-1080.png")).convert("RGBA")
d = ImageDraw.Draw(ogs)
text_center(d, (540, 600), "上门推拿 · 康养调理", font(36), (155, 231, 203))
text_center(d, (540, 668), "30 分钟技师到家", font(26), (118, 205, 180))
ogs.convert("RGB").save(os.path.join(ROOT, "web/og-square-1080.png"))
print("og done")

# ---------- 小程序分享 ----------
share_parts = [(scale_w(lock_w, 540), (400, 240))]
card((800, 640), DEEP, share_parts, "wechat/share-800x640.png", gradient=True)
sh = Image.open(os.path.join(ROOT, "wechat/share-800x640.png")).convert("RGBA")
d = ImageDraw.Draw(sh)
text_center(d, (400, 372), "上门推拿 · 康养调理", font(32), (155, 231, 203))
text_center(d, (400, 434), "扫码预约，30 分钟技师到家", font(22), (118, 205, 180))
sh.convert("RGB").save(os.path.join(ROOT, "wechat/share-800x640.png"))
print("wechat share done")

# ---------- 启动图：薄荷底 + 白盘 + 深墨绿字标 ----------
for size in ((1080, 1920), (750, 1334), (1242, 2688), (1536, 2048)):
    wl = int(size[0] * 0.56)
    mark_s = int(size[0] * 0.24)
    parts = [
        (B.resize(B.MASTERS["disc_white"], mark_s), (size[0] / 2, size[1] * 0.40)),
        (scale_w(word_deep, wl), (size[0] / 2, size[1] * 0.40 + mark_s * 0.78)),
    ]
    sp = Image.new("RGBA", size, MINT + (255,))
    for im, xy in parts:
        paste_c(sp, im, xy[0], xy[1])
    dsp = ImageDraw.Draw(sp)
    text_center(dsp, (size[0] / 2, size[1] * 0.615), "上门推拿 · 康养调理", font(int(size[0] * 0.030)), DEEP)
    text_center(dsp, (size[0] / 2, size[1] - int(size[1] * 0.09)), "安全 · 专业 · 就近派单", font(int(size[0] * 0.024)), (6, 96, 74))
    sp.convert("RGB").save(os.path.join(ROOT, "app", "splash",
                                        "splash-{0}x{1}.png".format(*size)))
print("splash done")

