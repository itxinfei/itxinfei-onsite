# -*- coding: utf-8 -*-
"""第三阶段：UI 用图标位（TabBar 五套 ×2 态、默认头像、空状态插画、等级徽标、地图 marker）。

说明：这一批是"界面位"而非 logo，按功能图标规范绘制（线宽统一、无渐变、无阴影），
与品牌标严格区分；后续设计换稿时直接按同名路径覆盖即可。
"""
import os
import math
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.abspath(__file__))

MINT = (43, 215, 155)
DEEP = (8, 75, 57)
WHITE = (255, 255, 255)
GREY_OFF = (138, 138, 138)
GREY_ON = (12, 107, 80)      # #0C6B50：压在 #2BD79B 上仍有 3.0:1，白底 6.8:1
GREY_ASH = (154, 160, 166)   # #9AA0A6 徽标一档（新人）
GOLD_TOP = (242, 210, 122)   # #F2D27A
GOLD_BOTTOM = (184, 134, 11) # #B8860B
LINE = (176, 186, 182)

TB = 162          # 绘制分辨率，最终 81
STROKE = 6


def new(size, color=(0, 0, 0, 0)):
    return Image.new("RGBA", size, color)


def poly_line(d, pts, fill, width=STROKE, joint="curve"):
    d.line(pts, fill=fill, width=width, joint=joint)


def draw_home(d, col):
    poly_line(d, [(26, 84), (81, 32), (136, 84)], col)
    poly_line(d, [(44, 80), (44, 136), (118, 136), (118, 80)], col)


def draw_order(d, col):
    d.rounded_rectangle([46, 36, 116, 140], radius=12, outline=col, width=STROKE)
    d.rounded_rectangle([64, 24, 98, 46], radius=6, outline=col, width=STROKE)
    for y in (66, 88, 110):
        d.line([63, y, 99, y], fill=col, width=STROKE - 1)


def draw_message(d, col):
    d.rounded_rectangle([30, 34, 132, 112], radius=20, outline=col, width=STROKE)
    d.polygon([(48, 110), (48, 140), (80, 110)], fill=col)
    for x in (57, 81, 105):
        d.ellipse([x - 7, 67, x + 7, 81], fill=col)


def draw_profile(d, col):
    d.ellipse([59, 30, 103, 74], outline=col, width=STROKE)
    d.arc([40, 88, 122, 170], start=180, end=360, fill=col, width=STROKE)
    d.line([40, 112, 40, 140], fill=col, width=STROKE)
    d.line([122, 112, 122, 140], fill=col, width=STROKE)


def draw_about(d, col):
    d.ellipse([31, 31, 131, 131], outline=col, width=STROKE)
    d.ellipse([74, 48, 88, 62], fill=col)
    d.line([81, 76, 81, 112], fill=col, width=STROKE)


TABS = [("home", draw_home), ("order", draw_order), ("message", draw_message),
        ("profile", draw_profile), ("about", draw_about)]

os.makedirs(os.path.join(ROOT, "tabbar"), exist_ok=True)
for name, fn in TABS:
    for state, col in (("", GREY_OFF), ("-active", GREY_ON)):
        im = new((TB, TB))
        fn(ImageDraw.Draw(im), col + (255,))
        im.resize((81, 81), Image.LANCZOS).save(
            os.path.join(ROOT, "tabbar", "tab-{0}{1}.png".format(name, state)))
print("tabbar:", len(TABS) * 2)

os.makedirs(os.path.join(ROOT, "content"), exist_ok=True)


def star(d, cx, cy, r, fill):
    pts = []
    for i in range(10):
        ang = -math.pi / 2 + i * math.pi / 5
        rr = r if i % 2 == 0 else r * 0.42
        pts.append((cx + rr * math.cos(ang), cy + rr * math.sin(ang)))
    d.polygon(pts, fill=fill)


def heart(d, cx, cy, r, fill):
    d.ellipse([cx - r, cy - r, cx, cy], fill=fill)
    d.ellipse([cx, cy - r, cx + r, cy], fill=fill)
    d.polygon([(cx - r * 0.98, cy - r * 0.18), (cx + r * 0.98, cy - r * 0.18),
               (cx, cy + r * 1.15)], fill=fill)


