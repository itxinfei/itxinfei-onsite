<div align="center">

<img src="docs/brand/banner.png" width="100%" alt="心飞到家 · ITXINFEI HOMECARE" />

<p><b>上门推拿 · 康养调理</b>　用户、技师、商户三方在一张订单里碰头</p>

<p><code>M1 迭代中</code>　Spring Boot 4.0.10 + JDK 25　uni-app / Vue 3 + TypeScript　MySQL 8.0</p>
<p>
  <b>GitHub Pages</b>　
  <a href="https://itxinfei.github.io/itxinfei-onsite/"><b>🌐 官网</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-onsite/demo/admin/"><b>🖥 后台演示</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-onsite/demo/merchant/"><b>🏪 商户端</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-onsite/demo/therapist/"><b>💆 技师端</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-onsite/demo/user/"><b>📱 用户端</b></a>
</p>

<p>
  <b>Cloudflare</b>　
  <a href="https://itxinfei-onsite.pages.dev/"><b>🌐 官网</b></a> ·
  <a href="https://itxinfei-onsite.pages.dev/demo/admin/"><b>🖥 后台演示</b></a> ·
  <a href="https://itxinfei-onsite.pages.dev/demo/merchant/"><b>🏪 商户端</b></a> ·
  <a href="https://itxinfei-onsite.pages.dev/demo/therapist/"><b>💆 技师端</b></a> ·
  <a href="https://itxinfei-onsite.pages.dev/demo/user/"><b>📱 用户端</b></a>
</p>

<p>
  <a href="https://gitee.com/itxinfei/itxinfei-onsite/stargazers"><img src="https://gitee.com/itxinfei/itxinfei-onsite/badge/star.svg?theme=gvp" alt="star" /></a>
  <a href="https://gitee.com/itxinfei/itxinfei-onsite/members"><img src="https://gitee.com/itxinfei/itxinfei-onsite/badge/fork.svg?theme=gvp" alt="fork" /></a>
  <img src="https://img.shields.io/badge/license-AGPL--3.0-blue" alt="License" />
  <img src="https://img.shields.io/badge/stage-M1%20in%20progress-yellow" alt="Stage" />
  <img src="https://img.shields.io/badge/business-home%20care-important" alt="Business" />
  <br>
  <img src="https://img.shields.io/badge/Spring%20Boot-4.0.10-brightgreen?logo=springboot&logoColor=white" alt="Spring Boot" />
  <img src="https://img.shields.io/badge/JDK-25%20LTS-orange?logo=openjdk&logoColor=white" alt="JDK" />
  <img src="https://img.shields.io/badge/uni--app-Vue3-2B9939" alt="uni-app" />
  <img src="https://img.shields.io/badge/Vue-3.5-42b883?logo=vue.js&logoColor=white" alt="Vue" />
  <img src="https://img.shields.io/badge/TypeScript-5.9-3178C6?logo=typescript&logoColor=white" alt="TypeScript" />
  <img src="https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white" alt="MySQL" />
</p>

<p align="center"><b>简体中文</b> · <a href="README.en.md">English</a></p>

<p align="center"><sub>演示站为静态 mock 数据，不对接真实后端；入口访问码 <code>itxinfei</code>（Cloudflare 与 GitHub Pages 一致），演示账号 <code>admin / 123456</code> 已预填，各端登录页直接点「登录」即可。完整后端需按「九、本地运行」本地部署。GitHub Pages 为备用镜像。</sub></p>

</div>

---

## 目录

