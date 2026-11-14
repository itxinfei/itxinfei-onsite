#!/usr/bin/env bash
# xfdj 单机全栈控制脚本（192.168.20.131）
# 用法：
#   xfdj-stack status            # 对账：编排声明 vs 实际容器 + 健康 + 端口
#   xfdj-stack health            # 只打各服务健康检查
#   xfdj-stack up                # 起 默认段 + web（mysql/redis/app + 四个前端）
#   xfdj-stack up all            # 再加 extra（rocketmq/xxl-job/minio）
#   xfdj-stack up extra          # 只补 extra
#   xfdj-stack stop              # 停容器（不删、不删卷）
#   xfdj-stack restart [服务]    # 重启（默认全部已启用的）
#   xfdj-stack logs <服务>       # 看日志，如 xfdj-stack logs app
#   xfdj-stack rebuild <服务>    # 重建镜像并强制重建容器（app|web-user|web-therapist|web-merchant|web-admin）
set -uo pipefail

SRC=${XFDJ_SRC:-/opt/xfdj/ci/src}
DEPLOY="$SRC/deploy"
ENVF=${XFDJ_STACK_ENV:-/opt/xfdj/ci/stack.env}

APP_PORTS="8081:web-user 8082:web-therapist 8083:web-merchant 8084:web-admin 8080:app 8088:xxl-job 9100:minio 9101:minio-console"
ALL_SERVICES="mysql redis app web-user web-therapist web-merchant web-admin rocketmq-namesrv rocketmq-broker xxl-job-admin minio"

die() { echo "✘ $*" >&2; exit 1; }

dc() {
  [ -d "$DEPLOY" ] || die "找不到 $DEPLOY，先确认 XFDJ_SRC"
  [ -f "$ENVF" ] || die "找不到密钥文件 $ENVF"
  docker compose --env-file "$ENVF" -f "$DEPLOY/docker-compose.single.yml" -f "$DEPLOY/docker-compose.vm.yml" "$@"
}

container_of() {
  case "$1" in
    mysql) echo xfdj-mysql ;;
    redis) echo xfdj-redis ;;
    app) echo xfdj-app ;;
    web-user) echo xfdj-web-user ;;
    web-therapist) echo xfdj-web-therapist ;;
    web-merchant) echo xfdj-web-merchant ;;
    web-admin) echo xfdj-web-admin ;;
    rocketmq-namesrv) echo xfdj-namesrv ;;
    rocketmq-broker) echo xfdj-broker ;;
    xxl-job-admin) echo xfdj-xxljob ;;
    minio) echo xfdj-minio ;;
    gitea) echo xfdj-gitea ;;
    *) echo "" ;;
  esac
}

cmd_status() {
  echo "服务            容器              状态                    镜像"
  echo "-----------------------------------------------------------------------------"
  for svc in $ALL_SERVICES gitea; do
    c=$(container_of "$svc"); [ -n "$c" ] || continue
    st=$(docker inspect -f '{{.State.Status}}{{if .State.Health}}/{{.State.Health.Status}}{{end}}' "$c" 2>/dev/null)
    img=$(docker inspect -f '{{.Config.Image}}' "$c" 2>/dev/null)
    if [ -z "$st" ]; then
      printf '%-14s %-17s %-23s %s\n' "$svc" "$c" "未创建" "-"
    else
      printf '%-14s %-17s %-23s %s\n' "$svc" "$c" "$st" "$img"
    fi
  done
  echo
  echo "编排声明（--profile '*' config --services）："
  dc --profile '*' config --services 2>/dev/null | sort | tr '\n' ' '; echo
}

cmd_health() {
  local fail=0
  for pair in $APP_PORTS; do
    port=${pair%%:*}; name=${pair#*:}
    case "$name" in
      web-user|web-therapist|web-merchant|web-admin) path=/health ;;
      app) path=/actuator/health ;;
      minio) path=/minio/health/live ;;
      xxl-job) path=/xxl-job-admin/ ;;
      minio-console) path=/ ;;
    esac
    code=$(curl -s -o /dev/null -m 8 -w '%{http_code}' "http://127.0.0.1:$port$path")
    if [ "$code" = "200" ] || { [ "$name" = "xxl-job" ] && [ "$code" = "302" ]; }; then
      echo "  ✔ :$port ($name) $code"
    else
      echo "  ✘ :$port ($name) $code"; fail=1
    fi
  done
  echo "  gitea :3000 -> $(curl -s -o /dev/null -m 8 -w '%{http_code}' http://127.0.0.1:3000/)"
  return $fail
}

cmd_up() {
  case "${1:-}" in
    all)   dc --profile web --profile extra up -d ;;
    extra) dc --profile extra up -d ;;
    web)   dc --profile web up -d ;;
    "")    dc --profile web up -d ;;
    *)     die "up 的可选参数：all | web | extra" ;;
  esac
  echo "已执行 up（${1:-web}），看状态：xfdj-stack status"
}

cmd_stop() {
  # 只停容器，不删容器、不删卷；要彻底清理用 docker compose down（本脚本故意不提供）
  dc --profile web --profile extra stop
  echo "已停止（容器与数据卷保留）"
}

cmd_restart() {
  local svc=${1:-}
  if [ -z "$svc" ]; then dc --profile web --profile extra restart; else
    c=$(container_of "$svc"); [ -n "$c" ] || die "未知服务：$svc"
    docker restart "$c" >/dev/null && echo "已重启 $c"
  fi
}

cmd_logs() {
  local svc=${1:?用法: xfdj-stack logs <服务>}
  c=$(container_of "$svc"); [ -n "$c" ] || die "未知服务：$svc"
  docker logs --tail 60 -f "$c"
}

cmd_rebuild() {
  local svc=${1:?用法: xfdj-stack rebuild <app|web-user|web-therapist|web-merchant|web-admin>}
  case "$svc" in
    app)
      ( cd "$SRC" && docker build -f deploy/Dockerfile -t xfdj-server:dev . ) || die "app 镜像构建失败"
      dc up -d --no-deps --force-recreate app ;;
    web-user|web-therapist|web-merchant|web-admin)
      local dir="$SRC/frontend/xfdj-${svc#web-}"
      [ -d "$dir" ] || die "找不到 $dir"
      [ -d "$dir/env" ] || { [ -d "/opt/xfdj/ci/env-template/xfdj-${svc#web-}" ] && cp -r "/opt/xfdj/ci/env-template/xfdj-${svc#web-}" "$dir/env"; }
      ( cd "$dir" && docker build -t "xfdj-${svc}:dev" . ) || die "$svc 镜像构建失败"
      dc --profile web up -d --no-deps --force-recreate "$svc" ;;
    *) die "rebuild 只支持 app 与四个前端" ;;
  esac
  echo "已重建 $svc"
}

case "${1:-status}" in
  status|st)   cmd_status ;;
  health|h)    cmd_health ;;
  up)          shift; cmd_up "${1:-}" ;;
  stop)        cmd_stop ;;
  restart)     shift; cmd_restart "${1:-}" ;;
  logs)        shift; cmd_logs "${1:-}" ;;
  rebuild)     shift; cmd_rebuild "${1:-}" ;;
  -h|--help|help)
    sed -n '2,16p' "$0" | sed 's/^# \{0,1\}//' ;;
  *) die "未知子命令：$1（用 xfdj-stack help 看用法）" ;;
esac
