# 心飞到家（xfdj）· AI 开发总规约

> 本项目 = 真实运营孵化项目，完整复刻「东郊到家」到家服务 O2O 模式。全栈由大模型开发（后端 + 小程序 + PC 后台）。
> 当前工作目录 = **需求合同（`docs/`）+ 待开发代码**；Gitee 只发布**读者需要的内容**（§8.2），AI 指令文件、内网运维编排、本机脚本、第三方 key 一律不上传（§8.1）。
> 本文件是大模型进入本仓库的第一强制文件。与 docs 任何文档冲突时：领域权威 > 本文件（本文件只是摘要与入口，见 §1 裁决链）。
> **开源发布边界是硬约束，见 §8；任何 push 到 Gitee 的动作先过 §8.3 自检。**

## 1. 强制阅读门禁与权威裁决链

**开工前必须先读**：`docs/00-README.md`（四层阅读顺序与全索引）→ 你要改的领域权威（下表）→ `docs/45-需求实现追踪矩阵.md` 中对应功能行（六向对账：功能→接口→表→状态→UI→验收）。

| 领域 | 唯一权威 | 口径 |
|---|---|---|
| 业务决策/拍板 | **05** | 最高业务权威；§7 待办/裁决行 = 未决与已裁清单 |
| 技术选型与版本基线 | **02** | 本文件 §4 仅为摘要 |
| 表结构 DDL | **07** | 表数/结构以 07 头部与 §2 为准 |
| 接口契约 | **08** | HTTP/WS 计数以 08 头部为准（计数公式与实测矩阵在 08 §9） |
| 错误码 | **24** | 五段码 + ErrorCode 枚举 |
| 订单状态机 | **25** | 14 态（0-13）转换矩阵，非法转换 20007 |
| UI 布局 | 裁决链 | **36-40 > 30-33 > 09 §6 > 09 §1-2** |
| 工程规范细节 | **10** | 分支模型、金额/时间/ID/Redis/日志约定 |
| 编码风格/技术红线 | **13** | 限域：不凌驾上列各领域唯一权威 |
| 里程碑范围 | **11** | M1/M2/M3 边界唯一权威 |
| 文档维护/冲突裁决程序 | **12** | 新文档编号规则、修订纪律 |

## 2. 里程碑边界（M1 施工期生效，防越权开发）

- **M1 = 用户端小程序 + 商户端运营职能（含代操作履约）+ 后端 + Mock 支付**。
- **独立技师 App、独立运营后台完整体、IM 真通道、呼叫中心组网 = M2/M3**，M1 一律不得提前施工对应页面与通道（M1 范围内后端接口按 08 §5.1-§5.11 基线实现）。
  - **2026-11-17 用户裁决（05 §7 第 150 批）**：用户拍板「M1 到 M3 都要做」，**解除上述时序约束中「前端页面 UI 不得提前施工」部分**——技师端/独立运营后台的页面 UI 可与 C 端/商户端并行开发。功能范围定义（11 §3/§4/§5）、业务口径（05 §7 M1 范围终裁）、禁发明接口（§3）、支付/IM 通道切换的里程碑依赖均不变；UI 先行、通道不提前启用。
- **🚫 已裁决不做清单**（出处 05 §7 第 7 批裁决行与 42 台账）：
  1. 商户代客发起加钟（extend 仅技师侧 + C端 extend-confirm 链路）
  2. C 端「我已开门」按钮（服务开始触发权唯一 = 技师 start / M1 商户代操作）
  3. C 端报警扩状态域（sos-alert 唯一口径 `status∈[2,5]`；状态 6 走顶部常驻安全入口→客服工单）
  4. 会员储值卡（05 §1.3，一期不做且无 M2 计划）
  5. G13/G15/G16 竞品项（裁决不追）
- IM 联系入口 M1 全部置灰（`im.phase1_scope=STUB`，35 #23）。

## 3. 严格实现条款（合同，不可自由发挥）

1. **禁止发明接口**：任何调用必须能在 08 中 grep 到；缺口 → 停手，登记 45 §8 冲突账本并报告，不得自造路径/字段/枚举值。
2. **禁止发明表与列**：DDL 唯一来源 07；迁移脚本走 Flyway，版号顺延以 22 占用登记为准。
3. **状态机零绕行**：所有订单状态迁移严格按 25 §2 矩阵 + `order_status_log` 留痕；每个转换接口校验前置状态，非法转换返回 20007。
4. **错误码只用 24 已注册码**；新增码须先补 24 再写代码。
5. **业务参数零硬编码**：可配置项一律走 sys_config + ConfigService（35 参数中心清单，现行 53 项，以 35 头部为准），运营改值=改业务规则。
6. **金额**：单位**分**、BIGINT、出参序列化为 String（10 §1）。
7. **时间**：Asia/Shanghai 本地存储口径（05 §3；13/07 摘要冲突以此为准，细则见 10）。
8. **ID**：Long 出参转 String（前端精度安全）。
9. **Redis key**：统一 `xfdj:` 前缀，命名细则 10。
10. **日志**：PII 脱敏强制（13 安全负面清单 + 19 数据分级）。

