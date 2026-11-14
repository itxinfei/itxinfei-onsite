#!/usr/bin/env bash
# xfdj Gitea 服务管理脚本（部署在 192.168.20.131：/opt/gitea/gitea-ctl.sh）
# 常用：gitea-ctl start | stop | restart | status | logs | upgrade | backup | version | user
# 全部参数可用环境变量覆盖，默认值对应 xfdj 开发虚拟机。
set -uo pipefail

CONTAINER="${GITEA_CONTAINER:-xfdj-gitea}"
DATA_DIR="${GITEA_DATA_DIR:-/opt/gitea/data}"
BACKUP_DIR="${GITEA_BACKUP_DIR:-/opt/gitea/backups}"
HTTP_PORT="${GITEA_HTTP_PORT:-3000}"
SSH_PORT="${GITEA_SSH_PORT:-2222}"
ROOT_URL="${GITEA_ROOT_URL:-http://192.168.20.131:3000/}"
DEFAULT_TAG="${GITEA_TAG:-gitea/gitea:28.3.0}"
RETENTION_DAYS="${GITEA_BACKUP_RETENTION:-14}"
WAIT_SECONDS="${GITEA_WAIT:-90}"
RUNNER_SERVICE="${GITEA_RUNNER_SERVICE:-act_runner}"
RUNNER_DIR="${GITEA_RUNNER_DIR:-/opt/xfdj/act-runner}"

log() { printf '%s %s\n' "[$(date '+%H:%M:%S')]" "$*"; }
die() { printf '错误: %s\n' "$*" >&2; exit 1; }

need_docker() {
  command -v docker >/dev/null 2>&1 || die "docker 不存在"
  docker info >/dev/null 2>&1 || die "docker daemon 没在跑"
}

run_container() {
  local image="$1"
  docker run -d --name "$CONTAINER" --restart unless-stopped \
    -p "${HTTP_PORT}:3000" -p "${SSH_PORT}:22" \
    -e USER_UID=1000 -e USER_GID=1000 \
    -e GITEA__server__PROTOCOL=http \
    -e GITEA__server__DOMAIN="$(echo "$ROOT_URL" | sed -E 's#http://([^:/]+).*#\1#')" \
    -e GITEA__server__ROOT_URL="$ROOT_URL" \
    -e GITEA__server__SSH_PORT="$SSH_PORT" \
    -e GITEA__database__DB_TYPE=sqlite3 \
    -e GITEA__database__PATH=/data/gitea/gitea.db \
    -e GITEA__security__INSTALL_LOCK=true \
    -e GITEA__service__DISABLE_REGISTRATION=true \
    -e GITEA__repository__ROOT=/data/git/repositories \
    -v "${DATA_DIR}:/data" \
    "$image" >/dev/null || die "容器启动失败（docker run）"
}

wait_http() {
  local i
  for i in $(seq 1 "$WAIT_SECONDS"); do
    local code
    code=$(curl -s -m 3 -o /dev/null -w '%{http_code}' "http://127.0.0.1:${HTTP_PORT}/" 2>/dev/null)
    if [ "$code" = "200" ] || [ "$code" = "302" ]; then
      log "HTTP $code（${i}s）"
      return 0
    fi
    sleep 1
  done
  return 1
}

running_version() {
  curl -s -m 5 "http://127.0.0.1:${HTTP_PORT}/api/v1/version" 2>/dev/null \
    | sed -E 's/.*"version":"([^"]+)".*/\1/' | head -1
}

latest_version() {
  curl -s -m 10 https://dl.gitea.com/gitea/version.json 2>/dev/null \
    | sed -E 's/.*"latest":\{"version":"([^"]+)"\}\}.*/\1/' | head -1
}

cmd_start() {
  need_docker
  if docker ps --format '{{.Names}}' | grep -qx "$CONTAINER"; then
    log "$CONTAINER 已在运行，无需启动"; cmd_status; return 0
  fi
  if docker ps -a --format '{{.Names}}' | grep -qx "$CONTAINER"; then
    log "启动已存在的容器 $CONTAINER"
    docker start "$CONTAINER" >/dev/null || die "docker start 失败"
  else
    log "容器不存在，用镜像 $DEFAULT_TAG 新建"
    run_container "$DEFAULT_TAG"
  fi
  wait_http || die "启动后 HTTP 未就绪，看日志: gitea-ctl logs"
  log "已启动，版本 $(running_version)"
}

cmd_stop() {
  need_docker
  if ! docker ps --format '{{.Names}}' | grep -qx "$CONTAINER"; then
    log "$CONTAINER 未在运行"; return 0
  fi
  log "停止 $CONTAINER"
  docker stop "$CONTAINER" >/dev/null || die "docker stop 失败"
  log "已停止"
}

