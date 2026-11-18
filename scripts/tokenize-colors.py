#!/usr/bin/env python3
"""色值令牌化替换工具：把散写 hex 色值替换为 var(--color-*) 令牌（13 §19.1，第 151 批）
用法：python3 scripts/tokenize-colors.py <file> [--dry-run]
中性色（#fff/#333/#999/#666/#ccc/#bbb/#eee/#000 等）豁免不替换。
"""
import re
import sys

COLOR_MAP = {
    '#084b39': 'var(--color-accent-ink)',
    '#0c6b50': 'var(--color-accent-ink)',
    '#1a1a1a': 'var(--color-ink)',
    '#5b6b65': 'var(--color-muted)',
    '#b8860b': 'var(--color-gold-ink)',
    '#b88230': 'var(--color-gold-ink)',
    '#c0c4cc': 'var(--color-rule-strong)',
    '#d4ede4': 'var(--color-accent-mid)',
    '#d4f0e5': 'var(--color-accent-mid)',
    '#ddd': 'var(--color-rule)',
    '#e0e0e0': 'var(--color-rule)',
    '#e4e7ed': 'var(--color-rule)',
    '#e8730c': 'var(--color-alert-cta)',
    '#e8f5ef': 'var(--color-accent-mid)',
    '#f0f0f0': 'var(--color-rule)',
    '#f0f7f4': 'var(--color-accent-mid)',
    '#f5a623': 'var(--color-star)',
    '#f5f6f8': 'var(--color-page-bg)',
    '#f8f9fa': 'var(--color-paper-2)',
    '#fef6e0': 'var(--color-gold)',
    '#52c41a': 'var(--color-success)',
    '#07c160': 'var(--color-success)',
    '#1890ff': 'var(--color-icon-blue)',
    '#722ed1': 'var(--color-tag-purple)',
    '#f5222d': 'var(--color-alert)',
    '#f56c6c': 'var(--color-alert-text)',
    '#faad14': 'var(--color-star)',
    '#ff4d4f': 'var(--color-alert)',
    '#fff8e6': 'var(--color-warn-soft)',
    '#fef0f0': 'var(--color-alert-soft)',
    '#f5f5f5': 'var(--color-paper-2)',
    '#f9f9f9': 'var(--color-paper-2)',
    '#fefefe': 'var(--color-paper)',
    '#4a90d9': 'var(--color-gender-male)',
    '#e8739e': 'var(--color-gender-female)',
}


def main():
    if len(sys.argv) < 2:
        print('用法: python3 scripts/tokenize-colors.py <file> [--dry-run]')
        sys.exit(1)
    path = sys.argv[1]
    dry = '--dry-run' in sys.argv
    with open(path, encoding='utf-8') as f:
        text = f.read()
    total = 0
    for hex_val, token in sorted(COLOR_MAP.items(), key=lambda x: -len(x[0])):
        # 长值优先，避免 #ddd 匹配到 #ddd123 的一部分；用负向前瞻防误匹配
        pattern = re.escape(hex_val) + r'(?![0-9a-fA-F])'
        new_text, n = re.subn(pattern, token, text, flags=re.IGNORECASE)
        total += n
        text = new_text
    if dry:
        print(f'[DRY] {path}: {total} 处色值替换')
    else:
        with open(path, 'w', encoding='utf-8', newline='') as f:
            f.write(text)
        print(f'{path}: {total} 处色值替换')
    sys.exit(0)


if __name__ == '__main__':
    main()