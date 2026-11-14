# -*- coding: utf-8 -*-
"""第一阶段：从母版重建图形标（几何圆盘 + 母版负形），产出全部品牌图标位。

原则：
- 颜色一律用规范值（#27C475 / #084B39 / #FFFFFF），不保留 JPEG 噪点；
- 圆盘边缘由几何重建，负形取自母版像素的双线性重采样，不重画、不改形；
- 每张输出都显式声明是否带 Alpha，与各平台校验口径一致。
"""
from PIL import Image, ImageDraw
import math
import os

ROOT = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(ROOT, "旧版图标", "icon-symbol-color.png")

MINT = (39, 196, 117)   # #27C475 真机主绿（09 v1.15）
DEEP = (8, 75, 57)      # #084B39
WHITE = (255, 255, 255)
GREY = (140, 140, 140)

CX, CY = 1024.0, 1031.0
R = 433.0               # 重建盘半径（实测 435.5，内缩 2.5 避开原始抗锯齿边）
EDGE_GUARD = 6.0
PAD = 6
SIDE = int(math.ceil(R * 2)) + PAD * 2
MASTER = 2048


def clamp(v, lo=0.0, hi=1.0):
    return lo if v < lo else hi if v > hi else v


def lerp(a, b, t):
    return a + (b - a) * t


def build_masks():
    src = Image.open(SRC).convert("RGB")
    px = src.load()
    samples = []
    for dy in (-320, -260, 260, 320):
        for dx in (-400, -340, 340, 400):
            p = px[int(CX + dx), int(CY + dy)]
            if p[0] < 160 and p[1] > 150:
                samples.append(p)
    mr = sum(s[0] for s in samples) / len(samples)
    mg = sum(s[1] for s in samples) / len(samples)
    mb = sum(s[2] for s in samples) / len(samples)

    disc = [0.0] * (SIDE * SIDE)
    glyph = [0.0] * (SIDE * SIDE)
    ox = CX - SIDE / 2.0
    oy = CY - SIDE / 2.0
    for y in range(SIDE):
        gy = oy + y + 0.5
        for x in range(SIDE):
            gx = ox + x + 0.5
            dist = math.hypot(gx - CX, gy - CY)
            a = clamp(R + 0.5 - dist, 0.0, 1.0)
            disc[y * SIDE + x] = a
            if a <= 0.0 or dist > R - EDGE_GUARD:
                continue
            r, g, b = px[int(min(max(gx, 0), src.width - 1)), int(min(max(gy, 0), src.height - 1))]
            d_white = math.sqrt((r - 255) ** 2 + (g - 255) ** 2 + (b - 255) ** 2)
            d_mint = math.sqrt((r - mr) ** 2 + (g - mg) ** 2 + (b - mb) ** 2)
            cov = d_mint / (d_mint + d_white + 1e-6)
            glyph[y * SIDE + x] = clamp((cov - 0.15) / 0.70, 0.0, 1.0)
    return disc, glyph


DISC, GLYPH = build_masks()


def sample_glyph(mx, my):
    """双线性采样负形覆盖率。"""
    if mx < 0 or my < 0 or mx >= SIDE - 1 or my >= SIDE - 1:
        return 0.0
    x0 = int(mx); y0 = int(my)
    fx = mx - x0; fy = my - y0
    i00 = y0 * SIDE + x0
    return (GLYPH[i00] * (1 - fx) * (1 - fy)
            + GLYPH[i00 + 1] * fx * (1 - fy)
            + GLYPH[i00 + SIDE] * (1 - fx) * fy
            + GLYPH[i00 + SIDE + 1] * fx * fy)


