# 心飞到家 · CI/CD 流水线建设与端到端验证手册

> 项目：心飞到家　版本 v1.0　日期 2026-11-14
> 范围：把 `16 §4.1` 的 CI 片段扩写为**完整可落盘的 CI/CD 链路**——触发与分支、阶段与门禁、Runner 与工具链、workflow 全文、Maven 插件与 profile、镜像与制品、凭据注入、部署与回滚、前端 CI、端到端验收标准、故障定位；同时逐项列出需求文档口径与代码实况的差距
> 关联文档：[16-部署与运维手册](16-部署与运维手册.md) · [02-技术选型与架构设计](02-技术选型与架构设计.md) · [13-AI编程规约(大厂级)](13-AI编程规约(大厂级).md) · [17-测试策略与验收标准](17-测试策略与验收标准.md) · [18-灰度发布与应急预案](18-灰度发布与应急预案.md) · [28-非功能指标与压测方案](28-非功能指标与压测方案.md) · [48-运维部署准备与中间件安装清单](48-运维部署准备与中间件安装清单.md) · [49-M1验收清单](49-M1验收清单.md) · [50-开发测试单机Docker部署与验证手册](50-开发测试单机Docker部署与验证手册.md) · [12-文件管理说明](12-文件管理说明.md)
> 编号说明：按 `12 §3.1` 末尾续号；`47`/`48`/`49`/`50` 已被占用，故本文编号 **51**；`43` 保留空号。
> 性质说明：本文是把 `50 §11` 的手工端到端验证**自动化**的配套文档，不覆盖 `48`（生产准备清单）、`50`（单机手工部署）任何结论。本文只新增这一份文档，不改仓库内任何现有配置文件；§3/§4/§5 给出的配置全文按标注路径落盘即可使用，其中标「待确认」的值必须先拍板。
> 机密等级：`docs/` 内部资料，按 `AGENTS §8.1` 严禁上传 Gitee。

---

## 1. 定位、依据与适用边界

### 1.1 本文解决什么问题

`16 §4.1` 只给了一个 4 阶段 workflow 片段和一个 deploy 片段，`28 §10.4` 另给了一个性能回归 workflow，`02 §9` 又给了一份四段流水线文字描述，`13 §10.1` 给了第三套四阶段图。三者**阶段划分、门禁阈值、部署方式互不相同**，且仓库里没有任何一条流水线命令当前能直接跑通。

本文做三件事：

1. 把散落在 `02`、`11`、`13`、`16`、`17`、`18`、`28` 的 CI/CD 口径按「触发 → 构建 → 门禁 → 制品 → 部署 → 验证 → 回滚」串成一条完整链路，逐项标出处。
2. 给出**可直接落盘的完整配置全文**（workflow、Maven 插件与 profile、settings 模板、部署脚本、前端 workflow），并明确每段是「需求文档原文」还是「按原文补齐的编排项」。
3. 给出与 `49`、`50` 号清单对齐的**端到端验收判据**，以及代码实况差距清单与全部待确认项。

### 1.2 与相邻文档的关系

**表 1-1　三份部署/CI 文档的职责边界**

| 文档 | 面向 | 部署形态 | 本文关系 |
|---|---|---|---|
| [48-运维部署准备与中间件安装清单](48-运维部署准备与中间件安装清单.md) | 运维/生产准备 | 按 `16 §3.1` 生产 compose 基线、分服务资源规格 | 本文不改其 33 项待确认裁决；其第 20/24 项（Gitea 体系/SonarQube 规格）在本文 §9 沿用 |
| [50-开发测试单机Docker部署与验证手册](50-开发测试单机Docker部署与验证手册.md) | 开发/测试单机 | 1 台 VM，`mysql + redis + app` 默认栈，宿主机只留 Docker | `50 §11` 的 A–F 组手工验收，是本文 §7 自动化验收的判定来源；`50 §1.2` 明确「CI/CD 不部署」，指**该单机环境不装 CI 服务**，与本文「建设 CI 流水线」不矛盾 |
| [49-M1验收清单](49-M1验收清单.md) | M1 验收 | — | 其 P1/W2/R1/R4「待环境验证」项，在本文 §7.3 映射到流水线阶段 |
| 本文（51） | 开发/运维/CI 建设 | CI Runner 侧构建 + 单 VM 部署 | 把上述手工动作固化为流水线；不引入需求文档未提及的中间件 |

### 1.3 信息判定口径（全文统一）

**表 1-2　四类标记的含义**

| 标记 | 含义 | 处理方式 |
|---|---|---|
| 文档原文 | 需求文档逐字复制的命令、阈值、版本 | 原样保留，标 `编号 §章节` |
| 代码实况 | 2026-11-14 对仓库文件/配置的实查结论 | 标文件路径，不推断 |
| 编排补齐 | 需求文档已提及该能力，但缺 workflow 结构/顺序/变量闭环 | 给出配置，逐项注明出处或「待确认」 |
| 待确认 | 需求文档未写、或两份以上文档互相冲突 | 集中列于 §9，不自行补值 |

外部核实仅用于**工具语法事实**（Gitea Actions 上下文变量名、包仓库认证限制），见 §4.4；不作为技术选型或版本依据。

### 1.4 明确排除

**表 1-3　本文不讨论的内容**

| 排除项 | 依据 |
|---|---|
| K8s / HPA / 多实例 / 多 AZ / 注册中心 / 网关 / 熔断看板 | `16 §1`、`02 §8`：M4 后规划 |
| MySQL 主从、Redis 哨兵、Dledger 集群 | `16 §1`：M4 后规划（`48` 号已登记里程碑冲突） |
| KMS / HSM / Vault / SealedSecret | `26 §3.4`：一期环境变量 / Docker Secrets，二期引入；`48` 号待确认第 25 项 |
| 生产 TLS/HSTS/SSL Labs、等保、渗透 | `16 §2/§8`、`18 §2.3`；本文 CI 不做安全加固类门禁 |
| 新增需求文档未提及的中间件、插件版本、镜像 tag、资源规格 | 沿用前序文档纪律：不臆造、不补齐 |

---

## 2. 现状盘点：文档口径 vs 代码实况

### 2.1 需求文档中的 CI/CD 口径索引

**表 2-1　CI/CD 口径出处总表**

| 出处 | 写明的口径 | 本文落点 |
|---|---|---|
| `16 §4.1` | Gitea Actions workflow：`self-hosted`、checkout@v4、setup-java@v4（JDK 25 temurin）、cache@v4、`mvn compile checkstyle:check@strict sonar:sonar -Dsonar.projectKey=xfdj`、`mvn test -Pcoverage`（`SPRING_PROFILES_ACTIVE=test`）、`mvn jacoco:check`、`mvn package jib:build -Pprod -Djib.to.image=registry.local/xfdj/xfdj-server -Djib.to.tags=${{ github.ref_name }},${{ github.sha }}`；deploy job `needs: build`、`if: github.ref == 'refs/heads/main'`、`cd /opt/xfdj` → `docker compose pull app` / `up -d --remove-orphans` / `curl -fsS http://127.0.0.1:8080/actuator/health \| grep '"UP"'` | §3.5 清单 3-1、清单 3-2 |
| `16 §4.1` Jib 要点 | `from.image=eclipse-temurin:25-jre`；`to.image` 指 Gitea Packages registry；`to.tags` = git tag + commit sha，禁 latest；认证走 `~/.m2/settings.xml <servers>` 或 `jib.to.auth.*`，禁写死 pom；CI 机器无需 Docker daemon / 无 Dockerfile；本地用 `jib:dockerBuild`；JVM 参数走 `jib.container.jvmFlags` | §3.6、§4.1、§4.3 |
| `16 §4.2` | Blocker=0、Critical=0、新增覆盖率 ≥80%（Application 层）、新增重复率 ≤3%、Major 新增 ≤5 个/次，违规 `pipeline fails` | §3.3 表 3-3 |
| `16 §3.2` | `APP_TAG=v1.0.0  # = git tag（CI 部署时注入），禁 latest`；`.env` 禁止入库 | §4.1、§9 #8 |
| `16 §3.1` | `image: registry.local/xfdj/xfdj-server:${APP_TAG}`；app 容器由 CI 用 Jib 构建推送，服务器只做 `pull + up -d`；Loki driver；禁 latest | §4.1、§5.1 |
| `16 §5` / `16 §6.3` | M1 上线 Checklist（15 项）；每周「Sonar 全量扫描 / 日志归档 / 性能测试」手动触发 | §7.2、§9 #24 |
| `02 §8` | 延续现有体系：Gitea + Act-Runner → Jib（`mvn package jib:build`，无需 Docker daemon）→ 服务器 `docker compose pull + up -d`；制品走 Gitea Packages（Maven + npm 双 registry）；K8s 为 M4 后规划 | §4.2 |
| `02 §9` | 流水线四段：`lint+compile（Checkstyle P3C/Spotless/enforcer）→ test（单测+Testcontainers 集成+JaCoCo 卡点：整体 ≥70% / Domain ≥90% / Application ≥80%）→ package+jib 镜像（tag=git tag，禁 latest）→ deploy（ssh compose 滚动）`；按 commit 前缀分流前端/后端；Conventional Commits + commitlint | §3.1、§9 #5/#15 |
| `02 §4.4` | `shared` 走 Gitea 私有 npm 包；CI 拉取 springdoc OpenAPI → `openapi-typescript` 生成类型包；CI 集成 `miniprogram-ci` 上传体验版；ESLint(flat config)+Prettier+husky 提交卡点 | §6 |
| `02 §4.1` / `05 §2` | JDK Eclipse Temurin 25 (LTS)、enforcer 锁版本、镜像 `temurin:25-jre`；质量门禁 Checkstyle(P3C)+Spotless+enforcer+JaCoCo+commitlint 全部进 CI | §3.4、§3.6 |
| `11 §6` / `11 §7.1` | M4 任务「CI/CD 流水线：Gitea + Act Runner」；交付验收：SonarQube 阻断问题=0、整体 ≥70% / Domain ≥90% / Application ≥80%、Swagger 全可访问、敏感信息无硬编码 | §3.3、§7.2 |
| `13 §9.2` / `13 §10` | Domain ≥90% 行、Application ≥80% 行、Infrastructure ≥50%、Interface ≥30%；覆盖率不达标阻断合并；四阶段图含 OWASP 依赖漏洞扫描、Testcontainers/newman 集成测试、`docker build → push` + `ssh 登录生产 → 滚动重启`；Sonar 重复率 >3% 为**警告** | §3.3、§9 #4/#5/#10 |
| `17 §2` / `17 §6.1` | JaCoCo：Domain <90% fail、Application <80% fail、Sonar 阻断漏洞 >0 fail、新增 URL/Service 单测 <60% warn、Pitest 变异分 <70% warn；部署验收「docker compose up 全绿；CI/CD pipeline 全 pass」 | §3.3、§7.1 |
| `18 §2.1` / `18 §3` | 发布检查：CI/CD pipeline 全绿（单测 + 覆盖率 + SonarQube + 集成测试 4 项全 PASS）、语义化版本 `v{major}.{minor}.{patch}` + tag 已打；回滚判据与「≤5 分钟」回滚步骤 | §5.2、§7.4 |
| `28 §10.1–10.4` | JMH 基线对比脚本 `scripts/ci/perf-compare.js`、`.benchmark/jmh-baseline.json`、`target/jmh-results.json`、阈值 0.20；`perf-regression.yml`（PR、`paths: xfdj-modules/**`、`runs-on: ubuntu-latest`、`mvn -B -Pbenchmark test-compile exec:java`、upload-artifact@v4）；工具链「Maven + Gitea Act-Runner（项目无 Gradle）」 | §3.5 清单 3-3 |
| `10 §7` | 分支模型唯一权威：`main`（PR+review+CI 通过）/ `develop`（PR+review）/ `feature/*` / `hotfix/*`（PR+2 人 review）；命名 `feature/{迭代代号}-{任务编号}/{简短描述}` | §3.2 |
| `README` / `AGENTS §6` | commit message 中文 `type: 简述`（含 `ci`）；`git config core.hooksPath scripts/hooks` 启用 pre-commit；`docs/*` 不上传 Gitee | §2.2、§4.3 |

