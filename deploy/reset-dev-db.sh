#!/usr/bin/env bash
# 受控重置 dev 库（唯一合法的"清库"入口）。
#   - 必须显式传 --confirm，否则直接拒绝
#   - 执行前强制备份（db-backup.sh），备份失败即中止
#   - 只对 dev 库 itxinfei-onsite 生效，DROP 由 root 执行；应用账号 itxinfei-onsite_app 已被收回 DROP 权限
# 用法：/opt/itxinfei-onsite/deploy/reset-dev-db.sh --confirm
set -euo pipefail

if [ "${1:-}" != "--confirm" ]; then
  echo "拒绝执行：本脚本会 DROP 并重建 itxinfei-onsite 库。确认要重置请加 --confirm"
  echo "提示：只想恢复某张表请用备份文件做单表恢复，不要整库重置。"
  exit 2
fi

ENVF=/opt/itxinfei-onsite/deploy/.env
PW=$(grep -E '^MYSQL_ROOT_PASSWORD=' "$ENVF" | cut -d= -f2-)
[ -n "$PW" ] || { echo "读不到 MYSQL_ROOT_PASSWORD，中止"; exit 1; }

echo "===== 1. 先备份（失败即中止） ====="
/opt/itxinfei-onsite/deploy/db-backup.sh

echo
echo "===== 2. DROP + 重建 itxinfei-onsite（仅 dev） ====="
docker exec -e MYSQL_PWD="$PW" itxinfei-onsite-mysql mysql -uroot -e \
  "DROP DATABASE IF EXISTS \`itxinfei-onsite\`;
   CREATE DATABASE \`itxinfei-onsite\` DEFAULT CHARACTER SET utf8mb4 DEFAULT COLLATE utf8mb4_unicode_ci;
   GRANT ALL PRIVILEGES ON \`itxinfei-onsite\`.* TO 'itxinfei-onsite_app'@'%';
   REVOKE DROP ON \`itxinfei-onsite\`.* FROM 'itxinfei-onsite_app'@'%';
   FLUSH PRIVILEGES;"

echo
echo "===== 3. 重启 app，Flyway 从空库重建 + 灌造数 ====="
cd /opt/itxinfei-onsite/deploy
docker compose -f docker-compose.single.yml -f docker-compose.vm.yml up -d --no-deps --force-recreate app
for i in $(seq 1 40); do
  h=$(docker inspect -f '{{if .State.Health}}{{.State.Health.Status}}{{else}}none{{end}}' itxinfei-onsite-app 2>/dev/null || echo none)
  [ "$h" = "healthy" ] && { echo "app healthy after $((i*3))s"; break; }
  sleep 3
done
docker exec -e MYSQL_PWD="$PW" itxinfei-onsite-mysql mysql -uroot -N -e \
  "select concat('itxinfei-onsite 表数: ', count(*)) from information_schema.tables where table_schema='itxinfei-onsite';"