def render_master(disc_scale=1.0):
    """一次遍历产出 5 个 2048 母版：透明盘/白盘/薄荷负形/白色负形/满版方。"""
    kinds = ["disc_mint", "disc_white", "glyph_mint", "glyph_white", "flat"]
    imgs = {k: Image.new("RGBA", (MASTER, MASTER), (0, 0, 0, 0)) for k in kinds}
    pxs = {k: imgs[k].load() for k in kinds}
    for y in range(MASTER):
        for x in range(MASTER):
            gx = (x + 0.5 - MASTER / 2.0) / disc_scale + MASTER / 2.0
            gy = (y + 0.5 - MASTER / 2.0) / disc_scale + MASTER / 2.0
            mx = gx - (MASTER / 2.0 - SIDE / 2.0)
            my = gy - (MASTER / 2.0 - SIDE / 2.0)
            dpx = 1.0 / disc_scale
            a = 0.0
            g = 0.0
            if 0 <= mx < SIDE and 0 <= my < SIDE:
                idx = int(my) * SIDE + int(mx)
                a_raw = DISC[idx]
                a = clamp(a_raw * 1.0, 0.0, 1.0)
                if a > 0:
                    g = sample_glyph(mx, my)
            # 盘外/盘内统一按"盘色-负形色"插值，保证缩小时无色边
            disc_col = (int(lerp(MINT[0], WHITE[0], g)),
                        int(lerp(MINT[1], WHITE[1], g)),
                        int(lerp(MINT[2], WHITE[2], g)))
            white_col = (int(lerp(WHITE[0], MINT[0], g)),
                         int(lerp(WHITE[1], MINT[1], g)),
                         int(lerp(WHITE[2], MINT[2], g)))
            pxs["disc_mint"][x, y] = disc_col + (int(a * 255),)
            pxs["disc_white"][x, y] = white_col + (int(a * 255),)
            pxs["glyph_mint"][x, y] = MINT + (int(a * g * 255),)
            pxs["glyph_white"][x, y] = WHITE + (int(a * g * 255),)
            # 满版：盘外补薄荷底
            if a >= 1.0:
                pxs["flat"][x, y] = white_col + (255,)
            else:
                blend = lambda c: int(lerp(MINT[c], white_col[c], a))
                pxs["flat"][x, y] = (blend(0), blend(1), blend(2), 255)
    return imgs


print("rendering masters ...")
MASTERS = render_master(disc_scale=1.0)
os.makedirs(os.path.join(ROOT, "图形标"), exist_ok=True)
for k, im in MASTERS.items():
    im.save(os.path.join(ROOT, "图形标", "master-{0}-2048.png".format(k)))
print("masters done")


def resize(im, size):
    """两级 LANCZOS，避免 128 倍单步缩放产生振铃。"""
    if size >= 1024:
        return im.resize((size, size), Image.LANCZOS)
    mid = 512 if size < 256 else 1024
    return im.resize((mid, mid), Image.LANCZOS).resize((size, size), Image.LANCZOS)


def opaque(im):
    """压平到不透明：Alpha 合成到自身底色（用于 iOS / 商店）。"""
    bg = Image.new("RGB", im.size, MINT)
    bg.paste(im, (0, 0), im)
    return bg


def rounded_icon(size, radius_ratio=0.225, content_scale=0.78):
    radius = int(round(size * radius_ratio))
    canvas = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(canvas)
    d.rounded_rectangle([0, 0, size - 1, size - 1], radius=radius, fill=MINT + (255,))
    content = resize(MASTERS["disc_white"], int(round(size * content_scale)))
    off = (size - content.width) // 2
    canvas.alpha_composite(content, (off, off))
    mask = Image.new("L", (size, size), 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, size - 1, size - 1], radius=radius, fill=255)
    canvas.putalpha(mask)
    return canvas


def flat_icon(size, disc_scale=0.80):
    """满版薄荷方 + 白盘 + 薄荷负形，盘径占画布 disc_scale。"""
    canvas = Image.new("RGB", (size, size), MINT)
    disc = resize(MASTERS["disc_white"], int(round(size * disc_scale)))
    off = (size - disc.width) // 2
    canvas.paste(disc, (off, off), disc)
    return canvas


def disc_only(size, kind="disc_mint"):
    """透明盘（由 2048 母版重采样）。"""
    return resize(MASTERS[kind], size)


def small_mark(size, boost=0.30, span=0.40):
    """≤32px 的"光学小尺寸"档：在目标分辨率直接算覆盖率，并做负形对比增强，
    避免细线（屋顶弧、底部承接弧）在缩小时糊成一团。"""
    out = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    px = out.load()
    scale = float(size) / (2 * R)
    half = size / 2.0
    for y in range(size):
        for x in range(size):
            dx = (x + 0.5 - half) / scale
            dy = (y + 0.5 - half) / scale
            dist = math.hypot(dx, dy)
            a = clamp(R + 0.5 / scale - dist, 0.0, 1.0)
            mx = dx + SIDE / 2.0
            my = dy + SIDE / 2.0
            g = sample_glyph(mx, my) if dist <= R - EDGE_GUARD else 0.0
            if g > 0.0:
                g = clamp((g - boost) / span, 0.0, 1.0)
            px[x, y] = (int(lerp(MINT[0], WHITE[0], g)),
                        int(lerp(MINT[1], WHITE[1], g)),
                        int(lerp(MINT[2], WHITE[2], g)),
                        int(a * 255))
    return out