cmd_restart() {
  cmd_stop
  cmd_start
}

cmd_status() {
  need_docker
  local state image started restarts
  if docker ps -a --format '{{.Names}}' | grep -qx "$CONTAINER"; then
    state=$(docker inspect -f '{{.State.Status}}' "$CONTAINER")
    image=$(docker inspect -f '{{.Config.Image}}' "$CONTAINER")
    started=$(docker inspect -f '{{.State.StartedAt}}' "$CONTAINER" | cut -c1-19 | tr 'T' ' ')
    restarts=$(docker inspect -f '{{.RestartCount}}' "$CONTAINER")
  else
    printf '状态: 容器不存在\n'; return 1
  fi
  printf '容器      : %s\n' "$CONTAINER"
  printf '状态      : %s（启动于 %s，重启次数 %s）\n' "$state" "$started" "$restarts"
  printf '镜像      : %s\n' "$image"
  printf '运行版本  : %s\n' "$(running_version)"
  printf '最新版本  : %s\n' "$(latest_version)"
  printf '访问      : %s （SSH 端口 %s）\n' "$ROOT_URL" "$SSH_PORT"
  printf '端口映射  : %s\n' "$(docker port "$CONTAINER" 2>/dev/null | tr '\n' ' ')"
  printf '数据目录  : %s（%s）\n' "$DATA_DIR" "$(du -sh "$DATA_DIR" 2>/dev/null | cut -f1)"
  printf '仓库数    : %s\n' "$(docker exec -u git "$CONTAINER" sh -c 'ls -1 /data/git/repositories 2>/dev/null | wc -l' 2>/dev/null)"
  printf '开机自启  : %s\n' "$(docker inspect -f '{{.HostConfig.RestartPolicy.Name}}' "$CONTAINER")"
  printf '备份      : %s 份（最近 %s）\n' \
    "$(ls -1 "$BACKUP_DIR"/gitea-dump-*.zip 2>/dev/null | wc -l)" \
    "$(ls -1t "$BACKUP_DIR"/gitea-dump-*.zip 2>/dev/null | head -1 | xargs -r basename)"
}

cmd_logs() {
  need_docker
  local tail_n="${1:-50}"
  docker logs --tail "$tail_n" "$CONTAINER" 2>&1
}

cmd_upgrade() {
  need_docker
  local new_tag="${1:-}"
  [ -n "$new_tag" ] || die "用法: gitea-ctl upgrade <镜像tag 如 gitea/gitea:29.0.0>"
  local old_image old_tag
  old_image=$(docker inspect -f '{{.Config.Image}}' "$CONTAINER" 2>/dev/null || echo "$DEFAULT_TAG")
  old_tag="$old_image"

  log "拉取 $new_tag"
  docker pull "$new_tag" >/dev/null 2>&1 || die "拉取失败（加速站可能还没缓存该 tag）"
  log "备份当前数据"
  cmd_backup >/dev/null || log "备份失败，继续升级（数据卷未改动）"

  log "停旧容器并换镜像（数据卷 $DATA_DIR 保留）"
  docker rm -f "$CONTAINER" >/dev/null 2>&1 || true
  run_container "$new_tag"
  if wait_http; then
    log "升级完成：$(running_version)"
    echo "$new_tag" > "$DATA_DIR/../current-tag" 2>/dev/null || true
  else
    log "新镜像起不来，回滚到 $old_tag"
    docker rm -f "$CONTAINER" >/dev/null 2>&1 || true
    run_container "$old_tag"
    wait_http || log "回滚后仍不可用，需人工介入"
    die "升级失败已回滚"
  fi
}

cmd_backup() {
  need_docker
  mkdir -p "$BACKUP_DIR" 2>/dev/null || sudo -n mkdir -p "$BACKUP_DIR" 2>/dev/null || die "备份目录建不了: $BACKUP_DIR"
  [ -w "$BACKUP_DIR" ] || die "备份目录不可写: $BACKUP_DIR（修复: sudo chown -R 1000:1000 $DATA_DIR $BACKUP_DIR）"
  local stamp f tmp
  stamp=$(date +%Y%m%d-%H%M%S)
  f="gitea-dump-${stamp}.zip"
  # 容器内 /data/gitea 由 git(uid 1000) 拥有，dump 写这里才不会 permission denied
  tmp="/data/gitea/backup-${stamp}.zip"
  log "生成备份 $f（gitea dump：sqlite + 仓库 + 配置）"
  docker exec -u git "$CONTAINER" gitea dump -c /data/gitea/conf/app.ini -f "$tmp" 2>&1 | tail -3
  docker exec -u git "$CONTAINER" test -f "$tmp" || die "gitea dump 未生成文件，看上面的报错"
  docker cp "$CONTAINER:$tmp" "${BACKUP_DIR}/${f}" >/dev/null || die "备份文件取出失败"
  docker exec -u git "$CONTAINER" rm -f "$tmp" >/dev/null 2>&1 || true
  log "备份完成：${BACKUP_DIR}/${f}（$(du -h "${BACKUP_DIR}/${f}" | cut -f1)）"
  find "$BACKUP_DIR" -name 'gitea-dump-*.zip' -mtime "+${RETENTION_DAYS}" -delete 2>/dev/null || true
}

