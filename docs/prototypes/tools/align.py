#!/usr/bin/env python3
"""C 端静态原型 × 东郊真机截图 · 对齐测量工具（阶段 0）。

作用：把「凭肉眼觉得差」变成可复现的数字。
    1. 在系统临时目录生成原型页面的「干净副本」（隐藏评审导航条 / 模拟状态栏 / 动画），
       用无头 Chrome 按固定视口渲染；仓库内 HTML/CSS 一个字节都不改。
    2. 把 1080×2400 真机截图等比归一到 390 CSS px，裁掉系统状态栏与底部手势条，
       与渲染图放进同一坐标系。
    3. 输出并排图 / 叠加图、逐页区块边界 Δy 表，并把汇总写回
       reference/measurements.md 的 <!-- ALIGN REPORT START/END --> 区块。

用法：
    python docs/prototypes/tools/align.py
    python docs/prototypes/tools/align.py --page home
    python docs/prototypes/tools/align.py --out D:/tmp/align --overlay

依赖：Pillow、本机 Chrome 或 Edge。无其它第三方依赖。
"""

from __future__ import annotations

import argparse
import json
import re
import shutil
import subprocess
import tempfile
from pathlib import Path

from PIL import Image, ImageChops, ImageDraw, ImageStat

# ---------------------------------------------------------------- 常量与映射

PROTOTYPES = Path(__file__).resolve().parents[1]
REFERENCE = PROTOTYPES / "reference"
SCREENSHOTS = REFERENCE / "screenshots"
MEASUREMENTS = REFERENCE / "measurements.md"

PAGES = [
    ("home", "c-home.html", "home.png"),
    ("discover", "c-discover.html", "discover.png"),
    ("merchant-list", "c-merchants.html", "merchant-list.png"),
    ("merchant-detail", "c-merchant-detail.html", "merchant-detail.png"),
    ("message", "c-message.html", "message.png"),
    ("mine", "c-mine.html", "mine.png"),
    ("login", "c-login.html", "login.png"),
]

VIEW_WIDTH = 390          # 原型画布逻辑宽度，与 tokens.css --mobile 一致
# 真机 2400 × 0.3611 ≈ 867，裁状态栏 25 + 手势条 12 = 830 CSS px 纯内容区。
# 原型视口必须与之等高，否则 position:fixed; bottom:0 的 TabBar 会整体偏下约 38px。
VIEW_HEIGHT = 830
# Chrome headless: --screenshot 的布局视口 = window-size 高；--dump-dom 会扣掉约 98px 窗口装饰。
# 实测 window-size=390,830 时 screenshot 的 fixed bottom:0 落在 y=824..829（即 830），
# 但 dump-dom 的 innerHeight 只有 732；用 928 才能让两种模式的 fixed 元素坐标一致。
DOM_VIEW_HEIGHT = VIEW_HEIGHT + 98
REF_WIDTH = 1080          # 基准截图物理宽度（reference/README.md：AVD 1080×2400, density 420）
STATUS_BAR = 25           # 系统状态栏，CSS px（假设值，待确认）
GESTURE_BAR = 12          # 底部手势条，CSS px（假设值，待确认）
SCALE = VIEW_WIDTH / REF_WIDTH

REPORT_START = "<!-- ALIGN REPORT START -->"
REPORT_END = "<!-- ALIGN REPORT END -->"
DOM_START = "<!-- DOM REPORT START -->"
DOM_END = "<!-- DOM REPORT END -->"

