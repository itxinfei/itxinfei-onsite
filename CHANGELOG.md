# 变更记录

> 格式：`日期 | 模块 | 更新内容 | 开发者`（遵循 personal myrule §三「文档同步」）。
> 仅记录工程代码与配置的实质变更；需求文档（docs/）的版本演进由各文档头部与 45 矩阵变更记录承载，不在本表重复。

## 发布说明 · v1.1.0

- **日期**：2026-11-19
- **Git 标签**：`v1.1.0` → `35991f6`（附注标签，已推送公开仓 `origin`）
- **基线**：基于 `v1.0.1`（`7e81b95`）
- **类型**：`feat`（运营后台新增两块功能）

### 变更内容

| 类型 | 模块 | 说明 |
|---|---|---|
| feat | itxinfei-onsite-user + itxinfei-onsite-admin | A3 用户管理（08 §5.3）：用户列表（PII 脱敏）/画像/冻结解冻 + 前端用户管理页；`{id}/orders` 因 OrderApi 未就绪（O-68）暂空页占位 |
| feat | itxinfei-onsite-merchant + itxinfei-onsite-therapist + itxinfei-onsite-admin | A2 入驻审核（08 §5.2）：商户/技师审核队列 + 通过/驳回（资质 audit_status 联动主表 status）+ 前端双 Tab 审核页 |

### 校验

- 后端：`itxinfei-onsite-user`/`itxinfei-onsite-merchant`/`itxinfei-onsite-therapist` 编译通过，15 个新增单测通过
- 前端：`itxinfei-onsite-admin` `vue-tsc` 类型检查 + `npm run build` 全量构建通过（产物含 user/audit chunk）
- pre-commit + §8.3 发布自检：0 命中
- 修复：补提两个遗漏的 Vue 页面文件（`35991f6`），避免公开仓路由白屏

---

## 发布说明 · v1.0.1

- **日期**：2026-11-19
- **Git 标签**：`v1.0.1` → `7e81b95`（附注标签，已推送公开仓 `origin`）
- **基线**：基于 `v1.0.0`（`c2a49b2`）
- **类型**：`docs`（纯文档补充，无功能代码变更）

### 变更内容

| 类型 | 文件 | 说明 |
|---|---|---|
| docs | `CONTRIBUTING.md` | 新增贡献指南 |
| docs | `SECURITY.md` | 新增安全策略 |
| docs | `.github/ISSUE_TEMPLATE/bug_report.md` | 新增 Bug 反馈模板 |
| docs | `.github/ISSUE_TEMPLATE/feature_request.md` | 新增需求建议模板 |

### 校验

- 发布前 §8.3 自检：路径过滤 0 命中，第三方凭据内容扫描 0 命中
- 待推提交仅 `7e81b95` 一个，未夹带其他会话提交
- 本地与远端标签 dereferenced commit 一致

---

## 发布说明 · v1.0.0

- **日期**：2026-11-19
- **Git 标签**：`v1.0.0` → `c2a49b2`（附注标签，已推送公开仓 `origin`；M1 首个对外发布基线）
- **类型**：`fix` + `docs`

### 变更内容

| 类型 | 模块 | 说明 |
|---|---|---|
| fix | `frontend/itxinfei-onsite-admin`（运营后台 PC） | 修复 localStorage token 无过期时间：setToken 写入 24h 兜底 TTL，getToken 过期即清理并返回 null，响应 401 的 toLogin 链路不变 |
| fix | `frontend/itxinfei-onsite-merchant`（商户端 PC） | 同上，token 存储加 24h 兜底过期时间，对齐 myrule §二/§六「localStorage 必须设置过期时间」 |
| docs | 根目录 | 初始化 CHANGELOG.md |

### 校验

- 两端 `vue-tsc --build` 类型检查通过（EXIT=0）
- pre-commit 自检通过，发布前 §8.3 自检 0 命中

---

## 变更明细（流水）

2026-11-19 | frontend/itxinfei-onsite-admin（运营后台 PC） | 修复 localStorage token 无过期时间：setToken 写入 24h 兜底 TTL，getToken 过期即清理并返回 null，响应 401 的 toLogin 链路不变 | 心飞为你飞
2026-11-19 | frontend/itxinfei-onsite-merchant（商户端 PC） | 同上，token 存储加 24h 兜底过期时间，对齐 myrule §二/§六「localStorage 必须设置过期时间」 | 心飞为你飞
2026-11-19 | itxinfei-onsite-user / frontend/itxinfei-onsite-admin | A3 用户管理（08 §5.3）：新增 AdminUserController/Service/DTO（列表脱敏+画像+冻结解冻，就近放 user 模块）+ 前端用户管理页/路由/菜单；{id}/orders 因 OrderApi 未就绪（O-68）暂空页占位；含 7 个单测 | 心飞为你飞
2026-11-19 | itxinfei-onsite-merchant / itxinfei-onsite-therapist / frontend/itxinfei-onsite-admin | A2 入驻审核（08 §5.2）：新增 AdminMerchantAuditController + AdminTherapistAuditController（就近放各自模块，审核队列+通过/驳回，资质 audit_status 联动主表 status）+ 前端审核页双 Tab/路由/菜单；含 8 个单测 | 心飞为你飞