- [一、项目简介](#一项目简介)　·　[二、界面预览](#二界面预览)　·　[三、系统架构](#三系统架构)　·　[四、订单主链路](#四订单主链路)　·　[五、当前进度](#五当前进度)
- [六、端与工程](#六端与工程)　·　[七、技术栈](#七技术栈)　·　[八、仓库结构](#八仓库结构)　·　[九、本地运行](#九本地运行)
- [十、接口与数据约定](#十接口与数据约定)　·　[十一、工程约定](#十一工程约定)　·　[十二、品牌资产](#十二品牌资产)　·　[十三、已知限制](#十三已知限制)
- [十四、开源边界](#十四开源边界)　·　[十五、许可与致谢](#十五许可与致谢)

## 一、项目简介

心飞到家做的事，一句话：让人在家里约到一位靠谱的技师。

用户在微信里点开，按位置挑人、约时间；技师上门按节点打卡，到门、开始、结束都留痕；商户在后台招人、派单、对账。三方的动作最后落在同一张订单上，从下单到分账走的是同一条链路，中间没有第二套流程在跑。

| 角色 | 在平台里做什么 |
|---|---|
| 用户 | 选技师、下单预约、跟踪履约、支付、评价与售后 |
| 技师 | 接单、上门服务、履约节点打卡、收入查看（M2 起有独立 App） |
| 商户 | 招募与审核技师、派单改派、订单管理、对账结算 |

这不是演示工程。仓库里的代码都能跑，但离能上线还差一截：支付还是 Mock，技师端还没拆出来。差在哪，下面的「十三、已知限制」写得比广告词实在。

开发方式也说一句。需求合同先定稿，再让 AI 工具链照合同写代码。省事是真的，费劲也是真的，最花时间的部分不在写页面，在划边界：哪些进这个仓库、哪些只能留在本地，得一条条定死，靠 `.gitignore` 和提交前的自检去挡。

对标的是东郊到家那套模式。他们的单量我们短期追不上，但工程上该有的规矩没打算省：订单每次状态迁移都留痕、金额只用分、日志里不出现手机号。这三件事看着笨，真出问题时就是它们救场。

### 痛点与解法

| 你关心的 | 这套怎么解 |
|---|---|
| 用户、技师、商户三方流程各跑一套，对不上账 | 三方动作落在同一张订单上，从下单到分账走同一条链路 |
| 上门履约没有凭据，出纠纷说不清 | 到门、开始、结束按节点打卡，每次状态迁移都留痕 |
| 金额用浮点算，分账对不齐 | 金额只用分存储，不涉及小数精度 |
| 日志把手机号打出来，隐私风险 | 日志里不出现手机号，客户敏感信息脱敏 |
| 派单靠人盯，技师在哪里不知道 | Redis GEO 按位置派单，Redisson 分布式锁防重复接单 |

## 二、界面预览

八张图取自本地静态原型（`docs/prototypes/`，属内部资料，不随开源版发布），导出为公开预览图放在 [`assets/screenshots`](assets/screenshots)。图中姓名、电话、地址、订单号均为脱敏占位，不对应真实用户。

**用户端（小程序 / H5）**

<table>
<tr>
<td align="center" width="25%"><img src="assets/screenshots/c-home.png" width="220" /><br /><sub>首页 · 服务分类与推荐项目</sub></td>
<td align="center" width="25%"><img src="assets/screenshots/c-therapist-detail.png" width="220" /><br /><sub>技师详情 · 资质认证与用户评价</sub></td>
<td align="center" width="25%"><img src="assets/screenshots/c-booking.png" width="220" /><br /><sub>确认订单 · 联系信息与预约时间</sub></td>
<td align="center" width="25%"><img src="assets/screenshots/c-order-list.png" width="220" /><br /><sub>我的订单 · 履约进度与支付状态</sub></td>
</tr>
</table>

**技师端（独立 App，M2 启用；M1 履约节点由商户后台代操作）**

<table>
<tr>
<td align="center" width="50%"><img src="assets/screenshots/t-grab.png" width="220" /><br /><sub>抢单池 · 订单距离与预计到手金额</sub></td>
<td align="center" width="50%"><img src="assets/screenshots/t-earnings.png" width="220" /><br /><sub>收入明细 · 阶梯抽佣与今日流水</sub></td>
</tr>
</table>

**商户端与运营后台（PC）**

<table>
<tr>
<td align="center" width="50%"><img src="assets/screenshots/m-dashboard.png" width="420" /><br /><sub>商户工作台 · 经营指标与订单流转</sub></td>
<td align="center" width="50%"><img src="assets/screenshots/o-dispatch.png" width="420" /><br /><sub>运营中台 · P0 报警值守与工单队列</sub></td>
</tr>
</table>

## 三、系统架构

<img src="assets/diagrams/architecture.png" width="100%" alt="系统架构图" />

图从上往下读：四端进来，一个部署单元接住，共用一层技术封装，底下挂五个中间件。

- **四端接入**：用户端小程序 / H5、技师端 App、商户与运营 PC 后台，共用 `/api/v1/{端}` 前缀，Sa-Token 统一鉴权。
- **单部署单元**：后端一期就一个服务，按业务域分包；Spring Modulith 在单测里校验模块边界，跨模块只能调对方的 `api` 包。
- **组件薄封装**：`itxinfei-onsite-starter` 把 ORM、缓存、消息、存储、调度、接口文档收成一层，业务模块不直接碰第三方细节。
- **基础设施**：MySQL、Redis、RocketMQ、MinIO、XXL-Job 由 `deploy/docker-compose.dev.yml` 一键起，端口都错开了本机常见的占用。

图上画的是当下真实状态，不是规划稿：认证、用户两个模块已经挂上，商户在写，订单 / 技师 / 财务 / 内容按周次往后排。网关、注册中心、微服务拆分，一条都没画，因为 M4 之前不做。

## 四、订单主链路

<img src="assets/diagrams/order-flow.png" width="100%" alt="订单主链路图" />

八个节点，就是一笔订单从选人走到评价的路：定位选人 → 费用试算 → 下单支付 → 商户派单 → 上门履约 → 完成服务 → 结算分账 → 评价售后。其中三处最容易做错：

- **状态机说了算**：每次迁移写留痕表，非法流转直接拒绝，不做隐式跳转，免得订单卡在半路。
- **M1 只跑通流程**：支付走 Mock，技师端操作由商户后台代行，先让单据流起来，钱的事往后放。
- **资金落在 M2**：真实支付、分账与结算随微信收付通一起接入，平台不自建钱包，也不做提现。

## 五、当前进度

设计与打样（M0）收了尾，最小闭环（M1）正在施工。

| 阶段 | 名称 | 状态 | 目标 |
|---|---|---|---|
| **M0** | 设计与打样 | 已完成 | 技术栈定稿、原型与视觉令牌、数据库基线、接口契约 |
| **M1** | 最小闭环 | 迭代中 | 用户端下单履约闭环 + 商户端接单派单 + 后端业务模块，支付走 Mock 通道 |
| **M2** | 履约与资金 | 未开始 | 独立技师 App、真实微信支付与分账、退款、完整运营后台 |
| **M3** | 增长与内容 | 未开始 | 优惠券、秒杀、发现页、IM |
| **M4** | 规模化 | 未开始 | 多实例部署、性能与可观测 |

代码层面：后端能起来，认证（`itxinfei-onsite-auth`）和用户（`itxinfei-onsite-user`）两个模块挂上了，商户模块在写；四个前端工程初始化完、依赖钉死、锁文件进库。四端的图标、TabBar、启动图也都换成了自己的品牌图，模板默认那套一个没留。

## 六、端与工程

| 端 | 形态 | 工程目录 | 技术栈 | 状态 |
|---|---|---|---|---|
| 用户端 | 微信小程序 / H5 | `frontend/itxinfei-onsite-user` | uni-app + Vue 3 + TS + wot-ui | 脚手架就绪，业务页面在建 |
| 技师端 | 独立 App | `frontend/itxinfei-onsite-therapist` | uni-app + Vue 3 + TS + wot-ui | 已建好，M2 启用；M1 履约由商户端代操作 |
| 商户端 | PC 后台 | `frontend/itxinfei-onsite-merchant` | Vue 3 + Element Plus | 登录与骨架就绪，订单 / 技师 / 财务在写 |
| 运营后台 | PC 后台 | `frontend/itxinfei-onsite-admin` | Vue 3 + Element Plus | 已建好，独立运营后台随 M2 交付 |
| 服务端 | 模块化单体 | `itxinfei-onsite-server` | Spring Boot 4.0.10 + Spring Modulith | 能启动，业务模块逐个挂载 |

一期只有 `itxinfei-onsite-server` 一个部署单元，按业务域分包，边界由 Spring Modulith 强制。等真到了要拆的时候再拆，现在拆只会多一堆运维活儿。

技师端现在建好了却不用：M1 的履约节点全在商户后台点。先建是因为 M2 一开工就要它，占位不算浪费；M1 就让它真跑，反而多一套要维护的通道。

## 七、技术栈

> 表里是此刻锁定的版本，来源是 `itxinfei-onsite-server/pom.xml` 和各工程 `package.json`。两边对不上，以文件为准。

| 层 | 选型 | 版本 |
|---|---|---|
| JDK | Eclipse Temurin（LTS，`maven-enforcer` 锁 `[25,26)`） | 25 |
| 核心框架 | Spring Boot | 4.0.10 |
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
| PC 端 | Vue 3 + Vite + Element Plus + Pinia + vue-router | 3.5.46 / 8.4.1 / 2.14.9 / TS 6.0.3 |
| 部署 | Docker Compose 单体拓扑，镜像构建用 Jib | — |

移动端请求层用 `uni.request` 自封装（`src/utils/request.ts` 是唯一实例），没再引第二个请求库；PC 端以 `axios` 唯一实例收口。依赖这块不打算堆，一期不引 Nacos、Gateway、Seata、Sentinel、ShardingSphere、Elasticsearch，等真需要了再加。

## 关键数字

以下均来自上表与 `pom.xml` / `package.json` 的版本锁定，是工程结构与版本统计，不是性能压测数据：

- **3 端**：用户端（uni-app）、技师端（M2 拆出）、商户后台（Vue 3）
- **16 项**技术组件在版本表里锁定，覆盖 JDK、框架、鉴权、ORM、DB、缓存、消息队列、调度、对象存储等层
- **Spring Boot 4.0.10 / JDK 25 LTS**，Maven enforcer 锁 `[25,26)`
- **一期刻意不引 7 个**中间件（Nacos / Gateway / Seata / Sentinel / ShardingSphere / Elasticsearch 等）

## 八、仓库结构

```text
itxinfei-onsite/
├── frontend/                       # 四端前端工程
│   ├── itxinfei-onsite-user/                  #   用户端 uni-app（H5 / 微信小程序）
│   ├── itxinfei-onsite-therapist/             #   技师端 uni-app（M2 启用）
│   ├── itxinfei-onsite-merchant/              #   商户 PC 后台
│   └── itxinfei-onsite-admin/                 #   运营 PC 后台
├── itxinfei-onsite-server/                    # 后端 · 一期模块化单体（单部署单元）
│   ├── itxinfei-onsite-bootstrap/             #   唯一启动模块：入口类 + 全局配置 + Flyway 脚本
│   │   └── src/main/resources/
│   │       ├── application.yml / application-dev.yml / logback-spring.xml
│   │       └── db/
│   │           ├── migration/      #     Flyway 版本化迁移（全量基线 + 基础种子）
│   │           └── seed-dev/       #     开发库可重复造数（不进生产）
│   ├── itxinfei-onsite-common/                #   统一响应体、错误码、异常体系、traceId、分页
│   ├── itxinfei-onsite-starter/               #   技术组件薄封装（MyBatis-Plus / Redisson / Sa-Token / springdoc）
│   └── itxinfei-onsite-modules/               #   业务模块聚合（auth / user 已挂载，其余按周次推进）
├── deploy/                         # 开发环境编排：docker-compose.dev.yml + mysql/ + rocketmq/
├── assets/                         # README 配图：架构图、主链路图、界面预览截图与生成脚本
│   ├── diagrams/                   #   架构图、订单主链路图（SVG + PNG + 生成脚本）
│   └── screenshots/                #   四端核心页面预览截图（PNG）与 shoot.mjs 导出脚本
├── docs/logo/README配图/          # 品牌展示图（27 件，随仓库发布；其余 docs 不入开源版）
└── .gitignore                      # 开源发布边界的唯一执行点
```

## 九、本地运行

### 环境要求

| 依赖 | 版本要求 | 说明 |
|---|---|---|
| JDK | Temurin 25.x | `JAVA_HOME` 指向 JDK 25，`maven-enforcer` 会拦低版本 |
| Maven | 3.9+ | 仓库未带 wrapper，需本机安装 |
| Node.js | 24.16.0 | 全仓统一 24.16.0，各端 `.nvmrc` 锁定，`engines` 对齐 |
| pnpm | 10.x | 四工程 `packageManager` 均为 `pnpm@10.10.0` |
| Docker | Desktop / Engine | 起 MySQL、Redis、RocketMQ、XXL-Job、MinIO |

Windows、macOS、Linux 都行；下面命令按 PowerShell 写，bash 等价替换。

### 1. 启动中间件

```powershell
cd deploy
Copy-Item .env.example .env      # 改掉默认口令后再启动
# 补一行 MinIO 镜像标签：compose 对 MINIO_TAG 是强校验，.env.example 未预置该键
# MINIO_TAG=RELEASE.2025-xx-xxTxx-xx-xxZ
docker compose -f docker-compose.dev.yml up -d
docker compose -f docker-compose.dev.yml ps
```

几个踩过的坑，先说在前面：

- MySQL 首次启动跑 `deploy/mysql/init.sql`，建好 `itxinfei-onsite` 库与应用账号 `itxinfei-onsite_app`（口令 `itxinfei-onsite_app_dev_2026`，仅限 dev，生产别照抄）。
- XXL-Job 首次启动前要把官方 2.4.1 的 `tables_xxl_job.sql` 导进 `xxl_job` 库，否则调度中心一起来就喊「表不存在」。
- MinIO 端口特意设成 `9100`（API）/ `9101`（控制台），给 unibest H5 默认的 9000 让路。
- 只联调认证和用户接口的话，MySQL + Redis 起来就够；RocketMQ、XXL-Job 是给超时取消、结算这类任务用的。

### 2. 启动后端

```powershell
cd itxinfei-onsite-server
$env:SPRING_PROFILES_ACTIVE = "dev"
$env:DB_PASS = "itxinfei-onsite_app_dev_2026"                      # 与 deploy/mysql/init.sql 里的 itxinfei-onsite_app 口令一致
$env:REDIS_PASS = "<deploy/.env 里的 REDIS_PASSWORD>"   # dev 的 Redis 也开了口令，漏配会连不上
mvn -DskipTests package
java -jar itxinfei-onsite-bootstrap/target/itxinfei-onsite-bootstrap-1.0.0-SNAPSHOT.jar
```

最后一条的 jar 名带版本号，以 `itxinfei-onsite-bootstrap/target/` 下实际生成的为准；在 IDE 里直接跑 `OnsiteApplication` 一样。

启动时 Flyway 自动迁移：全量基线 → 基础种子；`dev` profile 额外加载 `db/seed-dev` 的造数脚本，生产不激活这个 profile，自然不会加载。连接参数走环境变量覆盖（`DB_URL` / `DB_USER` / `DB_PASS` / `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASS`），默认值指向项目共用的开发中间件栈 `192.168.20.88`（MySQL 3306、Redis 6379）；本机另起一套时用环境变量覆盖即可。

验证两个地址就够：

- 健康检查 `http://localhost:8080/actuator/health`，应返回 `{"status":"UP"}`
- 接口文档 `http://localhost:8080/swagger-ui/index.html`（`/swagger-ui.html` 会 302 过来）

### 3. 启动前端

移动端（H5 联调最快）：

```powershell
cd frontend/itxinfei-onsite-user
pnpm install
pnpm dev:h5        # http://localhost:9000
```

联调前把 `env/.env.example` 复制成 `env/.env`（真实 `.env` 已被 `.gitignore` 排除，不会入库），`VITE_SERVER_BASEURL` 指向后端（默认 `http://192.168.20.88:8080`），跨端口就保留 `VITE_APP_PROXY_ENABLE=true`，H5 请求会加 `/fg-api` 前缀由 devServer 代理转发并剥掉前缀。`src/api/` 已按接口契约实现业务请求（地址、订单、技师、评价、安全等 10 个域），后端路径统一 `/api/v1/...`。

- 小程序用 `pnpm dev:mp`，记得在微信开发者工具里换成自己的 AppID，`manifest` 里的占位 AppID 用不了。
- 首次启动若报 `src/manifest.json` / `src/pages.json` 缺失，先跑 `pnpm init-baseFiles`——这两个文件由脚本从 `manifest.config.ts` / `pages.config.ts` 生成。

PC 后台：

```powershell
cd frontend/itxinfei-onsite-merchant      # 运营后台把目录换成 itxinfei-onsite-admin
pnpm install
$env:VITE_API_BASE_URL = "http://127.0.0.1:8080"   # 不设则默认同源 /api
pnpm dev                       # http://localhost:5173
```

### 4. 提交前自检

```powershell
cd itxinfei-onsite-server ; mvn -DskipTests package
cd frontend/itxinfei-onsite-user ; pnpm type-check ; pnpm lint        # 四个前端工程各跑一遍
```

## 十、接口与数据约定

- **统一前缀**：`/api/v1/{user|therapist|merchant|admin}`，按端切 Controller。
- **统一响应体**：`{ "code": 0, "message": "success", "data": {...}, "traceId": "..." }`，`code = 0` 为成功。
- **错误码五段**：`10xxx` 系统级、`20xxx` 用户端、`30xxx` 商户端、`40xxx` 运营端、`90xxx` 第三方对接。
- **金额**：单位一律为**分**，`BIGINT` 存，出参序列化成字符串，浮点误差不进门。
- **ID**：主键等 `Long` 型出参统一转字符串，前端不用再怕精度丢。
- **时间**：`Asia/Shanghai` 本地存储与序列化，`DATETIME(6)` 精度不截断。
- **鉴权**：Sa-Token，请求头 `Authorization: Bearer <token>`；不做 Refresh Token，token 绝对有效期由服务端配置。

## 十一、工程约定

这些约束对贡献者有效，对我自己一样有效——`verify()` 不过，构建就是红的。

1. **模块边界**：Spring Modulith 强制，跨模块只准调对方的 `api` 包；`ApplicationModules.verify()` 在单测里跑（`OnsiteModulithTests`），越界即失败。
2. **DDL 唯一入口**：Flyway（`classpath:db/migration`）。全量基线之后按版本号顺延增量脚本，已执行的不改；开发造数放 `db/seed-dev`，不随生产加载。
3. **业务参数零硬编码**：阈值、时效、上限一律落 `sys_config`，由 `ConfigService` 读，运营改值即改规则。
4. **Redis key 统一 `itxinfei-onsite:` 前缀**；日志统一带 traceId，写日志前做 PII 脱敏，手机号、证件号、住址不进日志。
5. **分支与提交**：按 `feat/<模块>-<简述>` 开分支；commit message 用中文 `type: 简述`（feat / fix / refactor / docs / test / chore / perf / ci）；凭据、构建产物、内部资料不入库。

## 十二、品牌资产

一套品牌落到 166 件图上，这事听着夸张，做过才知道为什么不夸张：微信标签页要 16px 的 ico，iPhone 要 13 档且不能带圆角，安卓要五套密度加自适应两层，商店要 512，启动图要两个比例，还要顾及深色侧栏、小程序头像、地图 marker、空状态、等级徽标。差一档，界面上就会出现一块白底，或者糊成一团的小方块。这 166 件没有一张是手工画的，全部从同一个母版用脚本派出来，改一次母版，全量重出。

规则统一在本地品牌规范中维护（不随开源版发布）：实心翠绿正圆（与界面主色同绿），圆内白色负形一形两读（既是心形，也是屋顶），右侧深墨绿「心飞到家」字标（品牌资产专用色，界面深墨绿另见 `--color-accent-ink`）。所有变体从同一母版派生，不另造第二套图形。

<table>
<tr>
<td align="center" width="33%"><img src="docs/logo/README配图/色卡-品牌主色.png" width="300" /><br /><sub>图形圆底、主视觉底色、强调色</sub></td>
<td align="center" width="33%"><img src="docs/logo/README配图/色卡-字标深墨绿.png" width="300" /><br /><sub>「心飞到家」四字、深色文字层级</sub></td>
<td align="center" width="33%"><img src="docs/logo/README配图/色卡-负形白.png" width="300" /><br /><sub>圆内心形 / 屋顶 / 承接弧，反白底</sub></td>
</tr>
</table>

> 功能色（警示、折扣、成功）只用于界面状态，不进 Logo 本体。金色 `#F2D27A` → `#B8860B` 只给徽标与实体物料等品牌资产用，不进 Logo 本体、也不进界面配色；界面星级金见原型色板 `--color-star`。

**主视觉与母版**

<table>
<tr>
<td align="center" colspan="3"><img src="docs/logo/README配图/品牌横幅.png" width="640" /><br /><sub>品牌横幅</sub><br /><sub>仓库头图、官网 hero、对外介绍页</sub></td>
</tr>
<tr>
<td align="center" width="33%"><img src="docs/logo/README配图/母版-满版方.png" width="110" /><br /><sub>满版方</sub><br /><sub>iOS / 商店 / 旧版安卓图标的派生源</sub></td>
<td align="center" width="33%"><img src="docs/logo/README配图/母版-薄荷盘.png" width="110" /><br /><sub>薄荷盘</sub><br /><sub>透明底，所有小尺寸的母本</sub></td>
<td align="center" width="33%"><img src="docs/logo/README配图/母版-白盘（深底）.png" width="110" /><br /><sub>反白盘</sub><br /><sub>深墨绿、品牌绿、照片底专用</sub></td>
</tr>
</table>

**组合标（透明底）**

<table>
<tr>
<td align="center" width="33%"><img src="docs/logo/README配图/组合标-横版彩色.png" width="220" /><br /><sub>彩色横版</sub><br /><sub>浅色页眉、后台白侧栏、官网白底导航</sub></td>
<td align="center" width="33%"><img src="docs/logo/README配图/组合标-横版反白（深底）.png" width="220" /><br /><sub>反白横版</sub><br /><sub>深墨绿侧栏、官网深色首屏（示意铺深底）</sub></td>
<td align="center" width="33%"><img src="docs/logo/README配图/组合标-PC浅色.png" width="200" /><br /><sub>PC 浅色</sub><br /><sub>后台两套底色：light 配白、deep 配深绿</sub></td>
</tr>
</table>

**图形标：5 套透明变体，按底色挑**

<table>
<tr>
<td align="center" width="20%"><img src="docs/logo/README配图/图形标-薄荷盘白负形.png" width="84" /><br /><sub>薄荷盘 + 白负形</sub><br /><sub>浅底深底都行，盘自带边界</sub></td>
<td align="center" width="20%"><img src="docs/logo/README配图/图形标-白盘薄荷负形（深底）.png" width="84" /><br /><sub>白盘 + 薄荷负形</sub><br /><sub>深墨绿、品牌绿、照片底（示意铺深底）</sub></td>
<td align="center" width="20%"><img src="docs/logo/README配图/图形标-薄荷负形.png" width="84" /><br /><sub>薄荷负形（无盘）</sub><br /><sub>白、米、浅灰底的水印位</sub></td>
<td align="center" width="20%"><img src="docs/logo/README配图/图形标-白负形（深底）.png" width="84" /><br /><sub>白色负形（无盘）</sub><br /><sub>深色底、地图浮标（示意铺深底）</sub></td>
<td align="center" width="20%"><img src="docs/logo/README配图/图形标-满版方.png" width="84" /><br /><sub>满版方</sub><br /><sub>需要不透明满版的图标位</sub></td>
</tr>
</table>

**App 图标、徽标与 favicon**

<table>
<tr>
<td align="center" width="16%"><img src="docs/logo/README配图/图标-iOS.png" width="72" /><br /><sub>iOS 13 档</sub></td>
<td align="center" width="16%"><img src="docs/logo/README配图/图标-安卓.png" width="72" /><br /><sub>安卓 5 密度</sub></td>
<td align="center" width="16%"><img src="docs/logo/README配图/徽标-阶梯金牌.png" width="64" /><br /><sub>等级徽标</sub></td>
<td align="center" width="16%"><img src="docs/logo/README配图/小图标-16.png" width="16" /><br /><sub>16</sub><br /><sub>标签页</sub></td>
<td align="center" width="16%"><img src="docs/logo/README配图/小图标-32.png" width="32" /><br /><sub>32</sub><br /><sub>常用</sub></td>
<td align="center" width="16%"><img src="docs/logo/README配图/小图标-48.png" width="48" /><br /><sub>48</sub><br /><sub>书签</sub></td>
</tr>
</table>

徽标有三套备选（均为品牌资产色，不进界面配色）：标准版只有翠绿，阶梯版从灰 `#9AA0A6` 走到翠绿、深墨绿、金，全金版一套 `#F2D27A → #B8860B` 的渐变，用在金牌技师、年度荣誉这类地方。16px 那档单独走过一道“光学小尺寸”流程，在目标分辨率直接算覆盖率，把负形对比度提一档，不然放大看是一团绿。

**实体物料示意**

<table>
<tr>
<td align="center" width="50%"><img src="docs/logo/README配图/物料-工牌示意.png" width="240" /><br /><sub>员工工牌 / 胸牌</sub><br /><sub>二维码是示意点阵，字段为占位</sub></td>
<td align="center" width="50%"><img src="docs/logo/README配图/物料-围裙示意.png" width="160" /><br /><sub>技师上门围裙</sub><br /><sub>胸口标识居中</sub></td>
</tr>
</table>

这些预览图都取自 [`docs/logo/README配图/`](docs/logo/README配图)，是按展示宽度 2 倍出的展示副本。随仓库发布的只有这 27 张展示图；母版、矢量源、应用图标、生成脚本与预览质检清单等品牌资产保留在本地，不随开源版发布。架构与链路图另见 [`assets/diagrams`](assets/diagrams)。

> 使用规则：安全区净空不小于图形圆半径的一半；浅色底用彩色版，深色 / 品牌绿 / 摄影底用反白版；透明叠放只认真 Alpha 图，`multiply` / `screen` 或同色底块那种“看起来透明”的做法不接受。不拉伸、不换色、不加渐变投影、不拆字改写。图标与徽标有配套真矢量源，位图全部是真 PNG，不是改了后缀的 JPEG。商标尚未注册，正式商用前需完成检索。

## 十三、已知限制

下面写的是现状，不是免责声明。

- M1 全链路按 Mock 跑：支付、短信、实名核身、IM 都是 Mock 或置灰（IM 在 M1 是 STUB）。流程能走通，钱一分不动。
- M1 没有独立技师 App，履约节点由商户后台代操作；M2 才拆出独立 App 与真实分账。
- 平台不自建钱包、储值余额与提现体系，资金链路随 M2 接入微信收付通。
- 四端前端在 unibest / Vite 脚手架上做业务改造：`src/api` 已按接口契约实现业务域（用户端 10 个、技师端 9 个），商户端与运营端为最小集；各端 `src/api/foo.ts` 仍是脚手架示例，可忽略。
- 仓库只含开发环境编排，生产拓扑、域名、证书与密钥都不在里面。
- 移动端依赖审计有若干 high 项，来自 uni-app / vite 工具链的传递依赖。没打算靠 `audit fix` 一把梭，跟升级批次一起处理。

## 十四、开源边界

这条线比一般开源项目画得狠，因为 `docs/` 里装的是商业规则，不是产品说明书。

- `docs/` 下的需求规格、接口契约、决策记录、初始化业务数据属于内部资料，不随开源版发布；这条边界由根目录 `.gitignore` 与提交前自检固定住。
- 发布内容限定为：业务代码、工程配置与锁文件、Flyway 结构与脱敏种子、脱敏测试数据、`docs/logo/README配图/` 品牌展示图、`assets/` 下的架构图、链路图与界面预览截图。
- 架构图、链路图与界面预览只呈现公开的分层、技术、业务流程与脱敏占位数据，不含接口清单、表结构、真实业务参数与资金规则。
- 凭据只走环境变量或本地 `.env`，`.env` 系列文件不入库；示例口令一律改掉再用。
- 许可性质：根目录 [`LICENSE`](LICENSE) 采用 AGPL-3.0（OSI 认证开源协议），可免费使用、修改、分发，包括商业用途；通过网络向用户提供服务时须公开修改后的源码，闭源商用可购买商业许可。这里说的「开源版」指按发布白名单过滤后对外公开的代码快照，内部需求文档与业务数据不在其中。

## 十五、许可与致谢

本仓库根目录 [`LICENSE`](LICENSE) 采用 **AGPL-3.0**（OSI 认证的开源协议），并采用双许可：默认按 AGPL-3.0 免费使用，闭源商用可购买商业许可，说明见 [`LICENSE-COMMERCIAL.md`](LICENSE-COMMERCIAL.md)。

| 项 | 内容 |
|---|---|
| 许可性质 | OSI 认证开源协议，Gitee 与 GitHub 均可正常识别 |
| 允许用途 | 使用、复制、修改、分发，包括商业用途 |
| 开源义务 | 通过网络向用户提供服务时，须按第 13 条向使用者提供修改后的完整源码，衍生作品继续以 AGPL-3.0 授权 |
| 必须履行 | 保留版权与许可声明，分发时附带许可全文 |
| 商业许可 | 闭源商用（私有化交付不公开源码、二次开发转售、闭源 SaaS）需购买商业许可 |
| 变更说明 | 2026-12-02 起由 BUSL-1.1 改为 AGPL-3.0；此前发布的版本仍按当时的 BUSL-1.1 授权 |
| 担保与责任 | 按「现状」提供，不含担保；不承担使用产生的损失 |
| 商标 | 明确不授予商标、商号、Logo 使用权 |

几点说明：

- 不购买商业许可也可以使用：只要满足 AGPL 的开源义务（向使用者提供修改后的源码）。需要闭源部署、交付客户或转售时，再联系作者谈商业许可。
- `docs/logo/README配图/` 的品牌展示图、`assets/diagrams/` 的架构图仅用于说明本仓库；依 Terms，代码授权不附带商标与 Logo 使用权。商标尚未注册，正式商用前需完成检索。
- 移动端两个工程基于 unibest（MIT）脚手架初始化，其 `LICENSE`（Copyright (c) 2025 菲鸽）与 PC 两个工程的 create-vue 模板许可原样保留。子目录许可只覆盖脚手架原始代码，**本项目自有代码适用根目录的 AGPL-3.0**；AGPL 的开源义务不改变脚手架原始代码的 MIT 授权。
- 各第三方依赖的许可以其各自仓库声明为准，本仓库不代为重新授权；后端 Spring Boot、MyBatis-Plus、Sa-Token、Redisson 等主要为 Apache-2.0 系，本项目以依赖方式使用，不受根许可影响。
- 本仓库不含任何第三方凭据，真实 key 一律通过环境变量注入；发布前由 `scripts/check-secrets.sh` 做内容级扫描。
- 感谢 Spring、uni-app、wot-ui、Element Plus、MyBatis-Plus、Sa-Token 这些开源项目，省了我们很多年。

---

参与开发：提 issue 请附现象与复现路径；提 PR 前先跑通[九、本地运行 · 4. 提交前自检](#4-提交前自检)，描述里写清改的是哪一端、哪个模块。代码写得不算漂亮，问题直说比夸有用。

## 联系

技术问题、bug 反馈、合作与闭源商用授权，都可以直接找我：

- 邮箱：[itxinfei@gmail.com](mailto:itxinfei@gmail.com)
- QQ：747011882 · QQ 群：[661543188](https://qm.qq.com/cgi-bin/qm/qr?k=gNgch-wCkfUu-QbI7DZSudrax2BN7vY0)
- 微信公众号：心飞为你飞 · 扫码关注
  <img src="wechat-qr.jpg" alt="心飞为你飞 公众号二维码" width="160">
- Gitee：[gitee.com/itxinfei](https://gitee.com/itxinfei) · GitHub：[github.com/itxinfei](https://github.com/itxinfei)

## 商业交付方案

本仓源码以 Apache-2.0 协议开源，可自由修改与商用，不收授权费。若需要在此基础上部署上线、按你的业务改造，或由我方承担交付，请先看方案：

- [在线查看方案](docs/paid/商业交付方案-onsite.md)　|　[下载 Word 版](docs/paid/商业交付方案-onsite.docx)
- 咨询与报价：itxinfei@gmail.com