## 4. 技术栈基线（摘要自 02 v1.2 / 13 §15，冲突以 02/13 原文为准）

- 后端：**JDK 25（Temurin）+ Spring Boot 4.0.10 + Spring Cloud 2025.1.1 + SCA 2025.1.0.0**（BOM 导入顺序 Boot 优先）；一期 **Spring Modulith 模块化单体**单部署单元（13 §16.1）；Nacos/Gateway 微服务化 = M4 后。
- 数据/中间件：MySQL 8.0（utf8mb4，严禁 H2）、Redis 7.x（Lettuce + GEO 派单）、RocketMQ 5.3.x（事务消息=订单/支付/分账，定时消息=超时取消/派单兜底/T+1）——**RocketMQ / XXL-Job / MinIO 一期未引入**，M1 以 `@Scheduled` + 本地实现替代，启用时点以 02 §4.1 为准（避免按本摘要引依赖）。
- 后端组件：Sa-Token 1.46、**MyBatis-Plus `mybatis-plus-spring-boot4-starter` ≥3.5.17**、MapStruct（13 §15.2 已审批依赖清单，禁止清单外依赖）。
- 前端：**uni-app 经典版 + Vue 3（移动端 3.4.21 / PC 3.5.45，以 13 §15.2.1 钉版表为准）+ TypeScript（strict 全开）+ Vite + unibest + wot-ui + Pinia + `uni.request`**（02 v1.4 收口，**luch-request 已废弃、禁用**）；PC 后台（商户/运营共用 RBAC）= Vue3 + Vite + Element Plus；官网 vite-ssg。
- **前端依赖未钉版**：M1 Week0 初始化时锁定并回填 13 §15.2.1，开工前先看该表是否已回填。
- TabBar/路由：uni-app 以 `pages.json` 为准（09 勘误注）。

## 5. 禁止行为红线（碰到就停）

- 生产库/公网服务器直接写操作或 DDL（本仓库现阶段无生产环境，任何"线上"字样先核实 dev/test）。
- `DROP TABLE` / `TRUNCATE` / 无 WHERE 的 `DELETE`；`git push --force` / `reset --hard` / `clean -fd`（唯一例外：历史清洗后一次性替换远端或重建内网仓，须先做 `.git` 备份并跑完 §8.3 自检）。
- **需付费的第三方云服务 key**（地图 / 云厂商 / LLM / 支付 / 短信 / 推送 / 对象存储）、**生产服务器账号与口令**、真实手机号 / 身份证 / 银行卡写入代码或文档（一律指向 `.env` / 13 安全条款 / 26 KMS）。dev / test / 内网虚拟机的容器口令（`admin123`、`123456` 等）**不在本列**，口径见 §8.1「明确不管」。
- M1 接真实支付/短信/IM 通道——一期全部 Mock/订阅消息口径（05 §7 终裁、15 §8 拆分清单）。
- 绕过 08 直接改他人模块数据（跨模块只走接口/事件，分层约束 13 §2）。
- 修改 07/08/25 头部计数或裁决口径而不走 12 的修订程序、不在 05 登记。
- 工程 UI 组件不复用：同工程 ≥2 个页面手写同款结构而不抽 `src/components/`（13 §19.1 + `assert-dup` 闸门，见 §10）。
- 未跟踪的用户文件随手删除；文档历史变更行（判例）回写改写。
- **静态原型页面（`docs/prototypes/*.html`）禁止删除、重命名、移动、合并、清空**；确有删除需求必须先拿到用户明确同意（点名对象 + 用户确认待删清单），细则见 `docs/prototypes/STYLE-RULES.md` §13。

## 6. Git 与交付纪律

- commit message 中文，`type: 简述`（feat/fix/refactor/docs/test/chore/perf/ci）；分支模型以 10 §7 为准。
- 提交文档改动逐路径 `git add`，禁止 `git add -A/.`。
- 每模块完工对照：45 追踪矩阵对应行 + 17 验收 Checklist + 11 里程碑验收标准；测试与覆盖率门禁按 17。
- 代码评审清单：13（自检指令章）+ 10。
- **本地 `main` 与 `origin/main` 同源**（2026-11-17 已用 `git filter-repo` 清洗历史，371 → 354 提交），可**普通 `git push origin main`**，不再需要 `push -f`；推送前必须跑完 §8.3 五条自检。

### 6.1 多 Agent 协作防冲突规约（多 Agent 并行开发强制）

多 Agent 同时施工易产生「同文件抢改」「同模块重复实现」「误提交内部文档」三类冲突，本规约从所有权、分支、防重复、提交闸门四层预防。

**① 模块所有权（防同文件抢改）**
- 每个 Agent 独占一个业务模块目录，开工前先声明所有权，期间不碰他人目录：
  - 后端：`xfdj-server/xfdj-modules/xfdj-<模块>/`（如 `xfdj-auth`、`xfdj-order`）。
  - 前端：`frontend/xfdj-<端>/`（如 `xfdj-user`、`xfdj-admin`）。
