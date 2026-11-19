# 心飞到家 · Week0 前端初始化执行手册

> 项目：心飞到家　版本 v1.3　日期 2026-11-19
> v1.3：第 153 批 依赖升级回填——§7 矩阵按四工程 `package.json` 实测值刷新：uni-app `3.0.0-5030420261029002`（原 50206）、PC 端 Vite `8.3.8`（原 8.3.7）/ vue-router `5.5.1`（原 5.4.0）/ axios `1.21.1`（原 1.21.0）；Vue / Pinia / wot-ui / unibest / Element Plus / TypeScript 不变。纯事实回填，不裁决版本号，联动 13 v2.9、05 v3.94。以下 v1.2 为历史快照）
> v1.2：第 58 批 O-15① 关闭回写——请求库选型经 05 v3.37 裁准**维持零依赖 `uni.request` 自封装**，02 v1.4 §4.1 选型表已删 luch-request 收口对齐；§4/§6 原「口径分歧登记 O-15」措辞转已裁决，O-15② 传递依赖高危项（移动端各 79 项）维持开放、随 uni-app/vite 升级按 13 §15.1 第 5 步消化。施工事实（删 alova、request.ts 唯一实例）不变。
> v1.1：Week0 执行完毕，回写实测结果——§4 增「施工实测与偏差」6 条（非交互创建 / manifest 生成与 `prepare` 修正 / 目录对齐落地 / 合规清理 / 验证口径 / 端口顺延）；§6 审计补镜像无 audit 端点须改公共源 + 移动端 79 项高危传递依赖登记 O-15；§7 八行占位全部替换为实测版本并补记 axios 1.21.0；§8 Checklist 增实测列。
> 范围：M1 Week0 四个前端工程初始化、依赖钉版落锁与 13 §15.2.1 回填（关闭 45 §8.2 O-1）的可执行操作手册
> 关联文档：[13-AI编程规约](13-AI编程规约(大厂级).md) §15.2.1/§16.2 · [02-技术选型](02-技术选型与架构设计.md) §4.1/§4.4 · [09-原型与UI规范](09-原型与UI规范.md) §6 · [10-工程规范](10-工程规范与开发约定.md) · [45-需求实现追踪矩阵](45-需求实现追踪矩阵.md) §8.2 O-1 · [00-README](00-README.md)

---

## 1. 目标与关闭条件

| 项 | 口径 |
|---|---|
| 目标 | 完成前端四工程初始化，依赖精确钉版 + 锁文件落库，回填 13 §15.2.1 版本矩阵 |
| 关闭条件 | ① 四工程 `package.json` 全部精确版本（无 `^`/`~`）；② 锁文件（`pnpm-lock.yaml`）入库；③ 13 §15.2.1 八行依赖全部回填实测版本；④ 45 §8.2 O-1 标记关闭 + 05 §7 台账补裁决行 |
| 本手册边界 | 仅前端工程初始化；后端 `xfdj-server` 骨架、CI/CD、HBuilderX 打包配置不在本手册（分别见 13 §16.1、16 号手册） |
| 纪律 | 本手册**不裁决任何版本号**——版本以脚手架实测为准回填（13 §15.2.1 明文）；施工遇缺口即停手登记 45 §8.2（AGENTS.md §3.1） |

## 2. 前置条件（工具链）

| 工具 | 基线要求 | 本机实测（2026-11-08） | 结论 |
|---|---|---|---|
| Node.js | ≥ 20（unibest 官方前置） | v22.22.2 | ✅ |
| pnpm | ≥ 9（unibest 官方前置） | 10.28.0 | ✅ |
| Git | 必须（husky 依赖） | 2.55.0 | ✅ |
| HBuilderX | App 端运行/云打包必须（正式版） | 未检测（App 打包环节再装） | ⚠ 延后项 |
| 微信开发者工具 | 小程序调试必须 | 未检测（`dev:mp-weixin` 环节再装） | ⚠ 延后项 |

镜像源配置（一次性）：

```bash
# pnpm 淘宝镜像（国内网络；Gitea 私有包发布时另配 registry，见 §6）
pnpm config set registry https://registry.npmmirror.com
```

## 3. 工程总览（四工程 + shared）