### 2.2 代码库实况（2026-11-14 实查）

**表 2-2　CI/CD 相关文件存在性**

| 路径 | 期望内容（依据） | 实查结果 | 影响 |
|---|---|---|---|
| `.gitea/workflows/build.yml` | `16 §4.1` 主流水线 | **不存在**（无 `.gitea/`、无 `.github/`） | 无任何自动构建 |
| `.gitea/workflows/perf-regression.yml` | `28 §10.4` 性能回归 | **不存在** | 无性能门禁 |
| `.gitea/workflows/frontend.yml` | `02 §4.4/§9` 前端 CI | **不存在** | 前端未进流水线 |
| `xfdj-server/pom.xml` 的 `jib-maven-plugin` | `16 §4.1` / `02 §8` | **不存在**；`<build>` 仅 `maven-compiler-plugin`（注解处理器链）与 `maven-enforcer-plugin`（`[25,26)`） | `jib:build` 无法执行 |
| `checkstyle` / `jacoco` / `sonar` / `spotless` / `spotbugs` / `owasp` 插件 | `16 §4.1`、`13 §10.1`、`02 §9` | **全部不存在** | 静态检查与覆盖率命令无法执行 |
| `-Pcoverage` / `-Pprod` / `-Pbenchmark` profile | `16 §4.1`、`28 §10.4` | **全部不存在**（grep `profile` 无命中） | 三条 `mvn` 命令报 profile 不存在 |
| `checkstyle:check@strict` 的 execution id `strict` | `16 §4.1` | **不存在** | 该 goal 无法解析 |
| `scripts/ci/perf-compare.js` | `28 §10.1/§10.4` | **不存在**（`scripts/` 只有 `generate-postman.mjs` 与 `hooks/`） | 性能对比步骤失败 |
| `.benchmark/jmh-baseline.json`、`target/jmh-results.json` | `28 §10.4` | **不存在**（`target/` 被忽略） | 基线步骤降级为 `echo "[]"`，对比恒跳过 |
| `deploy/Dockerfile`、`deploy/.dockerignore` | `50 §3` 给出的单机构建方案 | **不存在**（`deploy/` 只有 `.env.example`、`docker-compose.dev.yml`、`mysql/`、`rocketmq/`） | `16 §4.1` 的 Jib 路线无需 Dockerfile；`50` 号方案未落盘 |
| `~/.m2/settings.xml`（CI Runner 侧） | `16 §4.1` Jib 认证 | 仓库内**无模板**；`.gitignore` 排除凭据类文件 | 推送 `registry.local` 会认证失败 |
| `docs/postman/xfdj-m1.postman_collection.json` | `11 §3 Week1`、`13 §10.1` newman | **本地存在**（332 KB，153 端点/40 Controller）；但 `.gitignore` 有 `docs/*`，`AGENTS §8.1` 禁止上传 Gitee | CI checkout 后取不到该集合 |
| `scripts/hooks/pre-commit` | `AGENTS §6.1④` | **存在**，拦截未被忽略的 `docs/`、凭据、构建产物 | 新 workflow 文件不在拦截清单，可正常提交 |
| `git remote origin` | `02 §8` Gitea 体系 | **实为 `https://gitee.com/itxinfei/xfdj.git`** | 见 §9 #1：触发源待确认 |
| `frontend/` 下四个工程的 `package.json` | `02 §4.4` | 四工程均存在；`xfdj-user`/`xfdj-therapist` 有 `openapi`/`build`/`type-check`/`lint`/`test`；仅这两端有 `packageManager`，四端 `engines` 值不同（详见 §6），与 `README §0` 口径差异见 §9 #30 | 前端脚本可直接调用 |

### 2.3 流水线命令可执行性

**表 2-3　`16 §4.1` / `28 §10.4` 命令逐条判定**

| # | 命令 | 出处 | 当前可执行性 | 前置条件 |
|---|---|---|---|---|
| 1 | `mvn compile checkstyle:check@strict sonar:sonar -Dsonar.projectKey=xfdj ...` | `16 §4.1` | **否** | 需 checkstyle/sonar 插件、`strict` execution、SonarQube 服务与 token |
| 2 | `mvn test -Pcoverage` | `16 §4.1` | **否** | 需 `coverage` profile（JaCoCo agent + surefire 配置） |
| 3 | `mvn jacoco:check` | `16 §4.1` | **否** | 需 `jacoco-maven-plugin` 与 rule 阈值 |
| 4 | `mvn package jib:build -Pprod -Djib.to.image=...` | `16 §4.1` | **否** | 需 `jib-maven-plugin`、`prod` profile、registry 认证 |
| 5 | `APP_TAG=... docker compose pull app` / `up -d --remove-orphans` | `16 §4.1` | **否** | 需 `/opt/xfdj` 下有 `16 §3.1` compose 文件与 `.env`；当前仓库只有 `docker-compose.dev.yml` |
| 6 | `curl -fsS http://127.0.0.1:8080/actuator/health \| grep '"UP"'` | `16 §4.1` | **条件成立时可执行** | 需 app 容器监听 8080 且 actuator health 暴露（50 号 §8 已按此验证） |
| 7 | `mvn -B -Pbenchmark test-compile exec:java` | `28 §10.4` | **否** | 需 `benchmark` profile、JMH 基准代码、`exec-maven-plugin` |
| 8 | `node scripts/ci/perf-compare.js ...` | `28 §10.4` | **否** | 需 `scripts/ci/perf-compare.js` 与 `minimist` 依赖（28 §10.2 原文用 `require('minimist')`） |
| 9 | `docker compose -f infra up` + `newman` | `13 §10.1` | **否** | 需 infra compose 文件与可入库的 Postman 集合 |
| 10 | `pnpm lint` / `pnpm type-check` / `pnpm build` | `02 §9`、`package.json` | **是**（脚本真实存在） | 需 Node 22.18+/24.12+ 与 pnpm 10.10.0 |

> 结论：**需求文档已定义完整流水线，但仓库尚无一条 CI 命令可直接跑通**。§3.6、§10 的落地清单把这些前置条件逐项拆开，避免「照抄 workflow 后全线报红」。

**清单 2-1　端到端链路拓扑（`02 §8` / `16 §4.1` / `13 §10.1` 合并，冲突见 §9）**

```text
  开发者 push / PR（10 §7 分支模型）
        │
        ▼
  [代码托管]  Gitea 实例（16 §4.1 / 02 §8 口径）
        │     实况：git remote = gitee.com/itxinfei/xfdj.git  → 待确认 #1
        ▼
  [Runner]   Act-Runner, runs-on: self-hosted（16 §4.1）
        │     28 §10.4 另写 ubuntu-latest        → 待确认 #6
        ├─ checkout@v4 → setup-java JDK25 → cache@v4（16 §4.1）
        ├─ Stage 1 静态检查  Checkstyle + SonarQube（16 §4.1 / 02 §9 / 13 §10.1）
        ├─ Stage 2 编译+单测+JaCoCo 门禁（16 §4.1 / 13 §9.2 / 17 §2）
        ├─ Stage 3 集成测试  Testcontainers / newman（13 §10.1 / 18 §2 #2）→ 需 Docker daemon，待确认 #10
        ├─ Stage 4 镜像      mvn package jib:build（无需 daemon）→ registry.local/xfdj/xfdj-server
        │                      制品：Gitea Packages（Maven + npm 双 registry，02 §8）
        ▼
  [部署主机]  /opt/xfdj（16 §4.1 deploy 段，单 VM Docker Compose）
        ├─ docker compose pull app && up -d --remove-orphans
        ├─ curl actuator/health == "UP"
        ├─ 部署后验收：Swagger / Flyway / 登录链路（50 §11 → 本文 §7）
        └─ 异常 → 18 §3 回滚到上一 image tag
```

---

## 3. 流水线完整设计

### 3.1 阶段矩阵

**表 3-1　CI/CD 阶段、命令、产物与失败处置**

