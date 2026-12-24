<p align="center"><img src="docs/brand/banner.png" alt="心飞到家 · ITXINFEI HOMECARE" width="100%"/></p>

<h1 align="center">心飞到家 · itxinfei-onsite</h1>

<p align="center">
  <b>上门推拿 · 康养调理：用户、技师、商户三方在一张订单里碰头</b><br/>
  Spring Boot 4.0.10 · JDK 25 · Spring Modulith · Sa-Token · MyBatis-Plus · Redis/RocketMQ · uni-app + Vue 3 四端 · AGPL-3.0 + 商业双许可
</p>

<p align="center">
  <b>GitHub Pages</b>　
  <a href="https://itxinfei.github.io/itxinfei-onsite/"><b>🌐 官网</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-onsite/demo/admin/"><b>🖥️ 后台演示</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-onsite/demo/merchant/"><b>🏪 商户端</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-onsite/demo/therapist/"><b>💆 技师端</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-onsite/demo/user/"><b>📱 用户端</b></a>
</p>

<p align="center">
  <b>Cloudflare Pages</b>　
  <a href="https://itxinfei-onsite.pages.dev/"><b>🌐 官网</b></a> ·
  <a href="https://itxinfei-onsite.pages.dev/demo/admin/"><b>🖥️ 后台演示</b></a> ·
  <a href="https://itxinfei-onsite.pages.dev/demo/merchant/"><b>🏪 商户端</b></a> ·
  <a href="https://itxinfei-onsite.pages.dev/demo/therapist/"><b>💆 技师端</b></a> ·
  <a href="https://itxinfei-onsite.pages.dev/demo/user/"><b>📱 用户端</b></a>
</p>

<p align="center">
  <a href="https://gitee.com/itxinfei/itxinfei-onsite" target="_blank">Gitee</a> ·
  <a href="https://github.com/itxinfei/itxinfei-onsite" target="_blank">GitHub</a> ·
  <a href="https://gitee.com/itxinfei/itxinfei-onsite/releases">版本发布</a>
</p>

<p align="center">
  <a href="https://gitee.com/itxinfei/itxinfei-onsite/stargazers"><img src="https://gitee.com/itxinfei/itxinfei-onsite/badge/star.svg?theme=gvp" alt="star"></a>
  <a href="https://gitee.com/itxinfei/itxinfei-onsite/members"><img src="https://gitee.com/itxinfei/itxinfei-onsite/badge/fork.svg?theme=gvp" alt="fork"></a>
</p>

<p align="center"><b>简体中文</b> · <a href="README.en.md">English</a></p>

<p align="center"><sub>演示站为静态 mock 数据，不对接真实后端；入口访问码 <code>itxinfei</code>（Cloudflare 与 GitHub Pages 一致），演示账号 <code>admin / 123456</code> 已预填，各端登录页直接点「登录」即可。项目处于 M1 最小闭环迭代中，完整后端需按「快速启动」本地部署。GitHub Pages 为备用镜像。</sub></p>

---

> **⚠️ 先说清楚：克隆下来跑不起来是正常的**
>
> 本仓库只开放源码，不含建库脚本。数据库表结构与初始化数据随商业授权 / 私有化部署交付，克隆后启动连不上数据源属于预期现象，不是文件漏传。
>
> - **只想知道长什么样** → 点上面的演示地址，静态 mock 数据，不用装任何东西。
> - **要能真跑起来** → 拿预置虚拟机镜像（数据库、缓存、注册中心、消息队列全部配好，导入即用），或走私有化交付同时获取建库脚本。
> - **只想读代码、看架构** → 完全不受影响。
>
> 联系方式见文末。

## 60 秒看懂

