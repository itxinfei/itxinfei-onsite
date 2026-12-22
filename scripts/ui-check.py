#!/usr/bin/env python3
"""心飞到家 · 静态原型 UI 验收工具

把过去散落在 Temp 的临时脚本固化为一条命令，减少每次改 UI 重复造验证脚手架。
用法见 `python scripts/ui-check.py --help`；设计口径见项目根 `.impeccable.md`。

命令分组：
  原型侧 —— audit / snapshot / diff / regress / measure / shot / dup（跨页重复组件硬闸门）
  工程侧 —— assert（禁硬编码 px/色值，可 --staged 只查新增行）
             assert-engine（frontend/ 四工程 rpx/色值全量闸门，基线冻结+新增阻断，13 §19.0）
  视觉回归 —— baseline capture / compare / list（截图基线 + 像素 diff）
"""
from __future__ import annotations

import argparse
import collections
import json
import os
import pathlib
import re
import subprocess
import sys

# 路径：本文件在 <repo>/scripts/ 下，原型在 <repo>/docs/prototypes/
REPO = pathlib.Path(__file__).resolve().parent.parent
ROOT = REPO / "docs" / "prototypes"
TMP = pathlib.Path(__file__).resolve().parent / ".ui-check"
TMP.mkdir(exist_ok=True)


def proto_dir_available() -> bool:
    """原型目录是否可用。

    docs/prototypes/ 按 AGENTS §8 不发布（读者克隆后缺失），此时原型侧检查
    （样式基线 / 图标 / 组件复用）无扫描对象，一律跳过且不阻断提交；
    工程代码步骤（assert --staged / assert-engine）不依赖 docs，仍正常执行。
    """
    return ROOT.is_dir() and any(ROOT.glob("*.html"))


def chrome_path() -> str | None:
    """自动探测 Chrome，避免在每个子脚本里硬编码同一路径。"""
    candidates = [
        "C:/Program Files/Google/Chrome/Application/chrome.exe",
        "C:/Program Files (x86)/Google/Chrome/Application/chrome.exe",
        "/usr/bin/google-chrome",
        "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome",
    ]
    return next((p for p in candidates if pathlib.Path(p).exists()), None)


def browser(playwright, headless=True):
    exe = chrome_path()
    kw = {"headless": headless}
    if exe:
        kw["executable_path"] = exe
    return playwright.chromium.launch(**kw)


# ---------- audit：硬编码 / 同名不同值 ----------
SCALE = {2, 4, 8, 12, 16, 24, 32, 48, 64, 96}
TSCALE = {11, 12, 13, 14, 16, 18, 20, 24, 28}
SP = r"(?:padding|margin|gap|row-gap|column-gap|padding-\w+|margin-\w+)"


def audit() -> None:
    off = collections.Counter()
    off_ex = {}
    for f in sorted(ROOT.glob("*.html")):
        src = f.read_text(encoding="utf-8")
        for m in re.finditer(rf"({SP})\s*:\s*([^;{{}}]+)", src):
            prop, val = m.group(1), m.group(2)
            for pm in re.finditer(r"(?<![-\w.])(\d+)px(?![.\w])", val):
                n = int(pm.group(1))
                if n not in SCALE:
                    off[n] += 1
                    off_ex.setdefault(n, f"{f.name}:{prop}={val.strip()}")
    print("=== 离刻度间距 px（gap/padding/margin）===")
    for n, c in off.most_common():
        print(f"  {n}px x{c}  例如 {off_ex[n]}")

    print("\n=== 离刻度字号 px ===")
    offf = collections.Counter()
    for f in sorted(ROOT.glob("*.html")):
        for m in re.finditer(r"font-size\s*:\s*(\d+)px", f.read_text(encoding="utf-8")):
            n = int(m.group(1))
            if n not in TSCALE:
                offf[n] += 1
    for n, c in offf.most_common():
        print(f"  {n}px x{c}")

    print("\n=== 同名 class 跨页不同间距值（潜在不一致）===")
    cls = collections.defaultdict(lambda: collections.defaultdict(set))
    for f in sorted(ROOT.glob("*.html")):
        for m in re.finditer(r"(\.[\w-]+)\s*\{([^}]*)\}", f.read_text(encoding="utf-8")):
            sel, body = m.group(1), m.group(2)
            dm = re.search(rf"({SP})\s*:\s*([^;]+)", body)
            if dm:
                cls[sel][dm.group(1)].add(dm.group(2).strip())
    shown = 0
    for sel, props in sorted(cls.items()):
        for prop, vals in props.items():
            if 1 < len(vals) <= 8:
                print(f"  {sel} {prop}: {sorted(vals)}")
                shown += 1
                if shown > 40:
                    return
    if shown == 0:
        print("  无")


# ---------- snapshot / diff：计算样式 ----------
PROPS = ["font-size", "gap", "row-gap", "column-gap", "padding-top", "padding-right",
         "padding-bottom", "padding-left", "margin-top", "margin-right", "margin-bottom", "margin-left",
         # 颜色字段：改色任务也需前后断言（原工具只采尺寸，改色时会误报 0 差异）
         "color", "background-color", "border-top-color", "border-left-color", "fill", "stroke"]
SNAP_FILES = ["c-home.html", "c-confirm.html", "c-discover.html", "c-emergency-contact.html",
              "c-merchant-detail.html", "c-merchants.html", "c-message.html", "c-mine.html",
              "c-scene.html", "m-orders.html", "o-login.html",
              # 页面主标题一致性高频改动页（head-title 14px->20px 那类修复需被 diff 捕获）
              "c-booking.html", "c-order-list.html"]


def snapshot(tag: str) -> None:
    from playwright.sync_api import sync_playwright
    data = {}
    with sync_playwright() as p:
        b = browser(p)
        for name in SNAP_FILES:
            if not (ROOT / name).exists():
                continue
            pg = b.new_page(viewport={"width": 390, "height": 844}, device_scale_factor=2)
            errs = []
            pg.on("pageerror", lambda e: errs.append(str(e)))
            pg.goto((ROOT / name).as_uri(), wait_until="load")
            pg.wait_for_timeout(300)
            rec = pg.evaluate("""(props)=>{
              const out=[];
              document.querySelectorAll('*').forEach((el,i)=>{
                const cs=getComputedStyle(el);const vals={};
                props.forEach(pr=>vals[pr]=cs.getPropertyValue(pr));
                out.push([el.tagName+'.'+[...el.classList].join('.')+'#'+i, vals]);
              });return out;}""", PROPS)
            data[name] = {"styles": rec, "errors": errs}
            pg.close()
        b.close()
    out = TMP / f"snap_{tag}.json"
    out.write_text(json.dumps(data, ensure_ascii=False), encoding="utf-8")
    print(f"已存 {out}  文件={len(data)}  元素={sum(len(v['styles']) for v in data.values())}")


def diff(a: str, b: str) -> None:
    pa, pb = TMP / f"snap_{a}.json", TMP / f"snap_{b}.json"
    for p in (pa, pb):
        if not p.exists():
            print(f"缺少快照 {p}，请先 snapshot {a} / {b}")
            return
    before = json.loads(pa.read_text(encoding="utf-8"))
    after = json.loads(pb.read_text(encoding="utf-8"))
    n = 0
    for f in before:
        bs, aas = before[f]["styles"], after.get(f, {}).get("styles", [])
        if len(bs) != len(aas):
            print(f"[{f}] 元素数 {len(bs)} -> {len(aas)}")
            n += 1
        for (kb, vb), (ka, va) in zip(bs, aas):
            if kb != ka or vb != va:
                changed = {k: (vb[k], va[k]) for k in vb if vb.get(k) != va.get(k)}
                print(f"[{f}] {kb}: {changed}")
                n += 1
        if before[f]["errors"] != after.get(f, {}).get("errors"):
            print(f"[{f}] JS 异常变化")
            n += 1
    print(f"\n样式差异 = {n}（0 表示无回归）")


# ---------- regress：全站 JS 异常 ----------
def regress() -> None:
    from playwright.sync_api import sync_playwright
    files = sorted(ROOT.glob("*.html"))
    total = 0
    with sync_playwright() as p:
        b = browser(p)
        for f in files:
            pg = b.new_page(viewport={"width": 390, "height": 844})
            errs = []
            pg.on("pageerror", lambda e: errs.append(str(e)))
            pg.goto(f.as_uri(), wait_until="load")
            pg.wait_for_timeout(120)
            if errs:
                total += len(errs)
                print(f"[ERR] {f.name}: {errs}")
            pg.close()
        b.close()
    print(f"回归 {len(files)} 页，JS 异常总数 = {total}")


# ---------- measure：详情页卡片边距 ----------
MEASURE_CASES = {
    "c-service-detail.html": [".cover", ".info", ".section-block", ".entry-row", ".bottom-bar"],
    "c-order-detail.html": [".page-head", ".state-head", ".fulfill-card", ".fee-card", ".action-card"],
}


def measure() -> None:
    from playwright.sync_api import sync_playwright
    with sync_playwright() as p:
        b = browser(p)
        for name, sels in MEASURE_CASES.items():
            if not (ROOT / name).exists():
                continue
            pg = b.new_page(viewport={"width": 390, "height": 900}, device_scale_factor=2)
            pg.goto((ROOT / name).as_uri(), wait_until="load")
            pg.wait_for_timeout(300)
            print(f"\n=== {name} (viewport 390) ===")
            for s in sels:
                r = pg.evaluate("""(s)=>{const e=document.querySelector(s);if(!e)return null;
                    const r=e.getBoundingClientRect(),cs=getComputedStyle(e);
                    return {left:Math.round(r.left),right:Math.round(390-r.right),
                            w:Math.round(r.width),ml:cs.marginLeft,mr:cs.marginRight,radius:cs.borderRadius};}""", s)
                print(f"  {s:18s} {r}")
            pg.close()
        b.close()


