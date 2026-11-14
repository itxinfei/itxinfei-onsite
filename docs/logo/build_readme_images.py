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
print("共 {0} 张".format(len(ITEMS)))