心飞到家（itxinfei-onsite）是一个**上门推拿 · 康养调理服务的全栈教学与二次开发工程**，对标「用户下单 → 技师上门 → 商户派单对账」的三方履约模式：用户在小程序 / H5 选技师、约时间、下单支付、评价售后；技师接单、上门打卡、查看收入；商户在 PC 后台招募审核技师、派单改派、订单管理与对账结算。三方动作落在同一张订单上，从下单到分账走同一条链路。后端一期为**模块化单体**（Spring Boot 4.0.10 + Spring Modulith），前端含用户端、技师端（uni-app）与商户、运营两个 PC 后台（Vue 3）。

| 维度 | 说明 |
| --- | --- |
| 定位 | 上门推拿 / 康养生活服务平台教学骨架（三方订单 + 履约 + 派单 + 结算设计），**M1 迭代中** |
| 后端 | `itxinfei-onsite-server` 模块化单体，Boot 4.0.10 / JDK 25，644 个 Java 文件、4 个 Maven 模块，端口 8080 |
| 前端 | 用户端 / 技师端 uni-app（Vue 3 + TS + wot-ui），商户 / 运营 PC 后台 Vue 3 + Element Plus，Node 24.16.0 |
| 中间件 | MySQL 8 + Flyway、Redis + Redisson、RocketMQ、XXL-Job、MinIO（开发编排见 `deploy/`） |
| 许可 | **AGPL-3.0 + 商业双许可**（见 [LICENSE](LICENSE) 与 [LICENSE-COMMERCIAL.md](LICENSE-COMMERCIAL.md)） |

> **现状诚实说明**：M1 全链路按 Mock 跑——支付、短信、实名核身、IM 均为 Mock 或置灰，流程能走通但钱一分不动；独立技师 App 与真实分账在 M2 交付。本仓不是可直接上线的生产系统，详见「边界与限制」。

## 三条主线

1. **三方一张订单主线**：用户、技师、商户的动作汇聚到同一订单，覆盖定位选人、费用试算、下单支付、商户派单、上门履约、完成服务、结算分账、评价售后八个节点；每次状态迁移写留痕表，非法流转直接拒绝，不做隐式跳转。
2. **履约留痕与资金主线**：到门、开始、结束按节点打卡留痕，Redis GEO 按位置派单、Redisson 分布式锁防重复接单；金额一律以「分」存储（BIGINT），避免浮点误差；M1 支付走 Mock，真实支付与分账随 M2 接入微信收付通，平台不自建钱包、不做提现。
3. **模块化单体与四端工程主线**：一期只有 `itxinfei-onsite-server` 一个部署单元，按业务域分包，Spring Modulith 在单测中校验模块边界（跨模块只能调对方 `api` 包）；四端前端工程初始化完成、依赖锁定，商户 / 运营为 Vue 3 PC 后台，用户 / 技师为 uni-app。

## 关键数字

以下为 2026-12-19 对当前工作区的结构统计与项目文档自述（非压测数据）：