# ---------- assert：工程代码客观断言（静态扫描，替代人工看图） ----------

# 共享层公共原语清单（app.css / pc.css 定义，页面只引用不重定义；重定义即散乱之源）。
SHARED_CLASSES = [
    "toast", "tag", "btn", "card", "chip", "input", "badge", "avatar",
    "panel", "rule", "muted", "small", "xs", "strong", "stack", "row", "spacer",
    # App 壳与评审导航
    "tabbar", "tab", "tab__wrap", "tab__cta", "cta-disc",
    "proto-bar", "proto-brand", "proto-group", "proto-menu",
    # 状态原语
    "skeleton", "empty-state", "error-box",
    # 页头共享组件（第 131 批收敛：原多页逐字重复，提升为共享）
    "head-back", "head-title", "head-back--raised", "head-back--glass",
    "head-back--flush", "head-title--nowrap",
    "tt-header", "tt-header--hero", "tt-header__title", "tt-back",
    # 项目卡组件（第 130 批收敛至 app.css；页面只引用，重定义即散乱）
    "proj-list", "proj-list--tabbed",
    "proj-row", "proj-row__cover", "proj-row__body",
    "proj-row__top", "proj-row__name", "proj-row__foot",
    "proj-row__price", "proj-row__count", "proj-row__tagline",
    # 存量补充（2026-11-17 第 152 批：app.css 已定义但未登记；仅登记页面无同名定义者，
    # 有页面私有同名定义的那批需先拆命名空间再登记；结构后缀类（-list/-row/-card/-item）不登记，
    # 以免扩大 SHARED_STEMS 同义组件守卫误报）
    "action-bar", "app", "app--bottom-3xl", "app--bottom-lg", "app--column", "app--launch",
    "app--login", "app--paper", "app--wechat", "avatar--lg", "avatar--sm", "btn--danger",
    "btn--dark", "btn--icon", "btn--primary", "btn--quiet", "btn--sm", "card--flush",
    "center", "chip--static", "chips", "css", "deal-row__", "form-row__hint",
    "form-row__label", "head-action", "head-back--hero", "hero__back", "html", "icon-btn",
    "is-num", "is-on", "list-group", "list-row--alert", "list-row--static", "list-row__chevron",
    "list-row__label", "list-row__value", "meta-label", "meta-val", "modifier", "num",
    "order-card__cover", "order-card__foot", "order-card__head", "order-card__meta", "order-card__name", "order-card__status",
    "order-card__tech", "order-card__top", "page-body", "page-body--flush", "page-body--tight", "page-head--bar",
    "page-head--bare", "page-head--fixed", "page-head--float", "page-head--overlay", "page-head--soft", "page-head--split",
    "page-head--tall", "panel--flush", "panel-head", "proj-list--bleed", "proj-list--flush",
    "radio", "result", "result__desc", "result__icon", "result__icon--alert", "result__icon--brand",
    "result__title", "review-card__avatar", "review-card__head", "review-card__name", "review-card__stars", "review-card__tag",
    "review-card__tags", "review-card__text", "review-card__time", "review-list--page", "row--sm", "row--xs",
    "sec-title", "sr-only", "stack--sm", "stack--xs", "staff__more", "submit-bar",
    "tab-btn", "tag--alert", "tag--brand", "tag--confirm", "tag--doing", "tag--done",
    "tag--ok", "tag--pay", "tag--refund", "tag--warn", "toast--shell", "topbar__user",
    "upload-", "upload-grid", "upload-grid--loose", "upload-tile", "upload-tile--add", "upload-tile__del",
    "upload-tile__img",
    # 第 153 批（技师端顶栏钮 / 登录输入框附属钮，外观已上移共享层）
    "tt-action", "tt-rest", "tt-header__filter", "tt-refresh", "field__clear", "field__resend", "agreement", "agreement__check",
    # 组件化后漏登记（2026-11-17 第 155 批补齐，页面均已改用 marker 或共享层定义）
    
    # 第 155/156 批（商户筛选并入 .chip、C 端搜索拆 .search-entry / .search-bar）
    "search-entry", "search-entry__near", "search-bar", "search-bar__city", "search-bar__divider", "search-bar__icon", "search-bar__input", "search-bar__btn", "chip--lg", "chip--more", "chips--scroll", "head-icon",
    # 第 158 批（更多/全部小链接归一）
    "link-more", "gift__more", "proj-more__link", "stage__link",
    # 第 159 批（页头小钮语义类登记：页面定义已删净，仅热区锚点引用）
    "head-demo", "head-manage", "head-clear", "head-share", "link-more--warm",
    # 第 160 批（勾选行 / 开关 / 星评 / 排序 / 筛选 / 月历钮）
    "check-line", "check-line__box", "day-detail__edit", "filter-btn", "filter-btn__dot", "month-bar__btn", "month-bar__today", "sort-btn", "star-btn", "switch",
    # 第 161 批（卡片行动按钮 / 关闭钮 / 演示切换）
    "card-cta", "head-icon--chip", "profile__follow", "service-card__book", "merchant__action", "demo-btn", "modal__close", "card-cta--soft", "card-cta--inline",
    # 第 163 批（PC 筛选条）
    "filters", "filters__search", "filter-bar", "filter-field",
    # 第 164 批（PC 面板修饰 / 表格索引列 / 状态标签条）
    "panel-head--pad", "td-index", "status-tabs",
    # 第 165 批（登录 hero 头部）
    "login-hero", "login-hero__wrap", "login-hero__text", "login-hero__hello", "login-hero__sub", "login-hero__art", "login-hero__close",
    # 第 166 批（空态紧凑变体）
    "empty-state--compact", "login-field",
    # 清单脱节清理：app.css 已定义、页面私有定义已删净、且无结构后缀的漏登项。
    # 带 -list/-row/-card/-item 后缀的（list-row/review-card/order-card/tab-item 等）
    # 按踩坑记录①故意不登记，靠脱节检查排除后缀类解决，避免污染 SHARED_STEMS 误报。
    # asset-more/coupon__use/hero__feed/news-link 页面仍有同名私有定义，属真债，
    # 需先上移页面外观定义到 app.css 再登记，留待独立批次，此处不登记。
    "filter", "pay-amount",
    # 第 168 批（PC 分页条 / C 端小节标题）
    "pagination", "sec-label",
    # 第 169 批（描述列表 / 页头副标题 / 星级）
    "kv", "kv--wide", "head-sub", "stars",
    # 第 170 批（履约进度 step-track / 时间轴卡片）
    "step-track", "step-track__dot", "step-track__body", "step-track__title", "step-track__time", "timeline-card__title", "timeline-card--inset",
    # step-track__item 是 BEM 元素（双下划线），不构成 -item 结构后缀，正常登记；
    # timeline-card 结尾为 -card，由 check_manifest_drift 按踩坑①排除，不登记
    "step-track__item",
    # 第 172 批（内容分区基类 + 卡片修饰 / 页头标题统一）
    "section", "section--panel",
    # 第 173 批（登录卡片与主按钮 / PC 表单三件套）
    "form", "login-btn",
    # 第 174 批（演示态切换条 / 分类与快捷网格 / 证书网格 / 卡片小节标题 / PC 主区栅格）
    "demo-switch", "demo-switch__label", "cat-grid", "quick-grid",
    "cert-grid", "cert-grid--5", "section__title", "grid-main", "grid-main--dash",
    # 第 175 批（侧栏详情面板 / SLA / 技师端行程时间轴）
    "side-panel", "side-panel__head", "side-panel__body", "side-panel__sec",
    "side-panel__actions", "sla",
    "tl__item", "tl__dot", "tl__body", "tl__title", "tl__meta", "tl--wide",
    # 第 176 批（技师端卡片块 / 操作日志行）
    "card-block", "card-block--raised", "card-block__head",
    "log-line", "log-text", "log-time",
    # 第 177 批（P0 告警条 / 图表容器）
    "p0", "p0__tag", "p0__tag-text", "p0__text", "p0__sla", "p0__fuse",
    "chart", "chart--wide", "chart__axis",
    # 第 178 批（费用明细行 / 纵向列表 / 告警底按钮）
    "fee-line", "stack", "stack--pad-top", "btn--on-alert",
    # 第 181–182 批（列表加载更多 / 顶部筛选条间距 / 协议类正文）
    "more-loading", "review-list--flush", "doc-doc", "doc-doc__meta",
    # 第 183 批（帮助中心问答折叠）
    "faq", "faq__item", "faq__body",
]

# 结构后缀碰撞守卫（规则二）：从 SHARED_CLASSES 派生已占用的结构后缀，
# 页内新建同后缀类即判「疑似同义组件」，堵住「同义组件另起命名」的漏网。
STRUCTURAL_STEMS: tuple[str, ...] = ("list", "row", "card", "item")


def _class_stem(name: str) -> str | None:
    """取类名的结构后缀：list/row/card/item（复数归一，如 cards→card）。"""
    n = name.lower()
    if n.endswith("s") and not n.endswith("ss"):
        n = n[:-1]
    for stem in STRUCTURAL_STEMS:
        if n == stem or n.endswith("-" + stem):
            return stem
    return None


SHARED_STEMS: frozenset[str] = frozenset(
    s for s in (_class_stem(c) for c in SHARED_CLASSES) if s
)
SHARED_BY_STEM: dict[str, list[str]] = {}
for _c in SHARED_CLASSES:
    _s = _class_stem(_c)
    if _s:
        SHARED_BY_STEM.setdefault(_s, []).append(_c)

# 共享层文件：原语定义处，px/色值属合法定义，不纳入散写扫描。
SHARED_LAYER = {"app.css", "base.css", "pc.css", "tokens.css"}

