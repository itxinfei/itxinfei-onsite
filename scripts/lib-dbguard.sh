#!/usr/bin/env bash
# dev 库数据守卫（被 ci.sh source；也可单独测试）
# 目的：任何测试/流水线/部署都不允许让 xfdj 库掉行。
set -uo pipefail

DEPLOY_ENV=${DEPLOY_ENV:-/opt/xfdj/deploy/.env}
TEST_DB=${TEST_DB:-xfdj_test}
TEST_DB_URL="jdbc:mysql://127.0.0.1:3306/${TEST_DB}?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useLegacyDatetimeCode=false"

db_sql() {  # $1=SQL，走 root 只读查询
  local pw
  pw=$(grep -E '^MYSQL_ROOT_PASSWORD=' "$DEPLOY_ENV" | cut -d= -f2-)
  docker exec -i -e MYSQL_PWD="$pw" xfdj-mysql \
    mysql -uroot -N --default-character-set=utf8mb4 -e "$1"
}

snapshot_dev_db() {  # $1=输出文件；逐表 count(*)，不用 table_rows（InnoDB 是估算值）
  local gen
  gen=$(db_sql "set session group_concat_max_len=1000000;
    select group_concat(concat('select \"',table_name,'\",count(*) from \`xfdj\`.\`',table_name,'\`')
      separator ' union all ')
    from information_schema.tables
    where table_schema='xfdj' and table_type='BASE TABLE'")
  [ -z "$gen" ] && return 1
  db_sql "$gen" | sort > "$1"
  [ -s "$1" ] || return 1
}

check_data_loss() {  # $1=before $2=after；掉行或整表消失即返回 1
  local before=$1 after=$2 bad
  snapshot_dev_db "$after" || { echo "无法读取 dev 库快照"; return 1; }
  bad=$(awk 'NR==FNR{c[$1]=$2; next}
             ($1 in c) && ($2 < c[$1]) { printf "  %s: %s -> %s\n", $1, c[$1], $2 }' "$before" "$after")
  bad="$bad$(awk 'NR==FNR{a[$1]=1; next} {seen[$1]=1}
              END { for (t in a) if (!(t in seen)) printf "  %s: 表消失\n", t }' \
         "$before" "$after")"
  if [ -n "$bad" ]; then
    echo "检测到 dev 库数据减少："
    printf '%s\n' "$bad"
    return 1
  fi
  echo "dev 库 $(wc -l < "$before") 张表行数无减少"
}
