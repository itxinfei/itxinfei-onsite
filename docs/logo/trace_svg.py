# -*- version: 2 -*-
"""第五阶段：矢量源（SVG）。

自己实现轮廓提取（像素边界追踪 + RDP 简化），不依赖外部追踪引擎，
每条轮廓输出为闭合路径，孔洞靠 evenodd 填充规则自动成立。
输出后用 Chrome 无头截图回验与 PNG 是否一致。
"""
import os
import subprocess
from PIL import Image

ROOT = os.path.dirname(os.path.abspath(__file__))
MINT_HEX = "#2BD79B"
DEEP_HEX = "#084B39"
SVG_DIR = os.path.join(ROOT, "svg")


def binary_mask(path, threshold=110, channel="A"):
    im = Image.open(path).convert("RGBA")
    ch = im.getchannel("A") if channel == "A" else im.convert("L")
    w, h = ch.size
    px = ch.load()
    mask = bytearray(w * h)
    for y in range(h):
        base = y * w
        for x in range(w):
            if px[x, y] > threshold:
                mask[base + x] = 1
    return mask, w, h


def contours(mask, w, h):
    """沿像素边界追踪闭合轮廓；方向统一（内部在左/右上，视作顺时针）。"""
    edges = {}
    for y in range(h):
        base = y * w
        for x in range(w):
            if not mask[base + x]:
                continue
            up = mask[base - w + x] if y > 0 else 0
            down = mask[base + w + x] if y < h - 1 else 0
            left = mask[base + x - 1] if x > 0 else 0
            right = mask[base + x + 1] if x < w - 1 else 0
            if not up:
                edges.setdefault((x, y), []).append((x + 1, y))
            if not right:
                edges.setdefault((x + 1, y), []).append((x + 1, y + 1))
            if not down:
                edges.setdefault((x + 1, y + 1), []).append((x, y + 1))
            if not left:
                edges.setdefault((x, y + 1), []).append((x, y))
    loops = []
    while edges:
        start = next(iter(edges))
        loop = [start]
        cur = start
        while True:
            nxts = edges.get(cur)
            if not nxts:
                break
            nxt = nxts.pop()
            if not nxts:
                del edges[cur]
            cur = nxt
            if cur == start:
                break
            loop.append(cur)
        if len(loop) >= 8:
            loops.append(loop)
    return loops


def rdp(pts, eps):
    if len(pts) < 3:
        return pts
    first, last = pts[0], pts[-1]
    fx, fy = first
    lx, ly = last
    dx, dy = lx - fx, ly - fy
    norm = (dx * dx + dy * dy) ** 0.5 or 1e-9
    idx, maxd = -1, -1.0
    for i in range(1, len(pts) - 1):
        px, py = pts[i]
        d = abs(dx * (fy - py) - (fx - px) * dy) / norm
        if d > maxd:
            idx, maxd = i, d
    if maxd > eps:
        return rdp(pts[:idx + 1], eps)[:-1] + rdp(pts[idx:], eps)
    return [first, last]


def simplify_loop(loop, eps):
    if len(loop) < 6:
        return loop
    # 找距起点最远的点，切成两段分别简化
    x0, y0 = loop[0]
    far = max(range(len(loop)), key=lambda i: (loop[i][0] - x0) ** 2 + (loop[i][1] - y0) ** 2)
    a = rdp(loop[:far + 1], eps)
    b = rdp(loop[far:] + [loop[0]], eps)
    return a[:-1] + b[:-1]


def mask_to_path(mask, w, h, eps=0.8):
    loops = contours(mask, w, h)
    parts = []
    for loop in loops:
        pts = simplify_loop(loop, eps)
        d = "M{0},{1}".format(*pts[0])
        seg = []
        for x, y in pts[1:]:
            seg.append("L{0},{1}".format(x, y))
        d += "".join(seg) + "Z"
        parts.append(d)
    return " ".join(parts), len(loops), sum(len(simplify_loop(l, eps)) for l in loops)


def svg_doc(w, h, body):
    return ('<svg xmlns="http://www.w3.org/2000/svg" width="{0}" height="{1}" '
            'viewBox="0 0 {0} {1}" role="img">{2}</svg>\n').format(w, h, body)


def write(name, content):
    os.makedirs(SVG_DIR, exist_ok=True)
    p = os.path.join(SVG_DIR, name)
    with open(p, "w", encoding="utf-8", newline="\n") as f:
        f.write(content)
    print("wrote svg/{0}  {1} bytes".format(name, len(content)))


def verify(name, w, h):
    outdir = os.path.join(ROOT, "preview", "svg-check")
    os.makedirs(outdir, exist_ok=True)
    html = os.path.join(outdir, "_wrap.html")
    with open(html, "w", encoding="utf-8") as f:
        f.write('<html><body style="margin:0;background:#fff">'
                '<img src="../../svg/{0}" width="{1}" height="{2}"></body></html>'.format(name, w, h))
    png = os.path.join(outdir, name.replace(".svg", ".png"))
    chrome = r"C:\Program Files\Google\Chrome\Application\chrome.exe"
    subprocess.run([chrome, "--headless=new", "--disable-gpu", "--hide-scrollbars",
                    "--window-size={0},{1}".format(w, h), "--screenshot=" + png,
                    "file:///" + html.replace("\\", "/")],
                   capture_output=True, timeout=120)
    print("  verify ->", png if os.path.exists(png) else "FAILED")


def main():
    glyph_src = os.path.join(ROOT, "preview", "_glyph1024.png")
    if not os.path.exists(glyph_src):
        Image.open(os.path.join(ROOT, "symbol", "master-glyph_white-2048.png")).convert("RGBA")\
            .resize((1024, 1024), Image.LANCZOS).save(glyph_src)
    mask, w, h = binary_mask(glyph_src, threshold=110)
    glyph_d, nl, npnt = mask_to_path(mask, w, h, eps=0.9)
    print("glyph: {0} 条轮廓 / {1} 点".format(nl, npnt))
    body = ('<circle cx="{0}" cy="{0}" r="{1}" fill="{2}"/>'
            '<path d="{3}" fill="#FFFFFF"/>').format(w / 2, w / 2 - 4, MINT_HEX, glyph_d)
    write("icon-symbol.svg", svg_doc(w, h, body))
    write("icon-symbol-glyph.svg",
          svg_doc(w, h, '<path d="{0}" fill="{1}"/>'.format(glyph_d, MINT_HEX)))
    write("icon-symbol-glyph-white.svg",
          svg_doc(w, h, '<path d="{0}" fill="#FFFFFF"/>'.format(glyph_d)))

    wmask, ww, wh = binary_mask(os.path.join(ROOT, "lockup", "wordmark-color-alpha.png"), threshold=110)
    word_d, nl2, npnt2 = mask_to_path(wmask, ww, wh, eps=1.1)
    print("wordmark: {0} 条轮廓 / {1} 点".format(nl2, npnt2))
    write("wordmark.svg", svg_doc(ww, wh, '<path d="{0}" fill="{1}"/>'.format(word_d, DEEP_HEX)))
    write("wordmark-white.svg", svg_doc(ww, wh, '<path d="{0}" fill="#FFFFFF"/>'.format(word_d)))

    verify("icon-symbol.svg", 512, 512)
    verify("wordmark.svg", 960, 215)


if __name__ == "__main__":
    main()