- 跨模块只走接口/事件（13 §2），不得直接改他人模块的 Entity/Mapper/Service/Controller。
- 共享层（`xfdj-common`、根 `pom.xml`、`application.yml`）为公共区，改动前必须在本规约登记「改动人 + 改动点 + 预计完成时间」，避免多人同时改同一公共文件。

**② 分支隔离（防并行直改 main 致合并冲突）**
- 每个 Agent 一个特性分支：`feat/<模块>-<任务简述>`（如 `feat/auth-login`、`feat/user-home`），禁止多人同时在 `main` 上直改。
- 分支从最新 `main` 切出，完工后 `git rebase origin/main` 预检冲突再合并，禁止 `merge` 产生多余合并提交。
- 合并前跑本节 ④ 提交闸门自检。

**③ 开工前防重复（防同模块重复实现）**
- 开工前先查 `docs/45-需求实现追踪矩阵.md` 对应功能行，确认该功能是否已有实现或正在施工。
- 再查目标模块目录是否已有同类文件（Controller/Service/Entity），已有则不重复新建，改为续接或对接。
- 功能缺口先登记 45 §8 冲突账本，不自造接口/表/枚举（§3.1）。

**④ 提交闸门（防误提交内部文档/产物）**
- 克隆后一次性执行：`git config core.hooksPath scripts/hooks`，启用 `scripts/hooks/pre-commit` 自检钩子。
- 每次 `git commit` 自动扫描暂存区，拦截 §8.1 严禁上传内容（需求文档、内部指令、.env、AI 工具目录、构建产物、凭据证书），命中即阻断并列出违规路径。
- 钩子是 `.gitignore` 之后的第二道闸门，禁止 `git add -f` 绕过（§8.4）。

### 6.2 内网 CI 集成分支与操作约束（ci-integration）

**分支分工（硬约束）**
- 本地 `main` 保持纯净，与 gitee `origin/main` 同源，是**唯一开源发布分支**（§8）；不得把内网集成内容直接提交到 `main`。
- `10 §7` 的 `main / develop / feature/* / hotfix/*` 是**代码分支模型**；`ci-integration` 是**内网 CI 集成分支**，不属于该模型，两者不冲突、也不改动 `10 §7`。
- 内网 CI 集成分支 = `ci-integration`：由 `merge(gitea/main, main)` + 业务精修构成，用于更新部署源并触发 VM 自动部署。
- 发布到内网 = `git push gitea ci-integration:main`（推送即触发 CI，链路/阶段/开关见 `docs/51 §12`）。
- **禁止**把 `ci-integration` 推上 gitee `origin`；**禁止**把 `/opt/xfdj/ci`、`deploy/docker-compose.single.yml` 等内网编排入库（§8.1）。

**CI 操作红线**
- **CI 运行中禁止修改 VM 上的 `ci.sh` / compose / 容器**：bash 流式读取脚本，运行中改文件会读到改坏的内容（2026-11-21 判例：run37 admin 端「双分支」假象即由此产生）。
- 需要改 CI 配置时：先确认无 run 在跑（`pgrep -f 'bash /opt/xfdj/ci/ci.sh'` 为空），改完再触发新一轮。
- 部署失败先看阶段日志（`/opt/xfdj/ci/logs/`）再动配置；禁止「先推了再说」。

**权威口径**
- CI 链路、阶段、开关、故障定位以 `docs/51 §12`（落地实况）为准；`16 §4.1` 的 Jib 片段为设计稿，未落地。
- 本地前端联调：`pnpm dev:h5`（端口 5181，`/fg-api` 代理到 `192.168.20.131:8080`），见 `docs/51 §12.5`。

## 7. 文档地图速查

- 业务与功能：01（需求规格）/ 05（决策）/ 06（市场调研）/ 11（计划）/ 42（缺口台账）/ 44（缺口闭环设计）
- 数据与契约：07（DDL）/ 08（API）/ 21（回调与WS帧）/ 22（Flyway）/ 23（MQ）/ 24（错误码）/ 25（状态机）/ 29（资金链路）/ 35（参数中心）/ 41（客服中心组网）
- 体验与 UI：30/31/32/33（四端体验手册）/ 36/37/38/39/40（施工级布局）/ 09（原型与UI规范）/ 14（初始化数据.sql）
- 工程约束：02（选型）/ 03（技术方案）/ 04（合规资金）/ 10（工程规范）/ 13（AI 编程规约）/ 15（第三方对接）/ 16（部署运维）/ 17（测试）/ 18（灰度应急）/ 19（隐私合规）/ 20（客服SOP）/ 26（密码密钥）/ 27（SDK集成）/ 28（NFR压测）
- 体系治理：00（索引与裁决）/ 12（维护规则）/ 45（追踪矩阵）
- 版本快照一律以各文档头部为准，**不要引用任何文档正文里出现过的旧数字**（历史判例，如"330/343、72 张"均已作废）。

## 8. Gitee 开源发布边界（🚫 不适合开源的一律不入库）