| Stage | 名称 | 需求文档写明的动作 | 命令/工具 | 产物 | 失败处置 | 出处 |
|---|---|---|---|---|---|---|
| 0 | 触发与检出 | push / PR；`10 §7` 分支保护；checkout@v4、setup-java@v4（25/temurin）、cache@v4（`.m2/repository`） | Gitea Actions | 工作区、JDK 25、Maven 缓存 | 中断 | `16 §4.1`、`10 §7` |
| 1 | 静态检查 | Checkstyle + SonarQube；`02 §9` 另含 Spotless/enforcer；`13 §10.1` 另含 SpotBugs/OWASP 漏洞扫描 | `mvn compile checkstyle:check@strict sonar:sonar -Dsonar.projectKey=xfdj -Dsonar.java.checkstyle.reportPaths=target/checkstyle-result.xml` | `checkstyle-result.xml`、Sonar 报告 | pipeline fails | `16 §4.1`、`16 §4.2`、`02 §9`、`13 §10.1` |
| 2 | 编译与单测 | `SPRING_PROFILES_ACTIVE=test`；JaCoCo 卡点 | `mvn test -Pcoverage` → `mvn jacoco:check` | surefire 报告、`jacoco.xml`/`jacoco.exec` | 编译失败/测试失败/覆盖率不足均 fails | `16 §4.1`、`13 §9.2`、`17 §2` |
| 3 | 集成测试 | `13 §10.1`：`docker-compose -f infra` + newman 跑 Postman；`02 §9`：Testcontainers 集成；`18 §2 #2` 要求「集成测试 PASS」 | Testcontainers、newman | API 回归报告 | 关键 API 失败 → fails | `13 §10.1`、`02 §9`、`18 §2.1 #2` |
| 4 | 镜像构建与推送 | Jib 分层镜像；`to.tags` = git tag + commit sha；禁 latest；基础镜像 `eclipse-temurin:25-jre` | `mvn package jib:build -Pprod -Djib.to.image=registry.local/xfdj/xfdj-server -Djib.to.tags=...` | OCI 镜像（推 Gitea Packages） | 认证/网络失败 → fails | `16 §4.1`、`02 §8` |
| 5 | 部署 | `needs: build`、`if: github.ref == 'refs/heads/main'`；服务器只 `pull + up -d` | `cd /opt/xfdj` → `APP_TAG=... docker compose pull app` → `up -d --remove-orphans` | 运行中的 app 容器 | health 非 `UP` → 按 `18 §3` 回滚 | `16 §4.1`、`16 §3.1` |
| 6 | 部署后验证 | actuator health；Swagger/OpenAPI；`49`/`50` 号端到端项 | `curl -fsS .../actuator/health \| grep '"UP"'`；§7 命令集 | 验收记录 | 不通过 → 回滚 | `16 §4.1`、`16 §5 #10`、`17 §6.1` |
| 附 | 性能回归（独立 workflow） | PR 到 `main`/`release/*`、`paths: xfdj-modules/**`；JMH 退化 >20% 拒绝合入 | `mvn -B -Pbenchmark test-compile exec:java` + `node scripts/ci/perf-compare.js` | `target/jmh-results.json`、artifact | 退化 >20% → 退出码 1 | `28 §10.1–10.4` |
| 附 | 前端 CI（独立 workflow） | openapi 类型包、四端 lint/type-check/build、shared 私有 npm 包、`miniprogram-ci` 体验版 | `pnpm` 脚本 | 静态产物 / npm 包 | 构建失败 → fails | `02 §4.4`、`02 §9` |
| 附 | 人工周期任务 | 每周 Sonar 全量扫描、日志归档、wrk2 短压 | 手动触发 | 扫描/压测报告 | — | `16 §6.3`、`48 §6` |

### 3.2 触发与分支矩阵

**表 3-2　触发事件 × 分支 × 执行范围**

| 事件 | 分支/路径 | 执行内容 | 部署 | 出处 |
|---|---|---|---|---|
| `push` | 任意分支 | `16 §4.1` build job（原文 `on: [push, pull_request]` 未限定分支） | 否 | `16 §4.1` |
| `pull_request` | 任意分支 | build job；`10 §7` 要求 `main`/`develop` 强制 PR + review + CI 通过 | 否 | `16 §4.1`、`10 §7` |
| `push` | `refs/heads/main` | build job 成功后 deploy job（`needs: build`） | **是**（`cd /opt/xfdj`） | `16 §4.1` |
| `pull_request` | `branches: [main, release/*]` + `paths: xfdj-modules/**` | perf-regression workflow | 否 | `28 §10.4` |
| `push` / `pull_request` | 前端路径 | 前端 CI：`02 §9` 写「按 commit 前缀分流前端/后端」 | 否 | `02 §9`（与 `README` 中文 commit 规约冲突，§9 #15） |
| `release` / tag | `v{major}.{minor}.{patch}` | `18 §2 #6` 要求 tag 已打；`16 §3.2` 写 `APP_TAG = git tag` | 待确认 | `18 §2.1 #6`、`16 §3.2`、`16 §4.1`（§9 #8） |

> `10 §7` 分支模型是唯一权威：`main / develop / feature/* / hotfix/*`，命名 `feature/{迭代代号}-{任务编号}/{简短描述}`；`AGENTS §6.1②` 另给 `feat/<模块>-<任务简述>`。两者并存，§9 #16 登记。

### 3.3 质量门禁阈值汇总（含冲突）

**表 3-3　四份文档的门禁对照**

| 检查项 | `16 §4.2` | `13 §9.2/§10.2` | `17 §2` | `11 §7.1` / `02 §9` | 本文处置 |
|---|---|---|---|---|---|
| Sonar Blocker | = 0，fails | 阻断 ≥ 0 → 失败 | > 0 → pipeline fail | 阻断问题 = 0 | 按 `16 §4.2` 硬门禁；口径一致 |
| Sonar Critical | = 0，fails | 阻断 ≥ 0 → 失败 | 同上 | — | 同上 |
| 新增代码覆盖率 | ≥ 80%（Application 层），fails | 覆盖率 < 80% → 失败 | Application < 80% fail | Application ≥ 80% | 以「Application 层 ≥80%」为准 |
| 整体覆盖率 | 未写 | 未写 | 未写 | ≥ 70%（`11 §7.1`、`02 §9`） | 补入 JaCoCo 总阈值，出处 `11 §7.1` |
| Domain 层覆盖率 | 未写 | ≥ 90% 行 / ≥85% 分支 / 关键点 100% | < 90% fail | ≥ 90% | 补入，出处 `13 §9.2` / `17 §2` |
| Infrastructure / Interface | 未写 | ≥50% / ≥30%（SHOULD） | 未写 | 未写 | 标注为 SHOULD，不作 fail 判据 |
| 新增重复率 | ≤ 3%，**fails** | > 3% **警告** | 未写 | 未写 | **冲突 → §9 #4，落地前必须拍板** |
| Major 新增 | ≤ 5 个/次，fails | 未写 | 未写 | 未写 | 按 `16 §4.2` |
| 圈复杂度 / 方法长度 / 类长度 | 未写 | >10 / >50 行 / >500 行为警告 | 未写 | 未写 | 警告，不阻断 |
| 新增 URL/Service 单测 | 未写 | 未写 | < 60% → warn | 未写 | warn |
| Pitest 变异分 | 未写 | 未写 | < 70% → warn | 未写 | warn |
| OWASP 高危 CVE | 未写 | → 失败 | 未写 | 未写 | **冲突 → §9 #5**；`13 §10.1` 要求纳入 Stage 1，`16 §4.1` 无此步 |
| JMH 性能退化 | 未写 | 未写 | 未写 | `28 §10.1` > 20% 拒绝合入 | 独立 workflow，按 `28 §10.4` |
| 集成测试 | 未写 | newman 关键 API 失败 → 失败 | 未写 | `18 §2 #2` 4 项全 PASS | **冲突 → §9 #5**；`16 §4.1` 无 Stage 3 |

> 落地原则：**同一检查项只实现一份规则**，阈值取「多份文档一致值」；仅一处写明的按该处实现；互相冲突的一律挂 §9 待确认，不自行选边。

### 3.4 Runner 与工具链

**表 3-4　Runner / 构建工具基线**

| 组件 | 文档写明的版本 | 实况 | 出处 |
|---|---|---|---|
| JDK | Eclipse Temurin **25 (LTS)**；`maven-enforcer` `[25,26)` | `pom.xml` `java.version=25` / `maven.compiler.release=25`，enforcer 已配置 | `02 §4.1`、`16 §4.1`、`xfdj-server/pom.xml` |
| Maven | **3.9+**（仓库未带 wrapper，需本机安装） | 无 `mvnw` | `README §0` |
| Node.js | `README §0`：**22.18+ 或 24.12+**（PC 端 `engines`） | 实查 PC 两端 `engines.node = ^22.18.0 \|\| >=24.12.0`；uni-app 两端为 `>=20` | `README §0`、`frontend/*/package.json` |
| pnpm | `README §0`：**10.x**，且称四工程 `packageManager` 均为 `pnpm@10.10.0` | 实查仅 `xfdj-user`/`xfdj-therapist` 有 `packageManager: pnpm@10.10.0`（另有 `engines.pnpm >=9`）；PC 两端无该字段 → §9 #30 | `README §0`、`frontend/*/package.json` |
| 基础镜像 | `eclipse-temurin:25-jre` | `16 §4.1` Jib `from.image` | `16 §4.1`、`02 §4.1` |
| Docker / Compose | 版本待确认（仅 `23 §10.1` 示例 compose file version `"3.8"`） | 部署主机需 Docker 引擎；CI 机器按 `16 §4.1` 无需 daemon（Jib） | `16 §4.1`、`48 §4 #1` |
| Gitea / Act-Runner / SonarQube / Gitea Packages / `registry.local` | **全部待确认**（「延续现有体系」，未写版本、节点、资源、是否已存在） | 仓库内无相关配置 | `16 §4.1`、`02 §8`、`11 §6`、`48 §4 #20/#24` |
| `jib-maven-plugin` / `jacoco` / `checkstyle` / `sonar` / `spotless` / `spotbugs` / `owasp` / `newman` / `commitlint` / `miniprogram-ci` / `openapi-typescript` | **全部待确认**（`02 §4.1` 只列工具名，未钉插件版本） | pom 中无对应插件 | `02 §9`、`13 §10.1`、`48 §4 #20/#24` |

> `13 §15.2` 要求新增依赖走审批、禁区间版本；**上表所有「待确认」插件版本必须按该门禁钉版后填入，本文不代填**。

### 3.5 workflow 全文

**清单 3-1　`.gitea/workflows/build.yml` 基线原文（逐字复制 `16 §4.1`，不改一字）**

```yaml
# .gitea/workflows/build.yml
name: xfdj CI/CD
on: [push, pull_request]

jobs:
  build:
    runs-on: self-hosted
    env:
      MAVEN_OPTS: >-
        -Dmaven.repo.local=.m2/repository
    steps:
      - uses: actions/checkout@v4

      - name: Set up JDK 25
        uses: actions/setup-java@v4
        with: { java-version: '25', distribution: 'temurin' }

      - name: Cache Maven
        uses: actions/cache@v4
        with:
          path: .m2/repository
          key: maven-${{ hashFiles('**/pom.xml') }}

      - name: Static Analysis (Sonar + Checkstyle)
        run: >
          mvn compile
          checkstyle:check@strict
          sonar:sonar
          -Dsonar.projectKey=xfdj
          -Dsonar.java.checkstyle.reportPaths=target/checkstyle-result.xml

      - name: Compile + Test (单测)
        run: mvn test -Pcoverage
        env:
          SPRING_PROFILES_ACTIVE: test

      - name: Coverage Gate
        run: >
          mvn jacoco:check

      - name: Package + Jib 镜像构建推送（无需 Docker daemon / Dockerfile）
        run: >
          mvn package jib:build -Pprod
          -Djib.to.image=registry.local/xfdj/xfdj-server
          -Djib.to.tags=${{ github.ref_name }},${{ github.sha }}
        # 镜像认证走 settings.xml <servers> 或 CI 密钥环境变量，不落仓库

  deploy:
    needs: build
    if: github.ref == 'refs/heads/main'
    runs-on: self-hosted
    steps:
      - name: Deploy Docker Compose（pull + up）
        run: |
          cd /opt/xfdj
          APP_TAG=${{ github.ref_name }} docker compose pull app
          APP_TAG=${{ github.ref_name }} docker compose up -d --remove-orphans
          curl -fsS http://127.0.0.1:8080/actuator/health | grep '"UP"'
```

