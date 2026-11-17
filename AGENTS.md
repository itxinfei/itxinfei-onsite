# 心飞到家（xfdj）· AI 开发总规约

> 本项目 = 真实运营孵化项目，完整复刻「东郊到家」到家服务 O2O 模式。全栈由大模型开发（后端 + 小程序 + PC 后台）。
> 当前工作目录 = **需求合同（`docs/`）+ 待开发代码 + 运维编排**，均已纳入 Gitee 发布范围（2026-11-17 用户拍板，见 §8.2 第 8–9 条）；**唯一不上传的是第三方厂商 key 与真实凭据**（§8.1 第 1–2 行）。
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
- `DROP TABLE` / `TRUNCATE` / 无 WHERE 的 `DELETE`；`git push --force` / `reset --hard` / `clean -fd`（唯一例外：历史清洗后一次性替换远端或重建内网仓，须先做 `.git` 备份并跑完 §8.3 自检）。
- 凭据、密钥、真实手机号写入代码或文档（一律指向 `.env` / 13 安全条款 / 26 KMS）。
- M1 接真实支付/短信/IM 通道——一期全部 Mock/订阅消息口径（05 §7 终裁、15 §8 拆分清单）。
- 绕过 08 直接改他人模块数据（跨模块只走接口/事件，分层约束 13 §2）。
- 修改 07/08/25 头部计数或裁决口径而不走 12 的修订程序、不在 05 登记。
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

## 7. 文档地图速查

- 业务与功能：01（需求规格）/ 05（决策）/ 06（市场调研）/ 11（计划）/ 42（缺口台账）/ 44（缺口闭环设计）
- 数据与契约：07（DDL）/ 08（API）/ 21（回调与WS帧）/ 22（Flyway）/ 23（MQ）/ 24（错误码）/ 25（状态机）/ 29（资金链路）/ 35（参数中心）/ 41（客服中心组网）
- 体验与 UI：30/31/32/33（四端体验手册）/ 36/37/38/39/40（施工级布局）/ 09（原型与UI规范）/ 14（初始化数据.sql）
- 工程约束：02（选型）/ 03（技术方案）/ 04（合规资金）/ 10（工程规范）/ 13（AI 编程规约）/ 15（第三方对接）/ 16（部署运维）/ 17（测试）/ 18（灰度应急）/ 19（隐私合规）/ 20（客服SOP）/ 26（密码密钥）/ 27（SDK集成）/ 28（NFR压测）
- 体系治理：00（索引与裁决）/ 12（维护规则）/ 45（追踪矩阵）
- 版本快照一律以各文档头部为准，**不要引用任何文档正文里出现过的旧数字**（历史判例，如"330/343、72 张"均已作废）。

## 8. Gitee 开源发布边界（🚫 不适合开源的一律不入库）

> 远端 `origin` = **开源发布渠道**，承载「业务代码 + 需求文档 + 原型 + 运维编排 + 品牌资产」。
> **唯一硬红线 = 第三方厂商凭据**：地图 / 云厂商 / LLM / 支付 / 短信的 key、私钥块、平台 token，一旦公开会被盗刷额度（§8.1 第 1 行）。
> **2026-11-17 用户拍板**：项目仍是半成品、内容由 AI 生成，**除第三方 key 外一律可公开**——需求文档、内网 VM 运维编排（内网 IP、dev 弱口令）、原型素材、工具脚本均不限制；`.env` 真实凭据与证书仍不入库。
> 本地 `main` 与 `origin/main` 同源，发布 = 普通 `git push origin main`（§8.3）。

### 8.1 严禁上传（含历史提交、含"顺手带上"）

