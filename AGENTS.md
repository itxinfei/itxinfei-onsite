# 心飞到家（xfdj）· AI 开发总规约

> 本项目 = 真实运营孵化项目，完整复刻「东郊到家」到家服务 O2O 模式。全栈由大模型开发（后端 + 小程序 + PC 后台）。
> 当前工作目录同时承载两类内容：**`docs/` 需求合同（内部机密，只留本地、严禁上传 Gitee）** 与 **待开发代码（可开源，发布到 Gitee）**。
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
5. **业务参数零硬编码**：可配置项一律走 sys_config + ConfigService（35 的 35 项清单），运营改值=改业务规则。
6. **金额**：单位**分**、BIGINT、出参序列化为 String（10 §1）。
7. **时间**：Asia/Shanghai 本地存储口径（05 §3；13/07 摘要冲突以此为准，细则见 10）。
8. **ID**：Long 出参转 String（前端精度安全）。
9. **Redis key**：统一 `xfdj:` 前缀，命名细则 10。
10. **日志**：PII 脱敏强制（13 安全负面清单 + 19 数据分级）。

## 4. 技术栈基线（摘要自 02 v1.2 / 13 §15，冲突以 02/13 原文为准）

- 后端：**JDK 25（Temurin）+ Spring Boot 4.1.2 + Spring Cloud 2025.1.3 + SCA 2025.1.0.0**（BOM 导入顺序 Boot 优先）；一期 **Spring Modulith 模块化单体**单部署单元（13 §16.1）；Nacos/Gateway 微服务化 = M4 后。
- 数据/中间件：MySQL 8.0（utf8mb4，严禁 H2）、Redis 7.x（Lettuce + GEO 派单）、RocketMQ 5.3.x（事务消息=订单/支付/分账，定时消息=超时取消/派单兜底/T+1）。
- 后端组件：Sa-Token 1.46、**MyBatis-Plus `mybatis-plus-spring-boot4-starter` ≥3.5.17**、MapStruct（13 §15.2 已审批依赖清单，禁止清单外依赖）。
- 前端：**uni-app 经典版 + Vue 3.5 + TypeScript（strict 全开）+ Vite + unibest + wot-ui + Pinia + luch-request**；PC 后台（商户/运营共用 RBAC）= Vue3 + Vite + Element Plus；官网 vite-ssg。
- **前端依赖未钉版**：M1 Week0 初始化时锁定并回填 13 §15.2.1，开工前先看该表是否已回填。
- TabBar/路由：uni-app 以 `pages.json` 为准（09 勘误注）。

## 5. 禁止行为红线（碰到就停）

- 生产库/公网服务器直接写操作或 DDL（本仓库现阶段无生产环境，任何"线上"字样先核实 dev/test）。
- `DROP TABLE` / `TRUNCATE` / 无 WHERE 的 `DELETE`；`git push --force` / `reset --hard` / `clean -fd`（唯一例外：§8.3 发布快照强推 `origin main`，且必须先完成 §8.3 自检）。
- 凭据、密钥、真实手机号写入代码或文档（一律指向 `.env` / 13 安全条款 / 26 KMS）。
- M1 接真实支付/短信/IM 通道——一期全部 Mock/订阅消息口径（05 §7 终裁、15 §8 拆分清单）。
- 绕过 08 直接改他人模块数据（跨模块只走接口/事件，分层约束 13 §2）。
- 修改 07/08/25 头部计数或裁决口径而不走 12 的修订程序、不在 05 登记。
- 未跟踪的用户文件随手删除；文档历史变更行（判例）回写改写。

## 6. Git 与交付纪律

- commit message 中文，`type: 简述`（feat/fix/refactor/docs/test/chore/perf/ci）；分支模型以 10 §7 为准。
- 提交文档改动逐路径 `git add`，禁止 `git add -A/.`。
- 每模块完工对照：45 追踪矩阵对应行 + 17 验收 Checklist + 11 里程碑验收标准；测试与覆盖率门禁按 17。
- 代码评审清单：13（自检指令章）+ 10。
- **本地 `main` 含内部需求文档，禁止直接 `git push`**；对 Gitee 的发布只走 §8.3 快照流程。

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

## 7. 文档地图速查

