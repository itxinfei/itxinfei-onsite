# 心飞到家（xfdj）

本项目全部 AI 开发约束（阅读门禁、权威裁决链、里程碑边界、严格实现条款、技术栈基线、禁止红线、Git 纪律）以下列文件为唯一正文，请先完整读取再动手：

@AGENTS.md

- 文档仓当前状态：代码尚未开始，`docs/` 即开发合同；任何编码前必须先看 `docs/45-需求实现追踪矩阵.md` 对应功能行。
- 本文件不包含独立规则；若此处与 AGENTS.md 出现分歧，以 AGENTS.md 与其指向的领域权威文档为准。

## 开源发布边界（硬约束，见 AGENTS.md §8）

- Gitee 远端只发布**可开源代码 + `docs/logo/**` 品牌资产**。
- 一律不入库：`docs/` 需求文档（45 md + `14-初始化数据.sql`）、`AGENTS.md`/`CLAUDE.md` 及同类 AI 指令文件、`.workbuddy/`、`.qoder/`、`.creative-design/`、`.claude/`、`.cursor/`、`.codex/`、`.env*`（仅 `.env.example` 例外）、密钥证书、`target/`、`node_modules/`、`dist/`、`build/`、日志、数据库转储。
- 本地 `main` 含内部文档，**禁止直接 `git push`**；发布只走 AGENTS.md §8.3 快照强推，推送前四条自检必须全空。
- 禁止 `git add -f` 绕过 `.gitignore`；新增顶层目录先判定能否开源，判定不了默认不入库并报告。
