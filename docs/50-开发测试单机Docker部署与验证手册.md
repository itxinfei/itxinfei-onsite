# 心飞到家 · 开发测试单机 Docker 部署与验证手册

> 项目：心飞到家　版本 v1.5　日期 2026-11-24（第 195 批验收真实性收口：验证码从 Redis 取且日志无明文 code；Flyway 验收要求全部版本化/可重复迁移 success=1，V3 按实际记录核对；真实支付/IM 仍不启用）
> 范围：面向 dev/test 的**单虚拟机 Docker 部署**——应用与全部依赖组件均在该虚拟机内以容器运行，宿主机只保留 Docker 运行环境；含容器划分、网络端口、环境变量、持久化、启停、健康检查、日志、故障定位与端到端验收标准
> 关联文档：[48-运维部署准备与中间件安装清单](48-运维部署准备与中间件安装清单.md) · [49-M1验收清单](49-M1验收清单.md) · [16-部署与运维手册](16-部署与运维手册.md) · [02-技术选型与架构设计](02-技术选型与架构设计.md) · [12-文件管理说明](12-文件管理说明.md) · [README](../README.md)
> 编号说明：按 `12 §3.1` 末尾续号；`47`/`48`/`49` 已被占用，故本文编号 **50**；`43` 保留空号。
> 性质说明：本文是 **48 号文档的 dev/test 单机修订版**，面向"把代码跑起来并通过基本验证"；**48 号保留为生产/准备清单，本文不覆盖、不修改它**。本文只新增这一份文档，不改仓库内任何现有配置文件；§3 给出的配置内容按标注路径落盘即可直接使用。
> 机密等级：`docs/` 内部资料，按 `AGENTS §8.1` 严禁上传 Gitee。

---

## 1. 定位、依据与适用边界

### 1.1 本文解决什么问题

**目标**：在一台 Linux 虚拟机上，把仓库代码完整跑起来，并可用一组确定命令验证"容器健康 → 数据库迁移 → 免登录接口 → 登录与 Redis 会话 → 带 token 接口 → 重启后数据仍在"。

**与 48 号文档的根本差异**：48 号是"按需求文档汇编生产/准备口径的安装清单"，通篇是虚拟机台数、分服务资源规格、`16 §3.1` 生产 compose 基线、待确认冲突项。**本文不沿用这些生产假设**，采用仓库内真实代码与 `deploy/` 现状重新组织，以"能不能跑通"为唯一判据。

### 1.2 明确排除的内容（本文不讨论、不要求）

| 排除项 | 说明 |
|---|---|
| 高可用 / 多节点 / 集群 / 主从 / 哨兵 / Dledger | 全部组件单容器单实例，1 台 VM |
| 多 AZ、K8s、HPA、注册中心、网关、熔断 | 不部署；容器与本地统一连 VM `192.168.20.131` IP+端口（第 173 批裁决） |
| TLS/HTTPS、HSTS、SSL Labs、ACL 2.0、KMS/HSM、密钥托管、网络隔离策略 | 不做安全加固；**dev/test 内网 VM 按用户决定统一使用简单口令（见 §5.0），仅限内网、禁止上生产**；口令走 `deploy/.env` / `ci/stack.env`（已被 `.gitignore` 忽略） |
| 生产资源表（`16 §1.1` 的 4C16G/500G SSD 等）、容量压测、告警阈值 | 不适用；本文 §1.3 只给 dev 实施建议 |
| Prometheus / Loki / Tempo / Grafana 可观测栈 | 按 `16 §3.1` 基线本应随中间件一起启动；dev/test 单机为轻量先不部署，日志用 `docker logs` 直接看。属 `02/16` 要求的"应启动基础设施"之一，因当前代码未接线暂不强制纳入验收（差异登记于 §13-11） |
| CI/CD、镜像仓库、灰度发布、备份归档、BCP 降级 | 不部署 |
| 48 号列出的 33 项"待确认"业务/架构裁决 | 不属于本文范围；不因本文而视为已裁决 |

### 1.3 环境前提与宿主机边界（实施建议，非需求文档规定）

**表 1-1　单虚拟机前提**

| 项 | 本文建议 | 说明 |
|---|---|---|
| 虚拟机数量 | **1 台** | 所有容器同机，不拆分 |
| 规格 | 4C8G / 40GB 可用磁盘起 | dev/test 实施建议值；Maven 构建与 MySQL 初始化时内存峰值较高，2C4G 可能构建失败 |
| 操作系统 | 任意可跑 Docker Engine 的 Linux 发行版 | 命令以 bash 书写 |
| 宿主机**允许**存在 | Docker Engine 24+ 、Docker Compose v2、`git`（仅用于取源码）、基础 shell（`bash`/`sed`/`grep`）、可选 `curl`（诊断用，也可用容器内 curl 代替） | `git`/`curl` 属于取代码与诊断工具，不是运行时 |
| 宿主机**禁止**安装 | JDK / Maven、Node / pnpm、MySQL、Redis、Nginx、RocketMQ、MinIO、XXL-Job、任何应用进程 | 编译、打包、运行全部在容器内完成 |
| 源码位置 | `/opt/xfdj`（示例路径，可改） | 只作为 Docker 构建上下文，不是运行时依赖 |
| 网络 | 开发机能访问该 VM 的 8080（必需）；3306/6379 等按需 | 容器与本地统一连 VM `192.168.20.131` IP+端口（第 173 批裁决），不依赖服务名互访 |

> **"宿主机仅保留 Docker 运行环境"的判定**：VM 上除 Docker 守护进程外，不允许有 JDK/Maven/Node/数据库/中间件/应用进程常驻；源码目录只是构建材料。构建阶段用的 Maven 与 JDK 25 位于临时构建容器内，运行阶段只有 JRE 容器。

### 1.4 依据与代码事实（决定本文容器清单）

**表 1-2　口径来源**

| 事项 | 来源 | 结论 |
|---|---|---|
| 应用形态 | `xfdj-server/pom.xml`（Spring Boot 4.0.10 / JDK 25 / 模块化单体单部署单元）、`XfdjApplication.java` | 后端 = 1 个 jar 容器，端口 8080 |
| 应用真实依赖 | `xfdj-starter/pom.xml`：`mysql-connector-j`、`flyway-core`、`flyway-mysql`、`redisson-spring-boot-starter`、`sa-token-spring-boot4-starter`、`springdoc`；源码全库检索无 RocketMQ / MinIO / XXL-Job 依赖 | **当前 M1 代码只连 MySQL + Redis** |
| 连接参数 | `application.yml`：`DB_URL`/`DB_USER`/`DB_PASS`/`REDIS_HOST`/`REDIS_PORT`/`REDIS_PASS`，默认值已指向 `192.168.20.131`（第 173 批裁决） | 容器/本地同口径，均连 VM 中间件；仍可用环境变量覆盖（§5.2） |
| 数据库初始化 | `deploy/mysql/init.sql`（建 `xfdj`/`xxl_job` 库与 `xfdj_app` 账号）、`application.yml` Flyway、`V1__baseline.sql` / `V1_1__seed_base.sql` / `db/seed-dev/R__seed_dev.sql` | 表结构与种子由应用启动时 Flyway 自动建，不手工导 SQL |
| 现有编排 | `deploy/docker-compose.dev.yml`：MySQL / Redis / NameSrv / Broker / XXL-Job / MinIO，**不含 app**（注释写明 app 在宿主机 `mvn spring-boot:run`） | 与本文"宿主机仅 Docker"冲突 → 本文新建 `docker-compose.single.yml`，不改原文件 |
| 健康检查 | `application.yml`：`management.endpoints.web.exposure.include=health,info`；README §2 | `GET /actuator/health` → `{"status":"UP"}` |
| 接口与文档 | `docs/postman/xfdj-m1.postman_collection.json`、`springdoc` 配置 | `/swagger-ui/index.html`、`/v3/api-docs` |
| 前端现状 | `frontend/xfdj-user/Dockerfile` + `nginx.conf`；README §3 | H5 可由容器托管，但 `src/api` 仍是模板示例路径，不能作为业务联调依据 |

> **关键判断**：`RocketMQ`、`MinIO`、`XXL-Job` 在 `deploy/docker-compose.dev.yml` 中已定义，且 `02 §6` / `16 §3.1` 把它们列为**应启动的基础设施**。但当前代码（M1）**未引入任何对应依赖**（`XfdjApplication` 上仍是 `@EnableScheduling`，源码注释写明 M2 才切 XXL-Job / 对象存储），故本文把它们放进 profile `extra`，**不作为"代码跑通"的强制验收前置**；代码未接线前启动它们只是基础设施预备，不应算作部署失败。这一"应启动但暂不强制验收"的定位与 16 基线存在偏差，登记于 §13-11 / §13-12。

---

## 2. 容器划分与依赖关系

### 2.1 分层

- **默认栈（必跑，3 个容器）**：`mysql`、`redis`、`app`。三者起来即可完成本文 §11 的全部强制验收。
- **应启动基础设施（profile `extra`，4 个容器）**：`rocketmq-namesrv`、`rocketmq-broker`、`xxl-job-admin`、`minio`。按 `02 §6` / `16 §3.1` 属应启动基础设施，仓库已有编排；当前代码未接入，仅用于后续 M2 联调预备，不纳入强制验收（详见 §13-12）。
- **可选前端（profile `web`，1 个容器）**：`web-h5`（C 端 H5 静态页）。只验页面可访问，不纳入强制验收。

