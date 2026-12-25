# 变更记录

> 格式：`日期 | 模块 | 更新内容 | 开发者`（遵循 personal myrule §三「文档同步」）。
> 仅记录工程代码与配置的实质变更；需求文档（docs/）的版本演进由各文档头部与 45 矩阵变更记录承载，不在本表重复。

## v1.2.0（2026-12-25）

### 新增

- feat(analytics): 官网 canonical/og 统一为 CF Pages 根域并接入 Web Analytics
- feat(demo): 演示站统一扫码门禁与登录图形验证码
- feat: 演示站链接支持 ?code= 访问码自动放行（无需复制粘贴）
- feat: 官网迁移 v9 Astro 母版
- feat: 演示站首屏改为登录页，未通关前不展示后台（访问码 itxinfei）
- feat: 演示站首屏统一为公众号口令登录门禁（口令 itxinfei）
- feat(demo): 演示端统一先登录（admin/123456）
- feat: 演示页扫码识别后定位对应单据并高亮
- feat: 演示页统一支持扫码取景（有扫码入口即开摄像头）
- feat: 演示站加登录入口，水印统一为「演示环境 · 心飞软件」
- feat: 补齐全套品牌物料（logo/favicon/og/小程序/UI兜底）
- feat(user): G14 消息未读角标接线，新增 useUnreadNotice 与分类聚合口径（30 §9.9）
- feat(review): C端补充说明接线并对齐后端契约，追加窗口统一 72h（30 §8.4）
- feat(user): 下单前实名强校验拦截，5 处入口复用 useRealNameGuard（30 §1.3.1）
- feat(user): C 端实名认证接二要素契约，状态判定口径统一为 realName 非空（O-121）
- feat(ui): 商户端与运营后台补 44px 触控令牌，看板卡片无障碍化
- feat(user): 退款整页改为唯一入口，移除订单详情退款弹窗
- feat(user): 收藏 / 足迹 / 实名三页接真实数据
- feat(user): 第 220 批 个人资料昵称自助修改接线（PUT /user/profile）
- feat(therapist): 第 219 批 一键呼救双入口收口（抽 useSos）+ hover-stay-time 数值绑定修正
- …… 另 88 条

### 修复

- fix: 架构图脚本字体栈改用思源黑体优先，去掉微软雅黑
- fix(analytics): 修复 GitHub Pages 云统计信标未加载
- fix(docs): robots.txt 解除 gitignore 忽略并入库；pre-commit 放行站点根 robots.txt
- fix(config): 修复 JDBC 连接串缺失 jdbc:mysql:// 前缀与库名前斜杠
- fix(db): 建库脚本里的数据库账号与库名同步为 itxinfei_* 口径
- fix(naming): 补齐 META-INF 自动配置注册文件与残留引用中的旧包名
- fix(site): 站点基路径由 /xfdj/ 改为 /itxinfei-onsite/，修复改名后 GitHub Pages 样式丢载
- fix: 门禁脚本与二维码改短缓存，避免改版后老访客拿旧版
- fix: 门禁 SDK 缺省按演示登录页骨架渲染，杜绝后台先渲染再盖遮罩
- fix: 首页首屏图 src 与 srcset 同步站点前缀，消除 GitHub Pages 裂图
- fix: 访问码弹窗一律水平居中，取消演示登录页下的左偏布局
- fix: 演示站门禁改为浮在演示页上的轻模糊弹层
- fix(docs): 放行 _redirects/_headers 并补 CF 路径前缀映射
- fix(build): 根 POM 改为继承官方 spring-boot-starter-parent 4.0.10，移除对本地私有父 POM 的依赖
- fix: 演示页数据快照时间改为浏览器本地时间动态显示
- fix: xfdj 两应用前端工具链抬齐——vue 3.5.46、element-plus 2.14.9、 @types/node 26.6.11、eslint 10.16.0、stylelint 18.2.0
- fix: 分享卡片标题与分享图绝对化，演示壳防溢出
- fix: 演示页水印统一为演示环境·心飞软件
- fix: 演示页字块按字符数自适应字号
- fix(user): 完善下单支付与安全中心交互状态
- …… 另 89 条

### 性能

- perf: 门禁二维码改为内联 data URI，去掉独立图片请求并加一次失败重试
- perf(docs): 补 Cloudflare 响应头长缓存规则
- perf: 凭据扫描改为批量 git grep，修复大快照提交超时
- perf: 优化 VM 部署配置与 CI 门禁

### 文档与维护

- docs: 官网与演示链接切换到 Cloudflare Pages
- chore: 补齐开源协作基建（CODEOWNERS / dependabot / 行为准则）
- docs(readme): 开头点明克隆后跑不起来是正常的，避免重复提问
- style: 字体栈统一 Noto Sans SC 优先，清理商业字体声明
- style: 全站字体改用免费可商用的思源黑体（Noto Sans SC），清除商业字体声明
- chore: 升级 pnpm 12.23.0，补 workspace allowBuilds 并重生成 lockfile
- test: 测试数据与架构图旧代号 xfdj 清理
- chore: 同步 lockfile（依赖去 ^/~ 钉版后）
- chore: 前端依赖去 ^/~，钉精确版本
- refactor: 清理旧代号，环境示例与检查脚本目录统一现名
- chore: 清理冗余 pnpm-lock，统一保留 package-lock.json
- chore: 更新 pre-commit 钩子
- docs: 补 .github issue/PR 模板（+pr）
- docs: README 补接口与部署文档入口
- docs: 按九段模板统一 README 结构并核对技术栈与合规边界
- refactor: 补齐测试类作者署名统一为 itxinfei
- refactor: 统一作者署名为 itxinfei 并清理脚手架来源声明
- docs: 价目表补充声明——模板参考价，非最终报价（2026-12-18）
- docs: 商业交付方案价格整体上浮 30%，年维护最低 1.5 万（2026-12-18）
- docs: 增加商业交付方案（在线可读版 + Word 版）并补 README 入口；钩子放行 docs/paid
- …… 另 309 条

### 其它

- 统一 jdbc 库名分隔符为下划线
- 统一 onsite 环境变量前缀为 ITXINFEI_ONSITE_
- @ fix: C端导航与TabBar四项缺陷修复，共享层统一收口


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