> 该片段是**需求文档原文**，也是 `48 §6` 清单 6-1 的出处。它不能直接执行的原因见表 2-3；`${{ github.* }}` 在 Gitea Actions 中可用（§4.4 官方核实），但 `APP_TAG` 取值与 `16 §3.2`「= git tag」冲突（§9 #8）。清单 3-2 按原文补齐顺序与变量闭环，不新增需求文档未提及的工具。

**清单 3-2　`.gitea/workflows/build.yml` 修订完整版（编排补齐项逐行注明出处）**

```yaml
# .gitea/workflows/build.yml
# 基线：16 §4.1；补齐项出处见每行注释；「待确认」项见 51 §9，落地前须拍板。
name: xfdj CI/CD

on:
  push:
  pull_request:

jobs:
  build:
    runs-on: self-hosted                       # 16 §4.1（28 §10.4 用 ubuntu-latest → §9 #6）
    defaults:
      run:
        working-directory: xfdj-server         # 仓库根下后端模块目录（代码实况）
    env:
      MAVEN_OPTS: -Dmaven.repo.local=.m2/repository   # 16 §4.1
    steps:
      - name: Checkout
        uses: actions/checkout@v4              # 16 §4.1

      - name: Set up JDK 25
        uses: actions/setup-java@v4            # 16 §4.1
        with:
          java-version: '25'
          distribution: temurin

      - name: Cache Maven
        uses: actions/cache@v4                # 16 §4.1
        with:
          path: xfdj-server/.m2/repository
          key: maven-${{ hashFiles('xfdj-server/**/pom.xml') }}

      # Stage 1 —— 静态检查（16 §4.1 / 02 §9 / 13 §10.1）
      # 待确认 #5：是否纳入 Spotless / SpotBugs / OWASP；插件版本待确认（§9 #18）
      - name: Static Analysis (Sonar + Checkstyle)
        env:
          SONAR_TOKEN: ${{ secrets.SONAR_TOKEN }}          # 16 §4.1「认证不落仓库」
          SONAR_HOST_URL: ${{ vars.SONAR_HOST_URL }}       # SonarQube 地址待确认（§9 #17）
        run: >
          mvn compile
          checkstyle:check@strict
          sonar:sonar
          -Dsonar.projectKey=xfdj
          -Dsonar.java.checkstyle.reportPaths=target/checkstyle-result.xml

      # Stage 2 —— 编译 + 单测 + 覆盖率门禁（16 §4.1 / 13 §9.2 / 17 §2 / 11 §7.1）
      # -Pcoverage / jacoco:check 需先按 §3.6 落地插件与 profile（表 2-3 #2/#3）
      - name: Compile + Test
        env:
          SPRING_PROFILES_ACTIVE: test         # 16 §4.1
        run: mvn test -Pcoverage

      - name: Coverage Gate
        run: mvn jacoco:check                 # 阈值表见 §3.3；冲突项 §9 #4/#5

      # Stage 3 —— 集成测试（13 §10.1 / 18 §2.1 #2；16 §4.1 未含）
      # 待确认 #10：Testcontainers 需要 Docker daemon，与「CI 机器无需 Docker daemon」并存
      # 待确认 #2：docs/postman/*.json 被 .gitignore 排除，newman 集合需另定存放位置
      # 下列两步在 §9 #2/#5/#10 拍板前保持注释，不擅自启用
      # - name: Integration Test (Testcontainers)
      #   run: mvn verify -Pintegration
      # - name: API Regression (newman)
      #   run: newman run <集合路径> --env-var baseUrl=http://127.0.0.1:8080

      # Stage 4 —— Jib 镜像（16 §4.1 / 02 §8）
      # JIB_REGISTRY_USER / JIB_REGISTRY_TOKEN 来自 CI Secrets；Gitea 推 OCI 需 PAT（§4.4）
      - name: Package + Jib Image
        env:
          JIB_REGISTRY_USER: ${{ secrets.JIB_REGISTRY_USER }}
          JIB_REGISTRY_TOKEN: ${{ secrets.JIB_REGISTRY_TOKEN }}
        run: >
          mvn package jib:build -Pprod
          -Djib.to.image=registry.local/xfdj/xfdj-server
          -Djib.to.tags=${{ github.ref_name }},${{ github.sha }}
          -Djib.to.auth.username=$JIB_REGISTRY_USER
          -Djib.to.auth.password=$JIB_REGISTRY_TOKEN

      - name: Upload build reports
        uses: actions/upload-artifact@v4      # 28 §10.4 已有该 action
        with:
          name: xfdj-build-reports
          path: |
            xfdj-server/**/target/surefire-reports/
            xfdj-server/**/target/site/jacoco/

  deploy:
    needs: build                             # 16 §4.1
    if: github.ref == 'refs/heads/main'      # 16 §4.1（与 10 §7 分支保护配套）
    runs-on: self-hosted
    steps:
      # 待确认 #9：deploy 在 Runner 本机 /opt/xfdj 还是 ssh 到目标主机（16 §4.1 vs 02 §9/13 §10.1）
      # 待确认 #8：APP_TAG 取 ref_name（=main）还是语义化 git tag（18 §2 #6 / 16 §3.2）
      - name: Deploy Docker Compose（pull + up）
        run: |
          cd /opt/xfdj
          APP_TAG=${{ github.ref_name }} docker compose pull app
          APP_TAG=${{ github.ref_name }} docker compose up -d --remove-orphans
          curl -fsS http://127.0.0.1:8080/actuator/health | grep '"UP"'
```

> 清单 3-2 相对原文只补了三类内容：① 工作目录与缓存路径随仓库目录结构纠正（代码实况）；② Secrets 注入与制品归档（`16 §4.1` / `28 §10.4` 已有动作）；③ `13 §10.1` / `18 §2 #2` 已写明但原文缺失的集成测试位置（保持注释，不启用）。**没有新增任何中间件、插件、版本或阈值**。

**清单 3-3　`.gitea/workflows/perf-regression.yml`（逐字复制 `28 §10.4`）**

```yaml
# .gitea/workflows/perf-regression.yml
name: xfdj perf-regression
on:
  pull_request:
    branches: [main, release/*]
    paths:
      - 'xfdj-modules/**'

jobs:
  perf-check:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
        with: { fetch-depth: 0 }  # 需要拉取 main 分支基线

      - name: Set up JDK 25
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '25'
          cache: maven

      - name: Download baseline results
        run: |
          git show main:.benchmark/jmh-baseline.json > /tmp/jmh-baseline.json 2>/dev/null \
            || echo "[]" > /tmp/jmh-baseline.json

      - name: Run JMH Benchmark
        run: mvn -B -Pbenchmark test-compile exec:java

      - name: Compare with baseline
        run: node scripts/ci/perf-compare.js \
          --baseline /tmp/jmh-baseline.json \
          --current target/jmh-results.json \
          --threshold 0.20 \
          --benchmarks "benchmarkOrderCreation,benchmarkUserLogin,benchmarkLbsQuery"

      - name: Upload results
        uses: actions/upload-artifact@v4
        with:
          name: jmh-results
          path: target/jmh-results.json
```

> 执行前置：`-Pbenchmark`、`scripts/ci/perf-compare.js`（`28 §10.2` 全文）、`minimist` 依赖、`.benchmark/jmh-baseline.json`、`xfdj-benchmark` 模块（`28 §9` 注：基准代码放 `xfdj-benchmark` 模块或 `src/test/java` benchmark 包，通过 profile 隔离，不进默认构建）。`runs-on: ubuntu-latest` 与 `16 §4.1` 的 `self-hosted` 不一致 → §9 #6。

### 3.6 Maven 插件与 profile 落地片段

**清单 3-4　`xfdj-server/pom.xml` 需新增的 properties / plugins / profiles（版本全部占位，按 `13 §15.2` 钉版后替换）**

```xml
<!--
  落点：xfdj-server/pom.xml（父工程 packaging=pom）
  依据：16 §4.1 / 02 §9 / 13 §10.1 / 28 §10.4
  说明：以下 <version> 的 properties 值均为「待确认」，需求文档未钉插件版本；
        必须按 13 §15.2 依赖审批流程确定精确版本后再替换，禁止凭空填写或写区间。
-->
<properties>
  <jib.version>待确认</jib.version>
  <jacoco.version>待确认</jacoco.version>
  <checkstyle.version>待确认</checkstyle.version>
  <sonar.version>待确认</sonar.version>
  <spotless.version>待确认</spotless.version>
  <spotbugs.version>待确认</spotbugs.version>
  <owasp.version>待确认</owasp.version>
  <exec.version>待确认</exec.version>
</properties>

<build>
  <plugins>
    <!-- 16 §4.1：from.image / to.image / to.tags / jvmFlags -->
    <plugin>
      <groupId>com.google.cloud.tools</groupId>
      <artifactId>jib-maven-plugin</artifactId>
      <version>${jib.version}</version>
      <configuration>
        <from><image>eclipse-temurin:25-jre</image></from>
        <to>
          <image>registry.local/xfdj/xfdj-server</image>
          <!-- to.tags 由 16 §4.1 命令行 -Djib.to.tags 注入（git tag + commit sha，禁 latest） -->
        </to>
        <container>
          <jvmFlags>
            <jvmFlag>-XX:MaxRAMPercentage=75</jvmFlag>
            <jvmFlag>-Duser.timezone=Asia/Shanghai</jvmFlag>
          </jvmFlags>
        </container>
      </configuration>
    </plugin>

    <!-- 16 §4.1 checkstyle:check@strict 依赖此 execution id -->
    <plugin>
      <groupId>org.apache.maven.plugins</groupId>
      <artifactId>maven-checkstyle-plugin</artifactId>
      <version>${checkstyle.version}</version>
      <executions>
        <execution>
          <id>strict</id>
          <goals><goal>check</goal></goals>
        </execution>
      </executions>
    </plugin>

    <!-- 16 §4.1 mvn jacoco:check；阈值见 §3.3（冲突项 §9 #4 待确认后再写 rule） -->
    <plugin>
      <groupId>org.jacoco</groupId>
      <artifactId>jacoco-maven-plugin</artifactId>
      <version>${jacoco.version}</version>
    </plugin>

    <!-- 16 §4.1 sonar:sonar -->
    <plugin>
      <groupId>org.sonarsource.scanner.maven</groupId>
      <artifactId>sonar-maven-plugin</artifactId>
      <version>${sonar.version}</version>
    </plugin>
  </plugins>
</build>

<profiles>
  <!-- 16 §4.1：mvn test -Pcoverage -->
  <profile><id>coverage</id></profile>
  <!-- 16 §4.1：mvn package jib:build -Pprod -->
  <profile><id>prod</id></profile>
  <!-- 28 §10.4：mvn -B -Pbenchmark test-compile exec:java -->
  <profile><id>benchmark</id></profile>
  <!-- 13 §10.1 / 18 §2 #2：集成测试（是否启用见 §9 #5/#10） -->
  <profile><id>integration</id></profile>
</profiles>
```