# 默认头像（平台统一灰色剪影，30 §9）
av = new((200, 200))
d = ImageDraw.Draw(av)
d.ellipse([0, 0, 199, 199], fill=(233, 236, 235, 255))
d.ellipse([80, 44, 120, 84], fill=(169, 176, 173, 255))
d.ellipse([52, 96, 148, 220], fill=(169, 176, 173, 255))
mask = new((200, 200))
ImageDraw.Draw(mask).ellipse([0, 0, 199, 199], fill=(255, 255, 255, 255))
av.putalpha(mask.getchannel("A"))
av.save(os.path.join(ROOT, "content", "default-avatar-200.png"))
for s in (120, 80):
    av.resize((s, s), Image.LANCZOS).save(
        os.path.join(ROOT, "content", "default-avatar-{0}.png".format(s)))
print("default avatar done")

W, H = 600, 400


def empty_canvas():
    im = new((W, H))
    return im, ImageDraw.Draw(im)


# 1 订单空态
im, d = empty_canvas()
d.rounded_rectangle([210, 110, 390, 330], radius=18, outline=LINE + (255,), width=5)
d.rounded_rectangle([258, 88, 342, 132], radius=8, outline=LINE + (255,), width=5)
for i, y in enumerate((168, 210, 252)):
    d.line([250, y, 350 - i * 28, y], fill=(206, 214, 210, 255), width=4)
d.ellipse([336, 300, 372, 336], fill=MINT + (255,))
im.save(os.path.join(ROOT, "content", "empty-order.png"))

# 2 地址空态
im, d = empty_canvas()
d.ellipse([248, 96, 352, 200], outline=LINE + (255,), width=5)
d.polygon([(300, 236), (268, 190), (332, 190)], outline=LINE + (255,))
d.line([268, 190, 300, 236], fill=LINE + (255,), width=5)
d.line([332, 190, 300, 236], fill=LINE + (255,), width=5)
d.ellipse([286, 134, 314, 162], fill=MINT + (255,))
for x in range(180, 430, 34):
    d.line([x, 300, x + 16, 300], fill=(206, 214, 210, 255), width=4)
im.save(os.path.join(ROOT, "content", "empty-address.png"))

# 3 消息空态
im, d = empty_canvas()
d.rounded_rectangle([176, 110, 424, 286], radius=26, outline=LINE + (255,), width=5)
d.polygon([(214, 284), (214, 330), (262, 284)], outline=None, fill=None)
d.line([214, 286, 214, 330], fill=LINE + (255,), width=5)
d.line([214, 330, 262, 286], fill=LINE + (255,), width=5)
for x in (252, 300, 348):
    d.ellipse([x - 9, 189, x + 9, 207], fill=(206, 214, 210, 255))
heart(d, 372, 330, 22, MINT + (255,))
im.save(os.path.join(ROOT, "content", "empty-message.png"))

# 4 搜索空态
im, d = empty_canvas()
d.ellipse([214, 96, 342, 224], outline=LINE + (255,), width=5)
d.line([330, 212, 392, 274], fill=LINE + (255,), width=6)
d.line([238, 300, 300, 300], fill=(206, 214, 210, 255), width=4)
d.line([318, 300, 380, 300], fill=(206, 214, 210, 255), width=4)
im.save(os.path.join(ROOT, "content", "empty-search.png"))

# 5 网络异常
im, d = empty_canvas()
d.arc([196, 150, 404, 300], start=200, end=340, fill=LINE + (255,), width=5)
d.arc([232, 186, 368, 292], start=205, end=335, fill=(206, 214, 210, 255), width=5)
d.line([210, 120, 396, 306], fill=(255, 112, 67, 255), width=6)
im.save(os.path.join(ROOT, "content", "empty-network.png"))

# 6 通用空态
im, d = empty_canvas()
d.rounded_rectangle([196, 116, 404, 316], radius=16, outline=LINE + (255,), width=5)
d.line([196, 168, 404, 168], fill=(206, 214, 210, 255), width=4)
for y in (208, 240, 272):
    d.line([236, y, 330, y], fill=(206, 214, 210, 255), width=4)
star(d, 360, 250, 18, MINT + (255,))
im.save(os.path.join(ROOT, "content", "empty-generic.png"))
print("empty states done")