依据 02 §4.4（移动端）与 13 §16.2（PC 端），前端共 **4 个独立工程**：

| 工程 | 技术栈 | 依据 | M1 范围 |
|---|---|---|---|
| `xfdj-user` | unibest + uni-app + Vue3 + TS + Pinia + wot-ui | 02 §4.4 | C 端 App + 微信小程序 |
| `xfdj-therapist` | 同上（独立工程，非条件编译分端） | 02 §4.4 | 技师端 App + 微信小程序 |
| `xfdj-merchant` | Vue3 + Vite + TS + Element Plus + vue-router + Pinia | 13 §16.2 | 商户 PC（39 布局） |
| `xfdj-admin` | 同上 | 13 §16.2 | 运营 PC（40 布局） |
| `@xfdj/shared`（npm 包） | 请求/工具/类型/UI 主题 | 02 §4.4 | Gitea 私有 npm 包，**不用 git 子模块** |

> ⚠ shared 包发布依赖 Gitea Packages npm registry（02 §8）：若 Week0 时 Gitea 未就绪，允许临时以 `file:../shared` 本地路径引用过渡，但**必须登记 45 §8.2**（勿静默降级），Gitea 就绪后切回私有 registry 并关闭该行。

目录位置：四工程与 shared 平级放置于仓库根 `frontend/` 下（新增目录约定，属执行层布局，不改变 13 §16.2 的工程内部结构）。

## 4. 移动端两工程初始化（unibest）

**表 4-1 unibest 创建命令（官方 CLI，已核对 unibest.tech）**

```bash
cd frontend
# 用户端（C 端）
pnpm create unibest xfdj-user -t base -u wot-ui-v2 -p h5,mp-weixin
# 技师端
pnpm create unibest xfdj-therapist -t base -u wot-ui-v2 -p h5,mp-weixin
```

**表 4-2 创建后固定动作（两工程各自执行）**

| 步骤 | 命令/动作 | 说明 |
|---|---|---|
| 1 | `pnpm install` | 首次安装；生成 `pnpm-lock.yaml` |
| 2 | `pnpm dev:h5` 冒烟 | localhost:9000 可访问即通过 |
| 3 | 记录版本 | 从 `package.json` 抄录 `vue` / `@dcloudio/*`（uni-app）/ `vite` / `pinia` / `wot-ui` 精确版本 → 填 §7 矩阵 |
| 4 | 目录对齐 | 按 13 §16.2 校正 `src/api|pages|components|stores|utils|static`（unibest 约定式路由与 13 §16.2 兼容；冲突时 13 为准，`utils/request.ts` 唯一请求实例红线不可破） |
| 5 | 禁装 vue-router | uni-app 端用 `pages.json`（13 §15.2.1 明文） |

**施工实测与偏差（2026-11-09，两工程一致）**

1. **非交互创建**：CLI 仍会弹交互项，须 `printf '\r' | pnpm create unibest <name> -t base -u wot-ui-v2 -p h5,mp-weixin -l false -i false`（`-l false` 关登录策略、`-i false` 关 i18n；图表多选无对应 flag，回车取空数组）。
2. **`src/manifest.json` / `src/pages.json` 缺失**：两文件由 `scripts/create-base-files.js` 从 `manifest.config.ts` / `pages.config.ts` 生成；pnpm 10 默认不执行 `predev:h5`（仅 `predev` / `predev:app` / `predev:mp` 存在），故首次 `pnpm dev:h5` 直接报 `ENOENT src/manifest.json`。处置：① 首次执行 `pnpm init-baseFiles`；② 把脚手架 `prepare` 由 `pnpm init-husky & pnpm init-baseFiles` 改为 `pnpm init-baseFiles`——同时消除 `git init` 在子目录建嵌套仓库的风险（husky 钩子在父仓库不生效）。
3. **目录对齐落地**：`src/store/` → `src/stores/`；请求实例由 `src/http/http.ts` 迁至 `src/utils/request.ts`（13 §16.2 红线路径），拦截器/类型/枚举收至 `src/utils/http/`；删除脚手架 alova 演示层（`http/alova.ts`、`http/vue-query.ts`、`api/foo-alova.ts`、`service/`）并移除 `alova` / `@alova/adapter-uniapp` / `@alova/shared` 三个依赖——请求层改为零新增依赖的 `uni.request` 封装（第 58 批 O-15① 裁准维持此方案，02 v1.4 §4.1 已删 luch-request 收口对齐，05 v3.37；O-15② 传递依赖治理维持开放）。
4. **合规清理**：删除脚手架自带的 `AGENTS.md`、`.agents/`、`.cursor/`、`hermes/`（AGENTS §8.1 禁止入 Gitee）；`vue-router` 从移动端 `package.json` 移除（13 §15.2.1 与表 4-2 第 5 步）。
5. **验证口径**：`pnpm build:h5` + `pnpm build:mp-weixin` 均 `Build complete`；`pnpm type-check` 项目源码 0 错（`@wot-ui/ui` 自带 d.ts 有 20+ 历史类型噪声，非本项目代码，暂不处理）。mp-weixin 构建尾部「打开微信开发者工具失败」为本机未装该工具，不影响产物。
6. **端口占用**：9000 / 5173 / 5174 常被本机其他进程占用，vite 会自动顺延（9001 / 5175），冒烟以日志 `Local:` 行为准，勿硬编码端口断言。