> 远端 `origin` = **开源发布渠道**，只承载「业务代码 + 需求文档 + 原型 + 品牌资产」。
> **判断标准只有一条**（2026-11-17 用户拍板）：**这东西是给读者看的吗？不是 → 不上传。**「泄露了也无所谓」不等于「要上传」。
> 硬红线 = 第三方厂商凭据：地图 / 云厂商 / LLM / 支付 / 短信的 key、私钥块、平台 token，公开会被盗刷额度（§8.1 第 1 行）。
> 本地 `main` 与 `origin/main` 同源，发布 = 普通 `git push origin main`（§8.3）。

### 8.1 严禁上传（含历史提交、含"顺手带上"）

| 类别 | 具体条目 | 原因 |
|---|---|---|
| **第三方厂商凭据（唯一硬红线）** | 地图 SDK key（百度 / 高德 / 腾讯）、云厂商 AccessKey（阿里云 `LTAI*`、腾讯云 `AKID*`、AWS `AKIA*`）、LLM `sk-*`、Google `AIza*`、GitHub `ghp_*`、支付 / 短信 / 推送密钥、OAuth client secret、平台 token、私钥块（`-----BEGIN PRIVATE KEY-----`） | **公网泄露会被盗刷额度**；这些常硬编码在 `application-*.yml`、`manifest.config.ts`、`.env.example` 等白名单文件里，路径规则拦不住，一律由 `scripts/check-secrets.sh` 按内容拦截，发布前必须 0 命中 |
| 凭据文件与环境 | `.env`（`.env.example` 除外）、`*.pem` / `*.key` / `*.p12` / `*.jks`、`application-prod.*`、真实手机号 / 身份证 / 银行卡 / 家庭住址 | 安全红线（§5、13、19、26） |
| AI 指令文件与本机工具 | `AGENTS.md`、`CLAUDE.md`、`.cursorrules`、`.github/copilot-instructions.md`、`.impeccable.md` | 写给大模型和我们自己看的规则，不是给读者的项目说明 |
| AI 工具目录 | `.workbuddy/`、`.qoder/`、`.creative-design/`（设计源与竞品对标截图）、`.hallmark/`、`.claude/`、`.cursor/`、`.codex/`、`.aider*`、`.continue/`、`.serena/` | 会话缓存与设计草图，与开源代码无关 |
| 内网运维编排与本机脚本 | `deploy/` 下 `local-dev-vm.md`、`docker-compose.single.yml`、`docker-compose.vm.yml`、`gitea-ctl.sh`、`stack.sh`、`open-ports.sh`、`rocketmq/broker.single.conf`、`grafana/`、`loki/`、`prometheus/`、`tempo/`；`xfdj-server/run-dev.bat`、`start-dev-bg.bat` | 只对本地与内网 VM 有效，读者用不上；内网地址与 dev 口令公开无任何收益 |
| 构建产物与数据转储 | `target/`、`node_modules/`、`dist/`、`build/`、`out/`、`unpackage/`、`coverage/`、`*.log`、`logs/`、`*.sql.gz`、`*.dump` | 体积、可复现性与 PII |

> **明确不管（2026-11-26 用户拍板，口径优先于本条之前的收紧倾向）**：dev / test / 内网虚拟机里的账号口令公开无风险，可入库、可原样留在 Gitee——包括 `deploy/.env.example` 与 `deploy/mysql/init.sql` 的 `admin123`、Redis `123456`、MinIO / Grafana 弱口令、测试工具里连 VM 的地址口令。**不必**为此加密、改环境变量或从仓库撤出；判定红线只有两类：①需付费的第三方云服务 key；②真实生产服务器账号与口令。

> 唯一例外（2026-11-20 用户拍板收窄）：`docs/logo/README配图/**`、`assets/` 配图、业务代码与工程配置（§8.2）。**`docs/` 其余内容（需求文档、原型、postman 等）一律不入库**；2026-11-17 曾放开 `docs/` 全量，2026-11-20 用户改回只留 logo 配图。"泄露了也无所谓"只说明风险可控，不构成上传理由——2026-11-17 曾因误读「好的」把 `AGENTS.md`、`CLAUDE.md`、`.creative-design/`、`deploy/` 内网编排、`run-dev.bat` 推上去，已全部撤出。

### 8.2 允许上传（白名单；新增顶层目录必须先在本表登记）