**表 2-1　容器划分（全部位于同一台 VM）**

| 容器名 / 服务名 | 镜像或构建 | 角色 | profile | 当前代码是否依赖 | 依赖的容器 | 容器内端口 | 宿主机映射 | 持久化卷 |
|---|---|---|---|---|---|---|---|---|
| `xfdj-mysql` / `mysql` | `mysql:8.0` | 主库；首次启动执行 `init.sql`，表结构由 app 的 Flyway 建 | 默认 | ✅ 是 | 无 | 3306 | 3306→3306 | `mysql_data` |
| `xfdj-redis` / `redis` | `redis:7-alpine` | 缓存 / Sa-Token 会话 / 短信验证码 / GEO | 默认 | ✅ 是 | 无 | 6379 | 6379→6379 | `redis_data` |
| `xfdj-app` / `app` | 由 `deploy/Dockerfile` 多阶段构建 | 后端单 jar（Spring Boot 4.0.10 / JDK 25） | 默认 | — | `mysql`(healthy)、`redis`(healthy) | 8080 | 8080→8080 | 无（无状态） |
| `xfdj-namesrv` / `rocketmq-namesrv` | `apache/rocketmq:5.3.1` | MQ 注册发现 | `extra` | ❌ 否 | 无 | 9876 | 9876→9876 | 无 |
| `xfdj-broker` / `rocketmq-broker` | `apache/rocketmq:5.3.1` | MQ Broker | `extra` | ❌ 否 | `rocketmq-namesrv` | 10911 / 10909 | 10911→10911、10909→10909 | `rocketmq_data` |
| `xfdj-xxljob` / `xxl-job-admin` | `xuxueli/xxl-job-admin:2.4.1` | 调度中心 Console | `extra` | ❌ 否 | `mysql`(healthy)、需先导入官方建表 SQL | 8080 | 8088→8080 | 无 |
| `xfdj-minio` / `minio` | `minio/minio:${MINIO_TAG}` | S3 对象存储 | `extra` | ❌ 否 | 无 | 9000 / 9001 | 9100→9000、9101→9001 | `minio_data` |
| `xfdj-web-h5` / `web-h5` | `frontend/xfdj-user/Dockerfile`（Node 构建 + Nginx 托管） | C 端 H5 静态页 | `web` | ❌ 否（仅浏览器访问） | 无（浏览器直连 VM `:8080`） | 8080 | 8081→8080 | 无 |

**清单 2-1　依赖关系（ASCII 拓扑）**

```text
                     ┌──────────────── 单台 VM / Docker Engine ────────────────┐
   开发机浏览器       │                                                          │
   ── :8080 ────────▶│  [app :8080]  ◀── 唯一对外业务入口                       │
   ── :8081 ────────▶│  [web-h5 :8080]（profile web，可选）                     │
                     │      │                    │                              │
                     │      │ JDBC :3306        │ Redis 协议 :6379              │
                     │      ▼                    ▼                              │
                     │  [mysql :3306]        [redis :6379]                      │
                     │   mysql_data           redis_data                        │
                     │      ▲                                                   │
                     │      │ JDBC（仅 Console 读 xxl_job 库）                  │
                     │  [xxl-job-admin :8080] ── 宿主 :8088（extra）            │
                     │  [namesrv :9876] ◀── [broker :10911/10909]（extra）      │
                     │  [minio :9000/9001] ── 宿主 :9100/:9101（extra）         │
                     │                                                          │
                     │  中间件统一连 VM 192.168.20.131 IP+端口（第173批）       │
                     └──────────────────────────────────────────────────────────┘
   启动顺序：mysql / redis 健康 ──▶ app（depends_on: service_healthy）
             app 启动内 Flyway 自动执行 V1 → V1_1 → R__seed_dev
```

> 依赖关系**只有两条硬边**：`app → mysql`、`app → redis`。`xxl-job-admin → mysql` 与 `broker → namesrv` 仅存在于可选 profile，不影响默认栈。

---

## 3. 需要落盘的配置文件（可直接整段粘贴执行）

> 以下命令均在 **源码根目录 `/opt/xfdj`** 执行。所有新文件都写在 `deploy/` 与仓库根，**不改动** `deploy/docker-compose.dev.yml`、`deploy/.env.example`、`deploy/mysql/init.sql`、`deploy/rocketmq/broker.conf` 等现有文件。
> `<<'EOF'` 带单引号，保证 `${...}` 不被本机 shell 提前展开。

**清单 3-1　`deploy/Dockerfile`（后端运行镜像：直接打包 ci.sh 阶段 2 产出的 jar）**

> 与仓库现行 `deploy/Dockerfile` 一致（2026-11-21 第 173 批按实际文件回改：第 170 批 CI 口径改 Dockerfile 后本文清单未同步，原为「容器内 Maven 多阶段构建」旧稿）。构建上下文 = 仓库根目录；**镜像构建前须先产出 `xfdj-server/xfdj-bootstrap/target/xfdj-bootstrap-1.0.0-SNAPSHOT.jar`**（CI 阶段 2 或本机 `mvn -B -q -DskipTests package`）。

```bash
cat > deploy/Dockerfile <<'EOF'
# xfdj 后台服务镜像：直接打包 ci.sh 阶段 2 产出的可执行 jar，不在镜像内重复 mvn package。
# （宿主机已有 JDK 25 + Maven；镜像内再跑一次既慢，又要把体积近 400MB 的 maven 基础镜像
#  拉进 VM，而本 VM 直连 Docker Hub 超时、只能走 mirror，拉取时间不可控。）
FROM eclipse-temurin:25-jre
# 不装 curl/wget：VM 直连 archive.ubuntu.com 失败（apt 索引缺 libidn2-0），两者都装不上。
# compose healthcheck 用零依赖的 /proc/net/tcp 端口探测（检查 8080/0x1F90 LISTEN）。
WORKDIR /app
COPY xfdj-server/xfdj-bootstrap/target/xfdj-bootstrap-1.0.0-SNAPSHOT.jar /app/app.jar
ENV TZ=Asia/Shanghai
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
EOF
```

**清单 3-2　仓库根 `.dockerignore`（口令与构建产物不进入构建上下文）**

```bash
cat > .dockerignore <<'EOF'
.git
.workbuddy
.qoder
.atomcode
.creative-design
.hallmark
.idea
.serena
.joycode
docs
assets
**/target
**/node_modules
**/dist
**/unpackage
**/coverage
*.log
.env
.env.*
!.env.example
EOF
```

**清单 3-3　`deploy/rocketmq/broker.single.conf`（仅 profile `extra` 用）**

```bash
cat > deploy/rocketmq/broker.single.conf <<'EOF'
# 单 VM：Broker 注册与 namesrv 均用 VM 内网 IP+端口（第 173 批裁决，容器与本地同口径）
# 现有 broker.conf 的 brokerIP1=host.docker.internal 是 Docker Desktop 口径，
# 在 Linux VM 上不可解析，故新建本文件而不改原文件。
brokerIP1 = 192.168.20.131
namesrvAddr = 192.168.20.131:9876
autoCreateTopicEnable = false
autoCreateSubscriptionGroup = false
brokerName = broker-a
brokerClusterName = xfdj-single
brokerRole = ASYNC_MASTER
flushDiskType = ASYNC_FLUSH
listenPort = 10911
EOF
```

**清单 3-4　`deploy/docker-compose.single.yml`（主编排）**