## 5. PC 两工程初始化（create-vue + Element Plus）

**表 5-1 创建命令（Vue 官方脚手架 create-vue）**

```bash
cd frontend
npm create vue@latest xfdj-merchant   # 交互选：TypeScript + Router + Pinia + ESLint/Prettier（不选 JSX/Vitest 可后补）
npm create vue@latest xfdj-admin
```

**表 5-2 创建后固定动作（两工程各自执行）**

| 步骤 | 命令/动作 | 说明 |
|---|---|---|
| 1 | `pnpm install && pnpm add element-plus` | Element Plus 全量引入（M1 不做按需插件，39/40 为 px 布局 PC 端） |
| 2 | `pnpm dev` 冒烟 | 默认 5173 端口可访问 |
| 3 | 目录落位 | 按 13 §16.2 PC 要点建 `src/router/`（含权限守卫）、`src/views/<domain>/`、`src/api/`、`src/store/`、`src/layout/`、`src/styles/` |
| 4 | 记录版本 | 抄录 `vue` / `vite` / `vue-router` / `pinia` / `element-plus` 精确版本 → 填 §7 矩阵 |
| 5 | 请求实例 | `src/utils/request.ts` 唯一实例（axios），错误码映射以 24 为准（13 §16.2 分层职责） |

## 6. 依赖钉版与落锁（13 §15.1 红线）

1. **去前缀**：四工程 `package.json` 中所有 `dependencies`/`devDependencies` 的 `^`/`~` 前缀全部移除（保留精确版本）。两步校验：

```bash
# ① 粗筛（命中项须逐条确认；本仓实测仅剩 PC 工程 engines.node 运行环境约束，非依赖，保留）
grep -nE '"(\^|~)[0-9]' frontend/*/package.json

# ② 精检：只看 dependencies/devDependencies，输出 "OK: 零前缀" 为通过
node -e "const fs=require('fs');const bad=[];for(const d of ['xfdj-user','xfdj-therapist','xfdj-merchant','xfdj-admin']){const p=JSON.parse(fs.readFileSync('frontend/'+d+'/package.json','utf8'));for(const s of ['dependencies','devDependencies'])for(const [k,v] of Object.entries(p[s]||{}))if(/^[\^~]/.test(v))bad.push(d+' '+k+' '+v)}console.log(bad.length?bad.join('\n'):'OK: 零前缀')"
```

