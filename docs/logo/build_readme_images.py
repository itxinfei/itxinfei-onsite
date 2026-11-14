# -*- coding: utf-8 -*-
"""生成根 README 专用展示图：从各资产目录取源，统一落到「README配图/」，按展示宽度 2× 输出。"""
import os
from PIL import Image

ROOT = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(ROOT, "README配图")

# (源相对路径, 输出文件名, 目标宽度)
ITEMS = [
    ("网页/logo-banner-1200x400.png", "品牌横幅.png", 1200),
    ("图形标/master-flat-2048.png", "母版-满版方.png", 160),
    ("图形标/master-disc_mint-2048.png", "母版-薄荷盘.png", 160),
    ("图形标/master-disc_white-2048.png", "母版-白盘.png", 160),
    ("网页/logo-horizontal-color-560.png", "组合标-横版彩色.png", 400),
    ("网页/logo-horizontal-white-560.png", "组合标-横版反白.png", 400),
    ("电脑端/logo-horizontal-light-240.png", "组合标-PC浅色.png", 320),
    ("图形标/symbol-alpha-disc-mint-1024.png", "图形标-薄荷盘白负形.png", 120),
    ("图形标/symbol-alpha-disc-white-1024.png", "图形标-白盘薄荷负形.png", 120),
    ("图形标/symbol-alpha-glyph-mint-1024.png", "图形标-薄荷负形.png", 120),
    ("图形标/symbol-alpha-glyph-white-1024.png", "图形标-白负形.png", 120),
    ("图形标/symbol-flat-square-mint-1024.png", "图形标-满版方.png", 120),
    ("应用图标/苹果/app-icon-180.png", "图标-iOS.png", 120),
    ("应用图标/安卓/app-icon-192.png", "图标-安卓.png", 120),
    ("内容位/level-badge-tier-4.png", "徽标-阶梯金牌.png", 100),
    ("网页/favicon-16.png", "小图标-16.png", 16),
    ("网页/favicon-32.png", "小图标-32.png", 32),
    ("网页/favicon-48.png", "小图标-48.png", 48),
    ("实物物料/badge-id-card.png", "物料-工牌示意.png", 260),
    ("实物物料/apron-service.png", "物料-围裙示意.png", 180),
]

os.makedirs(OUT, exist_ok=True)
for rel, name, w in ITEMS:
    src = os.path.join(ROOT, rel.replace("/", os.sep))
    im = Image.open(src)
    if im.width > w:
        h = int(round(im.height * w / im.width))
        im = im.resize((w, h), Image.LANCZOS)
    im.save(os.path.join(OUT, name))
    print("{0} <- {1}  {2}x{3}".format(name, rel, im.width, im.height))

# 色卡：README 里用来展示三色，比 HTML bgcolor 稳妥（渲染端不会吞掉颜色）
from PIL import ImageDraw, ImageFont

SWATCH = [
    ("色卡-品牌主色.png", (39, 196, 117), "品牌主色", "#27C475", (8, 75, 57), None),
    ("色卡-字标深墨绿.png", (8, 75, 57), "字标深墨绿", "#084B39", (255, 255, 255), None),
    ("色卡-负形白.png", (255, 255, 255), "负形白", "#FFFFFF", (8, 75, 57), (222, 232, 228)),
]
FONT_PATHS = [r"C:\Windows\Fonts\msyhbd.ttc", r"C:\Windows\Fonts\msyh.ttc", r"C:\Windows\Fonts\simhei.ttf"]


def load_font(size):
    for fp in FONT_PATHS:
        if os.path.exists(fp):
            try:
                return ImageFont.truetype(fp, size)
            except OSError:
                continue
    return ImageFont.load_default()


W, H = 480, 240
for name, rgb, label, hexv, fg, border in SWATCH:
    im = Image.new("RGB", (W, H), rgb)
    d = ImageDraw.Draw(im)
    if border:
        d.rectangle([0, 0, W - 1, H - 1], outline=border, width=2)
    f1, f2 = load_font(52), load_font(32)
    for text, font, dy in ((label, f1, -26), (hexv, f2, 44)):
        bb = d.textbbox((0, 0), text, font=font)
        d.text(((W - (bb[2] - bb[0])) // 2, H // 2 + dy - (bb[3] - bb[1]) // 2), text, font=font, fill=fg)
    im.save(os.path.join(OUT, name))
    print("{0} 色卡".format(name))

print("共 {0} 张".format(len(ITEMS) + len(SWATCH)))

# 白色系资产在白底页面上看不见，另出一版铺深墨绿底的预览
DARK_TILES = [
    ("母版-白盘.png", "母版-白盘（深底）.png", 160, 200),
    ("组合标-横版反白.png", "组合标-横版反白（深底）.png", 400, 440),
    ("图形标-白盘薄荷负形.png", "图形标-白盘薄荷负形（深底）.png", 120, 160),
    ("图形标-白负形.png", "图形标-白负形（深底）.png", 120, 160),
]
DEEP = (8, 75, 57)
for src_name, out_name, w, canvas in DARK_TILES:
    src = Image.open(os.path.join(OUT, src_name)).convert("RGBA")
    if src.width > w:
        h = int(round(src.height * w / src.width))
        src = src.resize((w, h), Image.LANCZOS)
    cw = canvas
    ch = max(1, src.height + 2 * (canvas - src.width) // 2) if src.width < canvas else src.height + 40
    tile = Image.new("RGBA", (cw, ch), DEEP + (255,))
    tile.alpha_composite(src, ((cw - src.width) // 2, (ch - src.height) // 2))
    tile.convert("RGB").save(os.path.join(OUT, out_name))
    print("{0} 深底预览 {1}x{2}".format(out_name, cw, ch))