| 类别 | 具体条目 | 原因 |
|---|---|---|
| **第三方厂商凭据（唯一硬红线）** | 地图 SDK key（百度 / 高德 / 腾讯）、云厂商 AccessKey（阿里云 `LTAI*`、腾讯云 `AKID*`、AWS `AKIA*`）、LLM `sk-*`、Google `AIza*`、GitHub `ghp_*`、支付 / 短信 / 推送密钥、OAuth client secret、平台 token、私钥块（`-----BEGIN PRIVATE KEY-----`） | **公网泄露会被盗刷额度**；这些常硬编码在 `application-*.yml`、`manifest.config.ts`、`.env.example` 等白名单文件里，路径规则拦不住，一律由 `scripts/check-secrets.sh` 按内容拦截，发布前必须 0 命中 |
| 凭据文件与环境 | `.env`（`.env.example` 除外）、`*.pem` / `*.key` / `*.p12` / `*.jks`、`application-prod.*`、真实手机号 / 身份证 / 银行卡 / 家庭住址 | 安全红线（§5、13、19、26） |
| AI 工具会话缓存 | `.workbuddy/`、`.qoder/`、`.claude/`、`.cursor/`、`.codex/`、`.aider*`、`.continue/`、`.serena/` | 纯会话缓存，与代码无关、体积大 |
| 构建产物与数据转储 | `target/`、`node_modules/`、`dist/`、`build/`、`out/`、`unpackage/`、`coverage/`、`*.log`、`logs/`、`*.sql.gz`、`*.dump` | 体积、可复现性与 PII |

> 已放开、**不算敏感**（2026-11-17 用户拍板）：需求文档与原型（§8.2 第 8 条）、内网 VM 运维编排与 dev 弱口令（§8.2 第 9 条）、`AGENTS.md` / `CLAUDE.md`、`.creative-design/` 设计源、工具与验收脚本。内网 IP 与 `admin123` 类口令只作用于本地与内网 VM，公开不影响任何第三方服务。

### 8.2 允许上传（白名单；新增顶层目录必须先在本表登记）

1. 业务代码：后端模块目录、`src/`、`pages.json`、小程序/PC 前端工程——**`frontend/`**（2026-11-09 第 16 批登记：xfdj-user / xfdj-therapist / xfdj-merchant / xfdj-admin 四工程，仅代码/配置/锁文件；构建产物由各工程 `.gitignore` 与根 `.gitignore` 排除）
2. 品牌展示图：`docs/logo/README配图/**`（27 件）；`docs/logo/` 下其余目录与文件（母版、矢量源、应用图标、生成脚本、预览质检、旧版资产等）一律不发布
3. 工程配置：`pom.xml`、`package.json`、`pnpm-lock.yaml`/`package-lock.json`、`vite.config.*`、`tsconfig.json`、`Dockerfile`、`docker-compose.dev.yml`、脱敏后的 `nginx.conf`、`.gitignore`、`README.md`、`LICENSE`（根目录采用 Business Source License 1.1，源码可见、非 OSI 开源；个人学习/研究/教学免费，商用须书面授权，见 README §十五 许可与致谢）；`deploy/` 顶层目录**仅登记** dev 编排基础文件（`Dockerfile`、`docker-compose.dev.yml`、`.env.example`、`mysql/`、`rocketmq/broker.conf` 及配套通用脚本，README §快速开始引用），其余内网运维编排一律见 §8.1
4. 数据库脚本：Flyway 迁移脚本位于 `xfdj-server/xfdj-bootstrap/src/main/resources/db/migration/`（`spring.flyway.locations: classpath:db/migration`，权威见 22 §2.2，仓库根不设 `sql/` 目录）——**只放结构与脱敏种子**；`14-初始化数据.sql` 不得原样搬入，须先脱敏评审
5. 测试：`src/test/**` 与脱敏测试数据（手机号 `138****`、地址虚构）
6. 工程工具脚本：`scripts/`（2026-11-12 登记：`scripts/hooks/pre-commit` 提交闸门自检脚本，多 Agent 克隆后 `git config core.hooksPath scripts/hooks` 启用，见 §6.1 ④）
7. README 配图：`assets/`（2026-11-12 第 17 批登记：`assets/diagrams/` 内系统架构图与订单主链路图的 SVG/PNG 及生成脚本 `build_diagrams.py`，仅承载公开技术架构与业务流程，不含业务参数、接口清单或内部数据；2026-11-17 第 18 批登记：`assets/screenshots/` 内四端核心页面原型截图 PNG 及导出脚本 `shoot.mjs`，人物姓名、电话、地址、订单号均为脱敏占位，不对应真实用户）
8. 需求文档与原型（**2026-11-17 第 19 批登记，用户政策变更**）：`docs/` 全量——45 份需求合同 + `14-初始化数据.sql` + `docs/prototypes/`（原型页面、共享样式、`assets/` 图片、`_partials/` 模板）+ `docs/00-README.md` 索引。**排除**：`docs/logo/` 非配图资产（母版 / 矢量源 / 应用图标 / 旧版）、`docs/prototypes/reference/`（竞品对标截图，版权风险）、`docs/prototypes/node_modules/`。新增 `docs` 文件只需自查一条：**是否含第三方厂商 key**（§8.1 第 1 行），内网 IP 与 dev 弱口令无需处理
9. 内网运维编排与工具脚本（**2026-11-17 第 19 批登记，用户拍板**）：`deploy/` 全量（`local-dev-vm.md`、`docker-compose.single.yml`、`docker-compose.vm.yml`、`gitea-ctl.sh`、`stack.sh`、`open-ports.sh`、`rocketmq/broker.single.conf`、`grafana/`、`loki/`、`prometheus/`、`tempo/`）、`xfdj-server/run-dev.bat` 与 `start-dev-bg.bat`、`scripts/ui-check.py` / `ui-lint.sh` / `doc-link.py`、`.impeccable.md`。理由：内网 IP 与 dev 弱口令（`admin123` / `123456`）只作用于本地与内网 VM，公开不影响任何第三方服务；脚本可复用于读者自建环境
10. AI 指令文件与设计源（**2026-11-17 第 20 批登记，用户拍板**）：`AGENTS.md`、`CLAUDE.md`、`.creative-design/xfdj-logo-system/`（含 `reference/` 下两张东郊到家对标截图，已标注来源）。此前 2026-11-17 的历史剥离只作用于旧提交，不约束新生效的提交

