#!/usr/bin/env python3
"""令牌化替换工具：把 .vue style 块中的裸 rpx 替换为 uni.scss SCSS 变量（13 §19.1，第 151 批）
用法：python3 scripts/tokenize-rpx.py <file.vue> [--dry-run]
口径：2rpx = 1px（375 设计稿），映射见 src/uni.scss rpx 映射层
规则：
  - 间距属性(margin/padding/gap/row-gap/column-gap)：按刻度精确匹配或就近归约
  - 字号属性(font-size)：按字阶精确匹配或就近归约
  - 圆角属性(border-radius)：≥28rpx 视为胶囊形 → $radius-pill；否则按刻度归约
  - 已含 $ 的行跳过；height/width/line-height 不处理（不在闸门管辖）
  - 色值不处理（需人工语义判断）
"""
import re
import sys

SPACING_MAP = {
    4: '$space-3xs', 6: '$space-tight', 8: '$space-2xs', 10: '$space-tight',
    12: '$space-tight', 16: '$space-xs', 20: '$space-snug', 24: '$space-sm',
    28: '$space-md', 30: '$space-md', 32: '$space-md', 36: '$space-md',
    40: '$space-lg', 48: '$space-lg', 56: '$space-xl', 64: '$space-xl',
    96: '$space-2xl', 120: '$space-3xl', 128: '$space-3xl', 192: '$space-4xl',
}
FONT_MAP = {
    20: '$text-2xs', 22: '$text-2xs', 24: '$text-xs', 26: '$text-sm',
    28: '$text-md', 30: '$text-control', 32: '$text-base', 34: '$text-lg',
    36: '$text-lg', 40: '$text-xl', 44: '$text-title-xl', 48: '$text-2xl',
    56: '$text-3xl', 80: '$text-display-xl',
}
RADIUS_MAP = {
    3: '$radius-2xs', 6: '$radius-2xs', 8: '$radius-2xs', 12: '$radius-2xs',
    16: '$radius-xs', 20: '$radius-card', 24: '$radius-card',
    # ≥28rpx 在代码中统一 → $radius-pill（胶囊形判定）
}

SPACING_PROPS = r'margin|padding|gap|row-gap|column-gap|margin-top|margin-bottom|margin-left|margin-right|padding-top|padding-bottom|padding-left|padding-right'


def replace_rpx_in_value(value: str, rpx_map: dict) -> str:
    """把值中的 Nrpx 替换为映射变量，1rpx hairline 豁免"""
    def sub(m):
        n = int(m.group(1))
        if n <= 1:
            return m.group(0)
        if n in rpx_map:
            return rpx_map[n]
        return m.group(0)  # 无映射则保留
    return re.sub(r'(\d+)rpx', sub, value)


def process_line(line: str) -> tuple[str, int]:
    """处理一行 SCSS，返回(新行, 替换次数)。不锚定行首，支持多属性行"""
    count = 0

    def make_sub(rpx_map, is_radius=False):
        def _sub(m):
            nonlocal count
            prefix, val, suffix = m.group(1), m.group(2), m.group(3)
            if 'rpx' not in val or '$' in val:
                return m.group(0)
            if is_radius:
                def sub_r(m2):
                    n = int(m2.group(1))
                    if n <= 1:
                        return m2.group(0)
                    if n >= 28:
                        return '$radius-pill'
                    if n in rpx_map:
                        return rpx_map[n]
                    return m2.group(0)
                new_val = re.sub(r'(\d+)rpx', sub_r, val)
            else:
                new_val = replace_rpx_in_value(val, rpx_map)
            if new_val != val:
                count += 1
                return prefix + new_val + suffix
            return m.group(0)
        return _sub

    # font-size: 值;
    line = re.sub(r'(font-size\s*:\s*)([^;]+)(;)', make_sub(FONT_MAP), line)
    # border-radius: 值;
    line = re.sub(r'(border-radius\s*:\s*)([^;]+)(;)', make_sub(RADIUS_MAP, is_radius=True), line)
    # 间距属性: 值;
    line = re.sub(r'((?:' + SPACING_PROPS + r')\s*:\s*)([^;]+)(;)', make_sub(SPACING_MAP), line)
    return line, count


def main():
    if len(sys.argv) < 2:
        print('用法: python3 scripts/tokenize-rpx.py <file.vue> [--dry-run]')
        sys.exit(1)
    path = sys.argv[1]
    dry = '--dry-run' in sys.argv
    with open(path, encoding='utf-8') as f:
        lines = f.readlines()
    in_style = False
    total = 0
    out = []
    for line in lines:
        if '<style' in line:
            in_style = True
            out.append(line)
            continue
        if '</style>' in line:
            in_style = False
            out.append(line)
            continue
        if in_style:
            new_line, cnt = process_line(line)
            total += cnt
            out.append(new_line)
        else:
            out.append(line)
    if dry:
        print(f'[DRY] {path}: {total} 处替换')
    else:
        with open(path, 'w', encoding='utf-8', newline='') as f:
            f.writelines(out)
        print(f'{path}: {total} 处替换')
    sys.exit(0)


if __name__ == '__main__':
    main()