1. 业务代码：后端模块目录、`src/`、`pages.json`、小程序/PC 前端工程——**`frontend/`**（2026-11-09 第 16 批登记：xfdj-user / xfdj-therapist / xfdj-merchant / xfdj-admin 四工程，仅代码/配置/锁文件；构建产物由各工程 `.gitignore` 与根 `.gitignore` 排除）
2. 品牌展示图：`docs/logo/README配图/**`（27 件）；`docs/logo/` 下其余目录与文件（母版、矢量源、应用图标、生成脚本、预览质检、旧版资产等）一律不发布
3. 工程配置：`pom.xml`、`package.json`、`pnpm-lock.yaml`/`package-lock.json`、`vite.config.*`、`tsconfig.json`、`Dockerfile`、`docker-compose.dev.yml`、脱敏后的 `nginx.conf`、`.gitignore`、`README.md`、`LICENSE`（根目录采用 AGPL-3.0，OSI 认证开源协议，默认免费含商业用途；闭源商用可购商业许可，见 `LICENSE-COMMERCIAL.md` 与 README §十五 许可与致谢）；`deploy/` 顶层目录**仅登记** dev 编排基础文件（`Dockerfile`、`docker-compose.dev.yml`、`.env.example`、`mysql/`、`rocketmq/broker.conf` 及配套通用脚本，README §快速开始引用），其余内网运维编排一律见 §8.1
4. 数据库脚本：Flyway 迁移脚本位于 `xfdj-server/xfdj-bootstrap/src/main/resources/db/migration/`（`spring.flyway.locations: classpath:db/migration`，权威见 22 §2.2，仓库根不设 `sql/` 目录）——**只放结构与脱敏种子**；`14-初始化数据.sql` 不得原样搬入，须先脱敏评审
5. 测试：`src/test/**` 与脱敏测试数据（手机号 `138****`、地址虚构）
6. 工程工具脚本：`scripts/`——**范围以第 9 条白名单为准**（白名单 9 个：`hooks/pre-commit`、`check-secrets.sh`、`ui-lint.sh`、`ui-check.py`、`style-baseline.json`、`audit-prototype-layout.mjs`、`build-prototypes.mjs`、`tokenize-colors.py`、`tokenize-rpx.py`；2026-11-22 第 184 批 5→7 补登 `ui-check.py` / `style-baseline.json`——二者是已发布 `ui-lint.sh` / `audit-prototype-layout.mjs` 的运行时依赖，缺失则闸门无法执行；第 185 批 7→9 补登两个 tokenize 迁移工具（历史已在库，一次性令牌化替换，读者复现用，非本批引入）。多 Agent 克隆后 `git config core.hooksPath scripts/hooks` 启用，见 §6.1 ④）
7. README 配图：`assets/`（2026-11-12 第 17 批登记：`assets/diagrams/` 内系统架构图与订单主链路图的 SVG/PNG 及生成脚本 `build_diagrams.py`，仅承载公开技术架构与业务流程，不含业务参数、接口清单或内部数据；2026-11-17 第 18 批登记：`assets/screenshots/` 内四端核心页面原型截图 PNG 及导出脚本 `shoot.mjs`，人物姓名、电话、地址、订单号均为脱敏占位，不对应真实用户）
8. 需求文档与原型（**2026-11-20 用户拍板：不入库**）：`docs/` 下除 `docs/logo/README配图/**` 外一律不发布——需求合同（00-52）、`14-初始化数据.sql`、`docs/prototypes/`（原型页面、共享样式、`assets/`、`_partials/`）、`docs/postman/`、审查报告（53/54 等）全部只留本地。`.gitignore` 规则 `docs/*` + `!docs/logo/` + `!docs/logo/README配图/` 已落地，`scripts/hooks/pre-commit` 第 2b 条同步硬拦（防 `git add -f`）。新增 docs 文件必须先问用户是否要发布，默认不入库。
9. **不登记任何非读者内容**：内网运维编排、本机启动脚本、AI 指令文件、AI 设计源一律见 §8.1，不上传。`scripts/` 采取**白名单制**，仅以下 9 个「读者复现闸门」工具公开（2026-11-22 第 184 批由 5 扩至 7、第 185 批由 7 扩至 9）：`hooks/pre-commit`、`check-secrets.sh`、`ui-lint.sh`、`ui-check.py`、`style-baseline.json`、`audit-prototype-layout.mjs`、`build-prototypes.mjs`、`tokenize-colors.py`、`tokenize-rpx.py`；其余 `scripts/` 下脚本（内网 CI 触发、本地工具、开发辅助，清单见 `.gitignore`）不上传。
   **原型侧降级口径（硬性，第 185 批定）**：`ui-lint.sh` 步骤 3-6 与 `audit-prototype-layout.mjs` / `build-prototypes.mjs` 依赖 `docs/prototypes/`（按第 8 条不发布），读者克隆后该目录缺失——此时**一律跳过、不阻断提交**，仅工程代码步骤（`assert --staged` / `assert-engine`）对读者生效；实现见 `ui-check.py` 的 `proto_dir_available()` 与 `ui-lint.sh` 第 6 步分支。**禁止**把「原型侧步骤无对象」当作闸门失败（`exit 1`）；`docs/prototypes/` 缺失时 `.ui-style-baseline` 也不得自动生成（避免基线被空登记覆盖）。
   **根目录闸门基线 + 前端 env 样例补登（2026-11-26 第 193 批）**：仓库根 `.ui-engine-baseline`、`.ui-dup-baseline` 是 `ui-check.py`（`assert-dup` / `assert-engine`）的运行时依赖，缺失即闸门失效，属白名单同类，公开；`frontend/xfdj-user/env/.env.example`、`frontend/xfdj-therapist/env/.env.example` 为脱敏环境样例（AppID 占位、地址指共用开发栈 192.168.20.88），真实 `.env` / `.env.development` 等仍按 §8.1 不入库。
   **根目录 `DESIGN.md` 补登（2026-11-26 第 194 批）**：读者需要的四端视觉规范入口索引（令牌真源路径、交互口径、无障碍三档降级、组件复用闸门、禁止清单），只含路径与规则，不含业务参数、接口清单或内部数据；它是 §8.2 第 2 条「品牌/工程说明」同类，与 `README.md` 并列，公开。规范正文（`docs/09`、`docs/36`–`docs/40`、`docs/54`）仍按第 8 条不入库。

