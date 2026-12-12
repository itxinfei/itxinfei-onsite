#!/usr/bin/env bash
# dev 库备份：itxinfei-onsite + xxl_job 全库 mysqldump，gzip 压缩，默认保留 14 天。
# 用途：任何"清库/重置"操作之前必须先有备份；日常由 cron 每天 02:15 跑一次。
# 用法：/opt/itxinfei-onsite/deploy/db-backup.sh        （可加 KEEP_DAYS=30 OUT=/path 覆盖）
set -euo pipefail

ENVF=${ENVF:-/opt/itxinfei-onsite/deploy/.env}
OUT=${OUT:-/opt/itxinfei-onsite/backups}
KEEP_DAYS=${KEEP_DAYS:-14}

mkdir -p "$OUT"
PW=$(grep -E '^MYSQL_ROOT_PASSWORD=' "$ENVF" | cut -d= -f2-)
[ -n "$PW" ] || { echo "[backup] 读不到 MYSQL_ROOT_PASSWORD，中止"; exit 1; }

TS=$(date +%Y%m%d-%H%M%S)
F="$OUT/itxinfei-onsite-$TS.sql.gz"

docker exec -e MYSQL_PWD="$PW" itxinfei-onsite-mysql \
  mysqldump -uroot --single-transaction --quick --routines --events \
    --databases itxinfei-onsite xxl_job 2>/dev/null | gzip -6 > "$F"

gzip -t "$F" || { echo "[backup] 备份文件损坏：$F"; exit 1; }
SIZE=$(du -h "$F" | cut -f1)
echo "[backup] $F ($SIZE)"

find "$OUT" -name 'itxinfei-onsite-*.sql.gz' -mtime +"$KEEP_DAYS" -delete 2>/dev/null || true
echo "[backup] 保留最近 $KEEP_DAYS 天，当前共 $(find "$OUT" -name 'itxinfei-onsite-*.sql.gz' | wc -l) 份"
