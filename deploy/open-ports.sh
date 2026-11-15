#!/usr/bin/env bash
# ============================================================
# xfdj 端口一次性放行脚本（192.168.20.131 开发虚拟机）
# 覆盖需求文档中所有可能部署的中间件 + 前端 + 宝塔面板，共 25 个端口
# 出处：48 §3 表3-1~3-4 / 表5-1、16 §3.1、compose 端口映射
# 用法：sudo bash deploy/open-ports.sh
# ============================================================
set -euo pipefail

# 端口清单：端口:用途
PORTS=(
  "80:Nginx-HTTP"
  "443:Nginx-HTTPS"
  "888:宝塔-phpMyAdmin"
  "3000:Gitea"
  "3001:Grafana(避让Gitea)"
  "3100:Loki"
  "3200:Tempo-HTTP查询"
  "3306:MySQL"
  "4317:Tempo-OTLP-gRPC"
  "4318:Tempo-OTLP-HTTP"
  "6379:Redis"
  "8080:app后端"
  "8081:web-user(C端H5)"
  "8082:web-therapist(技师端)"
  "8083:web-merchant(商户端)"
  "8084:web-admin(运营后台)"
  "8088:xxl-job-admin"
  "8888:宝塔面板"
  "9090:Prometheus"
  "9100:MinIO-API"
  "9101:MinIO-Console"
  "9876:RocketMQ-NameSrv"
  "10909:RocketMQ-Broker-VIP"
  "10911:RocketMQ-Broker"
  "10912:RocketMQ-Broker-HA"
)

# 必须 root
if [ "$(id -u)" -ne 0 ]; then
  echo "错误：请用 sudo 执行" >&2
  exit 1
fi

echo "====== xfdj 端口放行（共 ${#PORTS[@]} 个）======"

open_port() {
  local port="$1" name="$2"
  if command -v firewall-cmd &>/dev/null && systemctl is-active --quiet firewalld; then
    firewall-cmd --permanent --add-port="${port}/tcp" >/dev/null
    echo "  [firewalld] ${port}/tcp  ${name}"
  elif command -v ufw &>/dev/null; then
    ufw allow "${port}/tcp" >/dev/null
    echo "  [ufw]      ${port}/tcp  ${name}"
  else
    echo "  [跳过]     ${port}/tcp  ${name}（未检测到 firewalld/ufw）"
    return 1
  fi
}

FAILED=0
for entry in "${PORTS[@]}"; do
  port="${entry%%:*}"
  name="${entry#*:}"
  open_port "$port" "$name" || FAILED=$((FAILED + 1))
done

# firewalld 需要 reload 才生效
if command -v firewall-cmd &>/dev/null && systemctl is-active --quiet firewalld; then
  firewall-cmd --reload >/dev/null
  echo "====== firewalld 已 reload ======"
fi

echo "====== 完成：$(( ${#PORTS[@]} - FAILED ))/${#PORTS[@]} 端口已放行 ======"
if [ "$FAILED" -gt 0 ]; then
  echo "警告：${FAILED} 个端口未放行，请检查防火墙软件" >&2
  exit 1
fi

# 验证
echo ""
echo "验证命令："
echo "  firewall-cmd --list-ports   # firewalld"
echo "  ufw status                  # ufw"