# 间距/字号裸 px 的令牌刻度白名单：值不在刻度内则无令牌可用，豁免保留。
# 间距刻度（tokens --space-*）：2/4/8/12/16/24/32/48/64/96
# 字号刻度（tokens --text-*）：11/12/13/14/15/16/18/20/22/24/28/40
SPACING_WHITELIST = {2, 4, 8, 12, 16, 24, 32, 48, 64, 96}
FONT_WHITELIST = {11, 12, 13, 14, 15, 16, 18, 20, 22, 24, 28, 40}

ASSERT_RULES = [
    # 间距/字号裸 px：该用令牌却用裸值是散乱主因。1px 边框、图标尺寸、
    # 大尺寸（width/height/max-width）等无令牌可用，放行不拦。
    ("硬编码间距字号px", re.compile(r"(?:margin|padding|gap|font-size)\s*:[^;]*\d+(?:\.\d+)?px"),
     "间距/字号走令牌 var(--space-*)/var(--text-*)，禁止裸 px"),
    ("硬编码色值", re.compile(r"#[0-9a-fA-F]{3,8}\b"),
     "颜色走设计令牌 var(--*)，禁止散写语义色"),
    # 函数色值（oklch/rgb/rgba）：原型主用 oklch，原规则只匹配 #hex 致裸值全漏。
    # 捕获组 1=函数名、2=参数，供中性色豁免判断。
    ("硬编码函数色值", re.compile(r"(?<![\w.-])(oklch|rgb|rgba)\s*\(([^)]*)\)", re.IGNORECASE),
     "颜色走设计令牌 var(--*)，禁止散写 oklch/rgb 函数色值（纯白/纯黑叠层除外）"),
    # 规则一：共享层已有原语，页面内行首主类重定义即散乱（声明数不限，单属性覆盖也拦）。
    # 正则按类名长度降序拼接，避免短名截断长名。
    ("重复定义共享类",
     re.compile(r"^\.(" + "|".join(re.escape(c) for c in sorted(SHARED_CLASSES, key=len, reverse=True)) + r")(?=[\s,{:.])"),
     "该类为共享层原语，页面内行首主类重定义即散乱（含单属性覆盖），只引用不重定义"),
    # 规则二：同义组件另起命名——页内新建类与共享层组件同结构后缀，疑似同义，
    # 堵住 deal-list vs proj-list 这类「类名不同、语义等价」的漏网。
    ("同义组件", re.compile(r"^\.([A-Za-z][\w-]*)(?=[\s,{:.])"),
     "页内新建类若与共享层组件同结构后缀，疑似同义组件，请复用共享组件或登记基线"),
]

# 中性灰/黑白：存量极多且无品牌语义，暂不拦截（语义色仍拦）。
NEUTRAL_COLORS = {
    "#fff", "#ffffff", "#000", "#000000",
    "#333", "#333333", "#666", "#666666", "#888", "#888888",
    "#999", "#999999", "#bbb", "#bbbbbb", "#ccc", "#cccccc",
    "#eee", "#eeeeee", "#f5f5f5", "#f5f6f8", "#f9f9f9",
}


def _is_neutral_func_color(func: str, args: str) -> bool:
    """纯白/纯黑函数色值豁免（无品牌语义，仅透明度叠层，不属散写语义色）。"""
    f = func.lower()
    a = args.strip().lower()
    if f == "oklch":
        # oklch(100% 0 0 / x) 纯白、oklch(0% 0 0 / x) 纯黑
        return a.startswith("100% 0 0") or a.startswith("0% 0 0")
    if f in ("rgb", "rgba"):
        compact = a.replace(" ", "")
        return compact.startswith("255,255,255") or compact.startswith("0,0,0")
    return False


def _iter_assert_lines(pairs):
    for path, ln, text in pairs:
        if ln == 1 and text.startswith("#!"):
            continue
        # 共享层是原语定义处，px/色值属合法定义，不纳入散写扫描。
        if path.rsplit("/", 1)[-1] in SHARED_LAYER:
            continue
        # 工程令牌定义层（uni.scss/variables.scss 等）同属合法定义处，
        # CRLF 归一化使暂存全文件呈"新增行"时也不应误拦框架内置变量。
        if path.rsplit("/", 1)[-1] in ENGINE_SHARED_LAYER:
            continue
        # CSS 变量定义行视为令牌定义，不算散写 px/色值
        if re.match(r"\s*--[\w-]+\s*:", text):
            continue
        for name, rx, hint in ASSERT_RULES:
            if name == "硬编码px" and re.search(r"(?<![\w.-])0px(?![\w.])", text):
                continue
            if name == "硬编码间距字号px":
                # 仅拦刻度内值（有令牌可换）；不在刻度的无令牌可用，豁免保留。
                is_font = bool(re.search(r"font-size\s*:\s*\d+(?:\.\d+)?px", text))
                pxs = re.findall(r"(\d+(?:\.\d+)?)px", text)
                wl = FONT_WHITELIST if is_font else SPACING_WHITELIST
                if any(float(p) in wl for p in pxs):
                    m = rx.search(text)
                    if m:
                        yield path, ln, name, m.group(0), hint
                continue
            if name == "硬编码函数色值":
                for m in rx.finditer(text):
                    if _is_neutral_func_color(m.group(1), m.group(2)):
                        continue
                    if "/" in m.group(2):
                        continue  # 半透明叠层无令牌可用，豁免
                    # rgba 逗号语法带 alpha（第 4 参数）同属半透明叠层，无令牌可用，豁免
                    if m.group(1).lower() == "rgba" and m.group(2).count(",") >= 3:
                        continue
                    yield path, ln, name, m.group(0), hint
                continue
            if name == "重复定义共享类":
                # 仅对 HTML 页内 <style> 生效；CSS 文件定义共享类合法。
                if not path.endswith(".html"):
                    continue
                m = rx.match(text)
                if m:
                    yield path, ln, name, m.group(0).strip(), hint
                continue
            if name == "同义组件":
                if not path.endswith(".html"):
                    continue
                m = rx.match(text)
                if not m:
                    continue
                cls = m.group(1)
                if cls in SHARED_CLASSES:
                    continue  # 规则一已拦，不重复报
                stem = _class_stem(cls)
                if stem and stem in SHARED_STEMS:
                    shared = SHARED_BY_STEM[stem]
                    yield path, ln, name, f".{cls}（同后缀 {stem}，共享层已有 {shared}）", hint
                continue
            m = rx.search(text)
            if m:
                if name == "硬编码色值":
                    if m.group(0).lower() in NEUTRAL_COLORS:
                        continue
                    # 图表色（#1xxx、#7xxx，SVG 数据色）无令牌可用，豁免
                    if re.match(r"#1[0-9a-f]|#7[0-9a-f]", m.group(0), re.IGNORECASE):
                        continue
                yield path, ln, name, m.group(0), hint


def staged_added_lines():
    """取 git 暂存区的新增行（-U0），供 pre-commit 只查本次引入的违规。"""
    out = subprocess.run(
        ["git", "diff", "--cached", "-U0", "--no-color", "--diff-filter=ACM"],
        cwd=str(REPO), capture_output=True, text=True, errors="replace",
    ).stdout
    cur, ln, res = None, 0, []
    for line in out.splitlines():
        if line.startswith("+++ b/"):
            cur = line[6:]
        elif line.startswith("@@"):
            m = re.search(r"\+(\d+)(?:,(\d+))?", line)
            if m:
                ln = int(m.group(1))
        elif cur and line.startswith("+") and not line.startswith("+++"):
            res.append((cur, ln, line[1:]))
            ln += 1
    return res


# ---------- baseline 检查：原型样式散乱（存量登记不阻断，新增阻断） ----------
BASELINE_FILE = REPO / ".ui-style-baseline"


def _extract_primary_classes(css_text: str) -> set[str]:
    """提取 CSS 文本中行首主类名（非后代选择器、非伪类），用于清单脱节校验。"""
    return {m.group(1) for m in re.finditer(r"^\.([\w-]+)(?=[\s,{:.])", css_text, re.M)}


def _has_solid_definition(css_text: str, cls: str) -> bool:
    """判断类在 CSS 里是否有「实体定义」（非纯 ::after/::before 热区锚点）。

    app.css 会给页面私有类补 ::after 触控热区（≥44px），例如 .asset-more::after、
    .coupon__use::after。这些类按规约第 158 批属页面私有，只在共享层放锚点，
    没有实体外观定义，不应被当成「共享组件」要求登记。
    判定：把行里所有 `类::after` / `类::before` 段剔除后，若该类的裸选择器
    （`类 {` 或 `类,` 或 `类.修饰`）仍出现，则视为有实体定义。
    """
    pat_after = re.compile(r"\." + re.escape(cls) + r"::(?:after|before)\b")
    for line in css_text.splitlines():
        if pat_after.search(line) is None:
            continue
        stripped = pat_after.sub("", line)
        # 剔除后行首若还剩本类的裸选择器，说明同一行有实体定义（罕见，保守算有）
        if re.search(r"\." + re.escape(cls) + r"(?=[\s,{:.])", stripped):
            return True
    # 再单独找没有 ::after 的实体规则行；排除纯 position:relative 的热区定位基座
    # （如 `.news-link, .modal__close, .demo-btn { position: relative; }`，
    #  只为让 ::after 锚点生效，按规约第 158 批这类是页面私有的布局保留，不算实体外观）。
    for line in css_text.splitlines():
        if pat_after.search(line) is not None:
            continue
        if re.match(r"^\." + re.escape(cls) + r"(?=[\s,{:.])", line):
            body = line.split("{", 1)[-1].split("}", 1)[0] if "{" in line else ""
            if re.fullmatch(r"\s*position\s*:\s*relative\s*;?\s*", body):
                continue
            return True
    return False