> 上述 `<profile>` 只声明 id，**内部插件/规则配置未给**——需求文档没有写明 `coverage`/`prod`/`benchmark`/`integration` 的具体内容，本文不代填。落地时按 `02 §9`（JaCoCo 卡点）、`16 §4.2`（Sonar 阈值）、`28 §10.1`（JMH）补齐；阈值冲突项先过 §9。

**表 3-5　配置全文与需求文档条目的对应**

| 配置 | 文件路径 | 来源 | 当前状态 |
|---|---|---|---|
| 主流水线 | `.gitea/workflows/build.yml` | `16 §4.1`（清单 3-1 原文 / 清单 3-2 修订版） | 仓库不存在，需新建 |
| 性能回归 | `.gitea/workflows/perf-regression.yml` | `28 §10.4`（清单 3-3 原文） | 仓库不存在，需新建 |
| 前端流水线 | `.gitea/workflows/frontend.yml` | `02 §4.4/§9`（§6 清单 6-1） | 仓库不存在，需新建 |
| Maven 插件与 profile | `xfdj-server/pom.xml` | `16 §4.1`、`02 §9`、`28 §10.4`（清单 3-4） | 需补；版本待确认 |
| Jib 认证 | Runner 侧 `~/.m2/settings.xml` | `16 §4.1`（§4.3 清单 4-1） | 不入库，CI Secrets 注入 |
| 性能对比脚本 | `scripts/ci/perf-compare.js` | `28 §10.2` 原文 JS | 仓库不存在，需按原文新建 |
| 部署脚本 | 部署主机 `/opt/xfdj/` | `16 §4.1` deploy 段（§5 清单 5-1） | 需 compose + `.env` |
| 单机容器栈 | `deploy/docker-compose.single.yml` | `50 §3` | 未落盘；`50` 号已给全文 |

---

## 4. 镜像、制品与凭据

### 4.1 镜像命名与 tag 规则

**表 4-1　镜像与 tag 口径**

| 项 | 文档写明的口径 | 出处 |
|---|---|---|
| 镜像名 | `registry.local/xfdj/xfdj-server`（Jib `to.image` / Gitea Packages registry） | `16 §3.1`、`16 §4.1`、`02 §8` |
| 基础镜像 | `eclipse-temurin:25-jre` | `16 §4.1`、`02 §4.1` |
| compose 引用 | `image: registry.local/xfdj/xfdj-server:${APP_TAG}` | `16 §3.1` |
| tag 规则 | `to.tags` = git tag + commit sha，**禁 latest**；`.env` 注释 `APP_TAG=v1.0.0 # = git tag（CI 部署时注入）` | `16 §4.1`、`16 §3.2` |
| deploy 注入 | `APP_TAG=${{ github.ref_name }}`（`if: refs/heads/main` 下取值为 `main`） | `16 §4.1` |
| 发布版本 | 语义化 `v{major}.{minor}.{patch}`（如 `v1.0.0`）+ tag 已打 | `18 §2.1 #6` |
| JVM 参数 | `jib.container.jvmFlags`，例 `-XX:MaxRAMPercentage=75 -Duser.timezone=Asia/Shanghai` | `16 §4.1` |
| 本地镜像 | `jib:dockerBuild`（产物进本机 Docker） | `16 §4.1` |
| 禁止项 | 镜像 tag 用 `latest`；凭据写死在 pom | `16 §3.1`、`16 §4.1` |

> **口径冲突（§9 #8）**：`16 §3.2` / `18 §2 #6` 要求语义化 git tag，`16 §4.1` deploy 实际注入的是分支名 `main`，而 `jib.to.tags` 推的是 `ref_name + sha`。三者必须统一后才能写 `APP_TAG` 的取值命令，本文不代选。

### 4.2 制品库

**表 4-2　Gitea Packages 双 registry 口径**

| 用途 | 文档写明 | 实况 / 待确认 |
|---|---|---|
| Maven 制品 | Gitea Packages（Maven + npm 双 registry） | `02 §8`；仓库无 `.m2/settings.xml` 或 `distributionManagement` 配置 → 待确认 |
| npm 制品 | `shared` 私有 npm 包（请求/工具/类型/UI 主题/openapi 类型包） | `02 §4.4`；`frontend/` 下无 `shared` 包目录实查 → 待确认（§9 #19） |
| OCI 镜像 | `registry.local/xfdj/xfdj-server`，文档称「指 Gitea Packages registry」 | `16 §4.1`；`registry.local` 是否与 Gitea Packages 同一地址、DNS/证书如何解析 → 待确认（§9 #14） |
| 构建产物 | `mvn package jib:build` 一步完成分层镜像 + 推送，CI 机器无需 Docker daemon、无 Dockerfile | `16 §4.1`、`02 §8` |
| 前端产物 | 四端 `dist` / `unpackage` 静态产物 | `50 §2` 的 H5 静态页走可选 `web` 服务；`16 §3.1` compose 基线不含前端静态容器 → 落位待确认（§9 #20） |

### 4.3 凭据与变量

**清单 4-1　Runner 侧 `~/.m2/settings.xml` 模板（不入库，`16 §4.1` 认证口径）**

```xml
<!--
  路径：Runner 用户 ~/.m2/settings.xml（禁止入库；.gitignore 已排除凭据类文件）
  依据：16 §4.1「认证走 settings.xml <servers> 或 CI 密钥环境变量，不落仓库」
  说明：server id 需与 Jib 认证所用的 registry id 一致；值由 CI Secrets 注入，不写死。
-->
<settings>
  <servers>
    <server>
      <id>registry.local</id>
      <username>${env.JIB_REGISTRY_USER}</username>
      <password>${env.JIB_REGISTRY_TOKEN}</password>
    </server>
  </servers>
</settings>
```

**表 4-3　CI Secrets / 变量清单**

| 名称 | 用途 | 注入方式 | 依据 / 状态 |
|---|---|---|---|
| `JIB_REGISTRY_USER` | 推送 `registry.local` 镜像的账号 | CI Secrets → `jib.to.auth.username` | `16 §4.1`；名称由本文按编排补齐，取值待确认 |
| `JIB_REGISTRY_TOKEN` | 推送镜像的 PAT / 口令 | CI Secrets → `jib.to.auth.password` | `16 §4.1`；Gitea 官方限制见 §4.4 → 必须用 PAT |
| `SONAR_TOKEN` | `sonar:sonar` 认证 | CI Secrets | `16 §4.1`「认证不落仓库」 |
| `SONAR_HOST_URL` | SonarQube 服务地址 | CI Variables | 版本/地址待确认（§9 #17） |
| `MYSQL_ROOT_PASSWORD` / `REDIS_PASSWORD` / `GRAFANA_ADMIN_PASSWORD` / `APP_TAG` | 服务器侧 `.env` | 部署主机 `.env`，禁止入库 | `16 §3.2`；值待确认（`48 §4 #27`） |
| `WECHAT_API_V3_KEY` | M2 微信收付通；M1 Mock 无需 | 部署主机 `.env` | `16 §3.2`、`15 §3` |
| `DB_PASS` / `REDIS_PASS` | 应用连库/连缓存 | 应用环境变量 | `README §1`、`50 §5`；与 `.env` 口令一致性见 `50 §5` |
| `SPRING_PROFILES_ACTIVE` | 构建期测试 profile = `test` | workflow `env` | `16 §4.1` |
| `MAVEN_OPTS` | `-Dmaven.repo.local=.m2/repository` | workflow `env` | `16 §4.1` |

> 密钥管理：`26 §3.4` 一期用环境变量 / Docker Secrets，KMS/HSM/Vault 为二期；`16 §3.2` 明确 `.env` 禁止入库；`.gitignore` 排除 `.env`、`.env.*`（保留 `.env.example`）、`application-prod.*`；`AGENTS §6.1④` 的 pre-commit 钩子拦截凭据类暂存。本文不引入任何密钥托管组件。

### 4.4 Gitea Actions 语法事实核实（外部官方文档）

**表 4-4　经官方文档核实的语法事实（非技术选型）**

| 事实 | 影响 | 来源 |
|---|---|---|
| Gitea Actions 表达式上下文为 `${{ gitea.* }}`，`${{ github.* }}` 是兼容别名 | `16 §4.1` 原文 `${{ github.ref_name }}` / `${{ github.sha }}` / `github.ref` **可直接使用**，无需改写 | Gitea Docs → Actions → Variables |
| workflow 文件路径为 `.gitea/workflows/*.yml` | 与 `16 §4.1` 注释一致；仓库当前无此目录 | Gitea Docs → Actions |
| `GITEA_TOKEN` **不能**用于向本仓库的包仓库推 OCI 镜像，须改用个人访问令牌（PAT） | `16 §4.1` 只写「settings.xml 或 CI 密钥」，未区分 token 类型 → 表 4-3 的 `JIB_REGISTRY_TOKEN` 必须是 PAT；登记 §9 #7 | Gitea Docs → Actions → Compared to GitHub Actions |
| `runs-on: self-hosted` 为 Gitea 默认 runner 形态；`ubuntu-latest` 需预先配置 | `16 §4.1` 与 `28 §10.4` 的两种写法能否共存 → §9 #6 | Gitea Docs → Actions → Comparison / FAQ |
| PR 事件下 `ref` 为 `refs/pull/:prNumber/head`（非 GitHub 的 `/merge`） | perf workflow 用 `git show main:...` 取基线，不受影响；但 PR 上的 `ref_name` 取值需在 §9 #8 一并确认 | Gitea Docs → Actions → FAQ |

> 本节只核实工具语法与平台限制，**不据此新增任何组件或版本**；与需求文档不一致处仍按 §9 登记为待确认。

---

## 5. 部署与回滚自动化

### 5.1 环境与触发

**表 5-1　`16 §1` 四环境 × CI 部署口径**

