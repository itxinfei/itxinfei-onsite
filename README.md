<div align="center">

<img src="docs/logo/lockup/lockup-horizontal.png" width="260" alt="心飞到家" />

**心飞到家（xfdj）· 到家服务 O2O 平台**

用户 · 技师 · 商户三方连接　|　LBS 找技师 → 下单 → 派单 → 上门履约 → 结算 → 评价

后端 Spring Boot 4.1.2 + JDK 25　·　前端 uni-app / Vue 3 + TypeScript　·　数据 MySQL 8.0

</div>

## 项目简介

心飞到家是一个到家推拿、康养调理服务的 O2O 平台。用户在小程序里按位置找到技师并预约上门服务，技师（手艺人）负责履约，商户（门店或机构）负责招募技师、接单派单与结算。核心交易链路固定为：LBS 找技师 → 费用试算 → 下单支付 → 商户派单 → 上门履约 → 结算分账 → 评价售后。

这是一个真实运营的孵化项目，不是演示 Demo：整套需求合同先定稿，再由 AI 编程工具链按合同施工，代码与需求文档分离。本仓库只承载可开源的代码、工程配置与品牌资产；需求规格、接口契约、决策记录等内部资料不随开源版发布，边界见「开源边界」一节。

## 当前进度

设计与打样（M0）已收口，最小闭环（M1）正在施工。

| 阶段 | 名称 | 状态 | 目标 |
|---|---|---|---|
| M0 | 设计与打样 | 已完成 | 技术栈定稿、原型与视觉令牌、数据库基线、接口契约 |
| M1 | 最小闭环 | 施工中 | 用户端下单履约闭环 + 商户端接单派单 + 后端业务模块，支付走 Mock |
| M2 | 履约与资金 | 未开始 | 独立技师 App、真实微信支付与分账、退款、完整运营后台 |
| M3 | 增长与内容 | 未开始 | 优惠券、秒杀、发现页、IM |
| M4 | 规模化 | 未开始 | 多实例部署、性能与可观测 |

落到代码层的现状：后端可启动，已挂载认证（`xfdj-auth`）与用户（`xfdj-user`）两个业务模块，商户模块代码起步中；四端前端工程已初始化并完成依赖钉版与锁文件；订单主流程与各端业务页面正按里程碑补齐。

## 端与工程

| 端 | 形态 | 工程目录 | 技术栈 | 状态 |
|---|---|---|---|---|
| 用户端 | 微信小程序 / H5 | `frontend/xfdj-user` | uni-app + Vue 3 + TS + wot-ui | 脚手架就绪，业务页面在建 |
| 技师端 | 独立 App | `frontend/xfdj-therapist` | uni-app + Vue 3 + TS + wot-ui | 脚手架就绪；M2 启用，M1 由商户端代操作履约 |
| 商户端 | PC 后台 | `frontend/xfdj-merchant` | Vue 3 + Element Plus | 登录与工程骨架就绪，订单 / 技师 / 财务在建 |
| 运营后台 | PC 后台 | `frontend/xfdj-admin` | Vue 3 + Element Plus | 脚手架就绪；独立运营后台随 M2 交付 |
| 服务端 | 模块化单体 | `xfdj-server` | Spring Boot 4.1.2 + Spring Modulith | 可启动，业务模块逐个挂载 |

一期只有 `xfdj-server` 一个部署单元，按业务域分包并由 Spring Modulith 强制模块边界；网关、注册中心、分布式事务、微服务拆分都属于 M4 之后的规划。

## 技术栈

版本全部钉死在 `xfdj-server/pom.xml` 与各工程 `package.json`，下表按当前锁定值列出，改动以文件为准。

| 层 | 选型 | 版本 |
|---|---|---|
| JDK | Eclipse Temurin（LTS，`maven-enforcer` 锁 `[25,26)`） | 25 |
| 核心框架 | Spring Boot | 4.1.2 |
| 模块治理 | Spring Modulith（模块边界校验进单测） | 2.1.2 |
| 鉴权 | Sa-Token（Boot 4 starter + Jackson 3 插件） | 1.46.0 |
| ORM | MyBatis-Plus（`mybatis-plus-spring-boot4-starter`） | 3.5.18.1 |
| 对象映射 | MapStruct / Lombok | 1.6.3 / 1.18.48 |
| API 文档 | springdoc（原生 swagger-ui） | 3.2.0 |
| 数据库 | MySQL（utf8mb4 / InnoDB）+ Flyway 迁移 | 8.0 |
| 缓存与锁 | Redis + Redisson（GEO 派单、分布式锁、限流） | 7.x / 4.8.0 |
| 消息队列 | RocketMQ（事务消息 / 定时消息） | 5.3.1 |
| 任务调度 | XXL-Job（超时、对账等兜底扫描） | 2.4.1 |
| 对象存储 | MinIO（S3 协议，前端预签名直传） | — |
| 序列化 | Jackson 3（Boot 4 默认） | — |
| 移动端 | uni-app 经典版 + Vue 3 + TS strict + Vite + unibest + wot-ui + Pinia | 脚手架 4.4.1 / UI 2.4.0 / Vite 5.2.8 / TS 5.8.3 |
| PC 端 | Vue 3 + Vite + Element Plus + Pinia + vue-router | 3.5.45 / 8.3.7 / 2.14.8 / TS 6.0.3 |
| 部署 | Docker Compose 单体拓扑，镜像构建用 Jib | — |