APP_IOS = [1024, 180, 167, 152, 120, 87, 80, 76, 60, 58, 40, 29, 20]
APP_AND = [192, 144, 96, 72, 48]
WEB = [256, 128, 96, 64, 48]
WEB_SMALL = [32, 24, 16]


def build_all():
    for sub in ("应用图标/苹果", "应用图标/安卓", "应用图标/自适应", "应用图标/商店", "应用图标/启动图",
                "网页", "小程序", "电脑端", "内容位", "标签栏"):
        os.makedirs(os.path.join(ROOT, sub), exist_ok=True)

    # iOS：满版、直角、无 Alpha（iOS 自行切圆角，不可预切）
    for s in APP_IOS:
        flat_icon(s, disc_scale=0.84).save(
            os.path.join(ROOT, "应用图标", "苹果", "app-icon-{0}.png".format(s)))
    print("ios icons:", len(APP_IOS))

    # Android 传统图标：圆角方 + 透明四角
    for s in APP_AND:
        rounded_icon(s).save(
            os.path.join(ROOT, "应用图标", "安卓", "app-icon-{0}.png".format(s)))
    print("android icons:", len(APP_AND))

    # 图形标目录圆角方三档（与安卓传统图标同构，白盘 78% 居中，四角透明）
    for s in (1024, 512, 216):
        rounded_icon(s).save(
            os.path.join(ROOT, "图形标", "app-icon-rounded-{0}.png".format(s)))
    print("rounded icons: 3")

    # Android 自适应：前景（白盘+薄荷负形，透明）+ 背景（纯薄荷）
    fg_size = 432
    fg = Image.new("RGBA", (fg_size, fg_size), (0, 0, 0, 0))
    core = resize(MASTERS["disc_white"], int(fg_size * 0.62))
    fg.alpha_composite(core, ((fg_size - core.width) // 2, (fg_size - core.height) // 2))
    fg.save(os.path.join(ROOT, "应用图标", "自适应", "app-icon-foreground-432.png"))
    Image.new("RGB", (fg_size, fg_size), MINT).save(
        os.path.join(ROOT, "应用图标", "自适应", "app-icon-background-432.png"))
    print("adaptive layers done")

    # 商店 / 鸿蒙
    for s in (1024, 512, 216, 180, 144):
        flat_icon(s, disc_scale=0.84).save(
            os.path.join(ROOT, "应用图标", "商店", "app-icon-store-{0}.png".format(s)))
    print("store icons done")

    # Web：透明盘 + 多尺寸 PNG
    for s in WEB:
        disc_only(s).save(os.path.join(ROOT, "网页", "favicon-{0}.png".format(s)))
    for s in WEB_SMALL:
        small_mark(s).save(os.path.join(ROOT, "网页", "favicon-{0}.png".format(s)))
    print("favicon pngs:", len(WEB) + len(WEB_SMALL))

    # favicon.ico：多尺寸打包（16/24/32/48/64）—— ICO 内嵌 PNG 帧
    ico = Image.open(os.path.join(ROOT, "网页", "favicon-64.png")).convert("RGBA")
    ico.save(os.path.join(ROOT, "网页", "favicon.ico"),
             sizes=[(16, 16), (24, 24), (32, 32), (48, 48), (64, 64)])
    print("favicon.ico done")

    # PWA：any（满版不透明）+ maskable（安全区）
    for s in (192, 512):
        flat_icon(s, disc_scale=0.84).save(
            os.path.join(ROOT, "网页", "pwa-{0}.png".format(s)))
    mask_src = Image.new("RGB", (512, 512), MINT)
    inner = resize(MASTERS["disc_white"], 318)
    mask_src.paste(inner, ((512 - 318) // 2, (512 - 318) // 2), inner)
    mask_src.save(os.path.join(ROOT, "网页", "pwa-maskable-512.png"))
    print("pwa done")

    # apple-touch-icon：不透明、不预切圆角
    flat_icon(180, disc_scale=0.86).save(
        os.path.join(ROOT, "网页", "apple-touch-icon-180.png"))
    print("apple touch icon done")


if __name__ == "__main__":
    build_all()