# 真机目标带（纯产品内容区 y / bottom）：2026-11-15 逐行「页面底色间隙」实测，
# 见 reference/measurements.md §4.2。只有登记目标带的页面才做 DOM 判定。
TARGET_BANDS = {
    "home": {
        ".hero": (0, 192), ".cat-grid": (204, 321), ".gift": (332, 450),
        ".deal-list": (494, None), ".deal-row": (494, 604),
    },
    "mine": {
        ".page-head": (0, 100), ".asset-row": (100, 204), ".order-card": (215, 433),
        ".fn-row": (444, 498), ".news-card": (510, 550), ".banner-card": (562, 649),
    },
    # 2026-11-15 第二轮：逐行「纯白卡边界 / 行平均色差 / 行平均色突边」实测，
    # 见 measurements.md §4.3。merchant-list 为纯白卡边界（精确到 1px）；
    # merchant-detail / discover / message 的起点来自强边界检测（±2~5px）。
    "merchant-list": {
        ".list > .merchant:nth-child(1)": (130, 241),
        ".list > .merchant:nth-child(2)": (252, 364),
        ".list > .merchant:nth-child(3)": (374, 486),
        ".list > .merchant:nth-child(4)": (496, 608),
        ".list > .merchant:nth-child(5)": (619, 730),
    },
    "merchant-detail": {
        ".hero": (0, 300),
        ".profile": (288, 426), ".facts": (429, 521), ".guarantee": (590, 636),
        ".proj-tabs": (647, 686), ".proj-list > .proj-row:nth-child(1)": (696, 790),
    },
    "discover": {
        ".page-head": (0, 66), ".feed > .card:nth-child(1)": (66, 307),
    },
    "message": {
        ".entry-card": (69, 185), ".empty-state p": (454, 474),
    },
}

# 目标带本身的可信精度：纯白卡边界可精确到 1px，用 3px 判据；
# 图片型/渐变型页面的起点靠强边界估读（±5px），用 8px 判据，不假装像素级精度。
DETAIL_START = "<!-- DETAIL REPORT START -->"
DETAIL_END = "<!-- DETAIL REPORT END -->"

# 细节层目标（阶段 3）：区块内部元件的几何，见 measurements.md §4.4。
# 格式 选择器 -> (x, y, width, height)，来自真机逐行颜色段实测，不是目测。
# 只登记有明确像素证据的元件；图标形状 / 图片构图归素材批次，不参与判定。
DETAIL_BANDS = {
    "home": {
        ".coupon__use": (25, 415, 65, 21),         # 真机橙红段 y=415..436、x=25..90
        ".deal-row .btn--sm": (300, 560, 68, 32),  # 真机绿段 y=560..595、x=300..368
    },
}
DETAIL_TOLERANCE = 4


BAND_TOLERANCE = {"discover": 8, "message": 8}


def dom_verdict(name: str, worst: int) -> str:
    limit = BAND_TOLERANCE.get(name, 3)
    return f"✅ 已收敛 (≤{limit}px)" if worst <= limit else f"⬜ 待收敛 (≤{limit}px)"

CLEAN_CSS = """<style data-align-clean>
.proto-bar, .statusbar { display: none !important; }
*, *::before, *::after { animation: none !important; transition: none !important; }
[data-enter] { opacity: 1 !important; transform: none !important; }
/* Chrome 无头布局视口最小 512px；若不钉死宽度，.app/.tabbar 的 auto 居中会让
   产品 UI 整体右移约 61px 并在 390px 截图右缘被裁。这里把画布还原成真实 390 视口。 */
html, body { width: 390px !important; min-width: 390px !important; max-width: 390px !important; margin: 0 !important; }
.app { margin-inline: 0 !important; }
.tabbar { left: 0 !important; transform: none !important; }
</style>"""


# ---------------------------------------------------------------- 渲染

def find_browser() -> Path:
    candidates = [
        Path("C:/Program Files/Google/Chrome/Application/chrome.exe"),
        Path("C:/Program Files (x86)/Google/Chrome/Application/chrome.exe"),
        Path("C:/Program Files/Microsoft/Edge/Application/msedge.exe"),
        Path("C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe"),
    ]
    for candidate in candidates:
        if candidate.exists():
            return candidate
    for name in ("chrome", "chromium", "msedge", "google-chrome"):
        found = shutil.which(name)
        if found:
            return Path(found)
    raise RuntimeError("未找到 Chrome / Edge，无法渲染原型")


def make_clean_copy(page_file: Path, work_dir: Path) -> Path:
    """生成只读原型的临时副本：隐藏评审 UI，并把相对资源指向原型目录。"""
    html = page_file.read_text(encoding="utf-8")
    base_url = PROTOTYPES.as_uri() + "/"
    # 内联 <style> 里的 @import 直接绝对化，避免不同浏览器对 <base> 解析不一致
    html = html.replace('@import url("./app.css")', f'@import url("{base_url}app.css")')
    # <base> 负责 assets/、../logo/、页面间跳转等其余相对 URL
    injection = f'<base href="{base_url}">\n{CLEAN_CSS}'
    html, count = re.subn(r"(<head[^>]*>)", lambda m: m.group(1) + "\n" + injection, html, count=1)
    if count == 0:
        raise RuntimeError(f"{page_file.name} 缺少 <head> 标签")
    clean_file = work_dir / f"clean-{page_file.name}"
    clean_file.write_text(html, encoding="utf-8")
    return clean_file