# 等级徽标 1-4：薄荷环 + 白心 + 星数（星数=等级，避免用数字字体）
for level in (1, 2, 3, 4):
    badge = new((96, 96))
    d = ImageDraw.Draw(badge)
    d.ellipse([0, 0, 95, 95], fill=MINT + (255,))
    d.ellipse([14, 14, 81, 81], fill=WHITE + (255,))
    r = 11 if level == 1 else (9 if level == 2 else 8)
    if level == 1:
        star(d, 48, 48, r, MINT + (255,))
    elif level == 2:
        star(d, 36, 48, r, MINT + (255,))
        star(d, 60, 48, r, MINT + (255,))
    elif level == 3:
        star(d, 48, 36, r, MINT + (255,))
        star(d, 36, 58, r, MINT + (255,))
        star(d, 60, 58, r, MINT + (255,))
    else:
        for cy in (36, 60):
            for cx in (36, 60):
                star(d, cx, cy, r, MINT + (255,))
    badge.save(os.path.join(ROOT, "content", "level-badge-{0}.png".format(level)))
print("badges done")


# --- v1.2 追加：高级感配色（拍板"可加土豪金"） ---
def gradient(size, top, bottom):
    g = new((size, size))
    px = g.load()
    for y in range(size):
        t = y / (size - 1)
        c = tuple(int(top[i] + (bottom[i] - top[i]) * t) for i in range(3))
        for x in range(size):
            px[x, y] = c + (255,)
    return g


def star_mask(level):
    m = Image.new("L", (96, 96), 0)
    d = ImageDraw.Draw(m)
    r = 11 if level == 1 else (9 if level == 2 else 8)
    pts = [(48, 48)] if level == 1 else (
        [(36, 48), (60, 48)] if level == 2 else
        ([(48, 36), (36, 58), (60, 58)] if level == 3 else [(36, 36), (60, 36), (36, 60), (60, 60)]))
    for cx, cy in pts:
        s = star_polygon(cx, cy, r)
        d.polygon(s, fill=255)
    return m


def star_polygon(cx, cy, r):
    pts = []
    for i in range(10):
        ang = -math.pi / 2 + i * math.pi / 5
        rr = r if i % 2 == 0 else r * 0.45
        pts.append((cx + rr * math.cos(ang), cy + rr * math.sin(ang)))
    return pts


def ring_mask():
    m = Image.new("L", (96, 96), 0)
    d = ImageDraw.Draw(m)
    d.ellipse([0, 0, 95, 95], fill=255)
    d.ellipse([14, 14, 81, 81], fill=0)
    return m


def compose_badge(level, ring_src, star_src):
    out = new((96, 96))
    out.paste(ring_src, (0, 0), ring_mask())
    ImageDraw.Draw(out).ellipse([14, 14, 81, 81], fill=WHITE + (255,))
    out.paste(star_src, (0, 0), star_mask(level))
    return out


GOLD = gradient(96, GOLD_TOP, GOLD_BOTTOM)
for level in (1, 2, 3, 4):
    # 阶梯版：灰 → 薄荷 → 深墨绿 → 金（越高级越沉，不引入第四色系）
    step = {1: GREY_ASH, 2: MINT, 3: DEEP}.get(level)
    ring_src = new((96, 96), step + (255,)) if step else GOLD
    star_src = ring_src
    compose_badge(level, ring_src, star_src).save(
        os.path.join(ROOT, "content", "level-badge-tier-{0}.png".format(level)))
    # 全金版：统一土豪金，用于金牌技师/年度荣誉等需要"贵气"的场合
    compose_badge(level, GOLD, GOLD).save(
        os.path.join(ROOT, "content", "level-badge-gold-{0}.png".format(level)))
print("premium badges done")

# 地图 marker：常规 + 选中
for name, fill in (("default", MINT), ("active", DEEP)):
    mk = new((64, 80))
    d = ImageDraw.Draw(mk)
    d.ellipse([2, 2, 62, 62], fill=fill + (255,))
    d.polygon([(18, 50), (32, 78), (46, 50)], fill=fill + (255,))
    d.ellipse([17, 17, 47, 47], fill=WHITE + (255,))
    heart(d, 32, 29, 7, fill + (255,))
    mk.save(os.path.join(ROOT, "content", "marker-{0}-64.png".format(name)))
    mk.resize((32, 40), Image.LANCZOS).save(
        os.path.join(ROOT, "content", "marker-{0}-32.png".format(name)))
print("markers done")