```bash
cat > deploy/docker-compose.single.yml <<'EOF'
name: xfdj-single

services:
  # ===== 默认栈：代码跑通必需 =====
  mysql:
    image: mysql:8.0
    container_name: xfdj-mysql
    environment:
      MYSQL_ROOT_PASSWORD: ${MYSQL_ROOT_PASSWORD:?请在 deploy/.env 设置 MYSQL_ROOT_PASSWORD}
      TZ: Asia/Shanghai
    command:
      - --character-set-server=utf8mb4
      - --collation-server=utf8mb4_unicode_ci
      - --default-time-zone=+08:00
    volumes:
      - mysql_data:/var/lib/mysql
      - ./mysql/init.sql:/docker-entrypoint-initdb.d/init.sql:ro
      - ./mysql/my.cnf:/etc/mysql/conf.d/99-custom.cnf:ro
    ports:
      - "3306:3306"
    healthcheck:
      test: ["CMD-SHELL", "mysqladmin ping -h 127.0.0.1 -uroot -p\"$$MYSQL_ROOT_PASSWORD\" --silent"]
      interval: 5s
      timeout: 3s
      retries: 30
      start_period: 20s
    restart: unless-stopped
    networks: [xfdj-net]

  redis:
    image: redis:7-alpine
    container_name: xfdj-redis
    environment:
      REDIS_PASSWORD: ${REDIS_PASSWORD:?请在 deploy/.env 设置 REDIS_PASSWORD}
    command:
      - sh
      - -c
      - exec redis-server --requirepass "$$REDIS_PASSWORD" --maxmemory 512mb --appendonly yes
    volumes:
      - redis_data:/data
    ports:
      - "6379:6379"
    healthcheck:
      test: ["CMD-SHELL", "redis-cli -a \"$$REDIS_PASSWORD\" ping | grep -q PONG"]
      interval: 5s
      timeout: 3s
      retries: 20
    restart: unless-stopped
    networks: [xfdj-net]

  app:
    build:
      context: ..
      dockerfile: deploy/Dockerfile
    image: xfdj-server:dev
    container_name: xfdj-app
    environment:
      SPRING_PROFILES_ACTIVE: dev
      # 中间件统一连 VM 192.168.20.131 IP+端口，容器与本地同口径（2026-11-21 第 173 批裁决）
      DB_URL: "jdbc:mysql://192.168.20.131:3306/xfdj?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useLegacyDatetimeCode=false"
      DB_USER: xfdj_app
      DB_PASS: ${DB_PASS:?请在 deploy/.env 设置 DB_PASS}
      REDIS_HOST: 192.168.20.131
      REDIS_PORT: "6379"
      REDIS_PASS: ${REDIS_PASSWORD:?请在 deploy/.env 设置 REDIS_PASSWORD}
      TZ: Asia/Shanghai
    ports:
      - "8080:8080"
    depends_on:
      mysql:
        condition: service_healthy
      redis:
        condition: service_healthy
    healthcheck:
      # 零依赖端口探测：镜像不装 curl/wget（VM apt 源缺 libidn2-0），bash /dev/tcp 在 healthcheck 上下文不可用；检查 8080(0x1F90) LISTEN（2026-11-21 第 173 批修）
      test: ["CMD-SHELL", "grep -qi ':1F90' /proc/net/tcp /proc/net/tcp6"]
      interval: 10s
      timeout: 5s
      retries: 30
      start_period: 60s
    restart: unless-stopped
    networks: [xfdj-net]

  # ===== 可选基础设施：仓库已定义、当前 M1 代码未接入 =====
  rocketmq-namesrv:
    profiles: ["extra"]
    image: apache/rocketmq:5.3.1
    container_name: xfdj-namesrv
    command: sh mqnamesrv
    ports:
      - "9876:9876"
    restart: unless-stopped
    networks: [xfdj-net]

  rocketmq-broker:
    profiles: ["extra"]
    image: apache/rocketmq:5.3.1
    container_name: xfdj-broker
    command: sh mqbroker -n 192.168.20.131:9876 -c /home/rocketmq/conf/broker.conf
    volumes:
      - rocketmq_data:/home/rocketmq/store
      - ./rocketmq/broker.single.conf:/home/rocketmq/conf/broker.conf:ro
    depends_on: [rocketmq-namesrv]
    ports:
      - "10911:10911"
      - "10909:10909"
    restart: unless-stopped
    networks: [xfdj-net]

  xxl-job-admin:
    profiles: ["extra"]
    image: xuxueli/xxl-job-admin:2.4.1
    container_name: xfdj-xxljob
    environment:
      PARAMS: >-
        --spring.datasource.url=jdbc:mysql://192.168.20.131:3306/xxl_job?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai
        --spring.datasource.username=root
        --spring.datasource.password=${MYSQL_ROOT_PASSWORD}
    depends_on:
      mysql:
        condition: service_healthy
    ports:
      - "8088:8080"
    restart: unless-stopped
    networks: [xfdj-net]

  minio:
    profiles: ["extra"]
    image: minio/minio:${MINIO_TAG:?请在 deploy/.env 设置 MINIO_TAG}
    container_name: xfdj-minio
    environment:
      MINIO_ROOT_USER: ${MINIO_ROOT_USER}
      MINIO_ROOT_PASSWORD: ${MINIO_ROOT_PASSWORD}
    command: server /data --console-address ":9001"
    volumes:
      - minio_data:/data
    ports:
      - "9100:9000"
      - "9101:9001"
    restart: unless-stopped
    networks: [xfdj-net]

  # ===== 可选前端：C 端 H5 静态页 =====
  web-h5:
    profiles: ["web"]
    build:
      context: ../frontend/xfdj-user
      dockerfile: Dockerfile
    image: xfdj-web-h5:dev
    container_name: xfdj-web-h5
    ports:
      - "8081:8080"
    healthcheck:
      test: ["CMD-SHELL", "wget -q -O /dev/null http://127.0.0.1:8080/h5/health || exit 1"]
      interval: 10s
      timeout: 3s
      retries: 12
    restart: unless-stopped
    networks: [xfdj-net]

networks:
  xfdj-net:
    driver: bridge

volumes:
  mysql_data:
  redis_data:
  rocketmq_data:
  minio_data:
EOF
```

**清单 3-5　`deploy/.env`（口令与镜像标签；`.gitignore` 已忽略，禁止入库）**

```bash
cat > deploy/.env <<'EOF'
# === dev/test 内网虚拟机弱口令（用户要求：内网 VM 不考虑安全性，统一简单口令）===
# 以下为当前 VM 192.168.20.131 实际生效值，详见 §5.0 环境凭据；禁止上生产
# MySQL root / 应用账号 xfdj_app / 自建 xfdj_admin 统一 admin123（MySQL 有复杂度要求）
MYSQL_ROOT_PASSWORD=admin123

# 应用账号口令：与 deploy/mysql/init.sql 中 xfdj_app 的口令逐字一致（均为 admin123）
DB_PASS=admin123

# Redis 口令（无复杂度要求，尽量简单）
REDIS_PASSWORD=123456

# 仅 profile extra 的 MinIO 使用（MinIO 要求最小 8 位，故用 admin123）
MINIO_ROOT_USER=admin
MINIO_ROOT_PASSWORD=admin123
# 该 RELEASE 标签真实存在；禁止 latest。启用 extra 前先执行 docker pull minio/minio:$MINIO_TAG 验证，
# 若 Docker Hub 的 minio/minio 不可拉取，把 compose 中 minio 的 image 换成 quay.io/minio/minio 同标签
MINIO_TAG=RELEASE.2024-05-28T17-19-04Z

APP_TAG=dev
EOF
chmod 600 deploy/.env
```

**清单 3-6　启用 profile `extra` 前，准备 XXL-Job 建表 SQL（默认栈不需要）**

```bash
# 方式 A：VM 上有 curl / wget 时
curl -fsSL -o deploy/mysql/tables_xxl_job.sql \
  https://raw.githubusercontent.com/xuxueli/xxl-job/2.4.1/doc/db/tables_xxl_job.sql

# 方式 B：宿主机不装任何工具，用一次性容器下载
# docker run --rm -v "$PWD/deploy/mysql":/out curlimages/curl:8.10.1 \
#   -fsSL -o /out/tables_xxl_job.sql \
#   https://raw.githubusercontent.com/xuxueli/xxl-job/2.4.1/doc/db/tables_xxl_job.sql

# 该文件仅用于 §7.4 手动导入 xxl_job 库；官方 SQL 未导入前不要启动 xxl-job-admin
```

> `deploy/.env.example` 与 `deploy/docker-compose.dev.yml` 存在三处会导致启动失败的已知问题（`MINIO_TAG` 未预置导致强校验报错、`brokerIP1=host.docker.internal` 在 Linux 不可解析、XXL-Job 建表需手工导入），已分别在清单 3-5、3-3、3-6 中给出规避方式；原文件保持不动。

---

## 4. 容器间网络与端口

### 4.1 网络

- 单一 bridge 网络 `xfdj-net`，由 Compose 自动创建；容器仍接入该网络，但**中间件连接统一走 VM 的 IP+端口（`192.168.20.131:<port>`）**，容器内与笔记本本地同口径（2026-11-21 第 173 批裁决，05 §7）：MySQL `192.168.20.131:3306`、Redis `192.168.20.131:6379`、NameSrv `192.168.20.131:9876`。
- 宿主机端口映射只服务于"开发机直连调试 / 用 DB 工具查数据"；容器访问 VM 自身 IP 不依赖映射（走宿主机网络栈），删掉映射不影响默认栈内部连通。
- 不需要独立网关容器、不需要 Nginx 反向代理后端；浏览器直接访问 VM 的 8080。前端静态页由 `web-h5` 自带 Nginx 容器托管。

**表 4-1　端口总表**

| 用途 | 容器内部地址 | 宿主机地址 | 默认栈是否需要 | 备注 |
|---|---|---|---|---|
| 后端 HTTP / Actuator / Swagger | `app:8080` | `<VM_IP>:8080` | ✅ 必须 | 唯一业务入口，防火墙需放行 |
| MySQL | `192.168.20.131:3306` | `<VM_IP>:3306` | 可选 | 验收查表 / DB 工具；app 也连此地址 |
| Redis | `192.168.20.131:6379` | `<VM_IP>:6379` | 可选 | 验收查 key；app 也连此地址 |
| H5 静态页 | `web-h5:8080` | `<VM_IP>:8081` | profile `web` | 避免与 app 的 8080 冲突 |
| XXL-Job Console | `xxl-job-admin:8080` | `<VM_IP>:8088` | profile `extra` | 内部仍是 8080 |
| NameSrv | `192.168.20.131:9876` | `<VM_IP>:9876` | profile `extra` | — |
| Broker | `192.168.20.131:10911` / `10909` | 同端口映射 | profile `extra` | `brokerIP1` 见清单 3-3 |
| MinIO API / Console | `minio:9000` / `9001` | `<VM_IP>:9100` / `9101` | profile `extra` | 沿用仓库既有错开端口 |

**清单 4-1　端口冲突检查（启动前）**

```bash
ss -ltnp | grep -E ':(8080|8081|8088|3306|6379|9100|9101|9876|10911|10909)\b' || echo "端口空闲"
```

---

## 5. 环境变量与配置项

### 5.0 环境凭据（dev/test 内网弱口令，禁止上生产）