- **后端结构**：Maven 根在 `itxinfei-onsite-server/pom.xml`（根目录无 pom），聚合 **4 个模块**（`itxinfei-onsite-bootstrap`、`common`、`starter`、`modules`）；约 **644 个 Java 文件**，唯一启动类 `com.itxinfei.onsite.OnsiteApplication`，服务端口 **8080**。
- **版本基线**：Spring Boot **4.0.10**、JDK **25**（`maven-enforcer` 锁 `[25,26)`）、Spring Modulith **2.1.2**、Sa-Token **1.46.0**、MyBatis-Plus **3.5.18.1**、Redisson **4.8.0**、RocketMQ **5.3.1**、XXL-Job **2.4.1**、springdoc **3.2.0**、MapStruct 1.6.3 / Lombok 1.18.48；MySQL 8 + Flyway、Redis、MinIO、Jackson 3。
- **前端工程**：`frontend/` 下 **4 个工程**——`itxinfei-onsite-user`（uni-app，`dev:h5` 约 9000）、`itxinfei-onsite-therapist`（uni-app，M2 启用）、`itxinfei-onsite-merchant`（Vue 3.5.46 + Vite 8.4.1 + Element Plus 2.14.9，`dev` 约 5173）、`itxinfei-onsite-admin`（同 PC 栈）；根 `.nvmrc` 为 **24.16.0**，pnpm 10.10.0。
- **数据脚本**：`docs/14-初始化数据.sql` 含约 **37 条 INSERT**（脱敏种子）；后端 Flyway 迁移位于 `itxinfei-onsite-server/itxinfei-onsite-bootstrap/src/main/resources/db/migration`，开发造数在 `db/seed-dev`（不随生产加载）。
- **界面素材**：`assets/screenshots/` 含 **8 张**脱敏预览 PNG（用户端 4、技师端 2、商户 / 运营 2）与 `shoot.mjs` 导出脚本；`docs/demo/` 含 admin / merchant / therapist / user / assets 五组静态演示；`docs/logo/README配图/` 随仓发布 27 张品牌展示图；`docs/paid/` 附商业交付方案（md + docx）。
- **CI / 部署**：`.github/workflows/deploy-cf-pages.yml` 部署演示站到 GitHub Pages / Cloudflare Pages；仓库未内置后端 CI 工作流。
- **编译验证**：2026-12-19 在本机 JDK 25 环境执行 `mvn -f itxinfei-onsite-server/pom.xml -DskipTests compile` **EXIT=0**（4 个模块全量编译通过）。
- **许可**：默认 **AGPL-3.0**（见 [LICENSE](LICENSE)），并提供 [商业许可说明](LICENSE-COMMERCIAL.md)；2026-12-02 起由 BUSL-1.1 改为 AGPL-3.0。

## 为什么选它

- **三方订单闭环设计**：用户、技师、商户共用一张订单与同一条状态机，避免三套流程对不上账；每次状态迁移留痕、非法流转拒绝，纠纷可追溯。
- **履约与资金的工程规矩**：到门 / 开始 / 结束节点打卡，金额只用分、Long 出参转字符串、日志做 PII 脱敏（手机号 / 证件号 / 住址不进日志），这些看似笨的约束在真实纠纷与对账时最关键。
- **派单与并发基础**：Redis GEO 按位置派单、Redisson 分布式锁防重复接单、RocketMQ 事务 / 定时消息与 XXL-Job 兜底超时取消与对账扫描。
- **克制的架构选型**：一期刻意不引 Nacos / Gateway / Seata / Sentinel / ShardingSphere / Elasticsearch，单部署单元 + Spring Modulith 边界校验，等真需要时再拆，避免过早微服务化。
- **四端工程齐全**：用户 / 技师 uni-app 与商户 / 运营 Vue 3 后台均已初始化，依赖锁定、锁文件入库，品牌图标与 TabBar 已替换为自有资产。
- **边界写得比广告词实在**：M1 支付 Mock、技师端未独立、资金在 M2、生产拓扑与密钥不在仓库，已知限制逐条列明。
- **双许可灵活授权**：默认 AGPL-3.0 可免费使用（网络服务须开源衍生源码），闭源商用可购买商业许可。

## 界面预览

以下 8 张图取自本地静态原型并导出为公开预览图（`assets/screenshots/`），图中姓名、电话、地址、订单号均为脱敏占位，不对应真实用户。

**用户端（小程序 / H5）**

| 首页 · 服务分类 | 技师详情 · 资质评价 | 确认订单 · 预约信息 | 我的订单 · 履约进度 |
| --- | --- | --- | --- |
| ![首页](assets/screenshots/c-home.png) | ![技师详情](assets/screenshots/c-therapist-detail.png) | ![确认订单](assets/screenshots/c-booking.png) | ![我的订单](assets/screenshots/c-order-list.png) |

**技师端（独立 App，M2 启用；M1 履约节点由商户后台代操作）**

| 抢单池 · 距离与到手金额 | 收入明细 · 阶梯抽佣 |
| --- | --- |
| ![抢单池](assets/screenshots/t-grab.png) | ![收入明细](assets/screenshots/t-earnings.png) |

**商户端与运营后台（PC）**