### 8.3 发布流程（2026-11-17 起改为普通推送）

历史清洗后本地 `main` 与 `origin/main` 同源，发布 = **普通 `git push origin main`**，不再使用孤儿快照、不再 `push -f`。

推送前五条自检必须全部为空（任一非空即停手，不许"先推了再说"）。前四条按路径过滤，第五条按内容扫描：

```bash
git ls-files 'docs/*' | grep -v '^docs/logo/README配图/'                                # docs 只留 logo 配图，其余一律不得入库
git ls-files | grep -Ei 'agents\.md|claude\.md|impeccable\.md|(^|/)\.env' | grep -v '\.env\.example'   # 指令文件 / 环境（.env.example 除外）
git ls-files | grep -Ei 'deploy/(local-dev-vm|docker-compose\.(single|vm)|gitea-ctl|stack|open-ports)|(^|/)run-dev\.bat|start-dev-bg\.bat'   # 内网编排与本机脚本
git ls-files | grep -E '(^|/)\.(workbuddy|qoder|creative-design|claude|cursor|codex)/'   # AI 工具目录
git ls-files | grep -E '(^|/)(target|node_modules|dist|build|out|unpackage|coverage)/'   # 构建产物
bash scripts/check-secrets.sh --tree                                                     # 第三方凭据内容扫描（§8.1，必须 0 命中）
git status --ignored --short   # 复核忽略清单是否符合预期
```

### 8.4 执行点与兜底

- `.gitignore` 是防止误上传的第一道闸门：**禁止用 `git add -f` 绕过它**（8.2 白名单除外）。
- `AGENTS.md` / `CLAUDE.md` / `.impeccable.md` / `.creative-design/` / `deploy/` 内网编排 / `run-dev.bat` 等已于 2026-11-17 全部撤出仓库（`.gitignore` 已加回规则），**磁盘文件保留**；**禁止 `git add -f` 重新入库**。`.gitignore` 是第一道闸门，`scripts/hooks/pre-commit` 是第二道。
- 新建工程、装依赖、装工具产生新目录时：先判定能否开源 → 不能则补 `.gitignore` → 再提交；判定不了默认不入库并报告。
- 已推送内容发现含机密：立即停手报告，讨论历史重写（强推 + Gitee 侧清理），不得静默继续或"下次注意"。

## 9. 原型样式单一来源（强制，违反即回滚）

> 详细规则、判定标准与反面案例：`docs/prototypes/STYLE-RULES.md`。

`docs/prototypes` 下 46 个页面曾各自在 `<style>` 里复制组件定义：同一个返回按钮出现 34 / 36 / 38 三种尺寸，同一个标题出现 700 / 800 两种字重，同一个 toast 位置在 7 页各写一遍。改共享层不生效、改一处要改十几页。以下八条为强制，不接受"先这样、回头再收敛"。

1. **组件样式只写在共享样式文件**：`tokens.css`（设计变量）、`base.css`（元素基线）、`app.css`（移动端组件）、`pc.css`（PC 后台组件）。页面 `<style>` 禁止为共享组件类写外观属性（`display` / 尺寸 / 内边距 / 边框 / 背景 / 颜色 / 字体 / 阴影 / `gap` / `flex` / `grid`）。
2. **差异只用修饰类表达**：`.组件--语义`（如 `.head-back--raised`、`.kpi-tape--6`、`.tt-header--hero`），禁止整页重定义同一组件，禁止用 `!important` 压过共享层。
3. **父子契约必须成立**：子项写 `flex:1` 时父级必须声明 `display:flex|grid`；flex 子项需 `min-width:0` 才能正确收缩。父级漏声明时 `flex:1` 语法合法但完全失效。
4. **布局改动必须附渲染证据**：`getBoundingClientRect()` / `getComputedStyle()` 实测值；涉及响应式的至少测断点两侧。只改 CSS 不给实测 = 未完成。
5. **提交前审计必须全绿**：`node scripts/audit-prototype-layout.mjs docs/prototypes` 输出 `ERROR 0`，否则不得提交。ERROR = 页面覆盖了共享层同名属性；WARN 需逐条判定，不许整批忽略。
6. **尺寸必须走令牌**：页面 `<style>` 里的 `font-size / width / height / padding / margin / gap / border-radius` 一律写 `var(--space-* / --text-* / --radius-* / --control-* / --icon-* / --geo-*)`，禁止写 px/rem 绝对值。唯一例外：`0`、`1px`/`2px` 描边、`auto`、`100%`。刻度表见 `STYLE-RULES.md` §9——同类元素（按钮、标签、卡片、标题）只允许一个值。图标边长只有 `--icon-sm` 16 / `--icon-md` 20 / `--icon-lg` 24 三档，**22px 已废除，禁止再写**。
7. **硬编码尺寸基线只降不升**：`scripts/style-baseline.json` 冻结存量（2026-11-17 第 159 批刷新：**631 条 / 52 页**，只降不升），审计对**新增**任何一条硬编码尺寸直接报 `ERROR`；清理后跑 `node scripts/audit-prototype-layout.mjs docs/prototypes --update-baseline` 刷新，数字变大即视为新增债务、必须回退。
8. **页面左右边距只许用 `--page-gutter`（12px，全站唯一值，2026-11-17 定版）**：页头 `.page-head` / `.tt-header`、内容区容器、底部 `.submit-bar` / `.action-bar` 的左右 `padding` 与水平 `margin` 一律 `var(--page-gutter)`，禁止再写 11 / 16 / 20；卡片内边距不属于页面边距。出血容器自身左右为 0，由内部子项承担 12。
9. **组件结构单一来源（partial 机制，2026-11-17 第 148 批）**：`docs/prototypes/_partials/` 是组件结构的唯一定义处；页面只能写成对 marker `<!-- @组件 {参数} -->` … `<!-- /@组件 -->`，marker 内的结构由 `node scripts/build-prototypes.mjs` 生成，**禁止手改**。改组件 = 改一份模板 + 跑一次展开，全站同组件页面同步；`--check` 已挂进 `scripts/ui-lint.sh` 第 7 步，两类漂移直接阻断：区块与模板不一致、marker 之外出现组件结构。规则 1-3 保**样式**同源，本规则保**结构**同源，缺一不可。