> **用户明确决定**：`192.168.20.131` 为内网开发测试虚拟机，**不考虑生产安全**，全部组件统一使用简单口令，记录于此便于团队直连。生产环境必须替换为强口令并通过密钥托管管理。

**表 5-0　当前 VM 实际生效凭据（与 `deploy/.env` / `ci/stack.env` 一致）**

| 组件 | 账号 | 口令 | 连接地址 | 备注 |
|---|---|---|---|---|
| MySQL | `root`（host `%`/`localhost`） | `admin123` | `192.168.20.131:3306` | 已转 `mysql_native_password`，任意客户端可直连；库 `xfdj` / `xxl_job` |
| MySQL | `xfdj_app`（应用用） | `admin123` | — | 由 `init.sql` 创建，与应用 `DB_PASS` 一致 |
| MySQL | `xfdj_admin`（自建兼容账户） | `admin123` | — | 仅作备用管理账户 |
| Redis | — | `123456` | `192.168.20.131:6379` | `--requirepass` |
| MinIO | `admin` | `admin123` | Console `:9101` / API `:9100` | MinIO 要求最小 8 位 |
| Gitea | `admin` | `admin123` | `:3000` | web 管理员；Gitea 密码策略最少 8 位 |
| XXL-Job | 后台 `admin` | `123456`（默认） | `:8088` | 调度中心以 `root`/`admin123` 连 `xxl_job` 库 |

> 更多一致性说明见 §5.2；改口令的完整步骤见 §10-2。

### 5.1 变量清单

**表 5-1　`.env` 变量与注入去向**

| 变量 | 示例值 | 注入到 | 被谁读取 | 漏配 / 配错的后果 |
|---|---|---|---|---|
| `MYSQL_ROOT_PASSWORD` | `admin123` | `mysql`、`xxl-job-admin` | MySQL 镜像初始化、healthcheck、XXL-Job 数据源 | `${VAR:?}` 直接报错，compose 拒绝启动 |
| `DB_PASS` | `admin123` | `app` → `DB_PASS` → `spring.datasource.password` | 应用连库 | 与 `init.sql` 的 `xfdj_app` 口令不一致 → `Access denied`，app 反复重启 |
| `REDIS_PASSWORD` | `123456` | `redis`（`--requirepass`）、`app`（`REDIS_PASS`） | Redis 服务、Redisson / Lettuce | 漏配 `REDIS_PASS` → `NOAUTH`，`/actuator/health` 变 DOWN |
| `MINIO_ROOT_USER` / `MINIO_ROOT_PASSWORD` | `admin` / `admin123` | `minio` | MinIO Console 登录 | 仅 `extra` 生效 |
| `MINIO_TAG` | `RELEASE.2024-05-28T17-19-04Z` | `minio` 镜像 tag | Docker | **即使不启用 `extra`，Compose 仍会插值解析该变量**，未设置即报错；示例值需实测可拉取 |
| `APP_TAG` | `dev` | 本文未使用 | — | 仅为与仓库 `.env.example` 口径对齐，可留 |

**表 5-2　`app` 容器固定注入（写在 compose 内，不进 `.env`）**

| 变量 | 值 | 对应 `application.yml` | 为什么必须这样写 |
|---|---|---|---|
| `SPRING_PROFILES_ACTIVE` | `dev` | 激活 `application-dev.yml` | 只有 dev profile 才追加 `classpath:db/seed-dev`，验收才有造数 |
| `DB_URL` | `jdbc:mysql://192.168.20.131:3306/xfdj?...` | `spring.datasource.url` | 统一连 VM IP+端口（第 173 批裁决），容器与本地同口径；`application.yml` 默认值同为该地址，仍可环境变量覆盖 |
| `DB_USER` | `xfdj_app` | `spring.datasource.username` | 与 `init.sql` 建的账号一致 |
| `REDIS_HOST` / `REDIS_PORT` | `192.168.20.131` / `6379` | `spring.data.redis.*` | 同上，统一 VM IP+端口 |
| `REDIS_PASS` | `${REDIS_PASSWORD}` | `spring.data.redis.password` | `redisson-spring-boot-starter` 也读同一份配置 |
| `TZ` | `Asia/Shanghai` | — | 与 `application.yml` 的 `jackson.time-zone`、MySQL `+08:00` 对齐 |
| `XFDJ_CONTACT_MOBILE_AES_KEY` | 不设 | `ContactMobileCipher` 的 `${...:}` | 空值时代码回落到内置 `DEV_SEED`，**不影响启动**；dev 不设即可 |

### 5.2 三条口令一致性链（最常见的启动失败原因）

**清单 5-1　一致性检查**

```text
① deploy/.env / ci/stack.env : MYSQL_ROOT_PASSWORD ──▶ mysql 容器 MYSQL_ROOT_PASSWORD / healthcheck / xxl-job PARAMS  （当前值 admin123）
② deploy/.env / ci/stack.env : DB_PASS ─────────────▶ app 容器 DB_PASS ──▶ spring.datasource.password
   必须与 deploy/mysql/init.sql 的 CREATE USER 'xfdj_app'@'%' IDENTIFIED BY 'admin123' 逐字一致
   （改口令 = 改 init.sql + 删除 mysql_data 卷重建，因为 initdb.d 只在空卷执行一次；当前 VM 实际口令文件为 ci/stack.env，见 §13-12）
③ deploy/.env / ci/stack.env : REDIS_PASSWORD ──────▶ redis 容器 --requirepass ＋ app 容器 REDIS_PASS  （当前值 123456）
   两侧必须同源，否则 NOAUTH / health DOWN
```

### 5.3 应用侧配置（代码已固定，不需要运维修改）

**表 5-3　关键配置项**

| 配置 | 值 | 位置 |
|---|---|---|
| 服务端口 | `8080` | `application.yml` `server.port` |
| 优雅停机 | `graceful` / `30s` | `application.yml` |
| Actuator 暴露 | `health,info` | `application.yml` `management.endpoints.web.exposure.include` |
| API 文档 | `/swagger-ui.html`（302 到 `/swagger-ui/index.html`）、`/v3/api-docs` | `application.yml` `springdoc` |
| Flyway | `classpath:db/migration`；dev 追加 `classpath:db/seed-dev`；`clean-disabled=true` | `application.yml` + `application-dev.yml` |
| Sa-Token | Header `Authorization: Bearer <token>`，7 天有效期 | `application.yml` `sa-token` |
| 日志 | 仅 `ConsoleAppender`，格式带 `traceId`，**不落文件** | `logback-spring.xml` |
| 全局拦截器 | `SaInterceptor` 拦 `/**` 但只做注解校验；仅排除 `/api/v1/common/callback/**` | `SaTokenConfig.java`；未标 `@SaCheckLogin` 的接口可匿名访问 |

---

## 6. 数据持久化

**表 6-1　具名卷**

| 卷 | 挂载点 | 内容 | 重建行为 |
|---|---|---|---|
| `mysql_data` | `/var/lib/mysql` | 库、表、Flyway 历史、种子与联调数据 | `down` 保留；`down -v` 删除（清空） |
| `redis_data` | `/data` | AOF 持久化文件、会话与验证码 | 同上 |
| `rocketmq_data` | `/home/rocketmq/store` | Broker 存储（仅 `extra`） | 同上 |
| `minio_data` | `/data` | 对象（仅 `extra`） | 同上 |

**表 6-2　持久化规则**

| 规则 | 说明 |
|---|---|
| 首次初始化 | `deploy/mysql/init.sql` 挂到 `/docker-entrypoint-initdb.d/`，**只在 `mysql_data` 为空时执行**，建 `xfdj` / `xxl_job` 库与 `xfdj_app` 账号 |
| 表结构 | 不手工导 SQL；`app` 启动后 Flyway 自动执行 `V1__baseline.sql` → `V1_1__seed_base.sql` → `R__seed_dev.sql`（dev profile） |
| 应用日志 | 不写文件、不挂卷，只输出到容器 stdout；`docker compose logs` 查看，容器删除后随之消失 |
| 无状态容器 | `app`、`web-h5`、`namesrv`、`xxl-job-admin` 不挂卷，可随时删除重建 |
| 危险操作 | `docker compose ... down -v` 会删除全部卷 = 清库清缓存；**本文不使用**，仅在需要彻底重置时用（§7.5） |

> 与生产口径的区别：不做每日备份、不做 binlog 归档、不做跨机复制；单机 dev/test 只需保证 `down` 不带 `-v` 时数据仍在，并用 §11 E 组验证。

---

## 7. 启动、停止与重建

> 统一在 `/opt/xfdj/deploy` 下执行命令；`.env` 就在该目录，Compose 会自动读取。`build.context: ..` 与 `./mysql/init.sql` 均相对 compose 文件所在目录解析，与当前工作目录无关。

**清单 7-1　首次启动（默认栈，完整顺序）**

```bash
cd /opt/xfdj
# 确认 §3 的文件都已落盘
ls -l deploy/Dockerfile deploy/docker-compose.single.yml deploy/.env .dockerignore

cd /opt/xfdj/deploy
set -a; . ./.env; set +a        # 把口令载入当前 shell，供验收命令复用

# 1) 环境预检
docker version --format '{{.Server.Version}}'
docker compose version
ss -ltnp | grep -E ':(8080|3306|6379)\b' || echo "端口空闲"

# 2) 预拉镜像（构建阶段镜像较大，先拉可避免误判为构建失败）
docker pull mysql:8.0
docker pull redis:7-alpine
docker pull maven:3.9-eclipse-temurin-25
docker pull eclipse-temurin:25-jre

# 3) 容器内 Maven 构建（宿主机无 JDK / Maven）
docker compose -f docker-compose.single.yml build app

# 4) 启动：mysql / redis 先健康，app 再启动并自动跑 Flyway
docker compose -f docker-compose.single.yml up -d

# 5) 等待全部 healthy
docker compose -f docker-compose.single.yml ps
docker compose -f docker-compose.single.yml logs -f --tail=100 app
```