| 商户工作台 · 经营指标 | 运营中台 · 工单队列 |
| --- | --- |
| ![商户工作台](assets/screenshots/m-dashboard.png) | ![运营中台](assets/screenshots/o-dispatch.png) |

在线静态演示（访问码 `itxinfei`，`admin / 123456`）：

- [后台演示（GitHub Pages）](https://itxinfei.github.io/itxinfei-onsite/demo/admin/) · [Cloudflare 镜像](https://itxinfei-onsite.pages.dev/demo/admin/)
- [商户端（GitHub Pages）](https://itxinfei.github.io/itxinfei-onsite/demo/merchant/) · [Cloudflare 镜像](https://itxinfei-onsite.pages.dev/demo/merchant/)
- [技师端（GitHub Pages）](https://itxinfei.github.io/itxinfei-onsite/demo/therapist/) · [Cloudflare 镜像](https://itxinfei-onsite.pages.dev/demo/therapist/)
- [用户端（GitHub Pages）](https://itxinfei.github.io/itxinfei-onsite/demo/user/) · [Cloudflare 镜像](https://itxinfei-onsite.pages.dev/demo/user/)

> 在线演示为静态 mock，不连接真实后端、支付或定位服务；完整功能以本地启动的后端与前端工程为准。

## 系统架构

四端接入、一个部署单元接住，共用一层技术封装，底下挂五个中间件；图上是当下真实状态，不是规划稿（网关、注册中心、微服务拆分在 M4 之前不做）。

```text
itxinfei-onsite/
├── frontend/
│   ├── itxinfei-onsite-user/          用户端 uni-app（H5 / 微信小程序，dev:h5 ≈ 9000）
│   ├── itxinfei-onsite-therapist/     技师端 uni-app（M2 启用，M1 商户代操作）
│   ├── itxinfei-onsite-merchant/      商户 PC 后台（Vue3 + Element Plus，dev ≈ 5173）
│   └── itxinfei-onsite-admin/         运营 PC 后台（Vue3 + Element Plus，随 M2 交付）
├── itxinfei-onsite-server/            后端 · 一期模块化单体（单部署单元，端口 8080）
│   ├── itxinfei-onsite-bootstrap/     唯一启动模块：OnsiteApplication + 全局配置 + Flyway 脚本
│   ├── itxinfei-onsite-common/        统一响应体、错误码、异常、traceId、分页
│   ├── itxinfei-onsite-starter/       技术组件薄封装（MyBatis-Plus / Redisson / Sa-Token / springdoc）
│   └── itxinfei-onsite-modules/       业务模块聚合（auth / user 已挂载，其余按周次推进）
├── deploy/                            开发环境编排：docker-compose.dev.yml + mysql/ + rocketmq/
├── assets/
│   ├── screenshots/                   8 张脱敏预览 PNG 与 shoot.mjs
│   └── diagrams/                      架构图、订单主链路图（SVG + PNG + 生成脚本）
├── docs/                              设计文档、demo、paid、logo 展示图（开源发布边界见「边界与限制」）
└── wechat-qr.jpg                      公众号二维码
```

- **接入层**：用户端小程序 / H5、技师端 App、商户与运营 PC 后台，共用 `/api/v1/{端}` 前缀，Sa-Token 统一鉴权（`Authorization: Bearer <token>`，不做 Refresh Token）。
- **应用层**：后端一期一个服务、按业务域分包，Spring Modulith 强制模块边界；`itxinfei-onsite-starter` 把 ORM、缓存、消息、存储、调度、接口文档收成一层，业务模块不直接碰第三方细节。
- **基础设施**：MySQL（utf8mb4 / InnoDB + Flyway）、Redis（Redisson GEO / 锁 / 限流）、RocketMQ（事务 / 定时消息）、XXL-Job（超时、对账兜底扫描）、MinIO（S3 协议、前端预签名直传），由 `deploy/docker-compose.dev.yml` 一键起。
- **订单主链路（8 节点）**：定位选人 → 费用试算 → 下单支付 → 商户派单 → 上门履约 → 完成服务 → 结算分账 → 评价售后；状态机迁移留痕，M1 支付 Mock、资金在 M2 接入微信收付通。
- **演示部署**：`docs/demo/` 为纯静态站，由 `deploy-cf-pages.yml` 部署到 GitHub Pages / Cloudflare Pages。

## 技术栈

| 类别 | 选型（以 `itxinfei-onsite-server/pom.xml` 与各前端 `package.json` 实际声明为准） |
| --- | --- |
| 后端框架 | Spring Boot **4.0.10**、JDK **25**（enforcer `[25,26)`）、Spring Modulith **2.1.2** |
| 鉴权 / ORM / 文档 | Sa-Token **1.46.0**、MyBatis-Plus **3.5.18.1**（spring-boot4-starter）、springdoc **3.2.0**、MapStruct / Lombok |
| 数据 / 缓存 / 消息 / 调度 / 存储 | MySQL 8 + Flyway、Redis + Redisson **4.8.0**、RocketMQ **5.3.1**、XXL-Job **2.4.1**、MinIO（S3）、Jackson 3 |
| 移动端 | uni-app 经典版 + Vue 3 + TypeScript strict + Vite + unibest + wot-ui + Pinia（用户 / 技师端） |
| PC 端 | Vue **3.5.46** + Vite **8.4.1** + Element Plus **2.14.9** + Pinia + vue-router + TypeScript |
| 部署 | Docker Compose 开发拓扑、镜像构建用 Jib；生产拓扑 / 域名 / 证书 / 密钥不在仓库 |
| 刻意不引入（一期） | Nacos、Gateway、Seata、Sentinel、ShardingSphere、Elasticsearch（M4 前不做微服务拆分） |
| 许可 | AGPL-3.0 + 商业双许可 |

## 快速启动

### 1. 环境要求

- JDK **25**（`JAVA_HOME` 指向 JDK 25，maven-enforcer 会拦低版本）、Maven 3.9+（仓库未带 wrapper）；
- Node.js **24.16.0**（各端 `.nvmrc` 锁定）、pnpm 12.x（uni-app 两端 `packageManager` 为 `pnpm@12.23.0`；PC 两端走 npm）；
- Docker Desktop / Engine（起 MySQL、Redis、RocketMQ、XXL-Job、MinIO）。

### 2. 启动中间件（开发环境）

```powershell
cd deploy
Copy-Item .env.example .env      # 改掉默认口令后再启动
# 按需补 MinIO 镜像标签：compose 对 MINIO_TAG 强校验
docker compose -f docker-compose.dev.yml up -d
docker compose -f docker-compose.dev.yml ps
```

注意：MySQL 首次启动执行 `deploy/mysql/init.sql`，建库 `itxinfei-onsite` 与应用账号（dev 口令仅限本地开发，生产勿照抄）；XXL-Job 首次启动前需导入官方 `tables_xxl_job.sql`；MinIO 端口为 9100（API）/ 9101（控制台），给 H5 默认 9000 让路。只联调认证与用户接口时，MySQL + Redis 即可。

### 3. 启动后端（端口 8080）

```powershell
cd itxinfei-onsite-server
$env:SPRING_PROFILES_ACTIVE = "dev"
$env:DB_PASS = "<deploy/.env 中的数据库口令>"
$env:REDIS_PASS = "<deploy/.env 中的 REDIS_PASSWORD>"
mvn -DskipTests package
java -jar itxinfei-onsite-bootstrap/target/itxinfei-onsite-bootstrap-1.0.0-SNAPSHOT.jar
```

也可在 IDE 中直接运行 `OnsiteApplication`。启动时 Flyway 自动迁移（全量基线 + 基础种子），`dev` profile 额外加载 `db/seed-dev` 造数脚本；连接参数可用 `DB_URL / DB_USER / DB_PASS / REDIS_HOST / REDIS_PORT / REDIS_PASS` 覆盖，默认指向项目共用开发中间件栈。验证：健康检查 `http://localhost:8080/actuator/health`（返回 `{"status":"UP"}`），接口文档 `http://localhost:8080/swagger-ui/index.html`。

> 2026-12-19 本机 JDK 25 执行 `mvn -f itxinfei-onsite-server/pom.xml -DskipTests compile` 验证 **EXIT=0**；`package` 与运行时行为以实际环境为准。

### 4. 启动前端

```powershell
# 用户端（H5 联调最快，约 http://localhost:9000）
cd frontend/itxinfei-onsite-user
pnpm install
pnpm dev:h5
# 小程序用 pnpm dev:mp（需在微信开发者工具换成自己的 AppID）；
# 首次启动若缺 src/manifest.json / src/pages.json，先跑 pnpm init-baseFiles

# PC 后台（商户端；运营后台把目录换成 itxinfei-onsite-admin）
cd frontend/itxinfei-onsite-merchant
pnpm install
$env:VITE_API_BASE_URL = "http://127.0.0.1:8080"
pnpm dev
```

移动端联调前把 `env/.env.example` 复制为 `env/.env`（真实 `.env` 已被 `.gitignore` 排除），`VITE_SERVER_BASEURL` 指向后端；跨端口可保留代理开关，H5 请求加 `/fg-api` 前缀由 devServer 代理转发并剥前缀。

### 5. 在线演示

访问 [GitHub Pages 演示站](https://itxinfei.github.io/itxinfei-onsite/) 或 [Cloudflare 镜像](https://itxinfei-onsite.pages.dev/)，输入访问码 `itxinfei`，使用 `admin / 123456` 查看四端静态演示；在线页面不连接真实后端。

## 文档与资源

- [项目官网（GitHub Pages）](https://itxinfei.github.io/itxinfei-onsite/) · [Cloudflare 镜像](https://itxinfei-onsite.pages.dev/)
- [docs/demo/](docs/demo/)：admin / merchant / therapist / user 静态演示；[assets/screenshots/](assets/screenshots/)：8 张脱敏预览图。
- [docs/logo/README配图/](docs/logo/README配图/)：随仓发布的 27 张品牌展示图（母版、矢量源与生成脚本保留在本地，不随开源版发布）。
- [docs/paid/商业交付方案-onsite.md](docs/paid/商业交付方案-onsite.md) · [Word 版](docs/paid/商业交付方案-onsite.docx)。
- [README.en.md](README.en.md)：English README；[LICENSE-COMMERCIAL.md](LICENSE-COMMERCIAL.md)：商业双许可说明。
- 工程规范：[CONTRIBUTING.md](CONTRIBUTING.md)、[AGENTS.md](AGENTS.md)、[CLAUDE.md](CLAUDE.md)、[SECURITY.md](SECURITY.md)、[CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md)、[CHANGELOG.md](CHANGELOG.md)、[DESIGN.md](DESIGN.md)、[GEMINI.md](GEMINI.md)。
- 仓库：[Gitee](https://gitee.com/itxinfei/itxinfei-onsite) · [GitHub](https://github.com/itxinfei/itxinfei-onsite) · [Releases](https://gitee.com/itxinfei/itxinfei-onsite/releases)。

> 说明：`docs/` 下另有完整需求规格、接口契约、决策记录与初始化业务数据等内部设计文档（编号 00–56），属于内部资料；开源发布内容以根目录 `.gitignore` 与发布白名单为准，可能不随公开快照发布。

- [08-接口设计(API).md](docs/08-接口设计(API).md)
- [16-部署与运维手册.md](docs/16-部署与运维手册.md)
- [21-API回调与事件规范.md](docs/21-API回调与事件规范.md)
- [48-运维部署准备与中间件安装清单.md](docs/48-运维部署准备与中间件安装清单.md)
- [50-开发测试单机Docker部署与验证手册.md](docs/50-开发测试单机Docker部署与验证手册.md)

## 边界与限制

- **M1 为迭代中的教学骨架，非可直接上线系统**：支付、短信、实名核身、IM 在 M1 均为 Mock 或置灰（IM 为 STUB），流程能走通但不产生真实资金；独立技师 App 与真实分账在 M2 交付，商户 / 运营后台仍在完善。
- **资金与支付合规**：平台一期不自建钱包、储值余额与提现体系；真实支付、分账与结算随 M2 接入微信收付通。生产经营须由持牌支付机构处理资金，完善验签、幂等、对账、退款、风控与分账合规，不得无证从事资金池、二清或提现结算。
- **上门服务合规**：上门推拿 · 康养调理属于生活服务，**不构成医疗诊断或治疗**；运营方须落实技师资质与健康证、服务安全与保险、用户住址 / 手机号 / 定位等个人信息保护、商户入驻审核与劳动用工合规，并遵守平台与当地监管要求。
- **AGPL-3.0 开源义务**：默认许可为 AGPL-3.0，通过网络向用户提供服务时须向使用者提供修改后的完整源码，衍生作品继续以 AGPL-3.0 授权；闭源商用、私有化交付不公开源码或二次开发转售，须购买[商业许可](LICENSE-COMMERCIAL.md)。2026-12-02 起由 BUSL-1.1 改为 AGPL-3.0，此前发布版本仍按当时协议授权。
- **开源发布边界**：`docs/` 下需求规格、接口契约、决策记录与初始化业务数据属内部资料，不随开源版发布（由 `.gitignore` 与提交前自检固定）；公开快照限定为业务代码、工程配置与锁文件、Flyway 结构与脱敏种子、脱敏测试数据、品牌展示图与架构 / 预览截图。凭据只走环境变量或本地 `.env`，`.env` 不入库，示例口令必须更换。
- **商标与品牌**：代码授权不附带商标、商号或 Logo 使用权；品牌商标尚未注册，正式商用前需完成检索，`docs/logo/` 母版与矢量源不随开源版发布。
- **生产部署不在仓库**：仓库只含开发环境编排，生产拓扑、域名、证书、密钥、备份容灾与安全加固需自行建设；移动端依赖审计存在来自 uni-app / Vite 工具链的传递依赖 high 项，应随升级批次处理。
- **演示站为静态 mock**：`docs/demo/` 仅展示界面与交互，不连接真实后端、支付或定位。
- **无 SLA 承诺**：项目按 AGPL-3.0 / 商业许可条款「现状」提供，不附带可用性、安全性、资金安全或合规保证。

## 开源版与商业交付

- 本仓默认以 **AGPL-3.0** 协议开源（见 [LICENSE](LICENSE)），可免费使用、修改与分发（含商业用途），但须履行 AGPL 的源码公开义务；闭源商用请购买[商业许可](LICENSE-COMMERCIAL.md)。
- 若需要在开源版基础上提供**上门服务系统定制、四端开发、支付与分账对接、私有化部署、运营合规咨询或培训**，可参考商业交付方案：
  - [在线查看方案](docs/paid/商业交付方案-onsite.md)　·　[下载 Word 版](docs/paid/商业交付方案-onsite.docx)
  - 咨询与报价：[itxinfei@gmail.com](mailto:itxinfei@gmail.com)（上门服务 / 资金类项目请先说明经营场景与合规要求）

## 授权与联系

- 开源协议：[AGPL-3.0](LICENSE)；商业授权：[LICENSE-COMMERCIAL.md](LICENSE-COMMERCIAL.md)。
- 作者：心飞为你飞（itxinfei）。
- 邮箱：[itxinfei@gmail.com](mailto:itxinfei@gmail.com)
- QQ：747011882 · QQ 群：[661543188](https://qm.qq.com/cgi-bin/qm/qr?k=gNgch-wCkfUu-QbI7DZSudrax2BN7vY0)
- Gitee：[gitee.com/itxinfei](https://gitee.com/itxinfei) · GitHub：[github.com/itxinfei](https://github.com/itxinfei)
- 微信公众号「心飞为你飞」：

<p align="center"><img src="wechat-qr.jpg" alt="心飞为你飞公众号" width="160"/></p>

## 常见问题（FAQ）

**1. M1 版本可以直接上线营业吗？**
不建议。M1 支付、短信、实名、IM 均为 Mock 或置灰，独立技师 App 与真实分账在 M2；上线前还需补齐真实支付与合规分账、技师 / 商户审核、隐私与安全加固、生产部署与备份。

**2. 为什么后端是单体而不是微服务？**
一期只有 `itxinfei-onsite-server` 一个部署单元，按业务域分包并用 Spring Modulith 强制模块边界；网关、注册中心、微服务拆分在 M4 之前不做，避免过早引入运维复杂度，等真需要时再拆。

**3. 后端端口和前端端口分别是多少？**
后端 8080（`/actuator/health`、`/swagger-ui/index.html`）；用户端 H5 约 9000，商户 / 运营 PC 后台约 5173（以各 Vite / uni 配置输出为准）。

**4. 支付和分账怎么接？**
M1 支付走 Mock；M2 计划接入微信收付通实现真实支付、分账与退款，平台不自建钱包、不做提现。生产必须由持牌支付机构处理资金并完善验签、幂等、对账、风控与合规。

**5. 四个前端工程怎么启动？**
用户 / 技师端在 `frontend/itxinfei-onsite-user`、`itxinfei-onsite-therapist` 下 `pnpm install` 后用 `pnpm dev:h5` / `pnpm dev:mp`（uni-app）；商户 / 运营端在 `frontend/itxinfei-onsite-merchant`、`itxinfei-onsite-admin` 下 `pnpm dev`（Vite）。均要求 Node 24.16.0；uni-app 两端用 pnpm 12.x，PC 两端用 npm。

**6. AGPL-3.0 对商用有什么影响？**
若通过网络向用户提供服务，须向使用者提供修改后的完整源码，衍生作品继续以 AGPL 授权；若需闭源部署、交付客户或转售，应购买商业许可（见 [LICENSE-COMMERCIAL.md](LICENSE-COMMERCIAL.md)）。

**7. `docs/` 里的设计文档为什么在公开仓库看不到？**
`docs/` 下需求规格、接口契约、决策记录与初始化业务数据属内部资料，开源发布以 `.gitignore` 与发布白名单为准；公开快照包含业务代码、工程配置、Flyway 结构与脱敏种子、品牌展示图与预览截图。

**8. 如何编译验证后端？**
在 `itxinfei-onsite-server` 目录执行 `mvn -DskipTests compile`，2026-12-19 本机 JDK 25 环境验证 EXIT=0；完整打包用 `mvn -DskipTests package`，运行时还需启动 MySQL / Redis 等中间件。

**9. 在线演示怎么进？**
访问 [GitHub Pages](https://itxinfei.github.io/itxinfei-onsite/) 或 [Cloudflare 镜像](https://itxinfei-onsite.pages.dev/)，输入访问码 `itxinfei`，使用 `admin / 123456` 查看四端静态演示；在线页面不连接真实后端。

## 参与贡献

欢迎提交 Issue 与 Pull Request。提交前请阅读：

- [CONTRIBUTING.md](CONTRIBUTING.md)：贡献流程与提交规范；
- [AGENTS.md](AGENTS.md)：仓库结构与协作约定；
- [CLAUDE.md](CLAUDE.md)：AI 协作与构建约定；
- [SECURITY.md](SECURITY.md)：安全问题披露；
- [README.en.md](README.en.md)：English README。

所有仓库主分支统一为 `master`；提交邮箱使用 `itxinfei@gmail.com`。提交前请在 `itxinfei-onsite-server` 跑通 `mvn -DskipTests package`（含 Spring Modulith 边界校验），四个前端工程分别跑类型检查与 lint；避免提交 `target/`、`node_modules/`、`dist/`、`.env` 等产物与凭据，涉及订单状态机、金额、支付、分账与隐私的改动须附带说明与测试。