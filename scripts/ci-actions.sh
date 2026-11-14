#!/usr/bin/env bash
# Gitea Actions 入口：把 workflow 交给 VM 上已有的 ci.sh 执行，并做两件事后校验
#   ① 构建的 commit 必须等于触发本次 run 的 commit（防止拉到旧分支头）
#   ② 汇总结果里出现 FAIL 就算失败（ci.sh 本身不聚合退出码）
# 口令等环境变量放在 /opt/xfdj/ci/ci.env（600），不进仓库。
set -uo pipefail

CI_ROOT=${CI_ROOT:-/opt/xfdj/ci}
ENV_FILE=${CI_ENV_FILE:-$CI_ROOT/ci.env}

if [ -r "$ENV_FILE" ]; then
  set -a
  # shellcheck disable=SC1090
  . "$ENV_FILE"
  set +a
  echo "[ci-actions] 已加载 $ENV_FILE"
else
  echo "[ci-actions] 缺少 $ENV_FILE，使用 ci.sh 的默认值（REPO_URL 会指向 Gitee）"
fi

bash "$CI_ROOT/ci.sh"
rc=$?

latest=$(ls -1t "$CI_ROOT"/logs/ci-*.log 2>/dev/null | head -1)
fails=0
if [ -n "$latest" ]; then
  fails=$(grep -c '^FAIL  ' "$latest" 2>/dev/null || true)
  echo "[ci-actions] 汇总: ${latest}（FAIL 行数: ${fails:-0}）"
fi

if [ -n "${CI_COMMIT_SHA:-}" ] && [ -d "$CI_ROOT/src/.git" ]; then
  built=$(git -C "$CI_ROOT/src" rev-parse HEAD 2>/dev/null || echo "")
  if [ "$built" != "$CI_COMMIT_SHA" ]; then
    echo "[ci-actions] ✘ 构建的 commit($built) ≠ 触发 commit($CI_COMMIT_SHA)"
    exit 3
  fi
  echo "[ci-actions] ✔ commit 一致: $built"
fi

if [ "$rc" -ne 0 ] || [ "${fails:-0}" -gt 0 ]; then
  echo "[ci-actions] ✘ CI 未通过（rc=$rc, FAIL=$fails）"
  exit 1
fi
echo "[ci-actions] ✔ CI 全绿"
