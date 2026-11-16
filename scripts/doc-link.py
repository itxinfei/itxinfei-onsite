#!/usr/bin/env python3
"""文档联动清单：改某类文档前，列出需要同步的文档与核对项。

口径来源：AGENTS.md §1/§7、12-文件管理说明.md、45-需求实现追踪矩阵.md。
用途：把「人肉六向对账」变成「工具提示 + 人工确认」，减少文档重复劳动。

用法：
  python scripts/doc-link.py --list          # 查看分层全表
  python scripts/doc-link.py --check         # 自校验：docs/*.md 与 LAYERS 是否一致
  python scripts/doc-link.py 08              # 查某文档的联动清单
  python scripts/doc-link.py 08 07 35        # 多个文档
"""
from __future__ import annotations

import pathlib
import re
import sys

REPO = pathlib.Path(__file__).resolve().parent.parent
DOCS = REPO / "docs"

# 分层口径：契约层严格维护；快照层唯一现状源；报告层归档不主动维护。
LAYERS = {
    "契约层": ["02", "03", "04", "07", "08", "10", "13", "21", "22", "23", "24", "25", "29", "35"],
    "快照层": ["42", "44", "45"],
    "体验UI层": ["09", "30", "31", "32", "33", "36", "37", "38", "39", "40"],
    "决策层": ["01", "05", "06"],
    "治理入口层": ["00", "11", "12"],
    "工程支撑层": ["15", "16", "17", "18", "19", "20", "26", "27", "28", "41"],
    "报告归档层": ["34", "46", "47", "48", "49", "50", "51"],
}

# 各层改动时必须联动核对的清单（按优先级排序）。
LINKS = {
    "契约层": [
        "45-需求实现追踪矩阵.md —— 对应功能行（六向对账：功能→接口→表→状态→UI→验收）",
        "05-项目决策文档.md —— 若涉及业务口径/新裁决，须登记",
        "本文件头部计数（如 07 表数 / 08 HTTP·WS·端点数 / 24 错误码数 / 35 参数数）",
        "02-技术选型与架构设计.md / 03-数据库与核心技术方案.md / 04-合规与资金专项方案.md —— 技术基线与合规口径",
        "17-测试策略与验收标准.md —— 验收项",
        "11-开发计划与交付.md —— 里程碑范围",
        "00-README.md / 12-文件管理说明.md —— 索引与计数回写",
    ],
    "快照层": [
        "45-需求实现追踪矩阵.md 自身 —— 唯一现状快照源，改动只落这里",
        "42-竞品缺口补齐路线图.md / 44-核心功能缺口闭环补充设计.md —— 与 45 §8 账本对账",
        "05-项目决策文档.md —— 若同时产生新裁决，登记",
    ],
    "体验UI层": [
        "45-需求实现追踪矩阵.md —— 对应 UI 行",
        "09-原型与UI规范.md —— 令牌/口径（36-40 布局为契约层）",
        "docs/prototypes/ —— 原型是否需同步（原型冻结后只改工程，见 .impeccable.md）",
        "对应工程目录 frontend/xfdj-* —— 实现是否已对齐",
    ],
    "决策层": [
        "45-需求实现追踪矩阵.md —— 裁决落账",
        "07/08/25/24/35 —— 裁决影响到的契约文档正文",
        "01-需求规格说明书.md / 06-市场调研与需求分析.md —— 业务口径源头同步",
        "00-README.md / 12-文件管理说明.md —— 索引计数",
    ],
    "治理入口层": [
        "全库计数锚点 —— 00/12 头部与各文档头部需一致",
        "11-开发计划与交付.md —— 里程碑范围与进度",
        "45-需求实现追踪矩阵.md —— 现状快照",
    ],
    "工程支撑层": [
        "契约层文档（02/03/04/07/08/10/13/21/22/23/24/25/29/35）—— 工程约束不得与契约冲突",
        "17-测试策略与验收标准.md —— 验收与覆盖率门禁",
        "00-README.md / 12-文件管理说明.md —— 索引与计数回写",
    ],
    "报告归档层": [
        "无强制联动 —— 归档文档不主动维护，按需只读引用",
    ],
}


def doc_name(num: str) -> str:
    for f in DOCS.glob("*.md"):
        if f.name.startswith(num + "-"):
            return f.name
    return f"{num}-（未找到）"


def layer_of(num: str) -> str:
    for layer, nums in LAYERS.items():
        if num in nums:
            return layer
    return "未分层"


def cmd_check() -> int:
    """校验 docs/*.md 与 LAYERS 是否一致：报告重复登记 / 未登记 / 登记但缺文件。"""
    md_files = sorted(p.name for p in DOCS.glob("*.md"))
    nums: dict[str, list[str]] = {}
    for name in md_files:
        m = re.match(r"^(\d{2})-", name)
        if m:
            nums.setdefault(m.group(1), []).append(name)

    registered: dict[str, str] = {}
    dup: list[tuple[str, str, str]] = []
    for layer, ns in LAYERS.items():
        for n in ns:
            if n in registered:
                dup.append((n, registered[n], layer))
            else:
                registered[n] = layer

    missing = [(n, layer) for n, layer in registered.items() if n not in nums]
    unreg = [(n, names[0]) for n, names in nums.items() if n not in registered]

    print("=== 分层自校验（docs 清单 vs LAYERS）===")
    print(f"docs/*.md 实测 {len(md_files)} 份；LAYERS 登记 {len(registered)} 份")

    problems = []
    if dup:
        problems.append(("重复登记（同一编号出现在多层）", dup))
    if unreg:
        problems.append(("未登记（docs 有文件但 LAYERS 无）", unreg))
    if missing:
        problems.append(("登记但缺文件（LAYERS 有但 docs 无）", missing))

    if not problems:
        print("OK：docs 清单与分层一致，无重复 / 未登记 / 失效编号。")
        return 0
    for kind, items in problems:
        print(f"\n[{kind}]")
        for it in items:
            print(f"  {it}")
    print("\n修法：只改 scripts/doc-link.py 的 LAYERS，勿在文档中另写分层口径。")
    return 1


def main() -> None:
    args = sys.argv[1:]
    if "--check" in args:
        sys.exit(cmd_check())
    if not args or "--list" in args:
        print("=== 文档分层全表 ===")
        for layer, nums in LAYERS.items():
            print(f"\n[{layer}] {len(nums)} 份")
            for n in nums:
                print(f"  {doc_name(n)}")
        print("\n用法：python scripts/doc-link.py 08 [07 ...]")
        return

    for num in args:
        if not re.fullmatch(r"\d{2}", num):
            print(f"跳过无法识别的参数：{num}")
            continue
        layer = layer_of(num)
        print(f"\n【{doc_name(num)}】分层：{layer}")
        if layer == "报告归档层":
            print("  归档文档：不主动维护，按需只读引用。")
            continue
        print("  改动需联动核对：")
        for i, item in enumerate(LINKS.get(layer, []), 1):
            print(f"    {i}. {item}")
        print("  提示：先读 12-文件管理说明.md §0 与 45-需求实现追踪矩阵.md §8；改完在 45 登记。")


if __name__ == "__main__":
    main()