cmd_version() {
  printf '运行中: %s\n最新版: %s\n' "$(running_version)" "$(latest_version)"
}

cmd_user() {
  need_docker
  local sub="${1:-list}"
  shift || true
  case "$sub" in
    list) docker exec -u git "$CONTAINER" gitea admin user list ;;
    add)  [ $# -ge 2 ] || die "用法: gitea-ctl user add <用户名> <口令> [邮箱]"
          docker exec -u git "$CONTAINER" gitea admin user create \
            --username "$1" --password "$2" --email "${3:-$1@xfdj.local}" --admin --must-change-password=false ;;
    passwd) [ $# -ge 2 ] || die "用法: gitea-ctl user passwd <用户名> <新口令>"
          docker exec -u git "$CONTAINER" gitea admin user change-password \
            --username "$1" --password "$2" ;;
    *) die "用法: gitea-ctl user [list|add|passwd]" ;;
  esac
}

cmd_runner() {
  local sub="${1:-status}"
  shift || true
  local svc="$RUNNER_SERVICE" dir="$RUNNER_DIR"
  case "$sub" in
    status)
      printf '服务: %s  状态: %s  开机自启: %s\n' "$svc" \
        "$(systemctl is-active "$svc" 2>/dev/null || echo unknown)" \
        "$(systemctl is-enabled "$svc" 2>/dev/null || echo unknown)"
      if [ -f "$dir/.runner" ]; then
        python3 - "$dir/.runner" <<'PY' 2>/dev/null || grep -E '"id"|"name"|"labels"|"address"' "$dir/.runner"
import json,sys
d=json.load(open(sys.argv[1]))
print('runner: id=%s name=%s address=%s labels=%s' % (d.get('id'), d.get('name'), d.get('address'), ','.join(d.get('labels') or [])))
PY
      fi
      log "最近任务（本机 CI 日志）："
      ls -1t /opt/xfdj/ci/logs/ci-*.log 2>/dev/null | head -3 | sed 's/^/  /' || echo "  （无）"
      ;;
    start) sudo systemctl start "$svc" && log "已启动 $svc" ;;
    stop) sudo systemctl stop "$svc" && log "已停止 $svc" ;;
    restart) sudo systemctl restart "$svc" && log "已重启 $svc" ;;
    logs) sudo journalctl -u "$svc" -n "${1:-60}" --no-pager ;;
    *) die "用法: gitea-ctl runner [status|start|stop|restart|logs]" ;;
  esac
}

usage() {
  cat <<'EOF'
用法: gitea-ctl <命令> [参数]

  start                 启动（容器不存在则按默认镜像新建）
  stop                  停止
  restart               重启（= stop + start）
  status                状态：运行版本、最新版本、端口、仓库数、备份数
  logs [行数]           最近日志（默认 50 行）
  upgrade <镜像tag>     升级：拉镜像→自动备份→换容器（失败自动回滚）
  backup                立即备份（sqlite+仓库+配置，保留 14 天）
  version               只比对运行版本与最新版本
  user list             账号列表
  user add <用户> <口令> [邮箱]     建管理员
  user passwd <用户> <新口令>       改口令

  runner status         Actions runner 状态：systemd、注册信息、最近 CI 日志
  runner start|stop|restart   启停 runner（Actions 的执行端）
  runner logs [行数]    runner 日志（默认 60 行）

环境变量覆盖: GITEA_CONTAINER / GITEA_DATA_DIR / GITEA_BACKUP_DIR /
             GITEA_HTTP_PORT / GITEA_SSH_PORT / GITEA_ROOT_URL / GITEA_TAG /
             GITEA_RUNNER_SERVICE / GITEA_RUNNER_DIR
EOF
}

main() {
  local cmd="${1:-}"
  shift || true
  case "$cmd" in
    start) cmd_start ;;
    stop) cmd_stop ;;
    restart) cmd_restart ;;
    status) cmd_status ;;
    logs) cmd_logs "$@" ;;
    upgrade) cmd_upgrade "$@" ;;
    backup) cmd_backup ;;
    version) cmd_version ;;
    user) cmd_user "$@" ;;
    runner) cmd_runner "$@" ;;
    ""|-h|--help|help) usage ;;
    *) usage; die "未知命令: $cmd" ;;
  esac
}

main "$@"
