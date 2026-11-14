# -*- coding: utf-8 -*-
"""第五阶段（续）：组合字标 SVG + UI 图标位 SVG。

小尺寸图标先 4× 双三次放大再描，轮廓更顺滑；字标的负形是"透明孔"，
所以用 mask 挖空而不是画一块白色。
"""
import os
from PIL import Image

import trace_svg as T

ROOT = os.path.dirname(os.path.abspath(__file__))
MINT_HEX = "#2BD79B"
DEEP_HEX = "#084B39"
WHITE_HEX = "#FFFFFF"
LINE_HEX = "#B0BAB6"
SOFT_HEX = "#CED6D2"
WARN_HEX = "#FF7043"
TMP = os.path.join(ROOT, "preview", "_tmp_trace.png")


def upscale(png, k):
    im = Image.open(png).convert("RGBA")
    if k == 1:
        im.save(TMP)
        return im.size
    big = im.resize((im.width * k, im.height * k), Image.LANCZOS)
    big.save(TMP)
    return big.size


def classify(p):
    r, g, b, a = p
    if a < 90:
        return None
    if r > 235 and g > 235 and b > 235:
        return "white"
    if g > 150 and r < 150 and b < 210:
        return "mint"
    if r < 60 and 40 < g < 120 and b < 100:
        return "deep"
    if max(r, g, b) - min(r, g, b) < 30:
        if (r + g + b) / 3.0 < 215:
            return "line"
    if r > 200 and 80 < g < 160 and b < 120:
        return "warn"
    return "line"


def trace_layers(png, layers, k=4, eps=1.0):
    w, h = upscale(png, k)
    im = Image.open(TMP).convert("RGBA")
    px = im.load()
    masks = {key: bytearray(w * h) for key in layers}
    for y in range(h):
        for x in range(w):
            key = classify(px[x, y])
            if key in masks:
                masks[key][y * w + x] = 1
    hexmap = {"mint": MINT_HEX, "white": WHITE_HEX, "deep": DEEP_HEX,
              "line": LINE_HEX, "soft": SOFT_HEX, "warn": WARN_HEX}
    body = []
    for key in layers:
        d, nl, npnt = T.mask_to_path(masks[key], w, h, eps=eps)
        if d:
            body.append('<path d="{0}" fill="{1}"/>'.format(d, hexmap[key]))
    return "".join(body), w, h


def trace_solid(png, color, k=4, eps=1.0):
    w, h = upscale(png, k)
    mask, _, _ = T.binary_mask(TMP, 110)
    d, nl, npnt = T.mask_to_path(mask, w, h, eps=eps)
    return '<path d="{0}" fill="{1}"/>'.format(d, color), w, h


def compose_lockup():
    lock = Image.open(os.path.join(ROOT, "lockup", "lockup-horizontal-color-alpha.png")).convert("RGBA")
    w, h = lock.size
    px = lock.load()
    r = h / 2.0 - 4
    cx = r + 4
    cy = h / 2.0

    # 负形 = 圆盘内部的"透明孔"
    hole = bytearray(w * h)
    for y in range(int(cy - r), int(cy + r)):
        for x in range(int(cx - r), int(cx + r)):
            if px[x, y][3] < 40:
                hole[y * w + x] = 1
    hole_d, nl, npnt = T.mask_to_path(hole, w, h, eps=0.7)
    print("lockup hole: {0} 轮廓 / {1} 点".format(nl, npnt))

    wm = Image.open(os.path.join(ROOT, "lockup", "wordmark-color-alpha.png")).convert("RGBA")
    mask, ww, wh = T.binary_mask(os.path.join(ROOT, "lockup", "wordmark-color-alpha.png"), 110)
    word_d, _, _ = T.mask_to_path(mask, ww, wh, eps=0.9)
    bbox = wm.getbbox()
    wox, woy = 515 + bbox[0], bbox[1]

    defs = ('<defs><mask id="ko"><rect x="0" y="0" width="{0}" height="{1}" fill="#FFFFFF"/>'
            '<path d="{2}" fill="#000000"/></mask></defs>').format(w, h, hole_d)
    color_body = ('<circle cx="{0:.1f}" cy="{1:.1f}" r="{2:.1f}" fill="{3}" mask="url(#ko)"/>'
                  '<path d="{4}" fill="{5}" transform="translate({6},{7})"/>').format(
        cx, cy, r, MINT_HEX, word_d, DEEP_HEX, wox, woy)
    T.write("lockup-horizontal.svg", T.svg_doc(w, h, defs + color_body))

    white_body = ('<circle cx="{0:.1f}" cy="{1:.1f}" r="{2:.1f}" fill="#FFFFFF" mask="url(#ko)"/>'
                  '<path d="{3}" fill="#FFFFFF" transform="translate({4},{5})"/>').format(
        cx, cy, r, word_d, wox, woy)
    T.write("lockup-horizontal-white.svg", T.svg_doc(w, h, defs + white_body))


def compose_ui():
    for name in ("home", "order", "message", "profile", "about"):
        for state, color in (("", "#8A8A8A"), ("-active", "#1CAC7C")):
            png = os.path.join(ROOT, "tabbar", "tab-{0}{1}.png".format(name, state))
            body, w, h = trace_solid(png, color, k=4, eps=1.4)
            T.write("tab-{0}{1}.svg".format(name, state), T.svg_doc(w, h, body))

    for lv in (1, 2, 3, 4):
        body, w, h = trace_layers(os.path.join(ROOT, "content", "level-badge-{0}.png".format(lv)),
                                  ["mint", "white"], k=4, eps=1.2)
        T.write("level-badge-{0}.svg".format(lv), T.svg_doc(w, h, body))

    for name in ("default", "active"):
        body, w, h = trace_layers(os.path.join(ROOT, "content", "marker-{0}-64.png".format(name)),
                                  ["mint", "deep", "white"], k=4, eps=1.2)
        T.write("marker-{0}.svg".format(name), T.svg_doc(w, h, body))

    for name in ("empty-order", "empty-address", "empty-message",
                 "empty-search", "empty-network", "empty-generic"):
        body, w, h = trace_layers(os.path.join(ROOT, "content", name + ".png"),
                                  ["line", "soft", "mint", "warn"], k=1, eps=0.9)
        T.write(name + ".svg", T.svg_doc(w, h, body))


if __name__ == "__main__":
    compose_lockup()
    compose_ui()
    T.verify("lockup-horizontal.svg", 940, 255)
    T.verify("tab-home.svg", 243, 243)
    T.verify("level-badge-2.svg", 192, 192)
    T.verify("empty-address.svg", 600, 400)

    for name, w0, h0 in (("lockup-horizontal.svg", 940, 255), ("tab-home.svg", 81, 81),
                         ("level-badge-2.svg", 96, 96), ("empty-address.svg", 600, 400)):
        T.verify(name, w0, h0)