- 业务与功能：01（需求规格）/ 05（决策）/ 06（市场调研）/ 11（计划）/ 42（缺口台账）/ 44（缺口闭环设计）
- 数据与契约：07（DDL）/ 08（API）/ 21（回调与WS帧）/ 22（Flyway）/ 23（MQ）/ 24（错误码）/ 25（状态机）/ 29（资金链路）/ 35（参数中心）/ 41（客服中心组网）
- 体验与 UI：30/31/32/33（四端体验手册）/ 36/37/38/39/40（施工级布局）/ 09（原型与UI规范）/ 14（初始化数据.sql）
- 工程约束：02（选型）/ 03（技术方案）/ 04（合规资金）/ 10（工程规范）/ 13（AI 编程规约）/ 15（第三方对接）/ 16（部署运维）/ 17（测试）/ 18（灰度应急）/ 19（隐私合规）/ 20（客服SOP）/ 26（密码密钥）/ 27（SDK集成）/ 28（NFR压测）
- 体系治理：00（索引与裁决）/ 12（维护规则）/ 45（追踪矩阵）
- 版本快照一律以各文档头部为准，**不要引用任何文档正文里出现过的旧数字**（历史判例，如"330/343、72 张"均已作废）。

## 8. Gitee 开源发布边界（🚫 不适合开源的一律不入库）

> 远端 `origin` = **开源发布渠道**，只承载「可开源代码 + 品牌资产」。
> 本地 `main` 同时存有需求合同与内部资料：**本地历史 ≠ 可推送内容**；能否上传只看本节，不看"是否已 commit"。

### 8.1 严禁上传（含历史提交、含"顺手带上"）

| 类别 | 具体条目 | 原因 |
|---|---|---|
| 需求文档 | `docs/` 下 45 份 md + `14-初始化数据.sql`（01–46 全部） | 业务规则 / 资金分账 / 决策裁决 / 竞品对标 / 运营 SOP = 商业机密 |
| AI 指令文件 | `AGENTS.md`、`CLAUDE.md` 及同类（`.cursorrules`、`.github/copilot-instructions.md` 等） | 引用内部文档路径与内部裁决口径 |
| AI 工具目录 | `.workbuddy/`、`.qoder/`、`.creative-design/`、`.claude/`、`.cursor/`、`.codex/`、`.aider*` | 会话缓存 / 设计源文件，与开源代码无关 |
| 凭据与环境 | `.env*`（仅 `.env.example` 例外）、`*.pem`/`*.key`/`*.p12`/`*.jks`、`application-prod.*`、真实手机号/身份证/银行卡/地址、生产与预发域名及账号口令 | 安全红线（§5、13、19、26） |
| 构建与依赖产物 | `target/`、`node_modules/`、`dist/`、`build/`、`out/`、`unpackage/`、`coverage/`、`*.log`、`logs/` | 体积与可复现性 |
| 数据转储 | `*.sql.gz`、`*.dump`、任何含真实数据的备份/导出 | PII 泄露 |
| 内网运维编排 | `deploy/` 下 `local-dev-vm.md`、`docker-compose.single.yml`、`docker-compose.vm.yml`、`gitea-ctl.sh`、`stack.sh`、`open-ports.sh`、`rocketmq/broker.single.conf`、`grafana/`、`loki/`、`prometheus/`、`tempo/` | 含内网 VM `192.168.20.131`、内网 Gitea/宝塔运维细节与内部文档编号（48/28/16），仅内网单机适用；`§8.2` 未登记，执行点见 `.gitignore` 同名规则 |
| 第三方凭据 | 地图 SDK key（高德/腾讯/百度）、云厂商 AccessKey（阿里云 `LTAI*`、腾讯云 `AKID*`、AWS `AKIA*`）、LLM `sk-*`、支付/短信/推送密钥、OAuth client secret、平台 token、私钥块 | **公网泄露会被盗刷额度**，安全红线；常硬编码在 `application-*.yml`、`manifest.config.ts`、`.env.example` 等白名单文件里，路径规则拦不住，一律由 `scripts/check-secrets.sh` 按内容拦截。**内网 VM 容器账号口令不在此列**，仅本地/内网保留即可 |

### 8.2 允许上传（白名单；新增顶层目录必须先在本表登记）