移动端请求层为 `uni.request` 自封装（`src/utils/request.ts` 是唯一实例），不额外引入请求库；PC 端以 `axios` 唯一实例收口。

一期不引入：Nacos、Gateway、Seata、Sentinel、ShardingSphere、Elasticsearch，也不做微服务拆分，以上均属 M4 之后的规划。

## 仓库结构

```text
xfdj/
├── frontend/                       # 四端前端工程
│   ├── xfdj-user/                  #   用户端 uni-app（H5 / 微信小程序）
│   ├── xfdj-therapist/             #   技师端 uni-app（M2 启用）
│   ├── xfdj-merchant/              #   商户 PC 后台
│   └── xfdj-admin/                 #   运营 PC 后台
├── xfdj-server/                    # 后端 · 一期模块化单体（单部署单元）
│   ├── xfdj-bootstrap/             #   唯一启动模块：入口类 + 全局配置 + Flyway 脚本
│   │   └── src/main/resources/
│   │       ├── application.yml / application-dev.yml / logback-spring.xml
│   │       └── db/
│   │           ├── migration/      #     Flyway 版本化迁移（全量基线 + 基础种子）
│   │           └── seed-dev/       #     开发库可重复造数（不进生产）
│   ├── xfdj-common/                #   统一响应体、错误码、异常体系、traceId、分页
│   ├── xfdj-starter/               #   技术组件薄封装（MyBatis-Plus / Redisson / Sa-Token / springdoc）
│   └── xfdj-modules/               #   业务模块聚合（auth / user 已挂载，其余按周次推进）
├── deploy/                         # 开发环境编排：docker-compose.dev.yml + mysql/ + rocketmq/
├── docs/                           # 内部需求与设计资料（不入开源版，仅 docs/logo 品牌资产随仓库发布）
└── .gitignore                      # 开源发布边界的唯一执行点
```

## 本地运行

### 环境要求

- JDK 25（Temurin 25.x）与 Maven 3.9+，`JAVA_HOME` 指向 JDK 25
- Node.js 22.18+（或 24.12+）与 pnpm 10.x
- Docker Desktop（MySQL / Redis / RocketMQ / XXL-Job / MinIO）
- Windows、macOS、Linux 均可；下面命令以 PowerShell 书写，bash 等价替换

### 1. 启动中间件

```powershell
cd deploy
Copy-Item .env.example .env      # 改掉默认口令后再启动
# 补一行 MinIO 镜像标签：compose 对 MINIO_TAG 是强校验，.env.example 未预置该键
# MINIO_TAG=RELEASE.2025-xx-xxTxx-xx-xxZ
docker compose -f docker-compose.dev.yml up -d
docker compose -f docker-compose.dev.yml ps
```

几个容易踩的点：

- MySQL 首次启动会执行 `deploy/mysql/init.sql`，建好 `xfdj` 库与应用账号 `xfdj_app`（口令 `xfdj_app_dev_2026`，仅限 dev，生产严禁沿用）。
- XXL-Job 首次启动前需把官方 2.4.1 的 `tables_xxl_job.sql` 导入 `xxl_job` 库，否则调度中心启动即报「表不存在」。
- MinIO 端口刻意设为 `9100`（API）/ `9101`（控制台），避让 unibest H5 默认的 9000。
- 只做认证与用户接口联调时，MySQL + Redis 起来就够了；RocketMQ、XXL-Job 在超时取消、结算这类任务才会被用到。

### 2. 启动后端

```powershell
cd xfdj-server
$env:SPRING_PROFILES_ACTIVE = "dev"
$env:DB_PASS = "xfdj_app_dev_2026"          # 与 deploy/mysql/init.sql 里的 xfdj_app 口令一致
$env:REDIS_PASS = "<deploy/.env 里的 REDIS_PASSWORD>"   # dev 的 Redis 也开了口令，漏配会连不上
mvn -DskipTests package
java -jar xfdj-bootstrap/target/xfdj-bootstrap-1.0.0-SNAPSHOT.jar
```

最后一条命令里的 jar 名随版本号变化，以 `xfdj-bootstrap/target/` 下实际生成的 jar 为准；在 IDE 里直接运行 `XfdjApplication` 等价。

启动时 Flyway 会自动执行迁移：全量基线 → 基础种子；`dev` profile 额外加载 `db/seed-dev` 的造数脚本，生产不激活该 profile 即天然不加载。连接参数走环境变量覆盖（`DB_URL` / `DB_USER` / `DB_PASS` / `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASS`），默认指向 `127.0.0.1`。

验证：

- 健康检查 `http://localhost:8080/actuator/health` 返回 `{"status":"UP"}`
- 接口文档 `http://localhost:8080/swagger-ui/index.html`（`/swagger-ui.html` 会 302 到此处）

### 3. 启动前端

移动端（H5 联调最快）：

