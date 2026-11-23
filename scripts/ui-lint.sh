#!/usr/bin/env bash
# UI 静态断言（客观规则，替代人工看图）：
#   1) 工程代码：只扫暂存新增行（硬编码 px/色值）
#   2) 工程代码：全量基线闸门（rpx/色值，存量冻结+新增阻断，13 §19.0，第 151 批）
#   3) 工程代码：组件复用闸门（同工程重复结构块新增阻断，13 §19.1，第 192 批）
#   4) 原型样式：基线检查（存量登记不阻断，新增散乱阻断）
#   5) 原型组件复用：暂存新增行不得复制其他页组件类（单一事实源）
#   6) 图标单一来源 / 组件模板校验
# 与 pre-commit 的机密扫描互补；规则与口径见 .impeccable.md「UI 事实源与冻结规则」。
#
# 退出码：0 通过；1 命中违规或环境缺失（Python / node 不可用即视为环境不满足，不静默放行）。
# 由 pre-commit 捕获输出统一阻断。
set -uo pipefail
root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

# 探测可用 Python：避开 WindowsApps 的 python stub（运行返回 49 且无输出，致断言空转）。
detect_py() {
  for c in python3.12 python3 python; do
    if command -v "$c" >/dev/null 2>&1 && "$c" -c 'import sys' >/dev/null 2>&1; then
      command -v "$c"; return 0
    fi
  done
  for p in "$HOME/.local/bin/python3.12" "/usr/bin/python3"; do
    [ -x "$p" ] && "$p" -c 'import sys' >/dev/null 2>&1 && { echo "$p"; return 0; }
  done
  return 1
}
if ! PY="$(detect_py)"; then
  echo "✗ UI 断言未执行：未探测到可用 Python（需 3.12+，见 .impeccable.md 前置要求）——闸门按未通过处理，禁止静默放行。" >&2
  exit 1
fi

rc=0
# 1) 工程代码：暂存新增行
"$PY" "$root/scripts/ui-check.py" assert --staged || rc=1
# 2) 工程代码：全量基线闸门（rpx/色值，存量冻结+新增阻断，13 §19.0，第 151 批）
"$PY" "$root/scripts/ui-check.py" assert-engine || rc=1
# 3) 工程代码：组件复用闸门（同工程重复结构块，存量冻结+新增阻断；跨工程仅提示）
"$PY" "$root/scripts/ui-check.py" assert-dup || rc=1
# 4) 原型样式：基线检查
"$PY" "$root/scripts/ui-check.py" assert "$root/docs/prototypes" --baseline || rc=1
# 5) 原型组件复用：暂存新增行不得复制其他页组件类（单一事实源硬闸门，第 130 批）
"$PY" "$root/scripts/ui-check.py" dup --staged || rc=1
# 6) 图标单一来源：use 引用 ⊂ 本页 sprite ⊂ 权威库 icons-sprite.inc，禁止手抄重复图形（第 185 批）
"$PY" "$root/scripts/ui-check.py" icon || rc=1
# 7) 原型组件模板：页面区块必须与 _partials 模板一致，marker 外不得手抄组件结构（第 148 批）
# 步骤 4-7 为原型侧检查，依赖 docs/prototypes/（按 AGENTS §8 不发布，读者克隆后缺失）——
# 缺失时跳过且不阻断，工程代码步骤 1-3 仍执行；参见 ui-check.py proto_dir_available()。
if [ ! -d "$root/docs/prototypes" ]; then
  echo "○ 未找到 docs/prototypes，跳过原型侧检查（步骤 4-7；工程代码步骤 1-3 仍执行）。"
elif command -v node >/dev/null 2>&1; then
  node "$root/scripts/build-prototypes.mjs" --check || rc=1
else
  echo "✗ 组件模板校验未执行：未探测到 node——闸门按未通过处理，禁止静默放行。" >&2
  rc=1
fi
exit $rc