新增共享组件前先查 `STYLE-RULES.md` §8 清单，避免出现第二个来源。

## 10. 工程 UI 组件复用红线（强制，违反即回滚）

> 详细条款：`docs/13-AI编程规约(大厂级).md` §19.1（同一 UI 模式在 ≥2 个页面重复出现 → 必须抽公共组件）、§19.2（页面 ≤400 行，超限拆子组件/composable）。

约束早就在 13 §19.1 里，但 2026-11-23 之前只有文字、没有门禁，导致 admin 20 页各写一遍页头。第 192 批起把条款变为可执行闸门，不接受“先这样、回头再收敛”。

1. **新建页面前先查 `src/components/`**：已有同类组件就复用，禁止在新页面重写同款结构；页面私有子组件放 `pages/xxx/_components/`。
2. **同工程 ≥2 处重复必抽组件**：同一 UI 结构（连续 ≥8 行同构模板块）在同一前端工程出现 ≥2 次 → 抽到 `src/components/`；存量已冻结在 `.ui-dup-baseline`（6 块 / 66 处），**只降不升**，新增由 `python scripts/ui-check.py assert-dup` 直接阻断（挂 `scripts/ui-lint.sh` 第 3 步，pre-commit 生效，读者克隆后同样生效）。跨工程同名文件（如 admin/merchant 各自 `page-head.vue`）无法共享源码，仅提示不阻断。
3. **公共组件规范**：PascalCase 命名、`<script setup lang="ts">`、props/emits 显式类型、顶部注释块（用途/props/emits/依赖令牌）、优先 slot；单文件 ≤400 行。

## 中间件地址约定（2026-11-24，禁改回）

dev/local 与共享默认配置统一指向共用中间件栈 **192.168.20.88** + 默认端口：MySQL 3306、Redis 6379、Nacos 8848/9848、MinIO 9000/9001、RabbitMQ 5672/15672、Elasticsearch 9200。

以下历史值已废弃，**禁止改回**：`192.168.20.130`、`192.168.20.131`、`192.168.20.133`、`172.168.20.222`、`192.168.200.128`、`localhost`、`127.0.0.1`；以及端口 `3307`、`3308`、`6380`、`6381`、`8858`、`9858`、`19200`、`9005`、`19005`、`19006`、`9100`、`9101`、`18080`。

原因与地址/端口映射表见 `D:\MyCode\部署手册-中间件与数据.md` §14。prod 配置由环境变量覆盖，不在此约定内。

## UI 硬约束（全局注入）

> 本节由 agent-kit/init-project.ps1 从 ~/.aiglobal/.rulesync/rules/CLAUDE.md 第 7 节注入。
> 改规则请改真源后重新分发，不要手改本节。工具链：~/.aiglobal/ui-kit/（体检 audit.py、安装 init.ps1）。

### UI 硬约束（细则）

#### 7.1 三条铁律（不可协商）
1. **只用 token，不写字面量**：颜色用 `var(--brand)`、间距用 `var(--space-4)`、圆角用 `var(--radius-md)`。禁止裸 `#F74346`、`padding: 18px`、`border-radius: 10px`，禁止模板里写 `style="..."`。
2. **不跟组件库打架**：改主题只改组件库自己的变量（TDesign `--td-*`、Element Plus `--el-*`）；禁止新增 `:deep()` 穿透，禁止 `!important`。组件不满足需求就在项目内包一层，不在页面里硬压。
3. **先规范后页面**：项目根没有 `DESIGN.md` 就先建，且以它为准；没有规范不许开始写页面。