| 环境 | 机器（`16 §1`） | 数据库 | CI 触发与动作 | 出处 |
|---|---|---|---|---|
| dev | 本地 / 单台云服务器 | MySQL 8.0 单实例 | 文档未写 CI 自动部署；`50` 号为手工单机 | `16 §1`、`50 §1` |
| test | 1 台 4C8G（compose 单机） | MySQL 8.0 + Redis 7（均单实例） | 文档未写 CI 自动部署；`13 §10.1` Stage 3 用 infra compose 做集成测试 | `16 §1`、`13 §10.1` |
| staging | 同生产减配（compose 单机） | 生产数据脱敏副本 | `18 §1` 写「CI/CD 自动 deploy 到 staging」+「staging E2E smoke test (15min)」 | `18 §1` |
| prod | 1 台 8C16G 起步（M1 全部容器同机） | MySQL 8.0 单实例 | `16 §4.1` deploy job：`if: refs/heads/main` → `/opt/xfdj` pull + up | `16 §1`、`16 §4.1` |

> 冲突登记：`16 §4.1` 只在 `main` 上部署且未区分环境，`18 §1` 写自动 deploy 到 staging，`18 §2` 又要求分级灰度（1%→5%→30%→100%），而 `16 §1` prod 是单实例单体拓扑，无分级灰度的实例基础 → §9 #12/#22。

**清单 5-1　部署主机 `/opt/xfdj` 侧脚本（`16 §4.1` deploy 段原文 + `18 §3` 回滚动作）**

```bash
#!/usr/bin/env bash
# 路径建议：/opt/xfdj/deploy.sh（服务器侧，非 Runner 侧）
# 依据：16 §4.1 deploy 段（逐字）；18 §3.2 回滚步骤仅摘取判据，命令参数待确认（§9 #21）
set -euo pipefail
cd /opt/xfdj

# APP_TAG 取值口径待确认：16 §4.1 传 github.ref_name（=main），16 §3.2/18 §2 #6 要求语义化 git tag
: "${APP_TAG:?APP_TAG 未注入，禁止使用 latest}"

docker compose pull app
docker compose up -d --remove-orphans
curl -fsS http://127.0.0.1:8080/actuator/health | grep '"UP"'
docker compose ps
```

### 5.2 回滚

**表 5-2　回滚触发与动作（`18 §3`）**

| 触发条件 | 决策 | 文档写明的回滚方式 | 出处 |
|---|---|---|---|
| 灰度 5% 5xx > 0.1% 持续 1 分钟 | 立即回滚 | `docker compose down` + tag 回滚上一 image | `18 §3.1` |
| 分账失败率 > 1% 持续 10 分钟 | 立即回滚 | `docker compose down` + 回滚 | `18 §3.1` |
| 数据安全异常（泄漏/越权） | 立即冻结 + 回滚 | 先 DB 事务 roll forward + 再 image 回滚 | `18 §3.1` |
| 单测覆盖率掉到门禁以下 | 阻止合入 | 非回滚问题，补测再合 | `18 §3.1` |
| 5xx 错误率 ≥ 0.05% / 告警通知数 ≥ 3 条每级 | 暂停灰度 / 回滚 | 回滚到上一位比例位 | `18 §1` |
| health 非 `"UP"` | 部署失败 | 本文 §7 判据；CI deploy 步骤即失败 | `16 §4.1` |

**清单 5-2　回滚命令序列（结构与出处，参数待确认）**

```bash
#!/usr/bin/env bash
# 18 §3.2「回滚步骤（≤ 5 分钟完成）」的结构化复述；原文含告警 curl 与
# `docker compose pull --tags 1.0.0-previous`，该参数写法待确认（§9 #21），故此处不照抄为可执行命令。
set -euo pipefail
cd /opt/xfdj

# 1) 通知（18 §3.2 原文：企微 webhook 告警，URL / 密钥为外部服务，待确认）
# 2) 切回上一个已验证的 APP_TAG，重新 pull + up -d
#    APP_TAG=<上一版本 tag，取值规则待确认 §9 #8> docker compose pull app
#    APP_TAG=<上一版本 tag> docker compose up -d --remove-orphans
# 3) 验证：curl -fsS http://127.0.0.1:8080/actuator/health | grep '"UP"'
# 4) 根因分析 24h 内完成并归档（18 §3.2）
```

> CI 侧「自动回滚触发链」未在任何需求文档中定义（仅 `18 §3.2` 写「流水线自动回滚」一句）；本文不设计新的判定逻辑，登记 §9 #22。

---

## 6. 前端 CI

**表 6-1　四端工程真实脚本（`frontend/*/package.json` 实查）**

| 工程 | packageManager / engines（实查值） | 可用脚本 | 说明 |
|---|---|---|---|
| `xfdj-user` | `packageManager: pnpm@10.10.0`；`engines.node >=20`、`engines.pnpm >=9` | `openapi`(openapi-ts)、`build`(uni build)、`type-check`(vue-tsc --noEmit)、`lint`(eslint)、`test`(vitest) | `02 §4.4` 类型契约 |
| `xfdj-therapist` | 同 `xfdj-user` | 同 `xfdj-user` | 同上 |
| `xfdj-merchant` | **无** `packageManager`；`engines.node = ^22.18.0 \|\| >=24.12.0` | `build`(run-p type-check + build-only)、`type-check`(vue-tsc --build)、`lint`(run-s lint:*) | PC 后台 |
| `xfdj-admin` | 同 `xfdj-merchant` | 同 `xfdj-merchant` | 运营后台 |

> `README §0` 写「四工程 `packageManager` 均为 `pnpm@10.10.0`」，实查只有 uni-app 两端有该字段，且两组 `engines.node` 不同；前端 matrix 如何统一 Node/pnpm 版本 → §9 #30。

**表 6-2　前端 CI 阶段与出处**

| 阶段 | 动作 | 出处 | 状态 |
|---|---|---|---|
| 触发 | `02 §9`「按 commit 前缀分流前端/后端」+ Conventional Commits/commitlint | `02 §9` | 与 `README`/`AGENTS §6` 中文 `type: 简述` 冲突 → §9 #15 |
| 依赖 | `pnpm install --frozen-lockfile`（四端各有 `pnpm-lock.yaml`） | 代码实况 | 可执行；registry 是否走 Gitea 私有 npm 待确认 |
| 类型契约 | CI 拉 springdoc OpenAPI → `openapi-typescript` 生成类型包 → `shared` 私有 npm 包 | `02 §4.4` | 生成脚本与包目录未见 → §9 #19 |
| 质量 | `pnpm lint` + `pnpm type-check`；ESLint(flat config)+Prettier+husky 提交卡点 | `02 §4.4`、四端 `package.json` | 脚本存在 |
| 构建 | `pnpm build`（mp-weixin / app / h5 多端）；`16 §5 #11` 要求多端可编译 | `02 §4.4`、`16 §5 #11` | 脚本存在；多端参数待确认 |
| 发布 | CI 集成 `miniprogram-ci` 上传体验版 | `02 §4.4` | 凭据/时机待确认（§9 #19） |
| 静态产物落位 | `16 §3.1` compose 基线不含前端静态容器 | `16 §3.1`、`50 §2` 可选 `web` 服务 | 待确认（§9 #20） |

**清单 6-1　`.gitea/workflows/frontend.yml`（按 §6 表 6-2 编排补齐，工具均为文档已提及项）**

```yaml
# .gitea/workflows/frontend.yml
# 依据：02 §4.4 / 02 §9 / 16 §5 #11；四端脚本名取自 frontend/*/package.json（表 6-1）
# 待确认：触发分流规则（§9 #15）、openapi 类型包与 shared 私有 npm 包（§9 #19）、
#         miniprogram-ci 凭据与上传时机（§9 #19）、多端 build 参数（§9 #20）、
#         四端 Node/pnpm 版本不统一时的 matrix 分组（§9 #30）
name: xfdj frontend CI

on:
  push:
    paths:
      - 'frontend/**'
  pull_request:
    paths:
      - 'frontend/**'

jobs:
  frontend:
    runs-on: self-hosted                 # 16 §4.1 的 Runner 口径（28 §10.4 例外见 §9 #6）
    strategy:
      matrix:
        app: [xfdj-user, xfdj-therapist, xfdj-merchant, xfdj-admin]
    steps:
      - name: Checkout
        uses: actions/checkout@v4

      # Node 22.18+ / 24.12+ 与 pnpm 10.10.0 来自 README §0 与 package.json；
      # 具体 setup action 与版本未在需求文档写明 → §9 #18，此处不引新 action
      - name: Install dependencies
        working-directory: frontend/${{ matrix.app }}
        run: pnpm install --frozen-lockfile

      - name: Lint
        working-directory: frontend/${{ matrix.app }}
        run: pnpm lint

      - name: Type check
        working-directory: frontend/${{ matrix.app }}
        run: pnpm type-check

      - name: Build
        working-directory: frontend/${{ matrix.app }}
        run: pnpm build
```

> `xfdj-merchant` / `xfdj-admin` 的 `lint` 为 `run-s "lint:*"`，执行前需确认子脚本存在；本文按 `package.json` 实况照抄，不补脚本。

---

## 7. 端到端验收标准

### 7.1 流水线阶段判据

**表 7-1　流水线「全绿」的确定性判据**

| 组 | 判据 | 验证方式 | 出处 |
|---|---|---|---|
| A1 | checkout / setup-java 成功，`java -version` 为 25 | Runner 日志 | `16 §4.1`、`02 §4.1` |
| A2 | `mvn compile` 成功，enforcer 未拦低版本 | Stage 1 退出码 0 | `02 §4.1`、`pom.xml` |
| A3 | Checkstyle 0 违规、Sonar Blocker=0 / Critical=0 | Stage 1 退出码 0 + Sonar 报告 | `16 §4.2` |
| A4 | `mvn test -Pcoverage` 全通过；JaCoCo 满足 §3.3 一致阈值 | Stage 2 退出码 0 + `jacoco.xml` | `16 §4.1`、`17 §2` |
| A5 | 镜像推送成功，registry 中存在 `ref_name` 与 `sha` 两个 tag，无 `latest` | `docker manifest inspect` / Packages 列表 | `16 §4.1`、`16 §3.1` |
| A6 | deploy job 仅在 `refs/heads/main` 且 build 成功后运行 | workflow run 记录 | `16 §4.1` |
| A7 | `docker compose ps` 全绿；health 返回 `"UP"` | `curl -fsS .../actuator/health` | `16 §4.1`、`16 §5 #4` |
| A8 | perf workflow：JMH 退化 ≤ 20%（或基线为空时按 `28 §10.4` 降级） | 步骤退出码 + artifact | `28 §10.1–10.4` |
| A9 | 前端四端 `lint` / `type-check` / `build` 全通过 | matrix 全绿 | `02 §9`、`16 §5 #11` |

> A3/A4 中涉及 §9 #4/#5 冲突阈值的，在拍板前**不作为可自动判定项**，只记录报告；不自行选边。

### 7.2 部署后验证（承接 `50 §11`、`49` 号）

**表 7-2　部署后必须通过的验证项**