def check_manifest_drift() -> int:
    """规则三：清单脱节校验——app.css 的共享类必须全部登记进 SHARED_CLASSES。

    清单与共享层脱节是规则一/二失效的根本原因（重定义该类不被拦）。
    每次 assert 调用时执行，漂移即阻断，强制补齐清单。
    """
    app_css = ROOT / "app.css"
    if not app_css.exists():
        return 0
    css_text = app_css.read_text(encoding="utf-8", errors="replace")
    app_classes = _extract_primary_classes(css_text)
    # 结构后缀类（-list/-row/-card/-item）按规约故意不登记进 SHARED_CLASSES：
    # 登记会污染 SHARED_STEMS，令同义组件守卫把全站同类后缀误判为重复（踩坑记录①）。
    # 热区锚点类（仅 ::after/::before，无实体定义）按规约第 158 批属页面私有，不登记。
    drift = sorted(
        c for c in (app_classes - set(SHARED_CLASSES))
        if _class_stem(c) is None and _has_solid_definition(css_text, c)
    )
    if drift:
        print(f"=== 清单脱节：app.css 共享类未登记进 SHARED_CLASSES（{len(drift)} 项）===")
        for c in drift:
            print(f"  .{c}")
        print("请补齐 SHARED_CLASSES，否则该类重定义不被拦截。")
        return 1
    return 0


CLASSNAME_BARE = re.compile(r"\.className\s*=\s*(['\"])(is-[\w-]+)\1")


def check_classname_assign() -> int:
    """规则五（第 170 批）：脚本改状态禁止裸 className 覆盖。

    `el.className = 'is-todo'` 会把组件基类一并抹掉：共享层样式静默失效，
    而页面「看起来还在」（状态色仍对），不报任何错。改状态只许
    `classList.add/remove`，或写全「组件基类 + 状态类」。
    """
    hits = []
    for f in sorted(ROOT.glob("*.html")):
        text = f.read_text(encoding="utf-8", errors="replace")
        for i, line in enumerate(text.splitlines(), 1):
            for m in CLASSNAME_BARE.finditer(line):
                hits.append((f.name, i, m.group(2)))
    if hits:
        print(f"=== 脚本裸 className 覆盖：组件基类会被抹掉（{len(hits)} 处）===")
        for name, ln, val in hits:
            print(f"  {name}:{ln} | className = '{val}' | 改 classList 或写全「基类 + 状态类」")
        print("\n断言未通过：脚本裸 className 覆盖会静默抹掉组件基类。")
        return 1
    return 0


def _scan_all(targets):
    """全量扫描目标文件，返回违规列表 [(path, ln, name, val, hint)]。"""
    pairs = []
    for t in targets:
        p = pathlib.Path(t).resolve()
        if not p.exists():
            continue
        files = [p] if p.is_file() else sorted(p.rglob("*"))
        for f in files:
            if f.suffix not in {".vue", ".scss", ".css", ".html"}:
                continue
            if any(part in {".workbuddy", ".hallmark", "node_modules", "unpackage", "dist"}
                   for part in f.parts):
                continue
            for i, line in enumerate(f.read_text(encoding="utf-8", errors="replace").splitlines(), 1):
                pairs.append((str(f.relative_to(REPO)).replace("\\", "/"), i, line))
    return list(_iter_assert_lines(pairs))


def _cmd_assert_baseline(targets):
    """原型样式基线检查：签名 path|rule|value（不带行号，避免行号漂移误报）。

    存量已登记到 .ui-style-baseline 的不阻断；不在基线的新增散乱阻断提交。
    首次运行登记基线，不阻断。
    """
    if not proto_dir_available():
        print("○ 未找到 docs/prototypes，跳过原型样式基线检查（工程代码步骤不受影响）。")
        return 0
    hits = _scan_all(targets)
    sigs = sorted({f"{h[0]}|{h[2]}|{h[3]}" for h in hits})
    if BASELINE_FILE.exists():
        old = {s.strip() for s in BASELINE_FILE.read_text(encoding="utf-8").splitlines() if s.strip()}
        new = [s for s in sigs if s not in old]
        if new:
            new_set = set(new)
            print(f"=== 原型样式基线检查：新增 {len(new)} 条散乱（存量已登记 {len(old)} 条）===")
            for h in hits:
                sig = f"{h[0]}|{h[2]}|{h[3]}"
                if sig in new_set:
                    print(f"  {h[0]}:{h[1]} | {h[2]} | {h[3]!r} | {h[4]}")
            print("\n断言未通过：新增散乱样式，请改用令牌/共享原语后重新提交。")
            return 1
        print(f"原型样式基线检查通过（无新增散乱，存量 {len(old)} 条已登记）。")
        return 0
    BASELINE_FILE.write_text("\n".join(sigs) + ("\n" if sigs else ""), encoding="utf-8")
    print(f"首次运行：已登记 {len(sigs)} 条存量散乱到 .ui-style-baseline，后续新增散乱将被拦截。")
    return 0


def cmd_assert(targets, staged=False, baseline=False):
    if baseline:
        return _cmd_assert_baseline(targets)
    drift_rc = check_manifest_drift()
    cls_rc = check_classname_assign()
    if cls_rc:
        return cls_rc
    if drift_rc:
        return drift_rc
    pairs = []
    if staged:
        # 设计本意（ui-lint.sh 注释）：staged 只查「工程代码」新增硬编码；
        # 原型样式由 --baseline 单独管。故这里按工程边界过滤，避免把
        # ① docs/ 下的叙述性 .md 与原型 .html（含存量被重写行）
        # ② scripts/ 下工具自身内嵌的「检测规则样本」字面量（如 '14px'）
        # 误判为散写硬编码。工程代码仅认 .vue/.scss/.css/.html 且不在 docs/scripts 下。
        ENGINE_SUFFIX = {"vue", "scss", "css", "html"}
        pairs = [(p, ln, t) for p, ln, t in staged_added_lines()
                 if not (p.startswith("docs/") or p.startswith("scripts/"))
                 and p.rsplit(".", 1)[-1].lower() in ENGINE_SUFFIX]
    else:
        for t in targets:
            p = pathlib.Path(t).resolve()
            if not p.exists():
                print(f"跳过不存在的路径 {t}")
                continue
            files = [p] if p.is_file() else sorted(p.rglob("*"))
            for f in files:
                if f.suffix not in {".vue", ".scss", ".css", ".html"}:
                    continue
                if any(part in {".workbuddy", ".hallmark", "node_modules", "unpackage", "dist"}
                       for part in f.parts):
                    continue
                for i, line in enumerate(f.read_text(encoding="utf-8", errors="replace").splitlines(), 1):
                    pairs.append((str(f.relative_to(REPO)).replace("\\", "/"), i, line))
    hits = list(_iter_assert_lines(pairs))
    scope = "暂存新增行" if staged else f"{len(targets)} 个目标（全量存量，非本次引入不阻断）"
    print(f"=== 客观断言（{scope}）：命中 {len(hits)} 条 ===")
    for path, ln, name, val, hint in hits:
        print(f"  {path}:{ln} | {name} | {val!r} | {hint}")
    if hits:
        if staged:
            print("\n断言未通过：本次新增行含硬编码 px/色值，请改用令牌后重新提交。")
            return 1
        print("\n存量问题（非本次引入）：建议随页面重构逐步收敛，不阻断提交。")
        return 0
    print("断言通过。")
    return None


# ---------- assert-engine：前端工程代码硬编码全量闸门（第 151 批，13 §19.0） ----------
ENGINE_BASELINE_FILE = REPO / ".ui-engine-baseline"

# 工程令牌定义层：合法定义 rpx/色值的地方，不纳入散写扫描。
ENGINE_SHARED_LAYER = {
    "tokens.scss", "tokens.css", "index.scss", "index.css",
    "uni.scss", "variables.scss", "iconfont.css",
}

# 工程代码排除目录名
ENGINE_EXCLUDE_DIRS = {"node_modules", "dist", "unpackage", ".git", ".taro"}

# 工程代码扫描根目录
ENGINE_ROOTS = [
    "frontend/itxinfei-onsite-user", "frontend/itxinfei-onsite-therapist",
    "frontend/itxinfei-onsite-merchant", "frontend/itxinfei-onsite-admin",
]

# rpx 白名单：1rpx hairline 边框无令牌可用，豁免。
ENGINE_RPX_WHITELIST = {0, 1}

# 工程硬编码检测规则（rpx 体系，13 §19.0 令牌红线）
ENGINE_RULES = [
    ("硬编码间距rpx",
     re.compile(r"(?:margin|padding|gap|row-gap|column-gap)(?:-\w+)?\s*:\s*[^;]*\d+(?:\.\d+)?rpx"),
     "间距走令牌 var(--space-*)/SCSS 变量，禁止裸 rpx"),
    ("硬编码字号rpx",
     re.compile(r"font-size\s*:\s*[^;]*\d+(?:\.\d+)?rpx"),
     "字号走令牌 var(--text-*)/SCSS 变量，禁止裸 rpx"),
    ("硬编码圆角rpx",
     re.compile(r"border-radius\s*:\s*[^;]*\d+(?:\.\d+)?rpx"),
     "圆角走令牌 var(--radius-*)/SCSS 变量，禁止裸 rpx"),
    ("硬编码色值",
     re.compile(r"#[0-9a-fA-F]{3,8}\b"),
     "颜色走令牌 var(--color-*)，禁止散写语义色"),
    ("硬编码函数色值",
     re.compile(r"(?<![\w.-])(?:rgb|rgba)\s*\(\s*\d{1,3}%?\s*,\s*\d{1,3}%?\s*,\s*\d{1,3}%?\s*\)", re.IGNORECASE),
     "颜色走令牌 var(--color-*)，禁止散写不透明 rgb/rgba"),
]