预期：`app` 日志出现 `Started XfdjApplication`、`Successfully applied ... migrations`，`ps` 三个服务均为 `Up (healthy)`。`logs -f` 会持续跟随，看到启动成功日志后按 `Ctrl+C` 退出即可，**不会停止容器**。

**清单 7-2　启动可选 profile**

```bash
cd /opt/xfdj/deploy

# extra：启用前先导入 XXL-Job 建表 SQL（见清单 3-6），否则 xxl-job-admin 启动即报表不存在
# 当前目录是 /opt/xfdj/deploy，故 SQL 路径为 mysql/tables_xxl_job.sql
docker exec -i xfdj-mysql mysql -uroot -p"$MYSQL_ROOT_PASSWORD" xxl_job \
  < mysql/tables_xxl_job.sql
docker compose -f docker-compose.single.yml --profile extra up -d

# web：前端 H5（首次会跑 pnpm 构建，耗时较长）
docker compose -f docker-compose.single.yml --profile web up -d

# 两个 profile 同时启用 / 查看全部容器
docker compose -f docker-compose.single.yml --profile extra --profile web up -d
docker compose -f docker-compose.single.yml --profile extra --profile web ps
```

> 带 profile 的服务在 `stop` / `down` / `logs` 时也要带同样的 `--profile` 参数，否则 Compose 不会把它们纳入操作范围；也可直接用容器名 `docker stop xfdj-minio`。

**清单 7-3　停止、启动、重启**

```bash
cd /opt/xfdj/deploy
C="docker compose -f docker-compose.single.yml"

$C stop                    # 停容器，保留卷与数据
$C start                   # 再启动（不重建镜像）
$C restart app             # 只重启后端
$C down                    # 删容器与网络，保留卷（常用）
$C ps                      # 查看状态/健康
```

**清单 7-4　重建代码镜像（改了 Java 代码后）**

```bash
cd /opt/xfdj/deploy
docker compose -f docker-compose.single.yml build app
docker compose -f docker-compose.single.yml up -d --force-recreate app
docker compose -f docker-compose.single.yml logs -f --tail=100 app
```

**清单 7-5　彻底重置（会清空所有数据，仅故障恢复时用）**

```bash
cd /opt/xfdj/deploy
docker compose -f docker-compose.single.yml --profile extra --profile web down -v
# -v 删除 mysql_data / redis_data / rocketmq_data / minio_data
# 之后重新执行清单 7-1；init.sql 与 Flyway 会重新初始化
```

---

## 8. 健康检查

**表 8-1　compose 内置 healthcheck**

| 容器 | 探针 | 判定 |
|---|---|---|
| `mysql` | `mysqladmin ping -h 127.0.0.1 -uroot -p... --silent` | 5s/次，30 次重试，20s 启动宽限 |
| `redis` | `redis-cli -a ... ping` 含 `PONG` | 5s/次，20 次重试 |
| `app` | `grep /proc/net/tcp` 检查 8080(0x1F90) LISTEN（零依赖，镜像不装 curl/wget） | 10s/次，30 次重试，60s 启动宽限（留给 Flyway） |
| `web-h5` | `wget /h5/health` | 10s/次，12 次重试 |

**清单 8-1　逐项人工复核命令（在 `/opt/xfdj/deploy` 执行，`set -a; . ./.env; set +a` 后）**

```bash
C="docker compose -f docker-compose.single.yml"

# 1) 全部容器状态
$C ps

# 2) 应用健康（宿主机有 curl 时）
curl -fsS http://127.0.0.1:8080/actuator/health          # 期望 {"status":"UP"}
#    宿主机没有 curl 时，用容器内零依赖探测（镜像不装 curl/wget）
docker exec xfdj-app sh -c "grep -qi ':1F90' /proc/net/tcp /proc/net/tcp6 && echo LISTEN"

# 3) MySQL / Redis
docker exec xfdj-mysql mysqladmin ping -h 127.0.0.1 -uroot -p"$MYSQL_ROOT_PASSWORD" --silent
docker exec xfdj-redis redis-cli -a "$REDIS_PASSWORD" ping      # 期望 PONG

# 4) Flyway 迁移结果
docker exec xfdj-mysql mysql -uroot -p"$MYSQL_ROOT_PASSWORD" -e \
  "SELECT version,description,success FROM xfdj.flyway_schema_history ORDER BY installed_rank;"

# 5) 可选组件（仅在启用 profile 后）
curl -fsS -o /dev/null -w '%{http_code}\n' http://127.0.0.1:8088/xxl-job-admin   # XXL-Job Console
curl -fsS -o /dev/null -w '%{http_code}\n' http://127.0.0.1:9100/minio/health/live
curl -fsS -o /dev/null -w '%{http_code}\n' http://127.0.0.1:8081/h5/health
```

**表 8-2　健康判定口径**

| 现象 | 结论 |
|---|---|
| `/actuator/health` 返回 `{"status":"UP"}` | DB、Redis、磁盘空间均正常；`show-details: when_authorized` 所以默认不展开明细 |
| 返回 `{"status":"DOWN"}` 或 503 | 多为 Redis 口令未注入 / MySQL 未就绪；看 `docker logs xfdj-app` 的 `Connection refused` / `NOAUTH` |
| 返回 401 / 未登录 JSON | 不是鉴权问题（`SaInterceptor` 无参构造只按注解校验）；先确认 URL 是否写错 |
| 容器反复 `Restarting` | 看 §10 的 1/2/7 项 |

---

## 9. 日志查看

**清单 9-1　常用日志命令**

```bash
cd /opt/xfdj/deploy
C="docker compose -f docker-compose.single.yml"

$C logs -f --tail=200 app                 # 实时跟后端日志
$C logs --since 10m app | grep -iE 'error|exception|flyway'
$C logs mysql | tail -50                  # MySQL 初始化 / 报错
$C logs redis | tail -30
docker logs -f xfdj-broker                # 可选组件直接按容器名看，不受 profile 影响
docker logs -f xfdj-web-h5
docker inspect xfdj-app --format '{{json .State.Health}}' | tail -c 800   # 探针失败记录
```

**表 9-1　关键日志与含义**

| 关键字 | 来源 | 含义 |
|---|---|---|
| `Started XfdjApplication in ... seconds` | app | 启动成功，可以开始验收 |
| `Flyway` / `Migrating schema` / `Successfully applied` | app | 迁移执行中 / 完成 |
| `HikariPool` + `Communications link failure` / `Access denied` | app | 连库失败，查 `DB_URL` / `DB_PASS`（§10-1/2） |
| `NOAUTH` / `Unable to connect to Redis` | app | Redis 口令问题（§10-3） |
| 短信 Mock 日志（仅记录 mobile，不明文打印 code） | app | 验证码从 Redis `xfdj:sms:code:<mobile>` 读取，用于 §11 D4 登录验收 |
| `Table 'xxl_job.xxl_job_info' doesn't exist` | xxl-job-admin | 未导入官方建表 SQL（§10-6） |
| `traceId=...` | app | 每条日志带 traceId，可跨日志串联一次请求 |

> 应用日志只有 `ConsoleAppender`（`logback-spring.xml`），**容器内没有日志文件**；`docker compose logs` 是唯一入口。容器日志随容器删除而消失；需要留存时，在 `down` 前执行 `docker compose logs app > app.log`。dev/test 不做日志轮转与集中采集。

---

## 10. 常见故障定位

**表 10-1　故障 → 原因 → 定位 → 处理**