1. 业务代码：后端模块目录、`src/`、`pages.json`、小程序/PC 前端工程——**`frontend/`**（2026-11-09 第 16 批登记：xfdj-user / xfdj-therapist / xfdj-merchant / xfdj-admin 四工程，仅代码/配置/锁文件；构建产物由各工程 `.gitignore` 与根 `.gitignore` 排除）
2. 品牌展示图：`docs/logo/README配图/**`（27 件）；`docs/logo/` 下其余目录与文件（母版、矢量源、应用图标、生成脚本、预览质检、旧版资产等）一律不发布
3. 工程配置：`pom.xml`、`package.json`、`pnpm-lock.yaml`/`package-lock.json`、`vite.config.*`、`tsconfig.json`、`Dockerfile`、`docker-compose.dev.yml`、脱敏后的 `nginx.conf`、`.gitignore`、`README.md`、`LICENSE`（根目录采用 BUSL-1.1，与 TMS 项目同口径，见 README §许可与致谢）；`deploy/` 顶层目录**仅登记** dev 编排基础文件（`Dockerfile`、`docker-compose.dev.yml`、`.env.example`、`mysql/`、`rocketmq/broker.conf` 及配套通用脚本，README §快速开始引用），其余内网运维编排一律见 §8.1
4. 数据库脚本：Flyway 迁移脚本位于 `xfdj-server/xfdj-bootstrap/src/main/resources/db/migration/`（`spring.flyway.locations: classpath:db/migration`，权威见 22 §2.2，仓库根不设 `sql/` 目录）——**只放结构与脱敏种子**；`14-初始化数据.sql` 不得原样搬入，须先脱敏评审
5. 测试：`src/test/**` 与脱敏测试数据（手机号 `138****`、地址虚构）
6. 工程工具脚本：`scripts/`（2026-11-12 登记：`scripts/hooks/pre-commit` 提交闸门自检脚本，多 Agent 克隆后 `git config core.hooksPath scripts/hooks` 启用，见 §6.1 ④）
7. README 配图：`assets/`（2026-11-12 第 17 批登记：`assets/diagrams/` 内系统架构图与订单主链路图的 SVG/PNG 及生成脚本 `build_diagrams.py`，仅承载公开技术架构与业务流程，不含业务参数、接口清单或内部数据）

### 8.3 发布流程（唯一合法推送路径）

本地 `main` 永不直接 `git push`。发布 = 生成快照强推：

```bash
git checkout --orphan publish
git rm -r --cached .
git add -A
git commit -m "chore: 公开发布快照"
git push -f origin publish:main
git checkout main && git branch -D publish
```

推送前在 `publish` 分支上（快照构建完成、`push -f` 之前）五条自检必须全部为空（任一非空即停手，不许"先推了再说"）。前四条按路径过滤，第五条按内容扫描：

```bash
git ls-files 'docs/*' | grep -v '^docs/logo/README配图/'                                  # 需求文档 + logo 非配图资产
git ls-files | grep -Ei 'agents\.md|claude\.md|(^|/)\.env' | grep -v '\.env\.example'     # 内部指令 / 环境（.env.example 除外）
git ls-files | grep -E '(^|/)\.(workbuddy|qoder|creative-design|claude|cursor|codex)/'   # AI 工具目录
git ls-files | grep -E '(^|/)(target|node_modules|dist|build|out|unpackage|coverage)/'   # 构建产物
bash scripts/check-secrets.sh --tree                                                     # 第三方凭据内容扫描（§8.1，必须 0 命中）
git status --ignored --short   # 复核忽略清单是否符合预期
```

### 8.4 执行点与兜底

- `.gitignore` 是防止误上传的第一道闸门：**发布快照构建（8.3 的 `git add -A`）中禁止 `-f` 绕过**（8.2 白名单除外）。
- 本地 `main` 若需给内部文件（`docs/` 具体文件、`AGENTS.md`、`CLAUDE.md`）留本地版本历史，可显式逐文件 `git add -f docs/<文件>` 提交——此类提交只存在于本地 `main`，发布快照（orphan + `git add -A`）因忽略规则永远不含它们；文档变更本身仍以各文档「变更记录」章节为权威。
- 新建工程、装依赖、装工具产生新目录时：先判定能否开源 → 不能则补 `.gitignore` → 再提交；判定不了默认不入库并报告。
- 已推送内容发现含机密：立即停手报告，讨论历史重写（强推 + Gitee 侧清理），不得静默继续或"下次注意"。