### 8.3 发布流程（2026-11-17 起改为普通推送）

历史清洗后本地 `main` 与 `origin/main` 同源，发布 = **普通 `git push origin main`**，不再使用孤儿快照、不再 `push -f`。

推送前五条自检必须全部为空（任一非空即停手，不许"先推了再说"）。前四条按路径过滤，第五条按内容扫描：

```bash
git ls-files 'docs/logo/*' | grep -v '^docs/logo/README配图/'                            # logo 非配图资产（需求文档已放开，正文不再按路径拦，改由第 5 条按内容扫）
git ls-files | grep -Ei '(^|/)\.env' | grep -v '\.env\.example'                          # 环境文件（.env.example 除外）
git ls-files | grep -E '(^|/)\.(workbuddy|qoder|creative-design|claude|cursor|codex)/'   # AI 工具目录
git ls-files | grep -E '(^|/)(target|node_modules|dist|build|out|unpackage|coverage)/'   # 构建产物
bash scripts/check-secrets.sh --tree                                                     # 第三方凭据内容扫描（§8.1，必须 0 命中）
git status --ignored --short   # 复核忽略清单是否符合预期
```

### 8.4 执行点与兜底

- `.gitignore` 是防止误上传的第一道闸门：**禁止用 `git add -f` 绕过它**（8.2 白名单除外）。
- `AGENTS.md` / `CLAUDE.md` / `.creative-design/` 已于 2026-11-17 重新纳入版本管理（§8.2 第 10 条）；此前的历史剥离只作用于旧提交，不约束新提交。`.gitignore` 仍排除 AI 会话缓存（`.workbuddy/`、`.claude/` 等）与构建产物。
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
9. **组件结构单一来源（partial 机制，2026-11-17 第 148 批）**：`docs/prototypes/_partials/` 是组件结构的唯一定义处；页面只能写成对 marker `<!-- @组件 {参数} -->` … `<!-- /@组件 -->`，marker 内的结构由 `node scripts/build-prototypes.mjs` 生成，**禁止手改**。改组件 = 改一份模板 + 跑一次展开，全站同组件页面同步；`--check` 已挂进 `scripts/ui-lint.sh` 第 4 步，两类漂移直接阻断：区块与模板不一致、marker 之外出现组件结构。规则 1-3 保**样式**同源，本规则保**结构**同源，缺一不可。

新增共享组件前先查 `STYLE-RULES.md` §8 清单，避免出现第二个来源。