#### 7.2 动手前 30 秒
- 读项目根 `DESIGN.md`（色彩/间距/圆角/字号/组件规范）；不存在就 `pwsh ~/.aiglobal/ui-kit/init.ps1 -Project <项目路径>` 生成骨架。
- 体检存量：`python ~/.aiglobal/ui-kit/audit.py <项目路径>`（扫全部 `--scan D:\MyCode`）。得分 <60 说明存量脏，只改当前这一屏，禁止顺手全局重构。

#### 7.3 写完必查
- `npx stylelint "src/**/*.{vue,less}"`：本次新增的裸值与 `!important` 必须为 0。
- 五态齐全：空态、加载态、错误态、超长文本、超多数据。
- 同一动作全站只有一个名字（"保存"就是"保存"，不混"确定/提交/确认"）。
- 截图自查：playwright 截桌面 + 手机宽度各一张，看过再交付。

#### 7.4 禁止清单（AI 味来源）
渐变文字、紫蓝渐变按钮、毛玻璃、emoji 当图标、假状态徽章与闪烁小圆点、卡片套卡片超过两层、左侧彩色竖条当强调、所有元素同一个圆角、编造数据冒充真实、"现代化/简洁/优雅"这类空话、"以上就是…"式结尾。

#### 7.5 设计 skill 的定位
- `design-taste-frontend` 定视觉方向、`/baoyu-design` 出 HTML 原型、`/ui-ux-pro-max` 查配色字体、`playwright` 截图验收 —— 都是"怎么更好看"的辅助。
- 它们**不能替代** 7.1 的铁律与 lint 守卫；多套设计理念在场时一律以 `DESIGN.md` 为准。
- `impeccable`、`hallmark`、`ui-ux-pro-max` 保持显式 `/` 调用，同一任务只用一个。

#### 7.6 自适应布局（防右侧裁切）
- 断点只认 CSS 视口 `window.innerWidth`，不认显示器物理分辨率或截图像素宽。Windows 150% 缩放下 1920 物理屏只有 1280 CSS 宽；把 1366 当"笔记本宽度"会让这类机器全部误判成窄屏。
- 侧栏/菜单默认常显：`>=1280` 必须保留完整菜单，只有 `<1280` 才允许自动折叠成图标栏，且汉堡可手动展开。禁止用"1280–1365 自动折叠"给表格腾位置，那只是把表格溢出换成导航消失。
- 布局链每层都要能收缩：flex 主列写 `flex: 1 1 0; width: 0; min-width: 0; max-width: 100%`；内容区与页面根写 `width: 100%; max-width: 100%; min-width: 0`。
- grid 一律用 `repeat(n, minmax(0, 1fr))`；grid/flex 子项补 `min-width: 0`，禁止子项按内容最小宽度把整页顶宽。
- 表格先做列宽预算：`Σ(min-width) + 左右单元格 padding + 边框 <= 最小支持视口下的内容区宽度`。超预算按顺序处理：合并从属字段为双行主副信息 → 下沉到详情抽屉 → 减列；禁止把列压到文字截断，禁止靠横向滚动把操作列甩到屏幕外。
- `el-table` 的 `width: 100%` 只表示跟随容器；每列 `min-width` 是硬下限，总和超了照样溢出。操作列不要默认 `fixed="right"`，它会盖住下方列；先消掉溢出，确实需要横向滚动时才固定。
- 验收按 CSS 视口量 1280、1366、1440、1920，并各看 125%/150% 缩放：`document.body.scrollWidth <= window.innerWidth`；侧栏宽度是否符合断点；`table.scrollWidth === table.clientWidth`；最后一列右边界不超出容器；表头不换行、无隐藏列。截图右边缘裁切或被按钮遮挡一律不算通过。
- 自动门禁：`node "$HOME/.aiglobal/ui-kit/layout-gate/audit.mjs" --config ui-layout.json`，有 FAIL 不许交付；`--inject-overflow` 只用于自检门禁是否真的能抓到溢出。配置、自检、自动登录见 `$HOME/.aiglobal/ui-kit/layout-gate/README.md`。
- 弹窗正文禁止底部横向滚动条：`.ant-modal-body { overflow-x: clip }` 收掉 Ant 栅格负 gutter 的 8px 透明溢出；弹窗宽度按内容分级（480–560 确认/简单 2×2，560–720 常规双列，820–960 复杂表单），不要为消滚动条一味加宽。
- 禁止只靠 `overflow: hidden` 遮住溢出；先修宽度链，遮罩只能兜底。

#### 7.7 样式与组件守卫（存量基线）
- 已有项目先接"存量基线"：stylelint 只抓裸色、裸 px、裸字号、圆角、间距、`!important`，违规按"文件 + 规则 + 该行声明文本"生成指纹，基线内放行，新增即失败。
- 同时统计模板内联 `style=` 与直写 `<el-table>` 的文件数/处数，只降不升；能复用列表组件就走组件，不在页面里各拼一套工具栏和表格。
- 基线是债务清单，不是许可证：清一页下调一次；禁止用 `--update-baseline` / `ui:baseline` 把新违规洗成存量。
- 交付前同时跑布局门禁与样式守卫：任一 FAIL 都不算完成。没有现成脚本时，用 `~/.aiglobal/ui-kit/init.ps1` 生成配置，再补基线比较。
