# itxinfei-onsite 前端视觉规范（入口索引）

> 本文件是四端 UI 的**入口索引与硬约束清单**，不是规范正文。
> 规范正文在 `docs/44-核心功能缺口闭环补充设计.md` 之前的四端布局文档：`docs/09-原型与UI规范.md`、`docs/36`–`docs/40`、审查结论 `docs/54-四端UI综合审查报告.md`（docs 不入库，克隆后本地缺失属正常）。
> **代码级唯一真源 = 各端令牌文件**，本文与 docs 冲突时以令牌文件为准；令牌文件之间冲突以用户端为基准。

## 1. 令牌真源（改视觉先改这里，不要在页面写值）

| 端 | 令牌文件 | 共享层 |
|---|---|---|
| 用户端 | `frontend/itxinfei-onsite-user/src/style/tokens.scss` | `app-shell.scss`、`controls.scss`、`index.scss` |
| 技师端 | `frontend/itxinfei-onsite-therapist/src/style/tokens.scss` | `app-shell.scss`（卡片/按钮/空态/页头骨架）、`index.scss`（基础交互层） |
| 商户端 | `frontend/itxinfei-onsite-merchant/src/styles/tokens.css` | `pc.css`、`dashboard.css` |
| 运营端 | `frontend/itxinfei-onsite-admin/src/styles/tokens.css` | `index.css`（基础交互层） |

四端同名令牌取值必须一致：`--dur-micro 120ms`、`--dur-short 220ms`、`--dur-long 420ms`、`--ease-out cubic-bezier(.16,1,.3,1)`、`--glass-blur 12px`、`--page-gutter 12px`、`--color-ink-inverse oklch(99% 0 0)`。新增令牌先加到用户端，再同步另外三端，不允许只在一端存在。

## 2. 交互口径

- **按压反馈在 pointer-down 生效**，不等 click：`:active` 只动 `transform: scale(.97)`（PC `.98`），过渡 `var(--dur-micro) var(--ease-out)`。
- 动效只允许动 `transform` / `opacity` / 颜色，禁止动宽高、`top/left`、`box-shadow` 做位移动画。
- 可中断：同一元素连续点击时，新动画从当前值续接，不回跳起点（用 transform 天然满足，勿用 `animation` 重播）。

## 3. 无障碍三档降级（每端基础层必须各写一遍）

- `prefers-reduced-motion: reduce`：过渡缩到 1ms，按压改透明度（`.86`）不位移。
- `prefers-reduced-transparency: reduce`：玻璃面（tabbar、吸顶筛选条、`.topbar`）改实心底色，`backdrop-filter: none`。
- `prefers-contrast: more`：细描边换 `--color-rule-strong`。

## 4. 组件复用

- 新建页面前先查 `src/components/`；页面私有子组件放 `pages/xxx/_components/`。
- 现有共享组件：用户端 `app-page-head` / `app-toast` / `deal-card` / `empty-state` / `schedule-picker` / `skeleton-list` / `SosButton` / `demo-badge`；技师端 `tech-page-head` / `tech-empty` / `tech-avatar`；商户端 `page-head` / `AppIcon` / `PcSprite`；运营端 `page-head` / `crud-page`。新页面按语义就近复用，不要为同一结构再写一份。
- 同工程同一结构出现 ≥2 次必须抽公共组件，闸门 `python scripts/ui-check.py assert-dup`（存量基线 `.ui-dup-baseline`，只降不升）。
- 单页 ≤400 行，超限拆子组件或 composable。

## 5. 禁止清单

裸色值/裸间距（token 之外的 `#hex`、`rgba()`、`px` 字面量，`0`/`1px` 描边/`100%` 除外）｜`!important`｜新增 `:deep()` 穿透｜渐变文字与紫蓝渐变按钮｜毛玻璃当装饰（只用于功能性 chrome）｜emoji 当图标｜假状态徽章与闪烁圆点｜卡片套卡片超两层｜左侧彩色竖条当强调｜全站同一圆角｜编造数据冒充真实。

## 6. 常用命令

```bash
pnpm -C frontend/itxinfei-onsite-user dev:h5        # 用户端 H5，5181
pnpm -C frontend/itxinfei-onsite-admin dev           # 运营端 PC
pnpm -C frontend/itxinfei-onsite-therapist build:h5  # 技师端 H5 构建（改 scss 后用它验语法）
python scripts/ui-check.py assert-dup     # 组件复用闸门
node scripts/audit-prototype-layout.mjs docs/prototypes   # 原型侧审计（docs 缺失时跳过）
```

## 7. 已踩过的坑（改之前先看）

- **`pages.json` 是生成物**：`@uni-helper/vite-plugin-uni-pages` 每次构建都会重写 `pages` 数组与 `globalStyle`，手改的 `style`（含 `navigationStyle: custom`）与 `<route>` 块都会被覆盖回默认。页面导航配置必须写在 `definePage` 中；技师端排班页已声明 `navigationStyle: 'custom'`，与其它 tab 页一致。条件编译块用于平台差异，不替代页面配置生成源。
- **组件自动导入**：`UniComponents({ deep: true })` 扫 `src/components`，文件名 kebab-case 即组件名 PascalCase（`tech-page-head.vue` → `<TechPageHead>`），无需 import。
- **`@import` 弃用警告**：两端 scss 仍用 `@import`（Dart Sass 3.0 将移除），迁移到 `@use` 会改所有页面的变量可见性，未纳入当前批次。