```powershell
cd frontend/xfdj-user
pnpm install
pnpm dev:h5        # http://localhost:9000
```

联调前把 `env/.env` 里的 `VITE_SERVER_BASEURL` 指到后端（例如 `http://127.0.0.1:8080`），需要跨端口时把 `VITE_APP_PROXY_ENABLE` 置为 `true`。当前仓库里该值仍是脚手架默认地址，`src/api/` 也还是模板示例路径，对接时按后端真实路径 `/api/v1/user/...` 改写。

- 小程序用 `pnpm dev:mp`，需在微信开发者工具里换成自己的 AppID，`manifest` 中的占位 AppID 不可用。
- 首次启动若报 `src/manifest.json` / `src/pages.json` 缺失，先执行 `pnpm init-baseFiles`（这两个文件由脚本从 `manifest.config.ts` / `pages.config.ts` 生成）。

PC 后台：

```powershell
cd frontend/xfdj-merchant      # 运营后台把目录换成 xfdj-admin
pnpm install
$env:VITE_API_BASE_URL = "http://127.0.0.1:8080"   # 不设则默认同源 /api
pnpm dev                       # http://localhost:5173
```

### 4. 提交前自检

```powershell
cd xfdj-server ; mvn -DskipTests package
cd frontend/xfdj-user ; pnpm type-check ; pnpm lint        # 四个前端工程各跑一遍
```

## 接口与数据约定

- 统一前缀 `/api/v1/{user|therapist|merchant|admin}`，按端分 Controller 切片。
- 统一响应体 `{ "code": 0, "message": "success", "data": {...}, "traceId": "..." }`，`code = 0` 为成功；错误码五段划分：`10xxx` 系统级、`20xxx` 用户端、`30xxx` 商户端、`40xxx` 运营端、`90xxx` 第三方对接。
- 金额单位一律为**分**，`BIGINT` 存储，出参序列化为字符串，避免浮点误差。
- 主键等 `Long` 型 ID 出参统一转字符串，规避前端精度丢失。
- 时间口径为 `Asia/Shanghai` 本地存储与序列化，`DATETIME(6)` 精度不截断。
- 鉴权走 Sa-Token，请求头 `Authorization: Bearer <token>`，无 Refresh Token，token 绝对有效期由服务端配置。

## 工程约定

这些约定对贡献者同样是硬约束，和代码走同一套规则：

1. **模块边界**：Spring Modulith 强制，跨模块只准调用对方的 `api` 包接口；`ApplicationModules.verify()` 在单测里执行（`XfdjModulithTests`），越界即单测失败。
2. **DDL 唯一入口**：Flyway（`classpath:db/migration`）。全量基线后按版本号顺延增量脚本，已执行脚本不改；开发造数放 `db/seed-dev`，不随生产加载。
3. **业务参数零硬编码**：阈值、时效、上限一律落 `sys_config`，由 `ConfigService` 读取，运营改值即改业务规则。
4. **Redis key 统一 `xfdj:` 前缀**；日志统一带 traceId，写日志前必须做 PII 脱敏（手机号、证件号、住址不进日志）。
5. **分支与提交**：按 `feat/<模块>-<简述>` 开分支开发；commit message 用中文 `type: 简述`（feat / fix / refactor / docs / test / chore / perf / ci）；凭据、构建产物、内部资料不入库。

## 已知限制

- M1 全链路按 Mock 跑：支付、短信、实名核身、IM 均为 Mock 或置灰（IM 在 M1 是 STUB），只负责把流程打通。
- M1 没有独立技师 App，履约节点由商户后台代操作；M2 才拆出独立 App 与真实分账。
- 平台不自建钱包、储值余额与提现体系，资金链路随 M2 接入微信收付通。
- 四端前端当前是脚手架 + 少量框架改造，`src/api` 内的模板示例会在对接时整体替换。
- 仓库只含开发环境编排，生产拓扑、域名、证书与密钥不在仓库内。
- 移动端依赖审计存在若干 high 项（来自 uni-app / vite 工具链的传递依赖），处理计划随升级批次推进。

## 开源边界

- `docs/` 下的需求规格、接口契约、决策记录、初始化业务数据属于内部资料，不随开源版发布；这条边界由仓库根 `.gitignore` 与提交前自检固定住。
- 仓库发布内容限定为：业务代码、工程配置与锁文件、Flyway 结构与脱敏种子、脱敏测试数据、品牌 Logo 资产。
- 任何凭据只走环境变量或本地 `.env`，`.env` 系列文件不入库；示例口令一律改掉再用。

## 许可与致谢

- 仓库根目录目前没有 `LICENSE` 文件，正式对外发布前会确定许可证并补齐；在此之前代码默认保留全部权利。
- 移动端两个工程基于 unibest（MIT）脚手架初始化，PC 两个工程基于 create-vue 官方模板，保留其许可与署名。
- 感谢 Spring、uni-app、wot-ui、Element Plus、MyBatis-Plus、Sa-Token 等开源项目。

---

参与开发：提 issue 请附现象与复现路径；提 PR 前先跑通「提交前自检」，并在描述里说明改动涉及哪一端、哪个模块。