2. **重新落锁**：去前缀后每工程执行 `pnpm install` 刷新 `pnpm-lock.yaml`，锁文件**必须入库**（`.gitignore` 不得排除）；随后 `pnpm install --frozen-lockfile` 必须零差异通过。
3. **审计**：每工程 `pnpm audit --prod` 记录结果（13 §15.1 流程第 4 步）；高危项按 §15.1 更新流程处理。
   - 工程 `.npmrc` 指向 npmmirror，该镜像**不实现 audit 端点**（`ERR_PNPM_AUDIT_ENDPOINT_NOT_EXISTS`），须显式改源复测：`pnpm audit --prod --registry https://registry.npmjs.org`。
   - Week0 实测（2026-11-09）：`xfdj-merchant` / `xfdj-admin` 0 项；`xfdj-user` / `xfdj-therapist` 各 79 项（high 34 / moderate 36 / low 9），高危集中于 uni-app 工具链传递依赖（vite 5.2.8、rollup、postcss、js-yaml、picomatch、immutable、vue-i18n 9.1.9 等），修复须升 uni-app / vite 主版本并全量回归 → 已登记 45 §8.2 **O-15**，Week0 不擅自升版。
4. **私有 registry**：`@xfdj/shared` 发布用 Gitea Packages 地址（`npm publish --registry <gitea-npm-url>`），与淘宝镜像并存于工程 `.npmrc`（发布源/安装源分离）。

## 7. 13 §15.2.1 回填模板（版本矩阵）

实测后按下表抄录精确版本回填 13 §15.2.1 八行（`x.y.z` 为占位，禁止手填猜测值）：

