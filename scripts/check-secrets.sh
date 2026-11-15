#!/usr/bin/env bash
# 第三方凭据内容扫描（AGENTS.md §8.1 / §8.3 第五条自检）
#
# 与 .gitignore / pre-commit 的「路径级」规则互补：本脚本按「内容」查，
# 拦住硬编码在 application-*.yml、manifest.config.ts、*.env.example 等
# 白名单文件里的真实 key（地图 / 云服务 / LLM / 支付 / 平台令牌）——
# 这类文件文件名合法，路径规则一律拦不住，泄露到公网会被盗刷额度。
#
# 用法：
#   bash scripts/check-secrets.sh --staged   扫暂存区内容（pre-commit 调用）
#   bash scripts/check-secrets.sh --tree     扫当前索引全部文件（发布快照 push 前调用）
#   bash scripts/check-secrets.sh --stdin    扫标准输入（自测 / 外部流水线）
#
# 命中即 exit 1；只输出「文件:行号 | 规则名」，绝不回显凭据明文。
# 内网 VM 容器账号口令（admin123 等）不在此列，按用户口径不纳入扫描。
set -euo pipefail

mode="${1:---staged}"

rules=(
 "云厂商AccessKey|(LTAI[A-Za-z0-9]{12,}|AKID[A-Za-z0-9]{20,}|AKIA[0-9A-Z]{16}|ASIA[0-9A-Z]{16})"
 "LLM-API-Key|sk-(ant-)?[A-Za-z0-9_-]{24,}"
 "平台令牌|(gh[pousr]_[A-Za-z0-9]{36}|xox[baprs]-[A-Za-z0-9-]{16,}|glpat-[A-Za-z0-9_-]{20,})"
 "私钥块|-----BEGIN ([A-Z ]+ )?PRIVATE KEY-----"
 "地图Key赋值|(amap|高德|腾讯地图|百度地图|map[_-]?key)[^:=]{0,40}[:=][[:space:]]*['\"]?[A-Za-z0-9]{24,}"
 "通用Key赋值|(api[_-]?key|apikey|app[_-]?secret|appsecret|secret[_-]?key|access[_-]?key[_-]?(id|secret)|client[_-]?secret|mch[_-]?key|private[_-]?key)[[:space:]]*[:=][[:space:]]*['\"]?[A-Za-z0-9_-]{24,}"
 "支付短信密钥|(wx[_-]?app[_-]?secret|partner[_-]?key|sms[_-]?access[_-]?key|jpush[_-]?master[_-]?secret)[[:space:]]*[:=][[:space:]]*['\"]?[A-Za-z0-9_-]{24,}"
)

bigre=""
for rule in "${rules[@]}"; do
  [ -n "$bigre" ] && bigre+="|"
  bigre+="(${rule#*|})"
done

hits=0

skip_line() {
  case "$1" in
    *'${'*|*'process.env.'*|*'import.meta.env.'*|*'VITE_'*|*'os.getenv'*|*'System.getenv'*) return 0;;
  esac
  printf '%s\n' "$1" | grep -qiE -e 'your_|xxxx|placeholder|changeme|dummy|example|:[[:space:]]*string|admin123' && return 0
  return 1
}

skip_file() {
  case "$1" in
    *pnpm-lock.yaml|*package-lock.json|*yarn.lock|*.png|*.jpg|*.jpeg|*.gif|*.ico|*.woff|*.woff2|*.ttf|*.eot|*.jar|*.zip|*.gz|*.pdf|*.class|*.svg|*.mp4|*.xlsx|*.docx) return 0;;
  esac
  return 1
}

rule_name() {
  local rule
  for rule in "${rules[@]}"; do
    if printf '%s\n' "$1" | grep -qEi -e "${rule#*|}"; then
      printf '%s' "${rule%%|*}"
      return
    fi
  done
  printf '疑似凭据'
}

report_hit() {
  local label="$1" ln="$2" line="$3"
  skip_line "$line" && return 0
  printf '%s:%s | %s\n' "$label" "$ln" "$(rule_name "$line")"
  hits=$((hits + 1))
}

scan_content() {
  local label="$1" content="$2" matches row ln line
  matches=$(printf '%s\n' "$content" | grep -nEi -e "$bigre" || true)
  [ -z "$matches" ] && return 0
  while IFS= read -r row; do
    [ -z "$row" ] && continue
    ln="${row%%:*}"
    line="${row#*:}"
    report_hit "$label" "$ln" "$line"
  done <<< "$matches"
}

parse_grep_rows() {
  local rows="$1" row path rest ln line
  [ -z "$rows" ] && return 0
  while IFS= read -r row; do
    [ -z "$row" ] && continue
    path="${row%%:*}"
    rest="${row#*:}"
    ln="${rest%%:*}"
    line="${rest#*:}"
    skip_file "$path" && continue
    report_hit "$path" "$ln" "$line"
  done <<< "$rows"
}

scan_tree() {
  local rows
  rows=$(git grep -n -I -i -E -e "$bigre" --cached -- . 2>/dev/null || true)
  parse_grep_rows "$rows"
}

case "$mode" in
  --stdin)
    scan_content "stdin" "$(cat)"
    ;;
  --staged)
    # 批量扫描：把暂存文件按 120 个一组交给 git grep --cached，一次读取索引。
    # 早期实现逐文件 git show + grep，Windows 上 949 文件的发布快照提交会 fork
    # 近 2000 个进程并超时中断，故改为分块批量（行为与逐文件一致）。
    files=$(git diff --cached --name-only --diff-filter=ACM \
      | grep -vE '\.(png|jpe?g|gif|ico|woff2?|ttf|eot|jar|zip|gz|pdf|class|svg|mp4|xlsx|docx)$|pnpm-lock\.yaml$|package-lock\.json$|yarn\.lock$' || true)
    if [ -n "$files" ]; then
      rows=$(printf '%s\n' "$files" | tr '\n' '\0' \
        | xargs -0 -n 120 git grep -n -I -i -E -e "$bigre" --cached -- 2>/dev/null || true)
      parse_grep_rows "$rows"
    fi
    ;;
  --tree)
    scan_tree
    ;;
  *)
    printf '用法: %s --staged | --tree | --stdin\n' "$0" >&2
    exit 2
    ;;
esac

if [ "$hits" -gt 0 ]; then
  printf '\n第三方凭据扫描未通过：%s 处命中（AGENTS.md §8.1，公网泄露会被盗刷额度）\n' "$hits"
  printf '处理：改用环境变量 / 占位符，或从发布内容中移除；禁止提交真实 key。\n'
  exit 1
fi
printf '第三方凭据扫描通过：0 处命中。\n'
exit 0