def _scan_engine_files():
    """扫描 frontend/ 四工程的 .vue/.scss/.css，返回 [(path, ln, text)]。

    用 os.walk + 原地剪枝排除目录，避免 rglob 递归进入 node_modules 导致跨文件系统慢扫。
    """
    pairs = []
    suffixes = (".vue", ".scss", ".css")
    for root_name in ENGINE_ROOTS:
        root = REPO / root_name
        if not root.exists():
            continue
        for dirpath, dirnames, filenames in os.walk(root):
            # 原地剪枝：不进入排除目录（node_modules 等）
            dirnames[:] = [d for d in dirnames if d not in ENGINE_EXCLUDE_DIRS]
            for fn in sorted(filenames):
                if not fn.endswith(suffixes):
                    continue
                if fn in ENGINE_SHARED_LAYER:
                    continue
                f = pathlib.Path(dirpath) / fn
                try:
                    text = f.read_text(encoding="utf-8", errors="replace")
                except Exception:
                    continue
                rel = str(f.relative_to(REPO)).replace("\\", "/")
                for i, line in enumerate(text.splitlines(), 1):
                    pairs.append((rel, i, line))
    return pairs


def _iter_engine_violations(pairs):
    """对工程代码行迭代检测硬编码违规，yield (path, ln, rule, val, hint)。"""
    for path, ln, text in pairs:
        stripped = text.strip()
        # 注释行跳过
        if stripped.startswith("//") or stripped.startswith("/*") or stripped.startswith("*"):
            continue
        # SCSS / CSS 变量定义行视为令牌定义
        if re.match(r"\s*(?:\$|--)[\w-]+\s*:", text):
            continue
        for name, rx, hint in ENGINE_RULES:
            if "rpx" in name:
                for m in rx.finditer(text):
                    nums = [float(n) for n in re.findall(r"(\d+(?:\.\d+)?)rpx", m.group(0))]
                    if nums and all(n in ENGINE_RPX_WHITELIST for n in nums):
                        continue
                    val = next((f"{n}rpx" for n in re.findall(r"(\d+(?:\.\d+)?)rpx", m.group(0))
                                if float(n) not in ENGINE_RPX_WHITELIST), m.group(0))
                    yield path, ln, name, val, hint
                    break
            elif name == "硬编码色值":
                for m in rx.finditer(text):
                    if m.group(0).lower() in NEUTRAL_COLORS:
                        continue
                    yield path, ln, name, m.group(0), hint
                    break
            else:  # 硬编码函数色值
                for m in rx.finditer(text):
                    yield path, ln, name, m.group(0), hint
                    break


def cmd_assert_engine(init=False):
    """前端工程代码硬编码全量闸门（13 §19.0 令牌红线，第 151 批）。

    扫描 frontend/ 四工程的 .vue/.scss/.css，检测裸 rpx/色值。
    --init：首次运行，登记存量基线到 .ui-engine-baseline，不阻断。
    默认：对比基线，新增违规阻断（存量已登记不阻断）。
    """
    pairs = _scan_engine_files()
    hits = list(_iter_engine_violations(pairs))
    sigs = sorted({f"{h[0]}|{h[2]}|{h[3]}" for h in hits})

    if init:
        ENGINE_BASELINE_FILE.write_text(
            "\n".join(sigs) + ("\n" if sigs else ""), encoding="utf-8")
        print(f"已登记 {len(sigs)} 条存量硬编码到 {ENGINE_BASELINE_FILE.name}，后续新增将被拦截。")
        by_rule = collections.Counter(h[2] for h in hits)
        print("分类统计：")
        for rule, cnt in by_rule.most_common():
            print(f"  {rule}: {cnt}")
        return 0

    if not ENGINE_BASELINE_FILE.exists():
        print(f"基线文件 {ENGINE_BASELINE_FILE.name} 不存在，请先运行：")
        print("  python scripts/ui-check.py assert-engine --init")
        return 2

    old = {s.strip() for s in ENGINE_BASELINE_FILE.read_text(encoding="utf-8").splitlines() if s.strip()}
    new_sigs = [s for s in sigs if s not in old]
    fixed = old - set(sigs)

    if new_sigs:
        new_set = set(new_sigs)
        print(f"=== 工程硬编码基线检查：新增 {len(new_sigs)} 条（存量已登记 {len(old)} 条）===")
        for h in hits:
            sig = f"{h[0]}|{h[2]}|{h[3]}"
            if sig in new_set:
                print(f"  {h[0]}:{h[1]} | {h[2]} | {h[3]!r} | {h[4]}")
        print("\n断言未通过：新增硬编码 rpx/色值，请改用设计令牌/SCSS 变量后重新提交。")
        return 1

    msg = f"工程硬编码基线检查通过（无新增，存量 {len(old)} 条已登记"
    if fixed:
        msg += f"，本次修复 {len(fixed)} 条"
    msg += "）。"
    print(msg)
    if fixed:
        print(f"提示：{len(fixed)} 条基线项已修复，可从 {ENGINE_BASELINE_FILE.name} 删除对应行以收紧基线。")
    return 0


# ---------- assert-dup：工程 UI 组件复用闸门（13 §19.1「≥2 页重复必抽公共组件」） ----------
# 背景（第 192 批）：admin/merchant 曾出现 24 处手写同款页头，根因是 13 §19.1 的复用条款
# 既未进入 AGENTS 强制门禁、也无任何可执行检查。本命令把该条款变成客观闸门：
# 跨文件重复出现的连续模板行块 = 未抽公共组件的重复结构，新增即阻断。
DUP_BASELINE_FILE = REPO / ".ui-dup-baseline"
DUP_WINDOW = 8            # 连续非空模板行视为一个「结构块」
DUP_MIN_HITS = 2          # 同一块出现在 ≥2 个位置即判重复


def _engine_vue_templates() -> list:
    """返回 [(rel, [(ln, raw_line), ...])]，仅 <template> 内行（含行号）。"""
    out = []
    for root_name in ENGINE_ROOTS:
        root = REPO / root_name
        if not root.exists():
            continue
        for dirpath, dirnames, filenames in os.walk(root):
            dirnames[:] = [d for d in dirnames if d not in ENGINE_EXCLUDE_DIRS]
            for fn in sorted(filenames):
                if not fn.endswith(".vue"):
                    continue
                f = pathlib.Path(dirpath) / fn
                try:
                    text = f.read_text(encoding="utf-8", errors="replace")
                except Exception:
                    continue
                rel = str(f.relative_to(REPO)).replace("\\", "/")
                lines = []
                inside = False
                for i, line in enumerate(text.splitlines(), 1):
                    s = line.strip()
                    if not inside:
                        if re.match(r"<template\b", s):
                            inside = True
                        continue
                    if re.match(r"</template>", s):
                        break
                    lines.append((i, line))
                if lines:
                    out.append((rel, lines))
    return out


def _tpl_norm(line: str) -> str:
    return re.sub(r"\s+", " ", line.strip())


def _block_meaningful(sig: str) -> bool:
    """过滤平凡块：必须含标签或属性绑定，且不是注释/纯文本。"""
    if "<" not in sig and "class=" not in sig:
        return False
    body = "\n".join(l for l in sig.splitlines()
                     if not l.startswith("<!--") and not l.startswith("//"))
    return len(body.strip()) >= 24


def _cross_project_component_copy(hits: list) -> bool:
    """豁免：不同工程 components/ 下的同名组件副本（跨工程无法共享源码，属既定结构）。"""
    files = {pathlib.Path(h[0]).name for h in hits}
    projects = {h[0].split("/")[1] for h in hits}
    return (
        len(files) == 1
        and len(projects) > 1
        and all("/components/" in h[0] for h in hits)
    )


def collect_dup_blocks(window: int = DUP_WINDOW) -> dict:
    """扫描四端 .vue 模板，返回 {sig: [(rel, start_ln), ...]}（仅出现 ≥2 次者）。

    后处理：①豁免跨工程同名公共组件副本；②命中位置集合完全相同的 sig 合并为一组
    （避免同一段结构被相邻窗口重复上报）。
    """
    seen = collections.defaultdict(list)
    for rel, lines in _engine_vue_templates():
        norm = [(ln, _tpl_norm(t)) for ln, t in lines if _tpl_norm(t)]
        for idx in range(0, max(0, len(norm) - window + 1)):
            block = norm[idx:idx + window]
            sig = "\n".join(t for _, t in block)
            if not _block_meaningful(sig):
                continue
            seen[sig].append((rel, block[0][0]))

    cand = [
        (sig, hits) for sig, hits in seen.items()
        if len(hits) >= DUP_MIN_HITS and not _cross_project_component_copy(hits)
    ]

    groups = {}
    parent = list(range(len(cand)))

    def find(x):
        while parent[x] != x:
            parent[x] = parent[parent[x]]
            x = parent[x]
        return x

    def union(a, b):
        ra, rb = find(a), find(b)
        if ra != rb:
            parent[rb] = ra

    by_file = collections.defaultdict(list)   # rel -> [(ln, idx)]
    for i, (_, hits) in enumerate(cand):
        for rel, ln in hits:
            for ln2, j in by_file[rel]:
                if abs(ln - ln2) < window:
                    union(i, j)
            by_file[rel].append((ln, i))

    clusters = collections.defaultdict(list)
    for i in range(len(cand)):
        clusters[find(i)].append(i)

    for idxs in clusters.values():
        # 代表 = 覆盖行数最多（sig 最长）者；命中集取并集，再按同文件行距归并为「出现区域」
        rep_i = max(idxs, key=lambda i: len(cand[i][0]))
        merged_hits = _merge_hit_lines({h for i in idxs for h in cand[i][1]}, window)
        groups[cand[rep_i][0]] = merged_hits
    return groups