| # | 现象 | 可能原因 | 定位命令 | 处理 |
|---|---|---|---|---|
| 1 | `app` 反复重启，日志 `Communications link failure` / `UnknownHostException` | `DB_URL` 未指向 VM（残留 `127.0.0.1` / 服务名口径混淆） | `docker exec xfdj-app printenv \| grep -E 'DB_\|REDIS_'` | 确认 compose 中 `DB_URL=jdbc:mysql://192.168.20.131:3306/...` 且 `REDIS_HOST=192.168.20.131`，改后 `up -d --force-recreate app` |
| 2 | `Access denied for user 'xfdj_app'` | `DB_PASS` 与 `deploy/mysql/init.sql` 中账号口令不一致 | `grep IDENTIFIED deploy/mysql/init.sql`；`grep DB_PASS deploy/.env` | 改成一致；**若改 init.sql，必须 `down -v` 重建卷**，因为 initdb.d 只在空卷执行 |
| 3 | `/actuator/health` = DOWN，日志 `NOAUTH` | Redis 起在 `--requirepass`，但 `REDIS_PASS` 没注入 | `docker exec xfdj-app printenv \| grep REDIS_PASS`；`docker exec xfdj-redis redis-cli -a "$REDIS_PASSWORD" ping` | 确认 `.env` 有 `REDIS_PASSWORD` 且 compose 两侧同源；重启 app |
| 4 | `docker compose up` 直接报 `MINIO_TAG is required` 或 `MYSQL_ROOT_PASSWORD is required` | `${VAR:?}` 强校验，`.env` 缺键 | `grep -c MINIO_TAG deploy/.env` | 按清单 3-5 补齐；`MINIO_TAG` 即使不启用 `extra` 也必须存在 |
| 5 | MySQL 首次启动后 `xfdj` 库没有 / 账号不存在 | `mysql_data` 卷非空，initdb.d 被跳过 | `docker compose ... logs mysql \| grep -i 'initializing\|skipping'` | 确认要清库后执行清单 7-5 重置；或手工 `CREATE USER` |
| 6 | `xxl-job-admin` 启动报「表不存在」 | 官方 `tables_xxl_job.sql` 未导入 | `docker exec xfdj-mysql mysql -uroot -p... -e "SHOW TABLES FROM xxl_job;"` | 按清单 3-6 下载 + 清单 7-2 导入，再 `restart xxl-job-admin` |
| 7 | 构建 `app` 失败：`requireJavaVersion [25,26)` 或编译错 | 构建镜像 JDK 不是 25 | `docker run --rm maven:3.9-eclipse-temurin-25 java -version` | 确认 Dockerfile 首行 tag；不要用 `maven:3.9-eclipse-temurin-21` |
| 8 | 构建卡在 `Downloading ...` 或超时 | 首次拉 Maven 依赖，国内网络慢 | `docker compose ... build app` 日志 | 在构建容器内配置 Maven 镜像源（改 `deploy/Dockerfile` 增加 `settings.xml`），或重试；**不要在宿主机装 Maven** |
| 9 | 镜像拉取失败 / `manifest unknown` | tag 不存在或 registry 不可达 | `docker pull minio/minio:$MINIO_TAG` | `RELEASE.2024-05-28T17-19-04Z` 是真实标签；若 Docker Hub 的 `minio/minio` 已不可访问，改拉 `quay.io/minio/minio` 同标签并同步改 compose 的 image；`maven:3.9-eclipse-temurin-25` / `eclipse-temurin:25-jre` 为现行官方 tag，拉取受限时配置镜像加速 |
| 10 | `Bind for 0.0.0.0:8080 failed: port is already allocated` | 宿主机端口被占 | `ss -ltnp \| grep :8080` | 停掉占用进程，或改 compose 的宿主侧端口（如 `8080→18080`），验收命令同步换端口 |
| 11 | Flyway 报 checksum / 迁移校验失败 | 改过 `V1__baseline.sql` 或 `R__seed_dev.sql` 后重启 | `docker compose ... logs app \| grep -i flyway` | dev 环境可 `down -v` 重建库；不要改 `flyway_schema_history` 表 |
| 12 | 登录接口返回 `code != 0`，验证码错误 | 60s 冷却锁 / 验证码 5 分钟过期 / 从旧日志取了码 | `docker compose ... logs app \| grep '短信验证码下发' \| tail -3` | 换一个虚构手机号重发，只取**最后一条**日志里的 code |
| 13 | `web-h5` 页面 200 但接口全失败 | 前端 `src/api` 仍是模板示例路径、`VITE_SERVER_BASEURL` 未指向 VM | 浏览器 DevTools Network | 属代码未对接（§13），不作为部署失败；后端单独用 §11 验收即可 |
| 14 | 部署口径三处失真：①清单 3-1 仍为第 170 批前的「容器内 Maven 多阶段构建」旧稿，实际 `deploy/Dockerfile` 是「直接打包 ci.sh 阶段 2 产出的 jar」单阶段；②healthcheck 装不上 curl——根因是 VM 直连 `archive.ubuntu.com` 失败、apt 索引缺 `libidn2-0`，`curl` 与 `wget` 均无法安装；③**真凶**：CI 部署叠加 `docker-compose.single.yml + docker-compose.vm.yml`，`vm.yml` 用 `exec curl .../actuator/health/liveness` 覆盖 app healthcheck，导致 `xfdj-app` 永远 `unhealthy`（实测报 `exec: "curl": executable file not found`）；④曾试 `bash /dev/tcp`，`docker exec` 下可用但 docker healthcheck 上下文不可用 | 2026-11-21 第 173 批按实际修：清单 3-1 同步为单阶段且不装 curl/wget；`single.yml` 与 `vm.yml` 的 healthcheck 统一改为零依赖的 `grep /proc/net/tcp` 端口探测（8080=0x1F90 LISTEN）；§8 探针同步；VM 侧 `single.yml`/`vm.yml`/Dockerfile 均已同步并实测 `healthy` | 属文档失真修复 + 健康检查修复，非功能变更；无接口/表/错误码/计数影响 |
| 15 | 磁盘被撑满 | 容器日志、Maven 构建缓存、旧镜像；历史上每次 `WITH_IMAGE` 重建 `:dev` 会堆旧镜像 + Build Cache | `df -h`；`docker system df` | **CI 已自动化回收**：`ci.sh` 第 8 步每次构建后默认执行 `docker image prune -af` + `docker builder prune -af` + `docker container prune -f` + 14 天日志轮转，且非前端构建时清 `src/frontend/*/node_modules` 死重，旧 `:dev` 镜像与孤儿缓存自动回收，无需手动清理；确有需要时再 `docker system prune`（谨慎，会删未使用镜像/网络） |

---

## 11. 端到端验收标准（代码完整运行 + 基本功能可验证）

> 执行前：`cd /opt/xfdj/deploy && set -a; . ./.env; set +a`。
> 下例用 `127.0.0.1` 表示**在 VM 本机执行**；从开发机执行时把 `BASE` 换成 `http://<VM_IP>:8080`。宿主机无需 `jq`，token 用 `sed` 提取。
> 统一响应体 `R`：`{"code":0,"message":"success","data":...,"traceId":...}`，**`code=0` 即成功**。

**清单 11-1　验收命令序列（可整段粘贴）**

```bash
cd /opt/xfdj/deploy
C="docker compose -f docker-compose.single.yml"
BASE=http://127.0.0.1:8080

# ---------- A 组：容器与健康 ----------
$C ps
curl -fsS $BASE/actuator/health

# ---------- B 组：API 文档在线 ----------
curl -fsS -o /dev/null -w 'swagger=%{http_code}\n' $BASE/swagger-ui/index.html
curl -fsS -o /dev/null -w 'api-docs=%{http_code}\n' $BASE/v3/api-docs

# ---------- C 组：数据库迁移与种子 ----------
docker exec xfdj-mysql mysql -uroot -p"$MYSQL_ROOT_PASSWORD" -e "
SELECT version,description,success FROM xfdj.flyway_schema_history ORDER BY installed_rank;
SELECT COUNT(*) AS biz_tables FROM information_schema.tables WHERE table_schema='xfdj';
SELECT COUNT(*) AS categories FROM xfdj.category;
SELECT COUNT(*) AS cities FROM xfdj.city_open;"

# ---------- D 组：业务接口（免登录 → 登录 → 带 token） ----------
# D1 免登录首页类目（DB 链路）
curl -fsS "$BASE/api/v1/user/home/categories" | head -c 300; echo

# D2 微信一键登录（M1 Mock，写 user 表 + 发 Sa-Token）
LOGIN=$(curl -fsS -X POST "$BASE/api/v1/user/auth/mini-login" \
  -H 'Content-Type: application/json' \
  -d '{"code":"e2e-001","nickname":"联调账号","avatar":""}')
echo "$LOGIN"
TOKEN=$(printf '%s' "$LOGIN" | sed -n 's/.*"token":"\([^"]*\)".*/\1/p')
test -n "$TOKEN" && echo "TOKEN_OK" || echo "TOKEN_MISSING"

# D3 带 token 查个人资料（Sa-Token + Redis 会话链路）
curl -fsS "$BASE/api/v1/user/profile" -H "Authorization: Bearer $TOKEN" | head -c 300; echo

# D4 短信登录链路（M1 Mock；验证码只从 Redis 取，日志不明文打印 code）
curl -fsS -X POST "$BASE/api/v1/user/auth/sms-send" \
  -H 'Content-Type: application/json' -d '{"mobile":"13800009991"}'; echo
CODE=$(docker exec xfdj-redis redis-cli -a "$REDIS_PASSWORD" --raw GET 'xfdj:sms:code:13800009991')
curl -fsS -X POST "$BASE/api/v1/user/auth/mobile-login" \
  -H 'Content-Type: application/json' \
  -d "{\"mobile\":\"13800009991\",\"code\":\"$CODE\"}"; echo

# D5 Redis 中确实有数据（Sa-Token 会话 key + 业务缓存 key）
# 说明：本部署已实现「Sa-Token 会话落 Redis」（xfdj-starter 提供 RedissonSaTokenDao，
# 复用项目既有 RedissonClient，不引入第二个 Redis 客户端），故登录后 Redis 出现 Sa-Token
# 会话 key，键名前缀取自 sa-token.token-name（Authorization），即：
#   Authorization:login:token:<tokenValue>     —— token 会话
#   Authorization:login:session:<sessionId>    —— 登录会话
# 这两条证明 Sa-Token 会话已持久化到 Redis（app 容器 restart 后同一 token 仍可用，见 §13-10）。
# 业务侧 xfdj:* 键（sms 验证码 + sys_config 缓存）由 Redisson 直接写入，亦在此验证。
docker exec xfdj-redis redis-cli -a "$REDIS_PASSWORD" --scan --pattern 'Authorization:login:*' | head
echo "--- 业务缓存 xfdj:* ---"
docker exec xfdj-redis redis-cli -a "$REDIS_PASSWORD" --scan --pattern 'xfdj:*' | head

# ---------- E 组：持久化（down 保留卷，重启后数据仍在） ----------
BEFORE=$(docker exec xfdj-mysql mysql -uroot -p"$MYSQL_ROOT_PASSWORD" -N -e "SELECT COUNT(*) FROM xfdj.user;")
$C down
$C up -d
# 等待 app 重新 healthy（最多 2 分钟），不写死 sleep
for i in $(seq 1 24); do
  docker inspect xfdj-app --format '{{.State.Health.Status}}' 2>/dev/null | grep -q healthy && break
  sleep 5
done
AFTER=$(docker exec xfdj-mysql mysql -uroot -p"$MYSQL_ROOT_PASSWORD" -N -e "SELECT COUNT(*) FROM xfdj.user;")
echo "user_before=$BEFORE user_after=$AFTER"
curl -fsS $BASE/actuator/health
```