| # | 验证项 | 命令/判据 | 出处 |
|---|---|---|---|
| 1 | 容器健康 | `docker compose ps` 全绿；`curl -fsS http://127.0.0.1:8080/actuator/health \| grep '"UP"'` | `16 §4.1`、`16 §5 #4` |
| 2 | Swagger / OpenAPI 可访问 | `http://localhost:8080/swagger-ui/index.html` 与 `/v3/api-docs` 返回 200 | `16 §5 #10`、`11 §7.1` |
| 3 | Flyway 迁移成功 | `flyway_schema_history` 有 `success=1` 记录；dev profile 下含 `R__seed_dev` | `22 §1.3`、`50 §11 C 组` |
| 4 | 免登录接口 | 类目/城市等 `GET` 返回 200 且响应体 `code` 为成功值 | `50 §11 D 组` |
| 5 | 登录链路 | Mock 短信验证码 → 登录取 token → 带 token 查用户资料 | `50 §11 D/E 组`、`15 §3` |
| 6 | Redis 会话键 | `xfdj:` 前缀键存在 | `02 §4.1`、`50 §11 E 组` |
| 7 | 重启后数据仍在 | `down` / `up` 后 `SELECT COUNT(*) FROM xfdj.user` 不减少 | `50 §11 F 组` |
| 8 | 敏感信息无硬编码 | 镜像/仓库不含口令；`.env` 未入库 | `11 §7.1`、`16 §3.2` |
| 9 | 回滚演练 | 切回上一 `APP_TAG` 后 health 恢复 `"UP"` | `18 §3.2`（参数待确认 §9 #21） |

### 7.3 与 `49` / `50` 号验收项的映射

**表 7-3　验收项归口**

| `49` 号待环境验证项 | 本文对应阶段 | `50` 号章节 |
|---|---|---|
| P1（接口/联调） | A4 + 表 7-2 #2/#4/#5 | `50 §11 B/D/E 组` |
| W2（Web/页面可访问） | A9 + 表 7-2 #2 | `50 §2` 可选 `web` 服务 |
| R1（Redis 会话） | 表 7-2 #6 | `50 §11 E 组` |
| R4（重启持久化） | 表 7-2 #7 | `50 §11 F 组` |

> 映射只改变「由谁执行」（手工 → 流水线），**不改变判据本身**；`49` 号清单原文未被修改。

### 7.4 一次完整演练

**清单 7-1　从 push 到回滚的演练命令序列（在 Runner / 部署主机分别执行）**

```bash
# 1) 前置：确认 §3.6 插件与 profile 已落地、§4.3 Secrets 已注入、/opt/xfdj 有 compose 与 .env
#    （前置缺一不可，逐项对照 §10 落地清单）

# 2) 触发：按 10 §7 从 main 切 feature 分支、提交后开 PR
git checkout -b feature/M1-CI/verify-pipeline main
git add .gitea/workflows/build.yml        # 逐路径 add，AGENTS §6 禁止 git add -A
git commit -m "ci: 打通构建与部署流水线"   # README/AGENTS §6：中文 type: 简述
git push -u origin feature/M1-CI/verify-pipeline

# 3) PR 阶段：确认 build job 全绿、perf workflow 按 paths 触发（若改动 xfdj-modules/**）
#    在 Gitea Actions 页面查看各步骤退出码与产物（表 7-1 A1–A5）

# 4) 合入 main：确认 deploy job 被触发（16 §4.1 if: refs/heads/main）
#    在部署主机执行：
cd /opt/xfdj && docker compose ps
curl -fsS http://127.0.0.1:8080/actuator/health | grep '"UP"'

# 5) 部署后验证：按表 7-2 逐项执行（Swagger、Flyway、登录、Redis、重启持久化）

# 6) 失败演练：按 18 §3 切回上一 APP_TAG，确认 health 恢复；命令参数待确认 §9 #8/#21

# 7) 记录：把各阶段退出码、镜像 tag、验收结果写入本次发布记录（18 §2 发布检查清单）
```

**表 7-4　上线/发布 Checklist（`18 §2.1` CI 相关项 + 本文状态）**

| # | 检查项 | 通过标准 | 当前状态 |
|---|---|---|---|
| 1 | 代码通过 Code Review | ≥1 人 Review + 0 未解决问题 | 待执行（`10 §7`） |
| 2 | CI/CD pipeline 全绿 | 单测 + 覆盖率 + SonarQube + 集成测试 4 项全 PASS | 集成测试阶段未落地（§9 #5） |
| 3 | API 文档与代码匹配 | Swagger 与 `08` 头部计数一致 | 对应表 7-2 #2 |
| 4 | DDL 脚本经过 Review | 无锁全表 ALTER | 不在本文范围 |
| 5 | 配置项确认 | 敏感项无硬编码；dev/test/prod 三套配置完整 | 对应 §4.3、表 7-2 #8 |
| 6 | 版本号语义化 | `v{major}.{minor}.{patch}` + tag 已打 | 与 `APP_TAG` 取值冲突（§9 #8） |
| 7 | 上线前压测复测 | P99 不超 M1 基线 | 不在本文范围 |
| 8 | DAST / RBAC / 日志脱敏 / 证书有效期 | `18 §2.3` 各判据 | 不在本文范围 |

---

## 8. 常见故障定位

**表 8-1　CI/CD 故障速查（15 项）**

| # | 现象 | 根因 | 定位命令 | 处置 |
|---|---|---|---|---|
| 1 | 流水线完全不触发 | 仓库实为 Gitee，无 `.gitea/workflows`；或 workflow 路径写错 | `git remote -v`；`ls .gitea/workflows` | 先拍板 §9 #1（触发源），再按 §10 新建目录 |
| 2 | `Unknown lifecycle phase` / `profile not found` | `-Pcoverage` / `-Pprod` / `-Pbenchmark` 未在 pom 定义 | `grep -n "<profile>" xfdj-server/pom.xml` | 按 §3.6 清单 3-4 补 profile |
| 3 | `No plugin found for prefix 'jib'` | 无 `jib-maven-plugin` | `grep -rn "jib-maven-plugin" xfdj-server --include=pom.xml` | 按 §3.6 补插件并钉版（`13 §15.2`） |
| 4 | `checkstyle:check@strict` 报 execution 不存在 | pom 未定义 id=`strict` 的 execution | `grep -n "strict" xfdj-server/pom.xml` | 按清单 3-4 补 execution |
| 5 | `requireJavaVersion [25,26)` 失败 | Runner JDK 不是 25 | `java -version`；Runner 日志 | 修 `setup-java@v4` 的 `java-version: '25'`（`16 §4.1`） |
| 6 | `sonar:sonar` 连不上 / 401 | SonarQube 地址或 token 未注入 | 检查 `SONAR_HOST_URL` / `SONAR_TOKEN` | 按表 4-3 注入；服务规格见 §9 #17 |
| 7 | JaCoCo 门禁误报或恒不触发 | 阈值冲突（§9 #4）或 agent 未挂到 `coverage` profile | `target/site/jacoco/index.html` | 先拍板阈值，再写 `jacoco:check` rule |
| 8 | Jib 推送 401 / `manifest unknown` | registry 认证错、用了 `GITEA_TOKEN` 而非 PAT、tag 不存在 | `docker manifest inspect registry.local/xfdj/xfdj-server:<tag>` | 按 §4.4 换 PAT；核对 `to.tags`（§9 #7/#8） |
| 9 | `registry.local` 无法解析 | DNS/证书/hosts 未配置，或与 Gitea Packages 地址关系未定 | `getent hosts registry.local` | §9 #14 待确认 |
| 10 | Testcontainers / newman 阶段失败 | Runner 无 Docker daemon；或 Postman 集合在 `docs/` 被 `.gitignore` 排除 | `docker info`；`git ls-files docs/postman` | 先拍板 §9 #2/#10；不要在流水线里 `git add -f` |
| 11 | perf workflow 恒通过 | `.benchmark/jmh-baseline.json` 缺失，降级为 `echo "[]"`，对比脚本跳过所有基准 | 检查 `git show main:.benchmark/jmh-baseline.json` | 按 `28 §10.1–10.3` 补基线与 `scripts/ci/perf-compare.js` |
| 12 | `node scripts/ci/perf-compare.js` 报模块缺失 | 脚本不存在，或 `minimist` 未安装（`28 §10.2` 原文用 `require('minimist')`） | `ls scripts/ci/` | 按 `28 §10.2` 落脚本并装依赖 |
| 13 | deploy 报 `no such file or directory: /opt/xfdj` | Runner 与目标主机不是同一台；`cd /opt/xfdj` 是 `16 §4.1` 原文假设 | `ls -la /opt/xfdj` | 拍板 §9 #9（本机部署 vs ssh），再改 deploy 段 |
| 14 | compose 起不来：`APP_TAG` 未设置 / 拉不到镜像 | `.env` 未注入；`APP_TAG=main` 与推送 tag 不匹配 | `docker compose config`；`docker compose pull app` | 拍板 §9 #8；`.env` 按 `16 §3.2` 注入 |
| 15 | health 检查失败 / 回滚不生效 | app 未监听 8080、actuator 未暴露；回滚命令参数未定 | `docker compose logs app`；`curl -v .../actuator/health` | 按 `50 §8/§10` 排查；回滚参数见 §9 #21 |

---

## 9. 待确认项汇总

**表 9-1　全部待确认项（需求文档未写或互相冲突，本文不代拍板）**