def render(browser: Path, clean_file: Path, target: Path) -> None:
    command = [
        str(browser),
        "--headless=new",
        "--disable-gpu",
        "--hide-scrollbars",
        "--allow-file-access-from-files",
        "--force-device-scale-factor=1",
        "--virtual-time-budget=3000",
        f"--screenshot={target}",
        f"--window-size={VIEW_WIDTH},{VIEW_HEIGHT}",
        clean_file.as_uri(),
    ]
    result = subprocess.run(command, capture_output=True, text=True, timeout=120)
    if not target.exists():
        raise RuntimeError(f"渲染失败 {clean_file.name}: {result.stderr[-600:]}")

DOM_JS = """<script>(function(){var s=__SELECTORS__,o={};s.forEach(function(k){var e=document.querySelector(k);if(!e)return;var r=e.getBoundingClientRect();o[k]={x:Math.round(r.left),y:Math.round(r.top+scrollY),w:Math.round(r.width),h:Math.round(r.height),b:Math.round(r.bottom+scrollY)}});var p=document.createElement('pre');p.id='ALIGN_GEOMETRY';p.textContent=JSON.stringify(o);document.body.appendChild(p)})();</script>"""


def collect_dom_geometry(browser: Path, clean_file: Path, work_dir: Path) -> dict:
    """用 getBoundingClientRect() 采集关键区块的精确 y / height / bottom。

    单独复制一份注入脚本的副本，避免 <pre> 出现在对照截图里。
    """
    selectors = sorted({s for bands in [*TARGET_BANDS.values(), *DETAIL_BANDS.values()] for s in bands})
    html = clean_file.read_text(encoding="utf-8")
    js = DOM_JS.replace("__SELECTORS__", json.dumps(selectors, ensure_ascii=False))
    dom_file = work_dir / f"dom-{clean_file.name}"
    dom_file.write_text(html.replace("</body>", js + chr(10) + "</body>"), encoding="utf-8")
    result = subprocess.run(
        [str(browser), "--headless=new", "--disable-gpu", "--allow-file-access-from-files",
         "--force-device-scale-factor=1", "--virtual-time-budget=3000", "--dump-dom",
         f"--window-size={VIEW_WIDTH},{DOM_VIEW_HEIGHT}", dom_file.as_uri()],
        capture_output=True, text=True, timeout=120,
    )
    match = re.search(r'<pre id="ALIGN_GEOMETRY">(.*?)</pre>', result.stdout, re.S)
    if not match:
        return {}
    # Chrome --dump-dom 会把文本节点里的 > / < 也实体化，选择器含子代组合符时必须还原，
    # 否则 ".list > .merchant" 会变成 ".list &gt; .merchant" 而漏判。
    raw = (match.group(1).replace("&quot;", '"').replace("&gt;", ">")
           .replace("&lt;", "<").replace("&amp;", "&"))
    return json.loads(raw)


def dom_delta_rows(name: str, geom: dict) -> list[dict]:
    rows = []
    for selector, (ref_y, ref_bottom) in TARGET_BANDS.get(name, {}).items():
        value = geom.get(selector)
        if not value:
            continue
        rows.append({
            "selector": selector,
            "ref_y": ref_y, "proto_y": value["y"], "delta_y": value["y"] - ref_y,
            "ref_bottom": ref_bottom, "proto_bottom": value["b"],
            "delta_bottom": (value["b"] - ref_bottom) if ref_bottom else None,
            "height": value["h"],
        })
    return rows


# ---------------------------------------------------------------- 图像分析

def normalize_reference(path: Path) -> Image.Image:
    """1080×2400 → 390 宽，裁掉系统状态栏与手势条，得到纯产品内容区。"""
    image = Image.open(path).convert("RGB")
    scaled_height = round(image.height * SCALE)
    scaled = image.resize((VIEW_WIDTH, scaled_height), Image.LANCZOS)
    return scaled.crop((0, STATUS_BAR, VIEW_WIDTH, scaled_height - GESTURE_BAR))


