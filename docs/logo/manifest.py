# -*- coding: utf-8 -*-
"""盘点 docs/logo 下全部产出：尺寸、色彩模式、是否带 Alpha、体积。
输出 markdown 表格片段，供 README 直接引用。"""
import os
from PIL import Image

ROOT = os.path.dirname(os.path.abspath(__file__))
SKIP_DIRS = {"icon", "master", "lockup", "preview"}
GROUPS = ["symbol", "app", "web", "wechat", "pc", "tabbar", "content", "svg", "lockup"]


def probe(path):
    if path.lower().endswith(".svg"):
        with open(path, "r", encoding="utf-8") as f:
            head = f.read(400)
        import re
        m = re.search(r'viewBox="0 0 (\d+) (\d+)"', head)
        vb = "{0}×{1}".format(m.group(1), m.group(2)) if m else "-"
        return vb, "SVG", True, os.path.getsize(path)
    im = Image.open(path)
    alpha = ("A" in im.getbands()) if im.mode in ("RGBA", "LA") else False
    return "{0}×{1}".format(*im.size), im.mode, alpha, os.path.getsize(path)


def fmt_bytes(n):
    return "{0:.1f} KB".format(n / 1024.0) if n >= 1024 else "{0} B".format(n)


total = 0
rows = []
for g in GROUPS:
    d = os.path.join(ROOT, g)
    if not os.path.isdir(d):
        continue
    files = []
    for base, _, names in os.walk(d):
        for n in sorted(names):
            if n.lower().endswith((".png", ".ico", ".svg")):
                files.append(os.path.join(base, n))
    if not files:
        continue
    rows.append((g, len(files)))
    print("\n### {0}（{1} 个）\n".format(g, len(files)))
    print("| 文件 | 尺寸 | 模式 | Alpha | 体积 |")
    print("|---|---|---|---|---|")
    for p in files:
        rel = os.path.relpath(p, ROOT).replace("\\", "/")
        size, mode, alpha, n = probe(p)
        print("| `{0}` | {1} | {2} | {3} | {4} |".format(
            rel, size, mode, "是" if alpha else "否", fmt_bytes(n)))
        total += 1

print("\n---\n合计 {0} 个文件：{1}".format(
    total, "、".join("{0} {1}".format(g, c) for g, c in rows)))