| 依赖 | xfdj-user | xfdj-therapist | xfdj-merchant | xfdj-admin | 13 §15.2.1 对应行 |
|---|---|---|---|---|---|
| uni-app（@dcloudio/* 主版本） | 3.0.0-5030420261029002 | 3.0.0-5030420261029002 | — | — | uni-app 行 |
| Vue | 3.4.21 | 3.4.21 | 3.5.45 | 3.5.45 | Vue 行 |
| Vite | 5.2.8 | 5.2.8 | 8.3.8 | 8.3.8 | Vite 行 |
| Pinia | 2.0.36 | 2.0.36 | 4.1.0 | 4.1.0 | Pinia 行 |
| wot-ui | @wot-ui/ui 2.4.0 | @wot-ui/ui 2.4.0 | — | — | wot-ui 行 |
| unibest（脚手架/CLI 版本） | CLI 4.0.18 / 模板 4.4.1 | CLI 4.0.18 / 模板 4.4.1 | — | — | unibest 行 |
| Element Plus | — | — | 2.14.8 | 2.14.8 | Element Plus 行 |
| vue-router | — | — | 5.5.1 | 5.5.1 | vue-router 行 |

> 回填规则：同一依赖多工程版本不一致时，13 表按"移动端 / PC 端"双值记录并注明工程来源（13 本表不独立裁决版本号）。
> 附带记录（13 §15.2.1 无独立行）：PC 请求层 `axios` **1.21.1**（本手册 §5 指定唯一实例）；移动端请求层为脚手架自带 `uni.request` 封装（零新增依赖），实现路径 `src/utils/request.ts`——第 58 批 O-15① 裁准维持该方案，02 v1.4 §4.1 已删 luch-request 收口对齐（05 v3.37）；O-15② 传递依赖高危项维持开放。
> 移动端 TypeScript **5.8.3**、PC 端 TypeScript **6.0.3**（随各自脚手架基线，同属构建工具链，不入 13 八行）。

## 8. 验收 Checklist 与 O-1 关闭流程

**表 8-1 验收 Checklist（含 2026-11-09 Week0 实测结果）**

| # | 检查项 | 通过标准 | Week0 实测 |
|---|---|---|---|
| 1 | 四工程存在且可启动 | `pnpm dev*` 冒烟通过 | ✅ 移动端 `dev:h5` HTTP 200；PC `pnpm dev` HTTP 200（5173/5174 被占时顺延 5175，移动端 9000 被占时顺延 9001，均以日志 `Local:` 行为准） |
| 2 | 零前缀 | §6 校验脚本输出为空 | ✅ 精检 `OK: 零前缀`；粗筛仅剩 PC `engines.node`（非依赖） |
| 3 | 锁文件入库 | 四份 `pnpm-lock.yaml` 在 git 内 | ✅ 四份锁文件已生成且 `--frozen-lockfile` 零差异 |
| 4 | 目录合规 | 移动端 = 13 §16.2 uni-app 结构；PC = §16.2 PC 要点 | ✅ 移动端 `api/pages/components/stores/utils/static`（`store/` 改 `stores/`，请求实例落 `utils/request.ts`）；PC `router`(含守卫)`/views/<domain>//api//store//layout//styles/` |
| 5 | 请求实例唯一 | 全仓 grep 无第二处 axios/uni.request 实例化 | ✅ 移动端仅 `src/utils/request.ts` 一处 `uni.request`；PC 仅 `src/utils/request.ts` 一处 `axios.create`（脚手架 alova/vue-query 演示层已移除） |
| 6 | 13 回填 | §7 矩阵全部实值，无占位残留 | ✅ 八行已回填（见 §7），并补记 axios / TypeScript |
| 7 | 审计 | `pnpm audit` 结果已记录 | ✅ PC 0 项；移动端各 79 项（high 34）已记录并登记 O-15 |

**表 8-2 O-1 关闭流程（四步台账联动，缺一不可）**

| 步骤 | 文档 | 动作 |
|---|---|---|
| 1 | 13 §15.2.1 | 八行版本回填 + ⚠ 未钉版注改为"已钉版（见锁文件）" |
| 2 | 45 §8.2 | O-1 行标 ✅ 关闭（引用本手册 §7 实测矩阵 + 各工程 lock 版本） |
| 3 | 05 §7 | 台账补裁决行（Week0 依赖钉版完成，四工程版本矩阵定稿） |
| 4 | 12 §4 | 维护记录补行（文档联动：13/45/05/46 四份） |

## 9. 纪律与边界

- 本手册为**执行层手册**，不产生新业务口径；与 13/02/10/24 冲突时以高位文档为准（12 §2.2 仲裁链）。
- unibest/create-vue 脚手架自带配置（ESLint、husky、UnoCSS 等）**视为已审批基线**，逐项增删需走 13 §15.1 引入流程。
- 施工中遇契约缺口（如 08 无对应接口、13 无目录约定）→ 停手登记 45 §8.2，禁止发明补齐（AGENTS.md §3.1）。
- 品牌官网（W001，vite-ssg）为 P1、不在 Week0 四工程内；如提前启动须先登记。

---

## 变更记录

| 版本 | 日期 | 变更内容 |
|---|---|---|
| **v1.3** | **2026-11-19** | 第 153 批 依赖升级回填：§7 矩阵按四工程实测刷新（uni-app `3.0.0-5030420261029002`、PC Vite `8.3.8` / vue-router `5.5.1` / axios `1.21.1`）；纯事实回填，不裁决版本号。联动 13 v2.9、05 v3.94 |
| **v1.2** | **2026-11-12** | 第 58 批 O-15① 关闭回写（用户拍板甲案，履行 05 v3.37 终裁）：请求库选型裁准**维持零依赖 `uni.request` 自封装**——①§4 目录对齐落地条与 §6 附带记录两处「与 02 §4.1 luch-request 口径分歧登记 O-15」措辞转已裁决（02 v1.4 已删 luch-request 收口对齐）；②施工事实零改动（alova 演示层移除、`src/utils/request.ts` 唯一实例、四工程零 luch-request 依赖）；③O-15② 传递依赖高危项（移动端各 79 项）维持开放，随 uni-app/vite 升级按 13 §15.1 第 5 步全量回归后消化。联动 02 v1.4、13 v2.6、45 v1.44、00/12 v6.34 |
| **v1.1** | **2026-11-09** | Week0 执行回写：§4 施工实测与偏差（unibest 非交互参数 / `init-baseFiles` 与 `prepare` 修正 / stores 与 utils/request.ts 对齐 / 删除脚手架 AI 目录与 alova 演示层 / build+type-check 验证口径 / 端口顺延）；§6 审计改公共源复测（PC 0 项、移动端各 79 项）并登记 O-15；§7 实测版本矩阵；§8 Checklist 实测列 |
| **v1.0** | **2026-11-08** | 初版：四工程初始化命令序列（unibest CLI 已核对官方文档 / create-vue 官方脚手架）+ 钉版落锁红线 + 13 §15.2.1 回填模板 + O-1 关闭四步台账流程；工具链实测 Node 22.22.2 / pnpm 10.28.0 / git 2.55.0 全部满足前置；本手册不裁决版本号、不产生新业务口径 |