def classify(pixel: tuple[int, int, int]) -> str:
    red, green, blue = pixel
    if green > red * 1.15 and green > blue * 1.05 and green > 110:
        return "green"
    if red > 238 and green > 238 and blue > 238:
        return "white"
    if abs(red - 243) < 10 and abs(green - 246) < 10 and abs(blue - 248) < 10:
        return "page"
    if red > 240 and green > 205 and blue > 200 and red > green + 12:
        return "warm"
    if red < 120 and green < 120 and blue < 120:
        return "ink"
    return "other"


def row_labels(image: Image.Image) -> list[str]:
    pixels = image.load()
    width, height = image.size
    labels = []
    for y in range(height):
        counts: dict[str, int] = {}
        for x in range(0, width, 4):
            label = classify(pixels[x, y])
            counts[label] = counts.get(label, 0) + 1
        labels.append(max(counts, key=counts.get))
    return labels


def bands(image: Image.Image, min_length: int = 8) -> list[tuple[str, int, int]]:
    """连续同类色带，返回 (类别, 起点 y, 终点 y)。"""
    labels = row_labels(image)
    result: list[tuple[str, int, int]] = []
    start = 0
    for y in range(1, len(labels) + 1):
        if y == len(labels) or labels[y] != labels[start]:
            if y - start >= min_length:
                result.append((labels[start], start, y))
            start = y
    return result


def top_green_height(image: Image.Image, limit: int = 400) -> int | None:
    """顶部连续绿色主导区的高度；无绿头页面返回 None（避免把零散绿按钮当成头部）。"""
    pixels = image.load()
    width, height = image.size
    length = 0
    gap = 0
    for y in range(min(limit, height)):
        hits = total = 0
        for x in range(0, width, 4):
            red, green, blue = pixels[x, y]
            total += 1
            if green > red * 1.15 and green > blue * 1.05 and green > 110:
                hits += 1
        if hits / total > 0.5:
            length += 1 + gap
            gap = 0
        else:
            gap += 1
            if gap > 3:
                break
    return length if length >= 30 else None


def first_content_y(image: Image.Image) -> int | None:
    """首个高度 ≥24px 的白卡 / 暖色券条带起点；图片型瀑布流页可能不适用。"""
    for label, start, end in bands(image):
        if label in ("white", "warm") and end - start >= 24:
            return start
    return None


def pair_bands(ref: Image.Image, proto: Image.Image, label: str, limit: int = 8) -> list[dict]:
    ref_hits = [b for b in bands(ref) if b[0] == label][:limit]
    proto_hits = [b for b in bands(proto) if b[0] == label][:limit]
    pairs = []
    for index in range(min(len(ref_hits), len(proto_hits))):
        _, ref_start, ref_end = ref_hits[index]
        _, proto_start, proto_end = proto_hits[index]
        pairs.append({
            "index": index,
            "ref_y": ref_start,
            "proto_y": proto_start,
            "delta_y": proto_start - ref_start,
            "ref_height": ref_end - ref_start,
            "proto_height": proto_end - proto_start,
        })
    return pairs


def mean_pixel_error(ref: Image.Image, proto: Image.Image) -> float:
    difference = ImageChops.difference(ref, proto)
    return round(sum(ImageStat.Stat(difference).mean) / 3, 1)


def draw_grid(image: Image.Image, step: int = 50) -> Image.Image:
    """并排图上加 50px 参考线与 y 刻度，便于人工精读 Δy。"""
    from PIL import ImageFont

    marked = image.copy()
    draw = ImageDraw.Draw(marked)
    font = ImageFont.load_default()
    for y in range(0, image.height, step):
        draw.line((0, y, image.width, y), fill=(214, 218, 222), width=1)
        draw.text((3, y + 2), str(y), fill=(40, 90, 120), font=font)
        draw.text((VIEW_WIDTH + 3, y + 2), str(y), fill=(40, 90, 120), font=font)
    return marked


# ---------------------------------------------------------------- 报告