def _merge_hit_lines(hits: set, window: int) -> list:
    """同一文件内相邻窗口的命中会重复上报同一区块，按行距 < window 归并为单个起始行。"""
    by_file = collections.defaultdict(list)
    for rel, ln in hits:
        by_file[rel].append(ln)
    out = []
    for rel, lns in by_file.items():
        lns = sorted(set(lns))
        start = prev = lns[0]
        for ln in lns[1:]:
            if ln - prev >= window:
                out.append((rel, start))
                start = ln
            prev = ln
        out.append((rel, start))
    return sorted(out)




def _fmt_sig(sig: str, limit: int = 6) -> str:
    lines = [l for l in sig.splitlines() if l][:limit]
    return " ⏎ ".join(lines)


def _same_project(hits: list) -> bool:
    """命中是否全部来自同一前端工程（跨工程无法共享源码，只提示不阻断）。"""
    return len({h[0].split("/")[1] for h in hits}) == 1


def cmd_assert_dup(init=False, list_all=False) -> int:
    """工程 UI 组件复用闸门（13 §19.1）。

    默认：对比 .ui-dup-baseline，新增的**同工程内**重复块阻断（存量已登记不阻断）；
          跨工程重复（如 user/therapist 各自 login 页）仅提示，不阻断。
    --init：登记存量基线，不阻断。
    --list：打印全部重复组（含存量），供清理。
    """
    groups = collect_dup_blocks()
    sigs = sorted(groups)
    local_sigs = [s for s in sigs if _same_project(groups[s])]

    if init:
        # sig 为多行指纹，必须用 JSON 序列化；纯文本逐行写会把一个块拆成多行导致比对失效
        DUP_BASELINE_FILE.write_text(
            json.dumps(sigs, ensure_ascii=False) + "\n", encoding="utf-8")
        total_hits = sum(len(v) for v in groups.values())
        print(f"已登记 {len(sigs)} 个重复结构块（共 {total_hits} 处，其中同工程 "
              f"{len(local_sigs)} 个）到 {DUP_BASELINE_FILE.name}，后续新增将被拦截。")
        return 0

    if list_all:
        if not sigs:
            print("组件复用检查：未发现跨页重复结构块。")
            return 0
        print(f"=== 组件复用：{len(sigs)} 个重复结构块（{sum(len(v) for v in groups.values())} 处）===")
        print("【同工程 · 须抽公共组件】")
        shown = False
        for i, sig in enumerate(local_sigs, 1):
            shown = True
            print(f"[{i}] 出现 {len(groups[sig])} 次：")
            for rel, ln in groups[sig][:8]:
                print(f"    {rel}:{ln}")
            if len(groups[sig]) > 8:
                print(f"    ……另 {len(groups[sig]) - 8} 处")
            print(f"    预览: {_fmt_sig(sig)}")
        if not shown:
            print("  （无）")
        cross = [s for s in sigs if s not in set(local_sigs)]
        if cross:
            print("【跨工程 · 仅提示（各工程独立源码，无法共享组件）】")
            for i, sig in enumerate(cross, 1):
                projs = sorted({h[0].split('/')[1] for h in groups[sig]})
                print(f"[{i}] 出现 {len(groups[sig])} 次（{', '.join(projs)}）："
                      f"{_fmt_sig(sig, limit=4)}")
        return 0

    if not DUP_BASELINE_FILE.exists():
        print(f"基线文件 {DUP_BASELINE_FILE.name} 不存在，请先运行：")
        print("  python scripts/ui-check.py assert-dup --init")
        return 2

    raw = DUP_BASELINE_FILE.read_text(encoding="utf-8").strip()
    try:
        old = set(json.loads(raw)) if raw.startswith("[") else \
            {s.strip() for s in raw.splitlines() if s.strip()}   # 兼容旧版纯文本基线
    except json.JSONDecodeError:
        print(f"基线文件 {DUP_BASELINE_FILE.name} 损坏，请运行 assert-dup --init 重新登记。")
        return 2
    new_sigs = [s for s in local_sigs if s not in old]
    if not new_sigs:
        print(f"组件复用基线检查通过（无新增同工程重复块，存量 {len(old)} 个已登记）。")
        return 0

    print(f"=== 组件复用基线检查：新增 {len(new_sigs)} 个同工程重复结构块 ===")
    for sig in new_sigs[:20]:
        hits = groups[sig]
        print(f"  出现 {len(hits)} 次：")
        for rel, ln in hits[:8]:
            print(f"    {rel}:{ln}")
        print(f"    预览: {_fmt_sig(sig)}")
    print("\n断言未通过：同一 UI 结构在同工程 ≥2 处重复出现，违反 13 §19.1"
          "（同一 UI 模式在 ≥2 个页面重复出现 → 必须抽公共组件）。")
    print("处理：抽取到 src/components/ 公共组件后重新提交；如确属合理复用，")
    print(f"      更新 {DUP_BASELINE_FILE.name} 或运行 assert-dup --init 重登基线。")
    return 1


# ---------- dup：跨页重复组件定义（组件单一事实源硬闸门，第 130 批） ----------

def _page_class_defs() -> dict:
    """扫描原型页页内 <style>，返回 {类名: {页文件名}}（仅页内定义，不含共享层）。"""
    defs = collections.defaultdict(set)
    for p in sorted(ROOT.glob("*.html")):
        html = p.read_text(encoding="utf-8", errors="replace")
        for block in re.findall(r"<style[^>]*>(.*?)</style>", html, re.S):
            for line in block.splitlines():
                s = line.strip()
                m = re.match(r"^\.([A-Za-z][\w-]*)", s)
                if m:
                    defs[m.group(1)].add(p.name)
    return defs


def _shared_class_defs() -> set:
    """共享层（app.css/base.css/pc.css/tokens.css）已定义的类名集合。"""
    names = set()
    for f in SHARED_LAYER:
        p = ROOT / f
        if not p.exists():
            continue
        for m in re.finditer(r"\.([A-Za-z][\w-]*)", p.read_text(encoding="utf-8", errors="replace")):
            names.add(m.group(1))
    return names


def _is_full_rule(s: str) -> bool:
    """完整重定义（≥2 条声明且闭合）；单属性覆盖不算，避免误伤后代选择器覆盖。"""
    s = s.strip()
    if "{" not in s or "}" not in s:
        return False
    body = s.split("{", 1)[1].rsplit("}", 1)[0]
    return len([d for d in body.split(";") if d.strip()]) >= 2


_HEAD_CACHE = {}


def _class_in_head(path, cls):
    """该文件在 HEAD 版本里是否已定义这个行首主类。

    区分「既有规则改值」与「新增复制组件」：前者只是改数值（如 --space-md → --page-gutter），
    不应被判为复制；后者是本文件原先没有该组件、本次整段抄进来，才需要阻断。
    """
    if path not in _HEAD_CACHE:
        r = subprocess.run(["git", "show", f"HEAD:{path}"], cwd=str(REPO),
                           capture_output=True, text=True, errors="replace")
        _HEAD_CACHE[path] = r.stdout if r.returncode == 0 else ""
    return bool(re.search(r"^\." + re.escape(cls) + r"(?=[\s,{:.])", _HEAD_CACHE[path], re.M))


def cmd_dup(staged=False):
    """组件复用断言：
    --staged 增量模式（pre-commit 用）：本次暂存新增行里「完整重定义」的类，
      若属共享层已有组件，或其他页也定义 → 判定复制组件，阻断；
    全量模式：列出跨页重复定义的存量清单（不阻断，供分批收敛）。
    仅检查行首主类，后代选择器内的单属性覆盖（如 .deal-row__foot .btn）不误伤。
    """
    defs = _page_class_defs()
    if staged:
        if not proto_dir_available():
            print("○ 未找到 docs/prototypes，跳过组件复用检查（工程代码步骤不受影响）。")
            return 0
        shared = _shared_class_defs()
        hits = []
        for path, ln, text in staged_added_lines():
            if not path.endswith(".html"):
                continue
            # 官网首页（docs/index.html）是独立整站的单页，不属于 docs/prototypes 的
            # _partials 组件体系；类名与原型撞名属正常（均为通用语义名），不按「复制组件」判定。
            if path.replace("\\", "/") == "docs/index.html":
                continue
            s = text.strip()
            m = re.match(r"^\.([A-Za-z][\w-]*)", s)
            if not m or not _is_full_rule(s):
                continue
            c = m.group(1)
            if _class_in_head(path, c):
                continue  # 本文件既有规则改值，不是新增复制
            others = defs.get(c, set()) - {pathlib.Path(path).name}
            if c in shared:
                hits.append((path, ln, c, ["共享层 " + "/".join(sorted(SHARED_LAYER))]))
            elif others:
                hits.append((path, ln, c, sorted(others)))
        print(f"=== 组件复用断言（暂存新增行）：命中 {len(hits)} 条 ===")
        for path, ln, c, where in hits:
            print(f"  {path}:{ln} | .{c} 已在 {', '.join(where)} 定义 | 组件须收敛共享层 app.css 复用，禁止页内复制")
        if hits:
            print("\n断言未通过：本次新增行复制了已有组件类，请收敛到 app.css 后重新提交。")
            return 1
        print("断言通过。")
        return None
    cross = {c: ps for c, ps in defs.items() if len(ps) >= 2}
    print(f"=== 跨页重复组件定义（全量存量）：{len(cross)} 个类 ===")
    for c, ps in sorted(cross.items(), key=lambda kv: (-len(kv[1]), kv[0])):
        print(f"  .{c}  ({len(ps)}页)  {', '.join(sorted(ps))}")
    print("存量不阻断；新增/复制将由 dup --staged 阻断。")
    return 0


# ---------- baseline：截图基线（视觉回归） ----------
BASELINE = TMP / "baseline"


def _slug(url: str) -> str:
    from urllib.parse import urlparse
    p = urlparse(url).path.strip("/").replace("/", "_")
    return re.sub(r"[^\w.-]", "_", p) or "page"