**表 11-1　验收通过标准**

| 组 | # | 检查项 | 通过标准 | 承接 49 号清单 |
|---|---|---|---|---|
| A | A1 | 默认栈容器状态 | `mysql`、`redis`、`app` 均 `Up (healthy)`，无 `Restarting`；可选 profile 未启用时不计入 | P1 |
| A | A2 | 应用健康 | `curl /actuator/health` 返回 `{"status":"UP"}` | P1 |
| B | B1 | Swagger UI | `/swagger-ui/index.html` 返回 200 | W2 / R4 |
| B | B2 | OpenAPI JSON | `/v3/api-docs` 返回 200 且为合法 JSON | W2 |
| C | C1 | Flyway 迁移 | `flyway_schema_history` 中所有版本化/可重复迁移均 `success=1`；基线包含版本 `1`、`1.1` 与可重复迁移 `R__seed_dev`（`version` 为 NULL，看 `script` 列）；后续新增 V3 等版本时按实际记录验收，不固定总行数 | P2 |
| C | C2 | 表与种子 | `biz_tables >= 79`（V1 基线 78 张业务表 + `flyway_schema_history` 1 张）；`category`、`city_open` 计数 > 0；若基线表数调整，以 C1 三条 `success=1` 为主判据 | W4 |
| D | D1 | 免登录接口 | `/api/v1/user/home/categories` 返回 `code=0` 且 `data` 非空 → DB 查询链路通 | F2 |
| D | D2 | 登录 | `mini-login` 返回 `code=0` 且 `data.token` 非空 → 写库 + 发令牌通 | F1 |
| D | D3 | 鉴权接口 | 带 `Authorization: Bearer <token>` 访问 `/api/v1/user/profile` 返回 `code=0` → Redis 会话通 | F1 / S2 |
| D | D4 | 短信 Mock 链路 | `sms-send` 返回 `code=0`；Redis `xfdj:sms:code:13800009991` 可取出验证码；`mobile-login` 用该码返回 `code=0` → Redis 读写通；日志不得出现明文 code | F1 / S4 |
| D | D5 | Redis 数据 | `--scan 'Authorization:login:*'` 有输出（`Authorization:login:token:<v>` 与 `Authorization:login:session:<id>`，由 `RedissonSaTokenDao` 写入，证明 Sa-Token 会话已落 Redis）；`--scan 'xfdj:*'` 有输出（`xfdj:sms:*` 验证码 / `xfdj:sys_config:*` 缓存，由 Redisson 写入） | F1 |
| D | D6 | 错误日志 | `docker compose logs app \| grep -i -e error -e exception` 无新增异常（Mockito/agent 警告可忽略） | — |
| E | E1 | 数据持久化 | `down` + `up -d` 后 `user` 表行数 `AFTER >= BEFORE`，且健康检查仍 UP | P1 |
| F | F1 | H5 页面（可选，profile `web`） | `http://<VM_IP>:8081/` 与 `/h5/health` 返回 200 | F15（仅页面层） |

**表 11-2　最终判定与记录**

| 判定 | 条件 |
|---|---|
| ✅ **通过** | A1–A2、B1–B2、C1–C2、D1–D6、E1 **全部通过**；即"代码在该单 VM 环境完整运行且基本功能可验证" |
| ⚠️ 有条件通过 | 仅 F1 未做或未通过（前端未对接属代码现状，不是部署问题），A–E 全通过 |
| ❌ 不通过 | A–E 任一项失败 → 按 §10 对应编号定位，修复后重跑清单 11-1 |

| 验收批次 | 执行人 | 日期 | VM 规格 | A | B | C | D | E | F | 结论 |
|---|---|---|---|---|---|---|---|---|---|---|
| 1 | WorkBuddy | 2026-11-14 | 1×Ubuntu 24.04（192.168.20.131，Docker 单机） | ✅ | ✅ | ✅ | ✅ | ✅ | —（H5 不在本后端仓库） | ✅ 通过：A–E 全部通过；F1/H5 需 uni-app 前端仓库，超出本后端 VM 范围 |

**表 11-3　可选的扩展验证（不属强制验收）**

| 项 | 命令 | 通过标准 |
|---|---|---|
| 用 Postman 全量跑接口 | 导入 `docs/postman/xfdj-m1.postman_collection.json`，把变量 `baseUrl` 改为 `http://<VM_IP>:8080`，先跑 `miniLogin` 再把返回 token 填入集合变量 | 免登录端点 `code=0`；需登录端点填 token 后 `code=0` |
| 可选基础设施可用性 | `--profile extra up -d` 后按清单 8-1 第 5 项检查 | Console / MinIO health 返回 200；MQ 端口可连 |
| H5 指向后端 | 构建前把 `frontend/xfdj-user/env/.env` 的 `VITE_SERVER_BASEURL` 改为 `http://<VM_IP>:8080`，再 `--profile web up -d --build` | 页面可打开；业务接口对接受限于代码现状（§13） |

---

## 12. 与 48 号文档的差异（修订说明）

**表 12-1　逐项差异**

| # | 48 号（生产/准备清单） | 本文（dev/test 单机修订版） |
|---|---|---|
| 1 | 生产 compose 基线 9 容器 + Nginx + Docker 运行时，11 个部署单元 | 默认栈 3 容器（`mysql`/`redis`/`app`）；可选 4+1 容器走 profile |
| 2 | 应用在 `16 §3.1` 模板中为容器，但仓库 `docker-compose.dev.yml` 实际让 app 跑在宿主机 | app 由 `deploy/Dockerfile` 多阶段构建成容器；宿主机不装 JDK/Maven |
| 3 | 以 `16 §1.1` 生产分服务资源表、8C16G、500G SSD 为主 | 不引用生产资源表；只给 1 台 4C8G/40G 的 dev 实施建议 |
| 4 | 逐项列版本、配置、节点数、资源、出处；未写明一律「待确认」 | 只写能直接执行的配置与命令；版本取自仓库 `pom.xml` / compose / 官方文档现行 tag |
| 5 | 列 33 项跨文档口径冲突待确认 | 不展开业务/架构裁决；只列本文范围内的实施限制（§13） |
| 6 | 包含 Prometheus / Loki / Tempo / Grafana / Nginx / Gitea / SonarQube | 全部不部署；日志用 `docker logs` |
| 7 | 讨论 MySQL 主从、Redis 哨兵、RocketMQ Dledger、K8s、多实例 | 全部排除（§1.2） |
| 8 | 面向"虚拟机安装与中间件搭建准备"，验收是 16 §5 的 15 项 Checklist | 面向"代码端到端跑通"，验收是 §11 的 A–E 组可执行 curl / SQL |
| 9 | 未涉及前端 | 给出可选 H5 容器与页面级验证，并说明代码未对接 |
| 10 | 明确"所有版本/参数不得自行补齐" | 为让代码可运行，补齐了 dev 侧必需的连接串、Dockerfile、healthcheck 等实施配置，均标注来源或标为实施建议 |
| 11 | 生产 compose 配置文件内容按原文复制 | §3 给出可直接落盘的完整新 compose / Dockerfile / `.env` / broker 配置 |
| 12 | 记录「需按 `12 §3.1` 补登 00-README / 12 索引，本次未改动」 | 同样未改动索引文件，状态记录于 §13 |

---

## 13. 已知限制与状态登记

**表 13-1　限制（不影响 A–E 验收，但必须知道）**