def build_page_report(name: str, ref: Image.Image, proto: Image.Image, out_dir: Path, overlay: bool) -> dict:
    height = min(ref.height, proto.height)
    ref_crop = ref.crop((0, 0, VIEW_WIDTH, height))
    proto_crop = proto.crop((0, 0, VIEW_WIDTH, height))

    side = Image.new("RGB", (VIEW_WIDTH * 2, height), "white")
    side.paste(ref_crop, (0, 0))
    side.paste(proto_crop, (VIEW_WIDTH, 0))
    draw_grid(side).save(out_dir / f"{name}-side.png")
    if overlay:
        Image.blend(ref_crop, proto_crop, 0.5).save(out_dir / f"{name}-overlay.png")

    ref_green = top_green_height(ref_crop)
    proto_green = top_green_height(proto_crop)
    green_delta = (proto_green - ref_green) if (ref_green is not None and proto_green is not None) else None
    ref_first = first_content_y(ref_crop)
    proto_first = first_content_y(proto_crop)
    first_delta = (proto_first - ref_first) if (ref_first is not None and proto_first is not None) else None
    white_pairs = pair_bands(ref_crop, proto_crop, "white")
    deltas = [pair["delta_y"] for pair in white_pairs]

    checks = []
    if green_delta is not None:
        checks.append(abs(green_delta) <= 3)
    if first_delta is not None:
        checks.append(abs(first_delta) <= 3)
    # 两项指标都适用且都达标才自动判定收敛；少于两项一律要求人工读数，
    # 避免图片型页面因「指标不适用」被误标为已对齐。
    converged = len(checks) >= 2 and all(checks)

    notes = []
    if green_delta is None:
        notes.append("该页无顶部连续绿头，头部指标不适用")
    if first_delta is None:
        notes.append("该页无 ≥24px 白卡带，首块内容指标不适用")
    if len(deltas) < 3:
        notes.append("白卡带配对不足 3 组，中位 Δy 仅供参考")

    return {
        "page": name,
        "content_height": height,
        "green_end": {"ref": ref_green, "proto": proto_green, "delta": green_delta},
        "first_content_y": {"ref": ref_first, "proto": proto_first, "delta": first_delta},
        "white_band_count": {"ref": len([b for b in bands(ref_crop) if b[0] == "white"]),
                             "proto": len([b for b in bands(proto_crop) if b[0] == "white"])},
        "white_band_pairs": white_pairs,
        "white_band_median_delta": round(sorted(deltas)[len(deltas) // 2], 1) if deltas else None,
        "mean_pixel_error": mean_pixel_error(ref_crop, proto_crop),
        "geometry_converged": converged,
        "notes": notes,
    }


def render_dom_table(reports: list[dict]) -> str:
    lines = ["| 页面 | 关键带 Δ（起点 / 终点） | 最大 |Δ| | 判定 |", "|---|---|---|---|"]
    for report in reports:
        rows = report.get("dom_deltas", [])
        if not rows:
            continue
        cells, worst = [], 0
        for row in rows:
            bottom = row["delta_bottom"]
            worst = max(worst, abs(row["delta_y"]), abs(bottom) if bottom is not None else 0)
            cells.append(f"`{row['selector']}` {signed(row['delta_y'])}/{signed(bottom)}")
        lines.append(
            f"| {report['page']} | {' · '.join(cells)} | {worst}px | {dom_verdict(report['page'], worst)} |"
        )
    return chr(10).join(lines)


def update_dom_table(reports: list[dict]) -> None:
    if not MEASUREMENTS.exists():
        return
    text = MEASUREMENTS.read_text(encoding="utf-8")
    if DOM_START not in text or DOM_END not in text:
        return
    before, rest = text.split(DOM_START, 1)
    _, after = rest.split(DOM_END, 1)
    block = (
        chr(10) + render_dom_table(reports) + chr(10) + chr(10)
        + "> 判据：纯白卡边界页 `|Δ| ≤ 3px`；渐变/图片型页（discover / message）目标带本身是强边界估读（±5px），"
        "按 `|Δ| ≤ 8px` 判定，见 §4.3。未登记目标带的页面不参与本表。" + chr(10)
    )
    MEASUREMENTS.write_text(before + DOM_START + block + DOM_END + after, encoding="utf-8")

def detail_delta_rows(name: str, geom: dict) -> list[dict]:
    rows = []
    for selector, (ref_x, ref_y, ref_w, ref_h) in DETAIL_BANDS.get(name, {}).items():
        value = geom.get(selector)
        if not value:
            continue
        rows.append({
            "selector": selector,
            "ref": (ref_x, ref_y, ref_w, ref_h),
            "proto": (value["x"], value["y"], value["w"], value["h"]),
            "deltas": (value["x"] - ref_x, value["y"] - ref_y,
                       value["w"] - ref_w, value["h"] - ref_h),
        })
    return rows


def render_detail_table(reports: list[dict]) -> str:
    lines = ["| 页面 | 元件 | x / y / w / h 的 Δ | 最大 |Δ| | 判定 |", "|---|---|---|---|---|"]
    for report in reports:
        for row in report.get("detail_deltas", []):
            worst = max(abs(d) for d in row["deltas"])
            cells = " / ".join(signed(d) for d in row["deltas"])
            verdict = "✅ 已收敛" if worst <= DETAIL_TOLERANCE else "⬜ 待收敛"
            lines.append("| " + report["page"] + " | `" + row["selector"] + "` | "
                         + cells + " | " + str(worst) + "px | " + verdict + " |")
    return chr(10).join(lines)


def update_detail_table(reports: list[dict]) -> None:
    if not MEASUREMENTS.exists():
        return
    text = MEASUREMENTS.read_text(encoding="utf-8")
    if DETAIL_START not in text or DETAIL_END not in text:
        return
    before, rest = text.split(DETAIL_START, 1)
    _, after = rest.split(DETAIL_END, 1)
    block = (chr(10) + render_detail_table(reports) + chr(10) + chr(10)
             + "> 判据：四项几何 `|Δ| ≤ 4px`（真机颜色段本身 ±2px）；未登记元件走人工复核。" + chr(10))
    MEASUREMENTS.write_text(before + DETAIL_START + block + DETAIL_END + after, encoding="utf-8")


def signed(value: int | float | None) -> str:
    if value is None:
        return "—"
    return f"{value:+d}" if isinstance(value, int) else f"{value:+.1f}"


def verdict(report: dict) -> str:
    rows = report.get("dom_deltas", [])
    if rows:
        worst = max(
            max(abs(r["delta_y"]), abs(r["delta_bottom"]) if r["delta_bottom"] is not None else 0)
            for r in rows
        )
        ok = worst <= BAND_TOLERANCE.get(report["page"], 3)
        return ("✅ DOM 已收敛（§4.2）" if ok else "⬜ DOM 待收敛（§4.2）")
    if report["geometry_converged"]:
        return "✅ 已收敛"
    if report["notes"]:
        return "⚠️ 需人工读数"
    return "⬜ 待收敛"


def render_markdown_table(reports: list[dict]) -> str:
    lines = [
        "| 页面 | 头部结束 Δy | 首块内容 Δy | 白色内容带数（真机/原型） | 像素 MAE | 几何判定 |",
        "|---|---|---|---|---|---|",
    ]
    for report in reports:
        white = report["white_band_count"]
        lines.append(
            f"| {report['page']} | {signed(report['green_end']['delta'])} | "
            f"{signed(report['first_content_y']['delta'])} | "
            f"{white['ref']} / {white['proto']} | "
            f"{report['mean_pixel_error']} | "
            f"{verdict(report)} |"
        )

    notes = [f"- **{r['page']}**：" + "；".join(r["notes"]) for r in reports if r["notes"]]
    if notes:
        lines += ["", "**指标适用性提醒**", ""] + notes
        lines += ["", "> 标「—」= 该指标不适用；「⚠️ 需人工读数」= 自动判据不足以判定，一律以 §4.1 人工读数为准。"]
    return "\n".join(lines)


def update_measurements(reports: list[dict]) -> None:
    if not MEASUREMENTS.exists():
        return
    text = MEASUREMENTS.read_text(encoding="utf-8")
    if REPORT_START not in text or REPORT_END not in text:
        return
    before, rest = text.split(REPORT_START, 1)
    _, after = rest.split(REPORT_END, 1)
    table = render_markdown_table(reports)
    block = (
        "\n> 本区块由 `tools/align.py` 自动生成，重跑即刷新；人工说明写在区块外。\n"
        f"> 坐标系：基准 {REF_WIDTH}px → {VIEW_WIDTH}px（×{SCALE:.4f}），"
        f"裁状态栏 {STATUS_BAR}px / 手势条 {GESTURE_BAR}px；原型视口 {VIEW_WIDTH}×{VIEW_HEIGHT}。\n\n"
        f"{table}\n\n"
        "- **Δy 为正** = 原型比真机更靠下（内容下移 / 上一块偏高）；为负则相反。\n"
        "- **几何判定**：两项适用指标均 `|Δy| ≤ 3` 才算收敛；任一不适用则标「⚠️ 需人工读数」，以 §4.1 为准。\n"
        "- **像素 MAE** 受占位图素材差异影响很大，只作趋势参考，不作为判定依据。\n"
    )
    MEASUREMENTS.write_text(before + REPORT_START + block + REPORT_END + after, encoding="utf-8")


# ---------------------------------------------------------------- 入口

def main() -> int:
    parser = argparse.ArgumentParser(description="原型 × 真机截图对齐测量")
    parser.add_argument("--page", help="只跑指定页面，如 home / merchant-list")
    parser.add_argument("--out", type=Path, help="对照图输出目录，默认系统临时目录")
    parser.add_argument("--overlay", action="store_true", help="额外生成 50% 叠加图")
    args = parser.parse_args()

    selected = [p for p in PAGES if (args.page is None or p[0] == args.page)]
    if not selected:
        raise SystemExit(f"未知页面 {args.page}，可选：{', '.join(p[0] for p in PAGES)}")

    out_dir = args.out or (Path(tempfile.gettempdir()) / "xfdj-align-output")
    out_dir.mkdir(parents=True, exist_ok=True)
    browser = find_browser()
    work_dir = Path(tempfile.mkdtemp(prefix="xfdj-align-"))

    print(f"浏览器: {browser}")
    print(f"对照图输出: {out_dir}")
    print(f"坐标系: {REF_WIDTH} → {VIEW_WIDTH} (×{SCALE:.4f}); 裁状态栏 {STATUS_BAR}px / 手势条 {GESTURE_BAR}px")
    print("-" * 78)

    reports = []
    for name, page_file, screenshot in selected:
        clean_file = make_clean_copy(PROTOTYPES / page_file, work_dir)
        rendered = work_dir / f"{name}-render.png"
        render(browser, clean_file, rendered)
        ref_image = normalize_reference(SCREENSHOTS / screenshot)
        proto_image = Image.open(rendered).convert("RGB")
        report = build_page_report(name, ref_image, proto_image, out_dir, args.overlay)
        reports.append(report)
        report["dom_geometry"] = collect_dom_geometry(browser, clean_file, work_dir) if (name in TARGET_BANDS or name in DETAIL_BANDS) else {}
        report["dom_deltas"] = dom_delta_rows(name, report["dom_geometry"])
        report["detail_deltas"] = detail_delta_rows(name, report["dom_geometry"])
        if report["detail_deltas"]:
            worst = max(max(abs(d) for d in r["deltas"]) for r in report["detail_deltas"])
            print("           细节层元件 %d 项，最大 |Δ| = %dpx  %s" % (
                len(report["detail_deltas"]), worst,
                "✅ 已收敛" if worst <= DETAIL_TOLERANCE else "⬜ 待收敛"))
        if report["dom_deltas"]:
            worst = max(
                max(abs(r["delta_y"]), abs(r["delta_bottom"]) if r["delta_bottom"] is not None else 0)
                for r in report["dom_deltas"]
            )
            print("           DOM 关键带 %d 项，最大 |Δ| = %dpx  %s" % (len(report["dom_deltas"]), worst, dom_verdict(name, worst)))
        green = report["green_end"]
        first = report["first_content_y"]
        print(
            f"{name:18s} 头部结束 真机 {str(green['ref']):>4s} / 原型 {str(green['proto']):>4s} "
            f"(Δ{signed(green['delta']):>4s})   首块内容 真机 {str(first['ref']):>4s} / 原型 {str(first['proto']):>4s} "
            f"(Δ{signed(first['delta']):>4s})   MAE {report['mean_pixel_error']}"
        )

    (out_dir / "report.json").write_text(
        json.dumps({"scale": SCALE, "status_bar": STATUS_BAR, "gesture_bar": GESTURE_BAR,
                    "pages": reports}, ensure_ascii=False, indent=2),
        encoding="utf-8",
    )
    print("-" * 78)
    if args.page is None:
        update_measurements(reports)
        update_dom_table(reports)
        update_detail_table(reports)
        print(f"已刷新 7 页基线表: {MEASUREMENTS}")
    else:
        print("单页模式：只打印读数，不刷新基线表（全量运行才刷新，避免把 7 页表覆盖成 1 行）")
    print(f"明细: {out_dir / 'report.json'}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
