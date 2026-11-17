# 原型样式规范（强制）

> 本文件是 `docs/prototypes/` 下 46 个原型的样式契约。与 `AGENTS.md` §9 同级强制：违反即回滚，不接受"先这样、回头再收敛"。
> 存在的原因：46 个页面曾各自在 `<style>` 里复制组件定义，同一个按钮出现 34 / 36 / 38 三种尺寸、同一个标题出现 700 / 800 两种字重，改一处要改十几页，且改共享层不生效。收敛后由本规范保证不再复发。

## 1. 样式写在哪：唯一来源

| 文件 | 职责 | 允许写 | 禁止写 |
|---|---|---|---|
| `tokens.css` | 设计变量 | 颜色、间距、圆角、阴影、字号、动效曲线的 `--*` 变量 | 具体组件规则 |
| `base.css` | 元素级基线 | reset、`html/body`、排版基线、滚动条 | 业务组件 |
| `app.css` | 移动端共享组件（C 端 + 技师端） | `.head-*`、`.submit-bar`、`.chip`、`.tt-*`、`.proj-*` 等组件与其修饰类 | PC 后台组件 |
| `pc.css` | PC 后台共享组件 | `.page-head`、`.kpi*`、`.table*`、`.panel*`、`.topbar*`、`.nav*` | 移动端组件 |

**页面 `<style>` 只允许写两类内容**：

1. 本页独有的布局：只在当前页出现、且不与任何共享组件重名的区块（如某一页特有的时间轴容器、独有的栅格）。
2. 本页独有的断点：前提是共享层未覆盖该断点。共享层一旦覆盖，页面必须删掉。

**页面 `<style>` 禁止出现共享组件的外观属性**。判定标准：
`display` / `width` / `height` / `min-*` / `max-*` / `padding` / `margin` / `border` / `border-radius` / `background` / `color` / `font-*` / `letter-spacing` / `line-height` / `box-shadow` / `gap` / `flex` / `grid-*` / `position` / `overflow` —— 只要选择器是共享组件类（或其子选择器），一律禁止。

## 2. 差异怎么表达：修饰类

同一组件的外观差异，统一用修饰类 `.{组件}--{语义}` 承载，并在 `app.css` / `pc.css` 里紧邻基础规则定义：

```css
.head-back          /* 基础：36×36，透明 */
.head-back--raised  /* 白底 + 阴影，用于浅色/渐变页头 */
.head-back--glass   /* 玻璃磨砂，用于压图场景 */
.head-back--flush   /* 左移 8px，用于大内边距的 sticky 页头 */

.kpi-tape           /* 四列 */
.kpi-tape--6        /* 六列（商户首页），窄卡片同步收紧内边距 */
.tt-header--hero    /* 技师端落地页头 */
.head-title--nowrap /* 长标题不折行 */
```

**禁止的替代做法**：
- 整页重定义组件（`.head-back { width: 38px; ... }` 写 16 遍）
- 按页覆盖共享属性（`.toast { bottom: 32px }` 写 7 遍）
- 用 `!important` 强行压过共享层

## 3. 父子契约

- 子项写 `flex: 1` 时，父级**必须**声明 `display: flex`（或 `grid`）。父级漏声明，`flex:1` 语法合法但完全失效——`.submit-bar` 曾因此让两个按钮按内容宽度排在左边。
- flex 子项要能正确收缩，需写 `min-width: 0`；否则长文案会把兄弟项挤出容器。
- 父级容器自身尺寸变化（如按钮 34→36），必须确认父容器是内容撑开还是固定高度：固定高度的会挤压标题。

## 4. 改动必须给渲染证据

**只改 CSS 文件、不给实测值，视为未完成。** 必须做到：

1. `getBoundingClientRect()` 读真实宽高与坐标；
2. `getComputedStyle()` 读最终生效值（背景、字重、圆角、定位）；
3. 涉及响应式的，至少在断点两侧各测一次（可强制视口）；
4. 涉及视觉的，给截图或数值对比；
5. 结论写进交付说明，不是只留在对话里。

## 5. 审计闸门

```powershell
node scripts/audit-prototype-layout.mjs docs/prototypes
```

- 退出码 `0` 才允许提交；非 0 表示有 ERROR。
- **ERROR** = 页面声明了它引用的共享层里的同名属性 → 改共享层不生效。必须删页面那份，或改成修饰类。
- **WARN** = 共享层缺该组件（≥2 页各写一份），或页面补了共享层没写的属性（可能是页面差异，也可能是同一段被抄多次）。WARN 需要逐条判定，不许整批忽略。
- 下划线前缀文件（`_*.html`）视为历史归档，不参与审计。

## 6. 新增/修改组件的标准流程

1. 先 `grep` 该组件在多少页出现、有几种写法：
   ```
   Select-String -Pattern '^\.组件 \{' *.html
   ```
2. 只有一种写法 → 直接提到共享层，删除各页定义。
3. 有多种写法 → 先判断是「变体」还是「同名不同义」：
   - 变体（同一组件不同外观/尺寸）→ 基础规则 + 修饰类，逐页挂类。
   - 同名不同义（如 `.timeline` 有的只是 `margin-top`、有的是 flex 容器）→ **禁止合并**，先改名再谈收敛。
4. 改完跑审计 + 逐页实测，两者都过才算完成。

## 7. 反面案例（真实发生过，别重犯）

| 现象 | 根因 | 教训 |
|---|---|---|
| `.submit-bar` 两个按钮排在左边 | 父级 `.submit-bar` 漏 `display:flex`，子项 `flex:1` 全部失效 | 父子契约不成立时，语法正确也不报错 |
| 差点删掉 `.head-back` 后按钮变形 | `app.css` 里只有 `::after` 触控热区规则，没有外观定义 | 「选择器出现过」≠「组件已定义」 |
| 审计误报 20 个 `.page-head` 冲突 | 把 `pc.css` 当成全站共享，没看页面实际 `<link>` | 共享层按页面实际引用判定 |
| `.toast` 的 `bottom` 冲突漏报 | 把 `bottom` 当成纯热区属性排除在比较之外 | 排除属性只能排除 `content` 这类非布局属性 |
| `.timeline` 5 页 5 种写法 | 同名不同义：有的是容器，有的只是间距 | 合并前先验语义，不能看名字相同就合并 |
| 同一按钮 34/36/38 三种尺寸 | 每页各写一份，没有共享组件 | 尺寸只允许一处定义 |

## 8. 现有共享组件清单（新增时先查是否已有）

`app.css`：`.head-row`、`.head-back`（`--raised` / `--glass` / `--flush`）、`.head-title`（`--nowrap`）、`.submit-bar`、`.action-bar`、`.chip`、`.tt-header`（`--hero`）、`.tt-header__title`、`.tt-back`、`.proj-list` 系列、触控热区 `.head-back::after` 等。

`pc.css`：`.page-head`、`.kpi`、`.kpi-tape`（`--6` + 四档响应式）、`.table` / `.table-wrap`、`.panel` / `.panel__body` / `.panel-head`、`.toast`、`.topbar`、`.nav`、`.statebox`。

新增组件前先在这里登记，避免第二个来源。