| # | 限制 | 影响 | 处理 |
|---|---|---|---|
| 1 | 当前 M1 代码未引入 RocketMQ / MinIO / XXL-Job（依据 `xfdj-starter/pom.xml` 与源码注释） | `extra` profile 只是基础设施预备，无法验证 MQ 消息、对象上传、调度任务链路 | 不计入 §11 验收；M2 接入代码后补验收项 |
| 2 | 前端四工程 `src/api` 仍是模板示例路径（README §3） | `web-h5` 只能验证静态页可访问，不能验证业务联调 | F1 列为可选；49 号 F15/F16 的"全流程联调"不在本文范围 |
| 3 | `MINIO_TAG` 示例值需在 VM 实测 `docker pull` | 拉不到会让 `extra` 启动失败，但**不影响默认栈** | 换任意可拉取的 RELEASE 标签；禁止 `latest` |
| 4 | `.env` 被根 `.gitignore` 的 `.env.*` 规则忽略 | 不会入库，符合 `AGENTS §8.1`；换机器需重新创建 | 实际生效的口令文件是 VM 的 `ci/stack.env`（stack.sh 以 `--env-file` 加载），`deploy/.env` 仅为仓库样例；dev/test 内网 VM 的弱口令已明文记录在 §5.0，**仅限内网、禁止上生产** |
| 5 | `deploy/mysql/init.sql` 中 `xfdj_app` 口令硬编码，且存在两份：仓库 `deploy/mysql/init.sql` 与 VM 实际 `ci/src/deploy/mysql/init.sql` | 当前均为 `admin123`，与 `DB_PASS` 一致；改口令须两处 init.sql 与 `stack.env` 同步并 `down -v` 重建卷 | 见 §5.0 / §5.2 |
| 6 | `mysql`/`redis` 端口对宿主机开放，无 TLS、无 ACL | 属 dev/test 单机口径；**不可用于生产或公网暴露** | 防火墙只放行 8080（及需要的 3306）给开发机 |
| 7 | 本文只新增文档，未改动 `00-README` / `12` 文档清单索引 | 按 `12 §3.1` 应补登新文档编号 | 与 48 号同样处理：本轮不改动索引，后续统一补登 |
| 8 | `49-M1验收清单` 的 P1 / W2 / R1 / R4 为"待环境验证" | 本文 §11 的 A/B/D 组正是这些项的可执行验证脚本 | 验收通过后回填 49 号对应状态 |
| 9 | 源码 `application.yml` 旧写 `prefix: Bearer`（Sa-Token 1.46 已弃用该属性名），导致 `Authorization: Bearer <token>` 的前端标准写法被整体当作 token，所有带 token 接口 401 | 已改为 `token-prefix: Bearer`（2026-11-14）；重建镜像后 D3 以标准 Bearer 头访问返回 code=0 | 若 uni-app 前端用原生 Sa-Token（不带 Bearer）也兼容；同时保留裸 token 可用 |
| 10 | Sa-Token 会话已落 Redis：`xfdj-starter` 的 `RedissonSaTokenDao`（实现 `SaTokenDao`，`@Primary @Component("saTokenDao")`）复用项目既有 `RedissonClient`，未引入 `sa-token-redis`/jedis/spring-data-redis 第二个客户端 | 登录后 Redis 写入 `Authorization:login:token:<v>` 与 `Authorization:login:session:<id>`；`docker compose restart app` 后同一 token 仍可访问受保护接口（重启存活，已实测 code=0），为多实例/滚动发布打基础 | 若改走官方 `sa-token-redis`，需先统一 Redis 客户端避免与既有 Redisson 冲突；本 profile 单机已满足 |
| 11 | 与 `16 §3.1` 基线的配置偏差：① Redis `maxmemory` 为 `512mb`（16 基线 `2gb`），且 `docker-compose.vm.yml` 把 redis `mem_limit` 限 `768m`，硬上 2gb 会与内存预算冲突；② MySQL 挂了 `my.cnf` 但 `innodb_buffer_pool_size=512M`（16 §3.3 给独立 8G MySQL 主机的 `4G`），因本共享单机 mysql 容器仅 `1g`；③ 可观测栈（Prometheus/Loki/Tempo/Grafana）未部署 | ① 512mb 对 dev/test 单机够用；② 若后续该 VM 专用于 MySQL 可上调至 4G；③ 日志用 `docker logs` 临时替代，M4 后再补可观测栈 | 属 dev/test 务实裁剪，已在 `my.cnf` 注释与 §1.2 说明；生产须回到 16 基线 |
| 12 | 中间件定位与 02/16 的偏差：`02 §6` / `16 §3.1` 将 RocketMQ / MinIO / XXL-Job / 可观测栈列为"应启动基础设施"，本文因 M1 代码未接线把它们放 `extra` 且不强制纳入验收 | 不视为部署失败，仅作 M2 联调预备；一旦代码接入即补对应验收项 | 见 §1.2 / §2.1 说明 |
| 13 | 中间件连接口径偏差：本文原按「容器间用 compose 服务名（`mysql:3306` / `redis:6379` / `rocketmq-namesrv:9876`）」编写，与用户要求「容器与本地统一连 VM `192.168.20.131` IP+端口」冲突 | 2026-11-21 第 173 批裁决统一为 IP+端口（承第 171 批 `application.yml` 默认值改动）：`docker-compose.single.yml`、`broker.single.conf`、`16 §3.1` 同步改口径 | 属口径统一，非功能变更；无接口/表/错误码/计数影响 |
| 14 | 清单 3-1 与清单 3-4 和仓库实际不符：①清单 3-1 仍为第 170 批前的「容器内 Maven 多阶段构建」旧稿，实际 `deploy/Dockerfile` 是「直接打包 ci.sh 阶段 2 产出的 jar」单阶段；②清单 3-1 写装 `curl`、清单 3-4/§8 探针写 `curl`，而实际镜像只装 `wget`，导致 `xfdj-app` 健康检查永远失败（VM 实测 `unhealthy`，报 `exec: "curl": executable file not found`） | 2026-11-21 第 173 批按实际文件回改：清单 3-1 同步为单阶段 + `wget`，清单 3-4 `healthcheck` 与 §8 探针/复核命令改用 `wget` | 属文档失真修复 + 健康检查修复，非功能变更；无接口/表/错误码/计数影响 |

---

## 变更记录

| 版本 | 日期 | 变更 |
|---|---|---|
| v1.0 | 2026-11-14 | 初版：面向 dev/test 单虚拟机 Docker 部署；明确默认栈 3 容器、宿主机仅 Docker、可选 profile；给出可直接落盘的 Dockerfile / compose / `.env` / broker 配置，及 A–F 组端到端验收标准；记录与 48 号的 12 项差异与 8 项限制 |
| v1.1 | 2026-11-14 | 验收执行（批次 1）：A–E 全部通过（容器 healthy、Flyway 三迁移 success=1、79 表、业务接口 D1–D4 code=0、Redis 有 `xfdj:*` 键、down/up 后 user 表 105 行保留）；修复 `application.yml` `prefix→token-prefix` 使 Sa-Token 支持标准 Bearer 头（D3 原 401 已解决）；F1/H5 因前端不在本仓库未验。**（注：v1.1 中"Sa-Token 为内存 DAO、`satoken:*` 不进 Redis"的 D5 口径已被 v1.2 推翻）** |
| v1.2 | 2026-11-14 | 新增「Sa-Token 会话落 Redis」增强（用户批准的可选增强项）：新增 `xfdj-starter` 的 `RedissonSaTokenDao`（`@Primary @Component("saTokenDao")`，复用既有 RedissonClient，不引入第二个 Redis 客户端），接管 Sa-Token 默认内存 DAO；重建镜像并 `--force-recreate app` 后：D2/D3/D4 仍 code=0、D6 无新增异常；Redis 出现 `Authorization:login:token:<v>` 与 `Authorization:login:session:<id>`；`docker compose restart app` 后同一 token 访问 `/api/v1/user/profile` 仍 code=0（重启存活，已实测）；据此修订 §11 D5 脚本与通过标准、新增 §13-10 |
| v1.3 | 2026-11-15 | 按用户要求统一简化全部组件口令并写入文档：MySQL root/xfdj_app/xfdj_admin → `admin123`（统一 `mysql_native_password`）；Redis → `123456`；MinIO `admin`/`admin123`；Gitea `admin`/`admin123`；XXL-Job 后台默认 `admin`/`123456`。口令已实际改到 VM（ALTER MySQL + 改权威 `ci/stack.env` + 重建 redis/app/minio/xxl-job-admin + Gitea 改密），并同步仓库 `.env.example` 与 `init.sql`。新增 §5.0 环境凭据小节明文记录弱口令（注明内网 VM、禁止上生产）；修正 §1.2/§2.1 中间件定位（"应启动基础设施"但因代码未接线不强制验收，偏差登记 §13-11/12）；§13 新增 #11（与 16 基线配置偏差：Redis 512mb、MySQL buffer pool 512M、可观测栈未部署）、#12（中间件定位偏差）；§5.1 变量示例值与 §5.2 一致性链同步新口令；`my.cnf` 已确认在 VM 生效（buffer pool 512M / log_bin ON） |
| v1.4 | 2026-11-21 | 按用户要求（第 173 批裁决，05 §7）把中间件连接口径由「容器间服务名」统一为「VM `192.168.20.131` IP+端口」，容器与笔记本本地同口径：§1.2/§1.3/§1.4、§2.1 拓扑、清单 3-3（`brokerIP1`/`namesrvAddr`）、清单 3-4（app `DB_URL`/`REDIS_HOST`、broker `-n`、xxl-job `PARAMS`）、§4.1 与表 4-1、§5.2 表 5-2、§10 排错同步修订。另修两处文档失真：清单 3-1 同步为实际 `deploy/Dockerfile`（单阶段打包 jar、不装 curl/wget），清单 3-4 `healthcheck` 与 §8 探针由 `curl` 改为零依赖的 `grep /proc/net/tcp` 端口探测（根因：VM apt 源缺 `libidn2-0`，curl/wget 均装不上；`bash /dev/tcp` 在 healthcheck 上下文不可用，原写法致 `xfdj-app` 健康检查永远失败）；§13 新增 #13 口径偏差、#14 文档失真登记；VM 侧已同步并实测 `xfdj-app` `healthy`、`DB_URL`/`REDIS_HOST` 指向 `192.168.20.131`；无接口/表/错误码/计数变化 |
