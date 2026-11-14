# 心飞到家 · xfdj

<div align="center">

<img src="docs/logo/web/logo-banner-1200x400.png" width="100%" alt="心飞到家 · 上门推拿与康养调理" />

<p>上门推拿 / 康养调理 O2O 平台　·　用户、技师、商户三方连接</p>

<p><b>M1 施工中</b>　·　Spring Boot 4.1.2 + JDK 25　·　uni-app / Vue 3 + TypeScript　·　MySQL 8.0</p>

</div>

---

## 目录

- [项目简介](#项目简介)　·　[系统架构](#系统架构)　·　[订单主链路](#订单主链路)　·　[当前进度](#当前进度)
- [端与工程](#端与工程)　·　[技术栈](#技术栈)　·　[仓库结构](#仓库结构)　·　[本地运行](#本地运行)
- [接口与数据约定](#接口与数据约定)　·　[工程约定](#工程约定)　·　[品牌资产](#品牌资产)　·　[已知限制](#已知限制)
- [开源边界](#开源边界)　·　[许可与致谢](#许可与致谢)

## 项目简介

心飞到家是一个到家推拿、康养调理的 O2O 平台。用户在小程序里按位置找到技师、预约上门服务，技师负责履约，商户负责招人、派单与结算——三方的活儿从下单到分账被一条订单链路串起来。

这是个真实运营的孵化项目，不是演示 Demo。需求合同先定稿，再由 AI 编程工具链按合同施工，代码和需求文档严格分开：仓库只放可开源的代码、工程配置与品牌资产，需求规格、接口契约、决策记录这些内部资料不进开源版，边界见[开源边界](#开源边界)。

| 角色 | 在平台里做什么 |
|---|---|
| 用户 | 选技师、下单预约、跟踪履约、支付、评价与售后 |
| 技师 | 接单、上门服务、履约节点打卡、收入查看（M2 起有独立 App） |
| 商户 | 招募与审核技师、派单改派、订单管理、对账结算 |

## 系统架构

<img src="assets/diagrams/architecture.png" width="100%" alt="系统架构图" />

四层从上往下看：

- **四端接入**：用户端小程序 / H5、技师端 App、商户与运营 PC 后台，共用 `/api/v1/{端}` 统一前缀，Sa-Token 统一鉴权。
- **单部署单元**：后端是一期唯一服务，按业务域分包，Spring Modulith 在单测里校验模块边界，跨模块只能调用对方的 `api` 包。
- **组件薄封装**：`xfdj-starter` 把 ORM、缓存、消息、存储、调度、接口文档的接入收敛成一层，业务模块不直接依赖第三方细节。
- **基础设施**：MySQL、Redis、RocketMQ、MinIO、XXL-Job 由 `deploy/docker-compose.dev.yml` 一键起，端口在本机已错开常见冲突。

图中标注了真实状态：认证、用户两个模块已挂载，商户在建，订单 / 技师 / 财务 / 内容按周次推进。一期不做网关、注册中心和微服务拆分，那些属于 M4 之后。

## 订单主链路

<img src="assets/diagrams/order-flow.png" width="100%" alt="订单主链路图" />

八个节点对应一笔订单的完整一生：定位选人 → 费用试算 → 下单支付 → 商户派单 → 上门履约 → 完成服务 → 结算分账 → 评价售后。三点需要说明：

- **状态机说了算**：每次状态迁移写留痕表，非法流转直接拒绝，不做隐式跳转，避免订单卡在半路。
- **M1 只跑通流程**：支付走 Mock，技师端操作由商户后台代行，先把闭环跑通再谈真实资金。
- **资金在 M2**：真实支付、分账与结算随微信收付通一起接入，平台不自建钱包与提现体系。

## 当前进度

设计与打样（M0）已收口，最小闭环（M1）正在施工。

| 阶段 | 名称 | 状态 | 目标 |
|---|---|---|---|
| **M0** | 设计与打样 | 已完成 | 技术栈定稿、原型与视觉令牌、数据库基线、接口契约 |
| **M1** | 最小闭环 | 施工中 | 用户端下单履约闭环 + 商户端接单派单 + 后端业务模块，支付走 Mock 通道 |
| **M2** | 履约与资金 | 未开始 | 独立技师 App、真实微信支付与分账、退款、完整运营后台 |
| **M3** | 增长与内容 | 未开始 | 优惠券、秒杀、发现页、IM |
| **M4** | 规模化 | 未开始 | 多实例部署、性能与可观测 |

落到代码层：后端可启动，认证（`xfdj-auth`）与用户（`xfdj-user`）两个业务模块已挂载，商户模块起步；四个前端工程完成初始化、依赖钉版与锁文件；订单主流程和各端业务页面按里程碑补齐。

## 端与工程

| 端 | 形态 | 工程目录 | 技术栈 | 状态 |
|---|---|---|---|---|
| 用户端 | 微信小程序 / H5 | `frontend/xfdj-user` | uni-app + Vue 3 + TS + wot-ui | 脚手架就绪，业务页面在建 |
| 技师端 | 独立 App | `frontend/xfdj-therapist` | uni-app + Vue 3 + TS + wot-ui | 脚手架就绪；M2 启用，M1 由商户端代操作履约 |
| 商户端 | PC 后台 | `frontend/xfdj-merchant` | Vue 3 + Element Plus | 登录与工程骨架就绪，订单 / 技师 / 财务在建 |
| 运营后台 | PC 后台 | `frontend/xfdj-admin` | Vue 3 + Element Plus | 脚手架就绪；独立运营后台随 M2 交付 |
| 服务端 | 模块化单体 | `xfdj-server` | Spring Boot 4.1.2 + Spring Modulith | 可启动，业务模块逐个挂载 |

一期只有 `xfdj-server` 一个部署单元，按业务域分包并由 Spring Modulith 强制边界；网关、注册中心、分布式事务与微服务拆分都排在 M4 之后。

## 技术栈

> 版本钉在 `xfdj-server/pom.xml` 与各工程 `package.json`，下表按当前锁定值列出，改动以文件为准。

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

移动端请求层用 `uni.request` 自封装（`src/utils/request.ts` 是唯一实例），不额外引请求库；PC 端以 `axios` 唯一实例收口。

一期不引入 Nacos、Gateway、Seata、Sentinel、ShardingSphere、Elasticsearch，也不做微服务拆分。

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
├── assets/diagrams/                # README 配图：架构图、主链路图（SVG + PNG + 生成脚本）
├── docs/                           # 内部需求与设计资料（不入开源版；docs/logo 品牌资产随仓库发布）
└── .gitignore                      # 开源发布边界的唯一执行点
```

## 本地运行

### 环境要求

| 依赖 | 版本要求 | 说明 |
|---|---|---|
| JDK | Temurin 25.x | `JAVA_HOME` 指向 JDK 25，`maven-enforcer` 会拦低版本 |
| Maven | 3.9+ | 仓库未带 wrapper，需本机安装 |
| Node.js | 22.18+（或 24.12+） | PC 端 `engines` 要求 `^22.18.0 \|\| >=24.12.0` |
| pnpm | 10.x | 四工程 `packageManager` 均为 `pnpm@10.10.0` |
| Docker | Desktop / Engine | 起 MySQL、Redis、RocketMQ、XXL-Job、MinIO |

Windows、macOS、Linux 均可；下面命令以 PowerShell 书写，bash 等价替换。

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

- MySQL 首次启动执行 `deploy/mysql/init.sql`，建好 `xfdj` 库与应用账号 `xfdj_app`（口令 `xfdj_app_dev_2026`，仅限 dev，生产严禁沿用）。
- XXL-Job 首次启动前需把官方 2.4.1 的 `tables_xxl_job.sql` 导入 `xxl_job` 库，否则调度中心启动即报「表不存在」。
- MinIO 端口刻意设为 `9100`（API）/ `9101`（控制台），避让 unibest H5 默认的 9000。
- 只联调认证与用户接口时，MySQL + Redis 起来就够；RocketMQ、XXL-Job 在超时取消、结算这类任务里才用到。

### 2. 启动后端

```powershell
cd xfdj-server
$env:SPRING_PROFILES_ACTIVE = "dev"
$env:DB_PASS = "xfdj_app_dev_2026"                      # 与 deploy/mysql/init.sql 里的 xfdj_app 口令一致
$env:REDIS_PASS = "<deploy/.env 里的 REDIS_PASSWORD>"   # dev 的 Redis 也开了口令，漏配会连不上
mvn -DskipTests package
java -jar xfdj-bootstrap/target/xfdj-bootstrap-1.0.0-SNAPSHOT.jar
```

最后一条的 jar 名随版本号变化，以 `xfdj-bootstrap/target/` 下实际生成的 jar 为准；在 IDE 里直接运行 `XfdjApplication` 等价。

启动时 Flyway 自动执行迁移：全量基线 → 基础种子；`dev` profile 额外加载 `db/seed-dev` 的造数脚本，生产不激活该 profile 即天然不加载。连接参数走环境变量覆盖（`DB_URL` / `DB_USER` / `DB_PASS` / `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASS`），默认指向 `127.0.0.1`。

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

联调前把 `env/.env` 里的 `VITE_SERVER_BASEURL` 指到后端（例如 `http://127.0.0.1:8080`），需要跨端口时把 `VITE_APP_PROXY_ENABLE` 置为 `true`。当前该值仍是脚手架默认地址，`src/api/` 也还是模板示例路径，对接时按后端真实路径 `/api/v1/user/...` 改写。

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

- **统一前缀**：`/api/v1/{user|therapist|merchant|admin}`，按端分 Controller 切片。
- **统一响应体**：`{ "code": 0, "message": "success", "data": {...}, "traceId": "..." }`，`code = 0` 为成功。
- **错误码五段**：`10xxx` 系统级、`20xxx` 用户端、`30xxx` 商户端、`40xxx` 运营端、`90xxx` 第三方对接。
- **金额**：单位一律为**分**，`BIGINT` 存储，出参序列化为字符串，避免浮点误差。
- **ID**：主键等 `Long` 型出参统一转字符串，规避前端精度丢失。
- **时间**：口径 `Asia/Shanghai` 本地存储与序列化，`DATETIME(6)` 精度不截断。
- **鉴权**：Sa-Token，请求头 `Authorization: Bearer <token>`，无 Refresh Token，token 绝对有效期由服务端配置。

## 工程约定

这些约定对贡献者同样是硬约束，和代码走同一套规则：

1. **模块边界**：Spring Modulith 强制，跨模块只准调用对方的 `api` 包接口；`ApplicationModules.verify()` 在单测里跑（`XfdjModulithTests`），越界即单测失败。
2. **DDL 唯一入口**：Flyway（`classpath:db/migration`）。全量基线后按版本号顺延增量脚本，已执行脚本不改；开发造数放 `db/seed-dev`，不随生产加载。
3. **业务参数零硬编码**：阈值、时效、上限一律落 `sys_config`，由 `ConfigService` 读取，运营改值即改业务规则。
4. **Redis key 统一 `xfdj:` 前缀**；日志统一带 traceId，写日志前必须做 PII 脱敏（手机号、证件号、住址不进日志）。
5. **分支与提交**：按 `feat/<模块>-<简述>` 开分支开发；commit message 用中文 `type: 简述`（feat / fix / refactor / docs / test / chore / perf / ci）；凭据、构建产物、内部资料不入库。

## 品牌资产

母版结构、用色与使用规则统一在 [`docs/logo/README.md`](docs/logo/README.md) 维护：实心薄荷绿正圆 + 圆内白色负形（心形与屋顶一形两读）+ 右侧深墨绿「心飞到家」字标，所有变体从同一母版派生，不另造第二套图形。

| 角色 | 色值 | 用法 |
|---|---|---|
| 品牌主色 | `#2BD79B` | 图形圆底、主视觉底色、强调色 |
| 字标深墨绿 | `#084B39` | 「心飞到家」四字、深色文字层级 |
| 负形白 | `#FFFFFF` | 圆内心形 / 屋顶 / 承接弧线、反白底 |

> 功能色（警示、折扣、成功）只用于界面状态，不进入 Logo 本体。

**主视觉与母版**

| 预览 | 文件 | 用途 |
|---|---|---|
| <img src="docs/logo/web/logo-banner-1200x400.png" width="300" alt="品牌横幅" /> | `web/logo-banner-1200x400.png` | 深墨绿底 + 白组合标：仓库头图、官网 hero、对外介绍页 |
| <img src="docs/logo/symbol/master-flat-2048.png" width="80" alt="满版方" /> | `symbol/master-flat-2048.png` | 满版方母本：iOS / 应用商店 / 旧版 Android 图标派生源 |
| <img src="docs/logo/symbol/master-disc_mint-2048.png" width="80" alt="薄荷盘" /> | `symbol/master-disc_mint-2048.png` | 透明盘母本：薄荷圆 + 白色负形，所有小尺寸的母本 |
| <img src="docs/logo/symbol/master-disc_white-2048.png" width="80" alt="白盘" /> | `symbol/master-disc_white-2048.png` | 反白盘母本：白圆 + 薄荷负形，深色底专用 |

**组合标（透明底）**

| 预览 | 文件 | 用途 |
|---|---|---|
| <img src="docs/logo/web/logo-horizontal-color-560.png" width="200" alt="横版组合标" /> | `web/logo-horizontal-color-560.png` | 彩色横版：浅色页眉、后台浅色侧栏、官网白底导航 |
| <img src="docs/logo/web/logo-horizontal-white-560.png" width="200" alt="反白组合标" /> | `web/logo-horizontal-white-560.png` | 反白横版：深墨绿侧栏、官网深色首屏 |
| <img src="docs/logo/pc/logo-horizontal-light-240.png" width="160" alt="PC 浅色侧栏" /> | `pc/logo-horizontal-{light,deep}-{120,240,480}.png` | PC 后台两套底色：light 配白侧栏、deep 配深墨绿侧栏 |

**图形标：5 套透明变体**

| 预览 | 文件 | 适合的底色 |
|---|---|---|
| <img src="docs/logo/symbol/symbol-alpha-disc-mint-1024.png" width="60" alt="薄荷盘白负形" /> | `symbol/symbol-alpha-disc-mint-1024.png` | 浅色 / 深色通用（盘自带边界） |
| <img src="docs/logo/symbol/symbol-alpha-disc-white-1024.png" width="60" alt="白盘薄荷负形" /> | `symbol/symbol-alpha-disc-white-1024.png` | 深墨绿、品牌绿、照片底 |
| <img src="docs/logo/symbol/symbol-alpha-glyph-mint-1024.png" width="60" alt="薄荷负形" /> | `symbol/symbol-alpha-glyph-mint-1024.png` | 白 / 米 / 浅灰底的水印位 |
| <img src="docs/logo/symbol/symbol-alpha-glyph-white-1024.png" width="60" alt="白色负形" /> | `symbol/symbol-alpha-glyph-white-1024.png` | 深色底、地图浮标 |
| <img src="docs/logo/symbol/symbol-flat-square-mint-1024.png" width="60" alt="满版方" /> | `symbol/symbol-flat-square-mint-1024.png` | 需要不透明满版的图标位 |

**App 图标、徽标与 favicon**

| 预览 | 文件 | 用途 |
|---|---|---|
| <img src="docs/logo/app/ios/app-icon-180.png" width="60" alt="iOS 图标" /> | `app/ios/app-icon-*.png` | iOS 13 档，满版直角无 Alpha |
| <img src="docs/logo/app/android/app-icon-192.png" width="60" alt="Android 图标" /> | `app/android/app-icon-*.png` | Android 48 / 72 / 96 / 144 / 192 五档 |
| <img src="docs/logo/content/level-badge-tier-4.png" width="50" alt="金牌徽标" /> | `content/level-badge-{tier,gold}-*.png` | 等级徽标：标准薄荷、阶梯（灰→薄荷→深绿→金）、全金三套 |
| <img src="docs/logo/web/favicon-16.png" width="16" alt="favicon 16" /> | `web/favicon-16.png` | 16×16 光学小尺寸档 |
| <img src="docs/logo/web/favicon-32.png" width="32" alt="favicon 32" /> | `web/favicon-32.png` | 32×32 常用档 |
| <img src="docs/logo/web/favicon-48.png" width="48" alt="favicon 48" /> | `web/favicon-48.png` | 48×48 书签档 |

**实体物料示意**

| 预览 | 文件 | 用途 |
|---|---|---|
| <img src="docs/logo/merchandise/badge-id-card.png" width="130" alt="员工工牌" /> | `merchandise/badge-id-card.png` | 员工工牌 / 胸牌落位示意（二维码为示意点阵，字段为占位） |
| <img src="docs/logo/merchandise/apron-service.png" width="90" alt="服务围裙" /> | `merchandise/apron-service.png` | 技师上门服务围裙穿戴示意，胸口标识居中 |

全量 166 件资产（网页 / App / 小程序 / PC / 内容位 / 矢量源）的分类、规格与选型表见 [`docs/logo/README.md`](docs/logo/README.md)；图表等 README 配图另见 [`assets/diagrams`](assets/diagrams)。

> 使用规则：安全区净空不小于图形圆半径的一半；浅色底用彩色版，深色 / 品牌绿 / 摄影底用反白版；透明叠放只许用真 Alpha 图，不许 `multiply` / `screen` 或同色底块伪装。不拉伸、不换色、不加渐变投影、不拆字改写。图标与徽标有真矢量源（`docs/logo/svg/`），位图全部为真 PNG；商标尚未注册，正式商用前需完成检索。

## 已知限制

- M1 全链路按 Mock 跑：支付、短信、实名核身、IM 都是 Mock 或置灰（IM 在 M1 是 STUB），只负责把流程打通。
- M1 没有独立技师 App，履约节点由商户后台代操作；M2 才拆出独立 App 与真实分账。
- 平台不自建钱包、储值余额与提现体系，资金链路随 M2 接入微信收付通。
- 四端前端当前是脚手架 + 少量框架改造，`src/api` 内的模板示例会在对接时整体替换。
- 仓库只含开发环境编排，生产拓扑、域名、证书与密钥不在仓库内。
- 移动端依赖审计存在若干 high 项（来自 uni-app / vite 工具链的传递依赖），处理计划随升级批次推进。

## 开源边界

- `docs/` 下的需求规格、接口契约、决策记录、初始化业务数据属于内部资料，不随开源版发布；这条边界由仓库根 `.gitignore` 与提交前自检固定住。
- 仓库发布内容限定为：业务代码、工程配置与锁文件、Flyway 结构与脱敏种子、脱敏测试数据、`docs/logo/` 品牌资产、`assets/` 下的 README 配图。
- 架构图与链路图只画公开的分层、技术与业务流程，不含接口清单、表结构、业务参数与资金规则。
- 任何凭据只走环境变量或本地 `.env`，`.env` 系列文件不入库；示例口令一律改掉再用。

## 许可与致谢

- 仓库根目录目前没有 `LICENSE` 文件，正式对外发布前会确定许可证并补齐；在此之前代码默认保留全部权利。
- 移动端两个工程基于 unibest（MIT）脚手架初始化，PC 两个工程基于 create-vue 官方模板，保留其许可与署名。
- 感谢 Spring、uni-app、wot-ui、Element Plus、MyBatis-Plus、Sa-Token 等开源项目。

---

参与开发：提 issue 请附现象与复现路径；提 PR 前先跑通[提交前自检](#4-提交前自检)，并在描述里说明改动涉及哪一端、哪个模块。