def _pixel_diff_ratio(a: pathlib.Path, b: pathlib.Path):
    try:
        from PIL import Image, ImageChops
    except ImportError:
        return None
    ia, ib = Image.open(a).convert("RGB"), Image.open(b).convert("RGB")
    if ia.size != ib.size:
        return None
    diff = ImageChops.difference(ia, ib)
    h = diff.histogram()
    total = ia.size[0] * ia.size[1] * 3
    zeros = h[0] + h[256] + h[512]
    return (total - zeros) / total if total else 0.0


def _open_page(p, url, width, height):
    b = browser(p)
    pg = b.new_page(viewport={"width": width, "height": height}, device_scale_factor=2)
    pg.goto(url, wait_until="load")
    pg.wait_for_timeout(400)
    return b, pg


def cmd_baseline(action, url=None, name=None, width=390, height=844, threshold=0.01):
    BASELINE.mkdir(exist_ok=True)
    if action == "list":
        for f in sorted(BASELINE.glob("*.png")):
            print(f"  {f.name}  {f.stat().st_size} bytes")
        return 0
    if action not in {"capture", "compare"}:
        print("baseline 子命令：capture | compare | list")
        return 2
    if not url:
        print(f"baseline {action} 需要 url")
        return 2
    from playwright.sync_api import sync_playwright
    name = name or _slug(url)
    base = BASELINE / f"{name}.png"
    with sync_playwright() as p:
        b, pg = _open_page(p, url, width, height)
        if action == "capture":
            pg.screenshot(path=str(base), full_page=True)
            pg.close(); b.close()
            print(f"基线已保存 {base}")
            return 0
        if not base.exists():
            pg.close(); b.close()
            print(f"缺少基线 {base}，请先 baseline capture --name {name}")
            return 2
        now = TMP / f"baseline-now-{name}.png"
        pg.screenshot(path=str(now), full_page=True)
        pg.close(); b.close()
    ratio = _pixel_diff_ratio(base, now)
    if ratio is None:
        same = base.read_bytes() == now.read_bytes()
        print("PIL 不可用，退化为字节比较：" + ("相同" if same else "不同"))
        print(f"  基线 {base}\n  当前 {now}")
        return 0 if same else 1
    print(f"像素差异率 = {ratio:.4%}（阈值 {threshold:.2%}）")
    print(f"  基线 {base}\n  当前 {now}")
    return 0 if ratio <= threshold else 1


# ---------- shot：全页截图 ----------
def shot(names: list[str]) -> None:
    from playwright.sync_api import sync_playwright
    with sync_playwright() as p:
        b = browser(p)
        for name in names:
            f = ROOT / (name if name.endswith(".html") else name + ".html")
            if not f.exists():
                print(f"跳过不存在的文件 {f}")
                continue
            pg = b.new_page(viewport={"width": 390, "height": 1500}, device_scale_factor=2)
            errs = []
            pg.on("pageerror", lambda e: errs.append(str(e)))
            pg.goto(f.as_uri(), wait_until="load")
            pg.wait_for_timeout(400)
            out = TMP / ("shot-" + f.stem + ".png")
            pg.screenshot(path=str(out), full_page=True)
            print(f"{f.name}: {out}  errors={errs}")
            pg.close()
        b.close()


# ---------- edges：全站 page-head 横向边距一致性（12px / --page-gutter 口径） ----------
def edges() -> None:
    """实测每页 .page-head 的左右计算内边距，标出偏离 12px 的页面。

    口径依据 09 §1.4.14 + STYLE-RULES §9：页面横向边距唯一值 12px（--page-gutter，2026-11-17 定版），
    改前全站 11 与 16 混用（c-home 11、其余 16），换页卡片宽 368/358 横跳；此命令使其可自动发现。
    """
    from playwright.sync_api import sync_playwright
    # 口径仅适用 C 端 app 页面（c-*.html）；m/o/merchant/operator/states 是
    # 技师端 / 运营后台 / PC 布局，page-head 为通栏容器（padding 0）属合理分层。
    files = sorted(ROOT.glob("c-*.html"))
    bad = []
    with sync_playwright() as p:
        b = browser(p)
        for f in files:
            pg = b.new_page(viewport={"width": 390, "height": 844})
            try:
                pg.goto(f.as_uri(), wait_until="load")
                pg.wait_for_timeout(80)
                r = pg.evaluate("""()=>{const e=document.querySelector('.page-head');
                    if(!e)return null;const cs=getComputedStyle(e);
                    return {l:cs.paddingLeft,r:cs.paddingRight};}""")
                if r and (r["l"] != "12px" or r["r"] != "12px"):
                    bad.append((f.name, r["l"], r["r"]))
            except Exception:
                pass
            pg.close()
        b.close()
    if bad:
        print("偏离 12px 口径的 page-head：")
        for name, l, r in bad:
            print(f"  {name:32s} 左={l:7s} 右={r}")
    print(f"检查 {len(files)} 页，偏离 {len(bad)} 页（0 为全站一致）")


def typecheck() -> None:
    """字号体系合规（09 §1.4.16）：页面禁止硬编码 font-size px，禁止已废弃语义别名。

    字号唯一来源 tokens.css 的 --text-* 9 级步长 + 3 个真机语义扩展。
    发现硬编码即报错；存量 SVG 的 line-height 特例不在此检查范围。
    """
    dead = ("text-display", "text-display-s", "text-section", "text-title", "text-lead")
    file_hits = []
    for f in sorted(ROOT.glob("*.html")):
        s = f.read_text(encoding="utf-8")
        hard = re.findall(r"font-size:\s*([0-9.]+px)", s)
        alias = [a for a in dead if f"var(--{a})" in s]
        if hard or alias:
            file_hits.append((f.name, hard, alias))
    if file_hits:
        print("字号违规（硬编码 px / 废弃别名）：")
        for name, hard, alias in file_hits:
            print(f"  {name:30s} 硬编码={hard or '-'} 废弃别名={alias or '-'}")
    print(f"检查 {len(list(ROOT.glob('*.html')))} 页，违规 {len(file_hits)} 页（0 为合规）")
    return 1 if file_hits else 0


def iconcheck() -> None:
    """图标规范合规（09 §1.4.17）：高频重复 SVG 必须走 sprite 的 <use> 引用。

    检查两类回退：①出现新的重复 SVG 块（同样图形抄 ≥2 份）；②<use> 的 href
    指向的 symbol 在权威库 icons-sprite.inc 中不存在（悬空引用）。
    """
    inc = ROOT / "icons-sprite.inc"
    if not proto_dir_available():
        print("○ 未找到 docs/prototypes，跳过图标单一来源检查（工程代码步骤不受影响）。")
        return 0
    if not inc.exists():
        print("缺少权威图标库 icons-sprite.inc，无法校验")
        return 1
    symbol_ids = set(re.findall(r'<symbol id="([^"]+)"', inc.read_text(encoding="utf-8")))
    norms = collections.defaultdict(list)
    dangling = []
    for f in sorted(ROOT.glob("*.html")):
        s = f.read_text(encoding="utf-8")
        page_syms = set(re.findall(r'<symbol id="([^"]+)"', s))  # 本页 sprite 实际注入的 symbol
        for m in re.finditer(r"<svg\b[^>]*>.*?</svg>", s, re.S):
            block = re.sub(r"\s+", " ", m.group(0)).strip()
            if "<use " in block or 'class="sprite-defs"' in block:  # use 引用与注入的 symbol 库都不算重复 SVG
                continue
            norms[block].append(f.name)
        for href in re.findall(r'<use href="#([^"]+)"', s):
            # 三向一致：<use> 引用的 id 必须同时存在于【本页 sprite】与【权威库】。
            # 只查权威库会漏掉「库里有的图标本页没注入」→ 渲染成空白（c-confirm 返回箭头踩过）。
            if href not in page_syms:
                dangling.append((f.name, href, "本页 sprite 未定义，渲染为空白"))
            elif href not in symbol_ids:
                dangling.append((f.name, href, "权威库 icons-sprite.inc 缺此 symbol"))
    repeats = [(len(v), k) for k, v in norms.items() if len(v) >= 2]
    if repeats:
        print("发现重复 SVG（应转为 sprite 引用）：")
        for n, k in sorted(repeats, reverse=True)[:10]:
            d = re.search(r'd="([^"]{0,40})', k)
            print(f"  x{n:3d} {(d.group(1) if d else k[:40])}")
    if dangling:
        print("悬空 use 引用（本页 sprite 或权威库缺 symbol）：")
        for name, href, why in dangling[:10]:
            print(f"  {name}: #{href} —— {why}")
    print(f"权威 symbol {len(symbol_ids)} 个，重复图形 {len(repeats)} 种，悬空引用 {len(dangling)} 处（0/0 为合规）")
    return 1 if repeats or dangling else 0


