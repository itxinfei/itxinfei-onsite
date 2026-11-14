# -*- version: 2 -*-
"""第五阶段（续）：按绘制坐标直接生成 UI 图标 SVG（TabBar / 徽标 / marker）。

这些图形本来就是几何图形，直接写成 SVG 路径比"描位图"更干净，
坐标与 build_ui.py 中的 PIL 绘制一一对应。
"""
import math
import os

ROOT = os.path.dirname(os.path.abspath(__file__))
SVG_DIR = os.path.join(ROOT, "矢量源")
MINT = "#2BD79B"
DEEP = "#084B39"
WHITE = "#FFFFFF"
OFF = "#8A8A8A"
ON = "#0C6B50"
ASH = "#9AA0A6"
GOLD_TOP = "#F2D27A"
GOLD_BOTTOM = "#B8860B"


def doc(w, h, body):
    return ('<svg xmlns="http://www.w3.org/2000/svg" width="{0}" height="{1}" '
            'viewBox="0 0 {0} {1}">{2}</svg>\n').format(w, h, body)


def write(name, content):
    os.makedirs(SVG_DIR, exist_ok=True)
    with open(os.path.join(SVG_DIR, name), "w", encoding="utf-8", newline="\n") as f:
        f.write(content)
    print("wrote 矢量源/" + name)


def stroke(color, width=6):
    return ('fill="none" stroke="{0}" stroke-width="{1}" stroke-linecap="round" '
            'stroke-linejoin="round"').format(color, width)


def star_path(cx, cy, r):
    pts = []
    for i in range(10):
        ang = -math.pi / 2 + i * math.pi / 5
        rr = r if i % 2 == 0 else r * 0.42
        pts.append("{0:.2f},{1:.2f}".format(cx + rr * math.cos(ang), cy + rr * math.sin(ang)))
    return "M" + " L".join(pts) + " Z"


def heart_path(cx, cy, r):
    # 两个圆 + 一个下尖三角，用 polygon 近似（与 PIL 版同构）
    return ("M{0:.2f},{1:.2f} L{2:.2f},{3:.2f} L{4:.2f},{5:.2f} Z").format(
        cx - r * 0.98, cy - r * 0.18, cx + r * 0.98, cy - r * 0.18, cx, cy + r * 1.15)


def tabbar():
    icons = {
        "home": '<polyline points="26,84 81,32 136,84" {0}/>'
                '<path d="M44,80 V136 H118 V80" {0}/>',
        "order": '<rect x="46" y="36" width="70" height="104" rx="12" {0}/>'
                 '<rect x="64" y="24" width="34" height="22" rx="6" {0}/>'
                 '<path d="M63,66 H99 M63,88 H96 M63,110 H91" stroke="#{1}" stroke-width="5" '
                 'stroke-linecap="round" fill="none"/>',
        "message": '<rect x="30" y="34" width="102" height="78" rx="20" {0}/>'
                   '<path d="M48,110 L48,140 L80,110 Z" fill="{2}"/>'
                   '<circle cx="57" cy="74" r="7" fill="{2}"/><circle cx="81" cy="74" r="7" fill="{2}"/>'
                   '<circle cx="105" cy="74" r="7" fill="{2}"/>',
        "profile": '<circle cx="81" cy="52" r="16" {0}/>'
                   '<path d="M44,128 A37,37 0 0 1 118,128" {0}/>'
                   '<path d="M44,128 V140 M118,128 V140" {0}/>',
        "about": '<circle cx="81" cy="81" r="50" {0}/>'
                 '<circle cx="81" cy="55" r="7" fill="{2}"/>'
                 '<path d="M81,72 V108" {0}/>',
    }
    for name, tpl in icons.items():
        for state, color in (("", OFF), ("-active", ON)):
            c = color
            body = tpl.format(stroke(c), c.lstrip("#"), c)
            write("tab-{0}{1}.svg".format(name, state), doc(162, 162, body))


def badges():
    GOLD = ('<defs><linearGradient id="g" x1="0" y1="0" x2="0" y2="1">'
            '<stop offset="0" stop-color="{0}"/><stop offset="1" stop-color="{1}"/>'
            '</linearGradient></defs>').format(GOLD_TOP, GOLD_BOTTOM)
    for level in (1, 2, 3, 4):
        r = 11 if level == 1 else (9 if level == 2 else 8)
        stars = []
        if level == 1:
            stars.append(star_path(48, 48, r))
        elif level == 2:
            stars += [star_path(36, 48, r), star_path(60, 48, r)]
        elif level == 3:
            stars += [star_path(48, 36, r), star_path(36, 58, r), star_path(60, 58, r)]
        else:
            for cy in (36, 60):
                for cx in (36, 60):
                    stars.append(star_path(cx, cy, r))
        star_d = " ".join(stars)

        def ring(fill):
            return ('<circle cx="48" cy="48" r="48" fill="{0}"/>'
                    '<circle cx="48" cy="48" r="33.5" fill="{1}"/>').format(fill, WHITE)

        write("level-badge-{0}.svg".format(level),
              doc(96, 96, ring(MINT) + '<path d="{0}" fill="{1}"/>'.format(star_d, MINT)))
        step = {1: ASH, 2: MINT, 3: DEEP}.get(level, "url(#g)")
        write("level-badge-tier-{0}.svg".format(level),
              doc(96, 96, GOLD + ring(step) + '<path d="{0}" fill="{1}"/>'.format(star_d, step)))
        write("level-badge-gold-{0}.svg".format(level),
              doc(96, 96, GOLD + ring("url(#g)") + '<path d="{0}" fill="url(#g)"/>'.format(star_d)))


def markers():
    # 心形由两个圆 + 一个下尖三角组成（与 PIL 绘制同构）
    for name, fill in (("default", MINT), ("active", DEEP)):
        body = ('<path d="M2,32 A30,30 0 1 1 62,32 L32,78 L2,32 Z" fill="{0}"/>'
                '<circle cx="32" cy="32" r="15" fill="{1}"/>'
                '<circle cx="28.5" cy="25.5" r="3.5" fill="{0}"/>'
                '<circle cx="35.5" cy="25.5" r="3.5" fill="{0}"/>'
                '<path d="M24.86,27.74 L39.14,27.74 L32,36.05 Z" fill="{0}"/>').format(fill, WHITE)
        write("marker-{0}.svg".format(name), doc(64, 80, body))


if __name__ == "__main__":
    tabbar()
    badges()
    markers()
