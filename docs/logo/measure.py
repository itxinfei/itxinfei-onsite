# -*- coding: utf-8 -*-
"""量取母版几何：包围盒、圆盘圆心/半径、负形尺寸。仅测量，不产出。"""
from PIL import Image
import os

ROOT = os.path.dirname(os.path.abspath(__file__))


def non_white_bbox(im, tol=244):
    rgb = im.convert("RGB")
    px = rgb.load()
    w, h = rgb.size
    minx, miny, maxx, maxy = w, h, -1, -1
    for y in range(h):
        for x in range(w):
            r, g, b = px[x, y]
            if not (r > tol and g > tol and b > tol):
                if x < minx: minx = x
                if x > maxx: maxx = x
                if y < miny: miny = y
                if y > maxy: maxy = y
    return minx, miny, maxx, maxy


def white_bbox_in(im, box, tol=244):
    rgb = im.convert("RGB")
    px = rgb.load()
    minx, miny, maxx, maxy = box[2], box[3], -1, -1
    for y in range(box[1], box[3] + 1):
        for x in range(box[0], box[2] + 1):
            r, g, b = px[x, y]
            if r > tol and g > tol and b > tol:
                if x < minx: minx = x
                if x > maxx: maxx = x
                if y < miny: miny = y
                if y > maxy: maxy = y
    return minx, miny, maxx, maxy


def scan_lines(im, cx, cy, tol=244):
    """沿水平/垂直中线扫，输出色段，判断圆边界。"""
    rgb = im.convert("RGB")
    px = rgb.load()
    w, h = rgb.size

    def cls(c):
        r, g, b = c
        if r > tol and g > tol and b > tol:
            return "W"
        if g > 140 and r < 140:
            return "M"
        return "O"

    out = {}
    for axis, fixed in (("H", cy), ("V", cx)):
        segs = []
        prev = None
        rng = range(w) if axis == "H" else range(h)
        for i in rng:
            c = px[i, fixed] if axis == "H" else px[fixed, i]
            t = cls(c)
            if t != prev:
                segs.append((i, t, c))
                prev = t
        out[axis] = segs
    return out


for f in ["旧版图标/icon-symbol-color.png", "旧版图标/icon-symbol-small.png", "旧版图标/app-icon.png"]:
    p = os.path.join(ROOT, f)
    im = Image.open(p)
    print("==", f, im.size, im.mode)
    box = non_white_bbox(im)
    print("  non-white bbox:", box, "w=", box[2] - box[0] + 1, "h=", box[3] - box[1] + 1)
    wb = white_bbox_in(im, box)
    print("  white-inner bbox:", wb, "w=", wb[2] - wb[0] + 1, "h=", wb[3] - wb[1] + 1)
    cx = (box[0] + box[2]) // 2
    cy = (box[1] + box[3]) // 2
    print("  center:", cx, cy)
    print("  hline segs:", scan_lines(im, cx, cy)["H"][:12])
    print("  vline segs:", scan_lines(im, cx, cy)["V"][:12])