def a11y() -> None:
    """可访问性与触控热区合规（09 §1.4.18）。

    检查两类违规（排除原型评审条 .proto-bar 与 aria-hidden 装饰容器）：
    ①纯图标 button 缺 aria-label（屏幕阅读器无可访问名）——全站；
    ②触控端页面（c-* / t-* / index / technician / merchant）上，已知热区扩展类
      （app.css ::after 外扩 ≥44）之外的可见可点元素 < 44×44。
      PC 控制台页（m-*/o-*/operator/states）鼠标精度场景不参与热区闸门，仅查 aria-label。
    任何页面 evaluate 失败一律计为违规并打印，绝不静默跳过。
    """
    from playwright.sync_api import sync_playwright

    files = sorted(ROOT.glob("*.html"))
    hit_ext = sorted({"head-back", "icon-btn", "star-btn", "chip", "btn",
                      "coupon__use", "merchant__action", "topbar__user", "proj-tab",
                      "service-card__book", "tt-back", "hero__close", "hero__back", "hero__feed",
                      "profile__fav", "field__clear", "field__resend", "asset-more", "head-action",
                      "upload-tile__del", "head-demo", "gift__more", "search__city", "search__btn",
                      "filter", "head-clear", "head-manage", "news-link", "modal__close",
                      "demo-btn", "tab-btn", "stage__link", "sort-item", "month-bar__btn",
                      "month-bar__today", "switch", "head-share", "profile__follow", "cta-btn",
                      "search-box", "filter-btn", "tt-header__filter", "tt-refresh",
                      "day-detail__edit", "tt-rest", "proj-more__link", "grab-card__cta", "tt-search",
                      "msg__act", "tt-header__mark", "onboard-entry__link"})
    mobile_re = re.compile(r"^(c-|t-|index|technician|merchant)")
    js = """([flagSmall, extList])=>{
      const inProto = el => el.closest('.proto-bar');
      const inDecor = el => el.closest('[aria-hidden="true"]');
      const EXT = new Set(extList);
      const noLabel = [], small = [];
      document.querySelectorAll('button,a,[role=button]').forEach(el=>{
        if(el.offsetParent===null||inProto(el)||inDecor(el))return;
        const r = el.getBoundingClientRect();
        if(r.width<=0||r.height<=0)return;
        const text=(el.textContent||'').trim();
        const labeled=el.getAttribute('aria-label')||el.getAttribute('title')||el.querySelector('svg[aria-label]');
        const cls=(typeof el.className==='string'?el.className:'').trim().split(/\\s+/)[0]||'(none)';
        if(!text&&!labeled) noLabel.push(cls);
        const agreeLink = el.tagName==='A' && el.closest('.agreement,.agree,.promise-row,.panel-head,.staff__more,.sheet__head');
        if(flagSmall && (r.width<44||r.height<44) && !EXT.has(cls) && !agreeLink)
          small.push(cls+':'+Math.round(r.width)+'x'+Math.round(r.height));
      });
      return {noLabel, small};}"""
    no_label, small, errors = [], [], []
    with sync_playwright() as p:
        b = browser(p)
        for f in files:
            pg = b.new_page(viewport={"width": 390, "height": 844})
            try:
                pg.goto(f.as_uri(), wait_until="load")
                pg.wait_for_timeout(60)
                args = [mobile_re.match(f.stem) is not None, hit_ext]
                r = pg.evaluate(js, args)
                for cls in r["noLabel"]:
                    no_label.append((f.name, cls))
                for x in r["small"]:
                    small.append((f.name, x))
            except Exception as e:
                errors.append((f.name, str(e)[:80]))
            pg.close()
        b.close()
    if no_label:
        print("纯图标 button 缺 aria-label：")
        for name, cls in no_label[:15]:
            print(f"  {name}: {cls}")
    if small:
        print("触控端热区 <44 且未纳入扩展名单：")
        for name, x in small[:15]:
            print(f"  {name}: {x}")
    if errors:
        print("页面检查失败（计为违规，不静默跳过）：")
        for name, e in errors:
            print(f"  {name}: {e}")
    print(f"缺 aria-label {len(no_label)} 处，热区未覆盖 {len(small)} 处，检查失败 {len(errors)} 页（0/0/0 为合规）")
    return 1 if no_label or small or errors else 0


# ---------- cardpad：卡片贴边硬闸门 ----------
def cardpad() -> None:
    """卡片内边距硬闸门（09 §1.4.14 卡片基准 / .impeccable.md 卡片基准）。

    .card / .panel 默认 16px 内边距（--space-md）；铺满卡面的媒体 / 通栏内容
    必须显式使用 .card--flush / .panel--flush。计算 padding 四边全 0 且未挂
    --flush 的卡片即报违规——states 的 .panel.card 漏修饰类贴边即此命令防。
    """
    from playwright.sync_api import sync_playwright
    files = sorted(ROOT.glob("*.html"))
    js = r"""()=>{
      const bad=[];
      document.querySelectorAll('.card,.panel').forEach(el=>{
        if(el.closest('.proto-bar'))return;
        const cs=getComputedStyle(el);
        const p=[cs.paddingTop,cs.paddingRight,cs.paddingBottom,cs.paddingLeft];
        if(!p.every(x=>x==='0px'))return;
        const cls=(typeof el.className==='string'?el.className:'').trim();
        if(/\b(card--flush|panel--flush)\b/.test(cls))return;
        bad.push(el.tagName.toLowerCase()+'.'+cls.split(/\s+/).join('.'));
      });
      return bad;}"""
    bad, errors = [], []
    with sync_playwright() as p:
        b = browser(p)
        for f in files:
            pg = b.new_page(viewport={"width": 390, "height": 844})
            try:
                pg.goto(f.as_uri(), wait_until="load")
                pg.wait_for_timeout(60)
                for sel in pg.evaluate(js):
                    bad.append((f.name, sel))
            except Exception as e:
                errors.append((f.name, str(e)[:80]))
            pg.close()
        b.close()
    if bad:
        print("卡片贴边（padding 0 且未挂 --flush，需补修饰类或显式 --flush）：")
        for name, sel in bad[:20]:
            print(f"  {name}: {sel}")
        if len(bad) > 20:
            print(f"  ... 其余 {len(bad) - 20} 处")
    if errors:
        print("页面检查失败（计为违规，不静默跳过）：")
        for name, e in errors:
            print(f"  {name}: {e}")
    print(f"检查 {len(files)} 页，贴边 {len(bad)} 处，失败 {len(errors)} 页（0/0 为合规）")
    return 1 if bad or errors else 0


def main() -> None:
    ap = argparse.ArgumentParser(description="心飞到家 · 静态原型 UI 验收工具")
    sub = ap.add_subparsers(dest="cmd", required=True)
    sub.add_parser("audit", help="硬编码 / 同名不同值审查")
    s_snap = sub.add_parser("snapshot", help="计算样式快照")
    s_snap.add_argument("tag", help="标签，如 before / after")
    s_diff = sub.add_parser("diff", help="对比两个快照")
    s_diff.add_argument("a")
    s_diff.add_argument("b")
    sub.add_parser("regress", help="全站 JS 异常回归")
    sub.add_parser("measure", help="详情页卡片左右边距实测")
    sub.add_parser("edges", help="全站 page-head 横向边距一致性检查（12px / --page-gutter 口径）")
    sub.add_parser("cardpad", help="卡片贴边硬闸门（.card/.panel 计算 padding 0 且未挂 --flush）")
    sub.add_parser("type", help="字号体系合规（禁硬编码 px / 废弃别名）")
    sub.add_parser("icon", help="图标规范合规（禁重复 SVG / 悬空 use 引用）")
    sub.add_parser("a11y", help="可访问性与触控热区合规（aria-label / ≥44px 命中区）")
    s_shot = sub.add_parser("shot", help="全页截图")
    s_shot.add_argument("names", nargs="+")
    s_assert = sub.add_parser("assert", help="工程代码客观断言（禁硬编码 px/色值）")
    s_assert.add_argument("targets", nargs="*", help="文件或目录；空 + --staged 扫暂存新增行")
    s_assert.add_argument("--staged", action="store_true", help="只扫 git 暂存新增行（pre-commit 用）")
    s_assert.add_argument("--baseline", action="store_true", help="原型样式基线检查（存量登记不阻断，新增散乱阻断）")
    s_dup = sub.add_parser("dup", help="跨页重复组件定义检查（--staged 增量阻断，组件单一事实源）")
    s_dup.add_argument("--staged", action="store_true", help="只查暂存新增行（pre-commit 用）")
    s_ae = sub.add_parser("assert-engine", help="前端工程硬编码全量闸门（rpx/色值，基线冻结+新增阻断）")
    s_ae.add_argument("--init", action="store_true", help="首次登记存量基线到 .ui-engine-baseline")
    s_ad = sub.add_parser("assert-dup", help="工程 UI 组件复用闸门（跨页重复结构，13 §19.1，基线冻结+新增阻断）")
    s_ad.add_argument("--init", action="store_true", help="首次登记存量基线到 .ui-dup-baseline")
    s_ad.add_argument("--list", action="store_true", help="打印全部重复组（含存量），供清理")
    s_bl = sub.add_parser("baseline", help="截图基线（视觉回归）")
    s_bl.add_argument("action", choices=["capture", "compare", "list"])
    s_bl.add_argument("url", nargs="?")
    s_bl.add_argument("--name", help="基线名（默认取 URL 路径）")
    s_bl.add_argument("--width", type=int, default=390)
    s_bl.add_argument("--height", type=int, default=844)
    s_bl.add_argument("--threshold", type=float, default=0.01, help="像素差异率阈值，默认 1%%")
    args = ap.parse_args()
    dispatch = {
        "audit": audit, "snapshot": lambda: snapshot(args.tag), "diff": lambda: diff(args.a, args.b),
        "regress": regress, "measure": measure, "edges": edges, "cardpad": cardpad,
        "type": typecheck, "icon": iconcheck, "a11y": a11y, "shot": lambda: shot(args.names),
        "assert": lambda: cmd_assert(args.targets, args.staged, args.baseline),
        "dup": lambda: cmd_dup(args.staged),
        "assert-engine": lambda: cmd_assert_engine(args.init),
        "assert-dup": lambda: cmd_assert_dup(args.init, args.list),
        "baseline": lambda: cmd_baseline(args.action, args.url, args.name, args.width, args.height, args.threshold),
    }
    rc = dispatch[args.cmd]()
    if rc:
        sys.exit(rc)


if __name__ == "__main__":
    try:
        main()
    except ImportError as e:
        print(f"缺少依赖：{e}；请先 pip install playwright 并安装 Chrome", file=sys.stderr)
        sys.exit(2)