| # | 待确认内容 | 出处 | 影响 |
|---|---|---|---|
| 1 | **CI 触发源**：需求文档统一写 Gitea + Act-Runner，实况 `git remote` 为 `gitee.com/itxinfei/xfdj.git`；`.gitea/workflows` 在 Gitee 侧是否生效、两仓库如何同步 | `16 §4.1`、`02 §8`、`11 §6`、`git remote -v` | 决定整条流水线能否触发 |
| 2 | **Postman 集合可入库位置**：`docs/postman/xfdj-m1.postman_collection.json` 被 `.gitignore` 的 `docs/*` 排除，`AGENTS §8.1` 禁止上传 Gitee；newman 阶段从何处取集合 | `11 §3 Week1`、`13 §10.1`、`.gitignore`、`AGENTS §8` | Stage 3 集成测试 |
| 3 | `16 §3.1` 生产 compose 文件与 `/opt/xfdj` 目录由谁创建、内容以哪份为准（仓库只有 `docker-compose.dev.yml`，`50 §3` 另给单机 compose） | `16 §3.1`、`16 §4.1`、`deploy/`、`50 §3` | deploy 阶段 |
| 4 | Sonar **重复率 >3%** 是 fails（`16 §4.2`）还是警告（`13 §10.2`）；Domain ≥90% 与「新增覆盖率 ≥80%」是否并存 | `16 §4.2`、`13 §9.2/§10.2`、`17 §2`、`11 §7.1` | 门禁规则 |
| 5 | 阶段划分：是否纳入 OWASP 漏洞扫描、Spotless/SpotBugs、Testcontainers/newman 集成测试（`13 §10.1`/`02 §9`/`18 §2 #2` 有，`16 §4.1` 无） | `13 §10.1`、`02 §9`、`18 §2.1 #2`、`16 §4.1` | workflow 结构 |
| 6 | Runner 标签：`16 §4.1` `self-hosted` vs `28 §10.4` `ubuntu-latest` 是否共存、由谁提供 | `16 §4.1`、`28 §10.4` | 两个 job 的调度 |
| 7 | 推 OCI 镜像的凭据类型：`16 §4.1` 只写 settings/CI 密钥；Gitea 官方要求 PAT，PAT 名称、轮换周期 | `16 §4.1`、§4.4 官方核实 | Jib 推送 |
| 8 | **`APP_TAG` 取值**：`16 §3.2`「= git tag」、`18 §2 #6` 语义化版本、`16 §4.1` 注入 `github.ref_name`（main 分支下为 `main`）、`jib.to.tags=ref_name+sha` | `16 §3.2`、`16 §4.1`、`18 §2.1 #6` | 镜像拉取与回滚 |
| 9 | deploy 位置：`16 §4.1` `cd /opt/xfdj`（Runner 本机）vs `02 §9`/`13 §10.1`「ssh 登录生产 / ssh compose 滚动」 | `16 §4.1`、`02 §9`、`13 §10.1` | deploy 实现方式 |
| 10 | 「CI 机器无需 Docker daemon」（Jib）与 `13 §10.1`/`02 §9` Testcontainers 集成测试需要 daemon 的冲突 | `16 §4.1`、`02 §9`、`13 §10.1`、`17 §1` | Runner 配置 |
| 11 | `16 §4.1` deploy job 无 checkout、无 `.env` 注入步骤；compose 与 `.env` 如何就位 | `16 §4.1`、`16 §3.2` | 部署稳定性 |
| 12 | `18 §1`「CI/CD 自动 deploy 到 staging」、分级灰度 1%→5%→30%→100% 与 `16 §1` prod 单实例拓扑如何共存 | `18 §1`、`18 §2`、`16 §1` | 环境策略 |
| 13 | Gitea / Act-Runner / SonarQube / Gitea Packages 的**版本、节点、资源、是否已存在**（「延续现有体系」） | `16 §4.1`、`02 §8`、`11 §6`、`48 §4 #20/#24` | 基础设施准备 |
| 14 | `registry.local` 与 Gitea Packages 是否同一地址；DNS、证书、端口、仓库命名空间 | `16 §3.1`、`16 §4.1`、`02 §8` | 镜像推送/拉取 |
| 15 | 前端/后端按 commit 前缀分流 + Conventional Commits/commitlint（`02 §9`）与中文 `type: 简述`（`README`、`AGENTS §6`）的冲突；`10 §7` 分支模型与 `AGENTS §6.1②` `feat/*` 命名并存 | `02 §9`、`10 §7`、`README`、`AGENTS §6` | 触发规则 |
| 16 | 分支命名：`feature/{迭代代号}-{任务编号}/{简短描述}` vs `feat/<模块>-<任务简述>` | `10 §7.3`、`AGENTS §6.1②` | 分支保护配置 |
| 17 | SonarQube 服务地址、`sonar.projectKey=xfdj` 之外的项目配置、每周全量扫描触发方式 | `16 §4.1`、`16 §6.3` | Stage 1 |
| 18 | 全部插件/工具版本待钉：`jib-maven-plugin`、`jacoco`、`checkstyle`、`sonar`、`spotless`、`spotbugs`、`owasp`、`newman`、`commitlint`、`miniprogram-ci`、`openapi-typescript`、`exec-maven-plugin`；前端 setup-node action 版本 | `02 §9`、`13 §10.1`、`28 §10.4`、`13 §15.2` | 构建可复现 |
| 19 | `shared` 私有 npm 包目录与发布流程、OpenAPI 类型包生成脚本、`miniprogram-ci` 体验版上传凭据与时机 | `02 §4.4`、`02 §9` | 前端 CI |
| 20 | 前端 `dist`/`unpackage` 静态产物落位：`16 §3.1` compose 基线无前端静态容器，`50 §2` 有可选 `web` 服务 | `16 §3.1`、`16 §5 #11`、`50 §2` | 前端部署 |
| 21 | `18 §3.2` 回滚命令 `docker compose pull --tags 1.0.0-previous` 的参数写法与「上一版本 tag」的确定规则；企微 webhook 地址 | `18 §3.2` | 回滚可执行性 |
| 22 | CI 自动回滚触发链（`18 §3.2` 仅一句「流水线自动回滚」）、与 `18 §3.1` 判据的联动逻辑 | `18 §3`、`16 §4.1` | 故障自愈 |
| 23 | `-Pcoverage` / `-Pprod` / `-Pbenchmark` / `-Pintegration` 四个 profile 的内部配置（需求文档只给命令未给内容） | `16 §4.1`、`28 §10.4`、`13 §10.1` | Maven 落地 |
| 24 | `16 §6.3` 每周「Sonar 全量扫描 / 日志归档 / 性能测试」是手动还是定时 workflow | `16 §6.3`、`48 §6` | 周期任务 |
| 25 | `28 §10.4` perf workflow 的 `paths: xfdj-modules/**` 与仓库实际路径 `xfdj-server/xfdj-modules/**` 是否匹配 | `28 §10.4`、代码实况 | 触发是否生效 |
| 26 | `mvn` 命令执行目录：`16 §4.1` 未写 `working-directory`，仓库后端在 `xfdj-server/` 子目录 | `16 §4.1`、代码实况 | build 全阶段 |
| 27 | `.env` 中 `MYSQL_ROOT_PASSWORD` / `REDIS_PASSWORD` / `GRAFANA_ADMIN_PASSWORD` / `APP_TAG` 实际值 | `16 §3.2`、`48 §4 #27` | 部署主机 |
| 28 | `16 §4.1` 与 `13 §10.1` 的「镜像构建方式」冲突：Jib（无 daemon/Dockerfile）vs `docker build → push` | `16 §4.1`、`02 §8`、`13 §10.1` | 构建路线 |
| 29 | `02 §9` JaCoCo 卡点「整体 ≥70%」与 `16 §4.2`「新增覆盖率 ≥80%」是同一指标还是两套 | `02 §9`、`16 §4.2` | 门禁规则 |
| 30 | `README §0` 称「四工程 `packageManager` 均为 `pnpm@10.10.0`」，实查仅 uni-app 两端有该字段；两组 `engines.node` 也不同（`>=20` vs `^22.18.0 \|\| >=24.12.0`）→ 前端 matrix 的 Node/pnpm 版本如何统一 | `README §0`、`frontend/*/package.json`、本文表 6-1 | 前端构建可复现 |

> 其中 **#1、#2、#8、#9、#13、#18** 决定「流水线能否第一次跑通」；#4/#5/#10/#12/#15/#28 决定「门禁与阶段怎么定」。`48` 号文档第 20/24 项待确认与本文 #13 同源，本文不视为已裁决。

---

## 10. 落地清单（按依赖顺序，均为新建/补齐，不改现有结论）

**表 10-1　需要落盘的文件与前置动作**

| 顺序 | 动作 | 路径 | 依据 | 前置 |
|---|---|---|---|---|
| 1 | 拍板 §9 #1/#13（CI 平台与现有体系） | — | `02 §8`、`16 §4.1` | 无 |
| 2 | 部署/确认 Gitea 实例 + Act-Runner（`self-hosted`）、SonarQube、Gitea Packages、`registry.local` | Runner 与基础设施 | `16 §4.1`、`02 §8` | 1 |
| 3 | 拍板 §9 #18 并按 `13 §15.2` 钉版；补 pom 插件与 4 个 profile | `xfdj-server/pom.xml` | 清单 3-4 | 1 |
| 4 | 配 Runner 侧 `~/.m2/settings.xml` 与 CI Secrets | Runner | 清单 4-1、表 4-3 | 2 |
| 5 | 新建主 workflow | `.gitea/workflows/build.yml` | 清单 3-2 | 3、4 |
| 6 | 准备部署主机 `/opt/xfdj` 的 compose 与 `.env` | 部署主机 | `16 §3.1/§3.2`、清单 5-1 | §9 #3/#8/#9 |
| 7 | 拍板 §9 #2/#5/#10，决定 Stage 3 形态 | — | `13 §10.1`、`18 §2 #2` | 5 |
| 8 | 落 `scripts/ci/perf-compare.js`、JMH 基线与 benchmark 模块 | `scripts/ci/`、`.benchmark/` | `28 §10.1–10.4` | 3 |
| 9 | 新建性能回归 workflow（并修正 §9 #25 的 paths） | `.gitea/workflows/perf-regression.yml` | 清单 3-3 | 8 |
| 10 | 新建前端 workflow，落 `shared` 包与 openapi 生成脚本 | `.gitea/workflows/frontend.yml`、`frontend/` | 清单 6-1 | §9 #19/#20 |
| 11 | 定义回滚 tag 规则与自动回滚触发链 | 部署主机 + workflow | `18 §3` | §9 #21/#22 |
| 12 | 按 §7 演练一次，把结果回填 `18 §2` 发布检查清单 | 发布记录 | §7 | 1–11 |

> 本文**未创建上述任何文件**，也**未修改** `pom.xml`、`.gitignore`、`16`/`02`/`13`/`28` 等需求文档；配置全文以清单形式给出，供按上表逐项落盘。

---

## 11. 变更记录与索引登记状态

**表 11-1　变更记录**

| 版本 | 日期 | 内容 |
|---|---|---|
| v1.0 | 2026-11-14 | 初版：汇总 `02/10/11/13/16/17/18/28` 的 CI/CD 口径；实查代码库现状；给出 4 份 workflow 全文、Maven 插件/profile 片段、settings 模板、部署与回滚脚本、端到端验收判据、15 项故障定位、30 项待确认与 12 步落地清单 |

**表 11-2　索引登记状态**

| 项 | 状态 |
|---|---|
| 编号 | 51，按 `12 §3.1` 末尾续号；`47`/`48`/`49`/`50` 已占用，`43` 保留空号 |
| 头部三行声明、章节编号、表格/代码块标题、>30 行 | 已按 `12 §3.1` 满足 |
| `00-README` 文档清单与 `12 §2` 文档清单补登 | **本次未改动**（沿用前序文档纪律：索引登记属独立修订流程）；与 `48`/`50` 号状态一致 |
| 机密等级 | `docs/` 内部资料，按 `AGENTS §8.1` 严禁上传 Gitee；`.gitignore` 已排除 |
| 对现有文件的影响 | 无；本轮只新增本文档 |
