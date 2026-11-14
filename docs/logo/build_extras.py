# -*- coding: utf-8 -*-
"""第二阶段：品牌延展物料（字标透明稿、PC / 官网 / 小程序基础位）。

字标一律从母版抠出，不重排字体；颜色只做"底色替换"，不改字形。
"""
import os
import math
from PIL import Image, ImageDraw, ImageFont, ImageFilter

import build_assets as B

ROOT = os.path.dirname(os.path.abspath(__file__))
MINT, DEEP, WHITE = B.MINT, B.DEEP, B.WHITE

LOCK_CROP = (253, 631, 2135, 1141)
FONT_REG = r"C:\Windows\Fonts\msyh.ttc"
FONT_BOLD = r"C:\Windows\Fonts\msyhbd.ttc"


def font(size, bold=False):
    path = FONT_BOLD if (bold and os.path.exists(FONT_BOLD)) else FONT_REG
    if not os.path.exists(path):
        return None
    return ImageFont.truetype(path, size)


def text_center(draw, xy, s, f, fill):
    if f is None:
        return
    w = draw.textlength(s, font=f)
    draw.text((xy[0] - w / 2, xy[1]), s, font=f, fill=fill)


def dewhite(im, thr=170.0):
    """白底母版 → 透明稿：按"离白距离"求覆盖率，再反解前景色。"""
    im = im.convert("RGB")
    w, h = im.size
    src = im.load()
    out = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    po = out.load()
    for y in range(h):
        for x in range(w):
            r, g, b = src[x, y]
            d = math.sqrt((255 - r) ** 2 + (255 - g) ** 2 + (255 - b) ** 2)
            a = min(1.0, d / thr)
            if a < 0.03:
                continue
            col = tuple(min(255, max(0, int(round((c - (1 - a) * 255) / a)))) for c in (r, g, b))
            po[x, y] = col + (int(round(a * 255)),)
    return out


def deblack_to_white(im):
    """黑底反白母版 → 纯白透明稿：亮度即覆盖率，颜色一律 #FFFFFF。
    亮度低于 20 的余量视为 JPEG 噪点直接丢弃，避免深色底上出现灰雾。"""
    im = im.convert("L")
    w, h = im.size
    out = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    po = out.load()
    px = im.load()
    for y in range(h):
        for x in range(w):
            v = px[x, y]
            if v <= 20:
                continue
            a = int(round(min(255, (v - 20) / 235.0 * 255)))
            po[x, y] = (255, 255, 255, a)
    return out


def recolor(im, color):
    out = Image.new("RGBA", im.size, color + (0,))
    out.putalpha(im.getchannel("A"))
    return out


def trim(im, pad=0):
    bbox = im.getbbox()
    if not bbox:
        return im
    if pad:
        bbox = (max(0, bbox[0] - pad), max(0, bbox[1] - pad),
                min(im.width, bbox[2] + pad), min(im.height, bbox[3] + pad))
    return im.crop(bbox)


def scale_w(im, width):
    h = int(round(im.height * width / im.width))
    return im.resize((width, h), Image.LANCZOS)


def build():
    color_master = Image.open(os.path.join(ROOT, "master", "logo-master-color.png"))
    white_master = Image.open(os.path.join(ROOT, "master", "logo-master-reverse-white.png"))

    print("decompose lockups ...")
    lock_color = trim(dewhite(color_master.crop(LOCK_CROP)), 2)
    lock_white = trim(deblack_to_white(white_master.crop(LOCK_CROP)), 2)
    print("  color:", lock_color.size, " white:", lock_white.size)

    os.makedirs(os.path.join(ROOT, "lockup"), exist_ok=True)
    lock_color.save(os.path.join(ROOT, "lockup", "lockup-horizontal-color-alpha.png"))
    lock_white.save(os.path.join(ROOT, "lockup", "lockup-horizontal-white-alpha.png"))

    for w in (560, 280, 140):
        scale_w(lock_color, w).save(os.path.join(ROOT, "web", "logo-horizontal-color-{0}.png".format(w)))
        scale_w(lock_white, w).save(os.path.join(ROOT, "web", "logo-horizontal-white-{0}.png".format(w)))
    for w in (480, 240, 120):
        scale_w(lock_color, w).save(os.path.join(ROOT, "pc", "logo-horizontal-light-{0}.png".format(w)))
        scale_w(lock_white, w).save(os.path.join(ROOT, "pc", "logo-horizontal-deep-{0}.png".format(w)))
    print("lockup scales done")

    for size in (64, 40, 32):
        B.disc_only(size).save(os.path.join(ROOT, "pc", "logo-mark-mint-{0}.png".format(size)))
        B.resize(B.MASTERS["disc_white"], size).save(
            os.path.join(ROOT, "pc", "logo-mark-white-{0}.png".format(size)))
    print("pc marks done")

    # 小程序头像
    for s in (256, 144):
        B.disc_only(s).save(os.path.join(ROOT, "wechat", "avatar-{0}.png".format(s)))
        B.flat_icon(s, disc_scale=0.84).save(
            os.path.join(ROOT, "wechat", "avatar-{0}-opaque.png".format(s)))
    print("wechat avatars done")


if __name__ == "__main__":
    build()
