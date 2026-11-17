# 原型样式规范（强制）

> 本文件是 `docs/prototypes/` 下 46 个原型的样式契约。与 `AGENTS.md` §9 同级强制：违反即回滚，不接受"先这样、回头再收敛"。
> 存在的原因：46 个页面曾各自在 `<style>` 里复制组件定义，同一个按钮出现 34 / 36 / 38 三种尺寸、同一个标题出现 700 / 800 两种字重，改一处要改十几页，且改共享层不生效。收敛后由本规范保证不再复发。

## 0. 用户拍板的原则（先读这 9 条，再看细则）

> 下面每条都是用户在多轮对话里反复拍过的，不是推断。括号里是用户原话或等价表述。**任何一次改动先对照本表，再动代码。**

| # | 原则 | 用户原话 | 曾违反过的样子 | 现在由谁守 |
|---|---|---|---|---|
| 1 | **页面左右边距全站 12px，已定版，不再改** | 「全部改成 12px，定下来了。以后不要再修改了。」 | c-mine 用 11、c-home 用 12，同屏对比一眼看出 | `--page-gutter`；AGENTS §9.8；`audit` 查页头/内容区/底栏左右向值 |
| 2 | **同一组件只许有一个来源，页面只引用不复写** | 「我强调很多次了，就是样式和布局必须一样，做成组件复用。」 | 同一个返回钮 34/36/38 三种尺寸；同一标题 700/800 两档字重；`.proj-list` 在 c-home 与 c-merchant-projects 各写一套 | `app.css` / `pc.css` 单点定义；`ui-check.py` 的 `SHARED_CLASSES` + `dup` 断言 |
| 3 | **不许到处另起设计，差异只许用修饰类** | 「不要乱设计，到处设计。」「不要随便设计样式。」 | `.hero` / `.cover` / `.section` 在多页各有一套；`.proj-row` 宽高各页不同 | `.{组件}--{语义}` 修饰类；`audit` 报 **ERROR**：页面覆盖共享层同名属性 |
| 4 | **规范里没有的值，一个都不许写** | 「规范没有 22px，就不要写啊。」 | c-message 返回钮图标写 22px（规范只有 16/20/24） | 图标三档 `--icon-sm/md/lg`；`audit` 只认令牌，写 px 即判违规 |
| 5 | **间距要有节奏：标题→内容、内容→列表，都按同一套 12 走** | 「推荐项目和下面的 `proj-row` 距离有点远了，用户看起来要一样边距啊。」 | c-home 标题到列表 24、别处 12；筛选条自带 12 又叠列表 16，变成 28 | 同类容器一律 12；`.{list}--flush` 收掉重复内边距；改动附实测值 |
| 6 | **改组件要能一处生效，不许每页去改** | 「到时候我要修改组件布局，不是要每一个页面都要去改？？？」 | 改共享层不生效，改一处要改十几页 | 样式靠共享层、结构靠 `_partials` marker；`build-prototypes.mjs --check` 阻断结构漂移 |
| 7 | **动布局必须附实测证据，不许只改 CSS 就说完事** | 「我要求就是页面样式统一、布局合理、好看好用的效果。」 | 改完不测，用户开页面就看出「距离有点远」 | 每次改动跑 `getBoundingClientRect` / `getComputedStyle` 实测值，写进批次条目 |
| 8 | **不许把已经好的布局调乱；提交只提交自己的改动** | 「怎么总是把好好的布局调乱呢？」「你提交你的。」 | technician 头部被改乱；把别人正在改的 `frontend/`、`AGENTS.md` 一起带走 | 改前对照截图、改后回归同批页面；`git add` 限定 pathspec，禁 `git add -A/.` |
| 9 | **静态原型页面一律不许删；要删必须先拿到用户明确同意** | 「静态原型页面禁止删除，要删除必须用户同意，写入规范里。」 | 误删 `icons-sprite.inc` 35 个 symbol；脚本重写把页面区块冲掉 | §13 文件生命周期；批量脚本禁带删除分支；`git rm` / 删文件前先贴清单等确认 |

### 每条原则对应的复查命令（提交前跑一遍）

```bash
node scripts/audit-prototype-layout.mjs docs/prototypes     # 原则 1/3/4/5：ERROR 0
python scripts/ui-check.py dup                              # 原则 2/6：0 个跨页重复类
node scripts/build-prototypes.mjs --check                   # 原则 6：组件结构漂移
python scripts/ui-check.py assert docs/prototypes --baseline # 原则 4/5：新增硬编码即 ERROR
git status --porcelain                                      # 原则 8：只暂存自己的路径
git status --porcelain | findstr /R "^ D ^D " 2>nul         # 原则 9：出现 D 就是有页面被删，立刻停手
```

### 为什么这些原则会反复违反（写在这里，就是让下次别再犯）

1. **新增页面时照着自己写**：新建页最容易把别页的组件复制进 `<style>`，因为「改别人的组件怕影响别处」。正确做法是**先查 §8 共享组件清单**，缺组件就加到共享层，而不是新页自写。
2. **只改一页觉得"不影响别人"**：任意一页的私有样式都是下一个页面的模板，一次将就就是一次扩散的起点。
3. **改了 CSS 没渲染验证**：`file://` 缓存极顽固，肉眼不看、数值不测，等于没改。
4. **拿"原型不用这么严"当借口**：原型是施工依据，原型不严 = 真机上线后各端各写一套。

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
.head-back          /* 基础：36×36，白底 + shadow-card，全站唯一外观 */
.head-back--hero    /* 压在页头大图左上：仅改定位（absolute），外观同基类 */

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
5. **结构也要单源**：组件在 ≥2 页出现且 DOM 结构一致时，把结构写进 `_partials/<组件>.html`，页面只留成对 marker，`node scripts/build-prototypes.mjs` 展开；`--check` 必须 exit 0。只搬 CSS 不搬结构 = 半成品，下次改布局仍要逐页改。

## 7. 反面案例（真实发生过，别重犯）

| 现象 | 根因 | 教训 |
|---|---|---|
| `.submit-bar` 两个按钮排在左边 | 父级 `.submit-bar` 漏 `display:flex`，子项 `flex:1` 全部失效 | 父子契约不成立时，语法正确也不报错 |
| 差点删掉 `.head-back` 后按钮变形 | `app.css` 里只有 `::after` 触控热区规则，没有外观定义 | 「选择器出现过」≠「组件已定义」 |
| 审计误报 20 个 `.page-head` 冲突 | 把 `pc.css` 当成全站共享，没看页面实际 `<link>` | 共享层按页面实际引用判定 |
| `.toast` 的 `bottom` 冲突漏报 | 把 `bottom` 当成纯热区属性排除在比较之外 | 排除属性只能排除 `content` 这类非布局属性 |
| `.timeline` 5 页 5 种写法 | 同名不同义：有的是容器，有的只是间距 | 合并前先验语义，不能看名字相同就合并 |
| 同一按钮 34/36/38 三种尺寸 | 每页各写一份，没有共享组件 | 尺寸只允许一处定义 |
| `.order-card` 三页三种东西（订单卡 / 我的订单入口卡 / 关联订单小卡） | 同名不同义，且都没定义在共享层 | 上移前先按语义拆名：`.order-card` / `.order-entry` / `.linked-order` |
| 评价卡两页两套版式（头像 40 vs 32，日期位置不同） | 只统一了类名，没统一版式 | 「同名」不等于「同款」；先定版式再谈复用 |
| 页头/项目卡/订单卡/评价卡 CSS 早已共享，页面仍在手抄结构 | 组件化只到 CSS 层，HTML 结构仍靠人复制 | **样式与结构都要单源**：结构进 `_partials`，用 marker 生成 |

## 8. 现有共享组件清单（新增时先查是否已有）

`app.css`：`.app`（版心容器，`--login` / `--launch` / `--wechat` / `--paper` / `--column` / `--bottom-lg` / `--bottom-3xl`，含 >431px 宽屏阴影）、`.page-head`（页头容器，**选择器带 `.app` 前缀**避免撞 pc.css 的 PC 版；`--soft` / `--bare` / `--tall` / `--fixed` / `--bar` / `--float` / `--split` / `--overlay`）、`.head-row`、`.head-back`（**36×36 + 白底 + `shadow-card` 全在基类内，全站 18 个实例同款外观**；唯一修饰类 `--hero` 只做压图绝对定位；`--raised` / `--glass` / `--flush` 已于 2026-11-17 第 139 批删除，**禁止再新增返回钮外观修饰类**；**`position: relative` 在基类内，供 `::after` 热区锚定，勿在页面或热区段重设**）、`.head-title`（`--nowrap`；`::after` 为标题下 15px 嫩绿高亮条，14 页统一，**新增页禁在页面重写 `::after`**）、`.submit-bar`、`.action-bar`、`.chip`、`.tt-header`（`--hero`）、`.tt-header__title`、`.tt-back`（含 `svg` 走 `--icon-md` 20px，**图标尺寸写进组件，页面禁写 `.tt-back svg`**）、`.proj-list` 系列（`--bleed` / `--flush` / `--tabbed`；项目卡几何**全站唯一**：卡 366×110 / 封面 90 / 内边距 10 / 名 14·800 / 按钮 72×34 圆角 12，c-home + c-merchant-projects + c-merchant-detail 三页 13 张卡同款，**`--home` 修饰类已删，禁止再出现第二套几何**）、`.upload-grid`（`--loose`）、`.upload-tile`（`--add`；`__img` / `__del`，3 页共用，**页面禁写 `.upload-*` 任何外观属性**）、触控热区 `.head-back::after` 等。

**2026-11-17 第 141 批（C 端补页新增，均已在 `app.css` 落地，页面直接复用）**：`.page-body`（内容区容器：纵向 + `--space-sm` 卡间距 + `--page-gutter` 页边距；`--flush` 顶贴页头 / `--tight` 底部接 `.submit-bar` 时收窄。**页面禁再自写容器类**）· `.sec-title`（内容区分组名）· `.list-group` / `.list-row`（设置、个人信息、地址簿、保单、费用明细共用；行最小高 `--control-h-lg` 46，行间 1px `--color-rule` 分隔；修饰 `--static` / `--alert`，子项 `__label` / `__value` / `__chevron`）· `.form-row`（`__label` / `__hint`）· `.radio`（`.is-on` 选中态）· `.result`（结果页：`__icon` 64 圆盘 + `--alert` / `--brand`、`__title`、`__desc`）· `.pay-amount`（金额大字 24·800·`--color-alert-cta`）· `.head-action`（页头右侧操作药丸：**2026-11-17 第 145 批统一为 74×32**——`min-width: 74px` 写在基类内、内容居中、`gap` 4、`--icon-md` 20px 图标 + 2 字文案，5 个实例（新增 / 清空 / 客服 ×2 / 保存）实测全为 74×32、右缘 564＝内容右缘；**必须有图标**，页面禁止给页头动作钮写 width / padding，禁止再造纯文本形态；**与 `c-mine` 竖排图标钮 `.head-icon-action` 是两种语义，后者留在该页，勿混用**）· 工具修饰 `.row--xs` / `.row--sm` / `.stack--xs` / `.stack--sm` / `.center`。命名避撞：金额类**不得**再用 `.amount`（`o-marketing` 已有同名自有类）、行类**不得**再用 `.set-row`（`t-mine` 已有同名自有类）。

**2026-11-17 第 146 批（C 端补充页）**：`.chips`（标签组容器：`display:flex` + `flex-wrap:wrap` + `--space-xs` 间距，配合既有 `.chip` 用于搜索页最近搜索 / 热门搜索；**页面禁再自写 wrap 容器或 `flex-wrap`**）。本批其余部分零新增共享件（我的评价 / 我的收藏全部由 `.card` / `.list-group` / `.list-row` / `.tag` / `.rule` / `.page-body` 拼装；搜索页搜索框直接复用 `.input`，不另立搜索框组件）。

**2026-11-17 第 147 批（底部操作栏几何定版）**：`.submit-bar` / `.action-bar` 由「悬浮白卡」改为**全宽出血条**——`margin: 0`、`padding: var(--space-sm) var(--page-gutter)`、只留 `border-top: 1px var(--color-rule)`，删 `border-radius` 与 `box-shadow: --shadow-pin`。改因：旧写法外 `margin` 12 + 内 `padding` 12 双缩进，按钮比内容卡片再窄 13px（用户报「联系客服外边距很大」），且短内容页底栏悬空（bar 底 675 / tabbar 顶 700 露 25px 灰缝）。配套两条结构规则：`.app:has(> .submit-bar)`（或 `> .action-bar`）＝ `flex column` + `padding-bottom: var(--tabbar-h)`，其 `> .page-body` ＝ `flex: 1 1 auto`——底栏永远贴 tabbar 顶，内容少也不悬空。实测 10 个 submit-bar 页 + c-confirm 的 action-bar：bar 186..576 全宽、按钮左 **198** 右 **564**（＝内容卡片左右缘）、双按钮 177/177、单按钮 366、滚到底 bar 底 749 ＝ tabbar 顶 749 零缝。
**2026-11-17 第 148 批（组件模板机制 · 结构单一来源）**：新增 `docs/prototypes/_partials/` 模板目录（首批 `proj-row-list.html` / `proj-row-deal.html`）+ `scripts/build-prototypes.mjs`。页面不再手写组件结构，改为**成对 marker**：上一行 `<!-- @proj-row-list {参数 JSON} -->`，下一行由脚本生成的结构，再下一行 `<!-- /@proj-row-list -->`。改组件 = 改一份模板 + `node scripts/build-prototypes.mjs` 展开：13 张项目卡（c-home 5 / c-merchant-projects 6 / c-merchant-detail 2）一次同步。`--check` 已挂进 `scripts/ui-lint.sh` 第 4 步，两类漂移阻断：① marker 区块与模板不一致（有人手改了展开结果）；② marker 之外出现组件结构（有人手抄一张新卡）。实测：手改一张卡的名称 → exit 1，build 复原 → exit 0；marker 外插一张手抄卡 → exit 1；迁移前后 13 卡几何全等（366×110 / 封面 90 / 按钮 72×34）。
**页面禁再自写底栏**（`.foot-bar` / `.bottom-bar` 之类），一律用 `.submit-bar`；页内不得给底栏写 margin / padding / 圆角。

**2026-11-17 第 149 批（订单卡上移 + 同名异义分离）**：`.order-card`（`__top` / `__cover` 56 / `__head` / `__name` / `__tech` / `__status` / `__meta` / `__foot`）与 `.meta-row`（`__label` / `__value`——实际子项名以 app.css 为准）、`.tag--pay` / `--doing` / `--confirm` / `--done` / `--refund` 由页面私有 21 条规则上移 `app.css`，模板 `_partials/order-card.html`（5 张卡一次生成，迁移前后 0 差异）。同批拆掉三处**同名异义**：`c-mine` 的"我的订单"入口卡改 `.order-entry`、`c-complaint` 的"关联订单"小卡改 `.linked-order`（封面 52 走 `--geo-linked-order-cover`）、`m-orders` 商户端状态标签改 `.m-tag--*`（商户端 confirm 是 `--color-accent-mid`，与 C 端 `success-soft` 不是一套）。删 `c-confirm` 页面 4 条 `.meta-row` 定义改用共享层（is-num 字重 700→600）。审计 `ERROR 0 · WARN 102`。
**2026-11-17 第 150 批（页头模板化）**：`build-prototypes.mjs` 的 `renderTemplate` 增加 `{{{key}}}` **原始插值**（先存 raw 数组 + `\u0000N\u0000` 占位，最后回填，不转义），供属性段与图标片段使用；`{{key}}` 仍转义。新增两个模板：`_partials/page-head.html`（标准页头：`head-row` + back + title + 可选 action，参数 `title` / `titleMod` / `backAttr` / `actionIcon` / `actionText` / `actionAttr`，**19 页**迁移）与 `_partials/page-head-bar.html`（`--bar` / `--bar --float` 平铺页头：back + title + 可选 `head-sub`，参数 `mods` / `backIcon` / `backLabel` / `backAttr` / `title` / `sub`，**4 页**迁移）。实测五页（c-address / c-favorites / c-complaint / c-order-list / c-settings）back 均 198,52,36×36、title 246,58 字重 800 字号 20、action 490,54,74×32；bar 四页 back 198,48,36×36、sub 右对齐。**剩余 `--soft`（含 tabs / search 容器）、`--tall`、`--fixed`（c-mine 个人头部）、`--overlay`、`--split`（带分享钮）、`--bar` + 搜索框（c-therapist-list）属不同头部形态，不并入上述两模板。**
**2026-11-17 第 151 批（评价卡统一）**：`.review-card` 原在 `c-merchant-reviews` 与 `c-therapist-detail` 各写一套（头像 40 vs 32、姓名 14·700 vs 12·600、日期右对齐 vs 独占一行、星级 14 vs 13、标签两套），现统一为单一来源：头像 `--control-h` 40 圆（图片走 `img`、文字走居中字）、姓名 14·700、日期 12 右对齐、星级 `--icon-sm`、正文 14、标签 `.review-card__tag`。容器 `.review-list`（只定义纵向 + `--space-sm` 间距，**不带 padding**）+ 修饰 `.review-list--page`（`--space-md` / `--page-gutter` / 顶 0，用于直接挂在 `.app` 下的页）。模板 `_partials/review-card.html`（7 张卡：商户 4 / 技师 3，参数 `avatarImg` / `avatarAlt` / `avatarText` / `name` / `time` / `starsAttr` / `stars` / `text` / `tags`）。实测两页卡片几何全等 366×174 / 头像 40 / 星级 88×16 / 标签 52×22。**评价卡的星级片段与标签片段用 `{{{stars}}}` / `{{{tags}}}` 原始插值，避免二次转义。**
**2026-11-17 第 152 批（tab 拆命名空间 + 清单补登）**：三页的 `.tabs` 是三种组件，全部按语义拆名，`.tabs` 一词从此不再跨页出现——`c-discover` 分类下划线切换 → `.cat-tabs` / `.cat-tab`（高亮条 `::after` 高 `--space-xs`）；`c-order-list` 胶囊筛选 → `.filter-tabs` / `.filter-tab` / `.filter-tab__count`（高 `--control-h-sm`）；`c-therapist-detail` 等分切换 + 面板 → `.detail-tabs` / `.detail-tab` / `.detail-panel`（指示条 `--space-lg` × 2px）。HTML 上**保留 `.tab-item` / `.tab-btn` 两个类名**（`<button class="tab-btn filter-tab">`），因为它们只承担 `app.css` 的 `::after` 触控热区（≥44px），拆掉会让移动端点按区域缩水；三页脚本选择器同步改名（实测订单筛选 all 5 / pay 1 / doing 2 / confirm 1 / refund 1，技师页点「用户评价」面板正常切换）。顺带补齐 `SHARED_CLASSES`：仅登记 **页面无同名定义** 的 109 项（`app.css` 已定义但清单漏登），结构后缀类（`-list` / `-row` / `-card` / `-item`）**故意不登记**，否则 `SHARED_STEMS` 的同义组件守卫会对 `.cost-list` / `.contact-row` 之类误报；清单脱节从 **130 项降到 42 项**。剩余 42 项都是页面仍有同名私有定义的真债（`.agreement` / `.filter` / `.filter-btn` / `.demo-btn` / `.coupon__use` / `.tt-header__filter` / `.tab-item` 等），必须「先删页面那份或改命名空间，再登记」，不许一次登记了事。
**2026-11-17 第 153 批（技师端顶栏钮 + 登录输入框附属钮）**：`.field__clear`（26 圆钮 + 14 图标）/ `.field__resend`（透明文字钮）原在 `c-login` 与 `t-login` 各写一份且逐条相同，现上移 `app.css`，两页 `<style>` 里的三条全删（实测两页清除钮均 505,274,26×26、图标 14）。技师端顶栏新建共享 `.tt-action`（半透明描边药丸：`min-height: --control-h-sm` 34 / `--icon-sm` 16 / `--space-md` 内边距 / `gap --space-2xs` / `--radius-pill` / `text-sm 600` / `ink-inverse 14%` 底 + `35%` 描边），`t-earnings` 的 `.tt-header__filter`（原 32 高、15 图标）与 `t-grab` 的 `.tt-refresh`（原 34 高、16 图标）挂上该类、删各自私有两条，实测两页均 79×34、图标 16。`.tt-rest`（状态行内联「休息」钮，28 高 / `text-xs` / 透明底白描边）从 `technician` 上移共享并补 `flex: none` + `white-space: nowrap`——原先被父行挤压成 29×40 **竖排两字**，修后 41×28 横排。三个原类名保留（承载 `app.css` 的 `::after` 热区）。清单脱节 42 → 37。**同批发现但未修**：`technician` 顶部状态胶囊 `#workState`「在线接单」仍是 38×77 竖排，根因是 hero 区三列（头像 / 状态 / 下一单卡）把 194px 行宽挤满，属该页 hero 布局问题，需单独一批处理（候选：文案收为「在线」或状态胶囊下移）。
**2026-11-17 第 154 批（登录协议行）**：`.agreement`（勾选圆钮 18 + 图标 12 + `text-sm` / `--leading-body` / `--space-2xs` 间距 + `--space-md` 顶距）在 `c-login` 与 `t-login` 各写一份且逐条相同，现上移 `app.css`，两页四条全删（实测两页协议行均 333×62、勾选圆钮 18×18、链接色 `--color-accent-deep`）。**`.agree` 不能合并**：`c-wechat-login` 的 `.agree` 是方形勾选框协议行（16 方框 + `is-on` 态），`t-onboard` 的 `.agree` 是协议列表容器（`__row` 40 高带边框行），同名不同义，留待拆 `.consent` / `.agree-terms`。清单脱节 37 → 36。
**2026-11-17 第 155 批（商户筛选并入 chip）**：`c-merchants` 的 `.filters` / `.filter` / `.filter.is-on` / `.filter--more`（6 条私有）全部并入共享 `.chip` 族，新增两个修饰 `.chip--lg`（`min-height: --control-h-sm` 34 / `--space-md` 内距 / `--text-sm`）与 `.chip--more`（图标钮 16），容器新增 `.chips--scroll`（不换行 + `--page-gutter` 边距 + 隐藏滚动条）。选中色由原来的「粉底 + `--color-alert-strong` 红字」统一为全站绿色（`accent-soft` / `accent-deep` / `accent-ink`），实测 6 个胶囊 85×34 / `--text-sm` 13 / 横向可滚 473。
**2026-11-17 第 156 批（C 端搜索拆两种组件）**：`.search` 在 `c-home`（页头搜索入口 40 高白胶囊 + 「附近」）与 `c-merchants`（顶部搜索表单 44 高绿边 + 城市 / 分隔线 / 输入 / 搜索钮）是两种组件，拆为 `.search-entry`（+ `__near`）与 `.search-bar`（+ `__city` / `__divider` / `__icon` / `__input` / `__btn`），`c-therapist-list` 的 `.search-box`（36 高灰底假搜索框）统一并入 `.search-entry`（40 高白胶囊，实测 198×40）。热区锚点组同步改名（`.search-bar__city` / `__btn` / `.search-entry`），`.chip--lg::after` 不再单列（`.chip` 自带热区）。`c-home` 页面上只保留定位（`position: relative; z-index: 1; margin-top`），外观全部来自共享层。清单脱节 36 → 24。
**踩坑（2026-11-17 第 155/156 批实测记录，必读）**：① 往 `SHARED_CLASSES` 登记带 `-list / -row / -card / -item` 后缀的类（`list-row` / `review-card` / `tab-item` 等）会让 `SHARED_STEMS` 同义组件守卫把全站 **91 条** `*-row / *-card / *-item / *-list` 判成「疑似同义组件重复」，`assert --staged` 直接阻断提交——这类后缀类**永不登记**，靠 partial 机制约束结构即可。② 登记某个共享类后，页面里残留的同名行首规则立刻被判「重复定义共享类」并阻断，所以「登记」与「删页面那份」必须**同一批**完成，不能先登记后清理。③ 页面里为共享组件补定位时，写成 `.hero .search-entry { position: relative; z-index: 1; margin-top: … }`（行首换成页面自己的父类），不要写成 `.search-entry { … }`，否则被当成页面重定义。④ 改类名时务必把**同名的隐藏/媒体查询规则**一起核对：`c-home` 里那条 `.hero .search.hero__aux { display: none }` 在改名后若不处理，会让首屏搜索条从「可见」变「隐藏」——本次已删掉搜索框那一段（只保留城市行的折叠），实测 390/823 两视口搜索条均 366×40 `display:flex`。
**2026-11-17 第 157 批（页头小钮归一）**：页头右侧原本四套写法——`c-emergency-contact` 的 `.head-demo`（28 高描边文字钮，**HTML 里根本没有该元素，是死样式，本批直接删除**）、`c-message` 的 `.head-clear`（30 高图标+文字钮）与 `.head-manage`（透明图标钮，图标 21）、`c-therapist-detail` 的 `.head-share`（34×34 圆钮 / 图标 20）。现统一为两个共享组件：文字钮一律复用已有 `.head-action`（74 起、32 高、白底 pill、`text-sm` 600、阴影），图标钮新建 `.head-icon`（`--control-h-sm` 34 见方、`place-items: center`、透明底、图标 `--icon-md` 20）。三页私有 6 条全删，实测 `c-message` 清空钮 100×32（内容自适应）/ 管理钮 **34×34**，`c-therapist-detail` 分享钮 **34×34**，两页 `head-back` 均 **36×36**、`head-title` 20px·800 不变。
**2026-11-17 第 158 批（更多 / 全部小链接归一）**：四处「更多」入口原本各写一套——`c-home` 的 `.gift__more`（红字 13·600）、`c-merchant-detail` 的 `.proj-more__link`（16 字号 · 600 绿字）、`c-mine` 的 `.news-link`、`merchant` 的 `.stage__link`（12 字号，另有一份 hover 下划线）。现统一为共享 `.link-more`（`inline-flex` / `gap --space-2xs` / `--text-sm` 13 / 600 / `--color-accent-deep` / hover 下划线 / `white-space: nowrap`），营销红色用修饰 `.link-more--warm`（`--color-alert-strong`）。四页各删私有，实测四页均 **13px·600·21 高**（c-home 72 / c-merchant-detail 85 / merchant 68；`c-mine` 因容器 `flex:1` 撑满 249，其布局属性保留在页面，只删外观）。**不动**：`.coupon__use`（券面「去使用」渐变小按钮，65×21）与 `.asset-more`（`c-mine` 的图标切换钮，一钮四用途），二者语义不是文字链接，属页面私有。
**2026-11-17 第 159 批（协议行同名异义拆分）**：`.agree` 在两个页面是完全不同的东西——`c-wechat-login` 是**整行可交互勾选框**（`role=checkbox`、`.agree__box` 16 见方、`is-on` 切换），`t-onboard` 是**协议条目列表容器**（`.agree__row` 三条 40 高的描边行）。同名不同义无法合并，按语义拆命名空间：前者 → `.consent` / `.consent__box`（保留 `is-on` 态与 JS），后者 → `.agree-terms` / `.agree-terms__row`。app.css 热区锚点同步改为 `.agreement a, .consent a, .agree-terms a`。实测 `c-wechat-login` 协议行 **390×66**、勾选框 **16×16**、字号 12，与改名前逐项一致（零视觉变化）。顺带刷新硬编码基线：**702 → 631 条**（前几批把 `.chip` / `.search-entry` / `.head-*` / `.link-more` 上移后页面硬编码实减，基线一直没刷，本批 `--update-baseline` 落账，52 页不变、总数只降）。
**2026-11-17 第 160 批（表单/控件族上移）**：六个页面各自养着一套小控件，全部上移共享层。① **勾选行**——`c-booking` 的 `.promise-row` 6 条与 `c-wechat-login` 的 `.consent`（16 见方方框 + `is-on` 态）本就是同一组件，合并为 `.check-line` / `.check-line__box`（`min-height --control-h`、`--icon-sm` 16 方框、勾 11、`--radius-2xs`），两页改挂共享类、各删私有（`c-wechat-login` 只留 `padding` 与 `align-items: flex-start` 两行定位）。② `.switch`（46×28 开关，滑块用 `::after`）、`.star-btn`（星评 28 图标 + `is-on`）从 `c-review` 上移。③ `.sort-item` → **改名 `.sort-btn`**（`-item` 是结构后缀，会触发同义组件守卫）并上移，同时把 30 高统一为 `--control-h-sm` 34；`c-therapist-list` 的 JS `querySelectorAll('.sort-item')` 一并改。④ `.filter-btn`（34 高描边药丸 + 红点 `.filter-btn__dot`）上移。⑤ `.month-bar__btn`（32 圆，改用 `--space-xl`）、`.month-bar__today`（30 → 34）从 `t-schedule` 上移；`.day-detail__edit` 直接改挂既有 `.link-more`。app.css 热区锚点 `.sort-item` 同步改 `.sort-btn`。实测：承诺行 333×40 / 勾选框 16×16，协议行 390×66 / 16×16（与改前逐项一致），开关 46×28、星评 32×32（图标 28）、排序项 **50×34**、筛选钮 71×34、月历钮 32×32、回到今天 51×34、编辑链接 52×21（13·600）。脱节清单 31 → **19**。
**2026-11-17 第 161 批（卡片行动按钮族 + 关闭钮 + 演示切换）**：三个页面各自养着「卡片上的行动按钮」——`c-therapist-detail` 的 `.profile__follow`（关注，40 高 / 描边 pill / 浅绿底）、同页的 `.service-card__book`（去预约，32 高 / 12 圆角 / 渐变底）、`c-merchants` 的 `.merchant__action`（去下单，40 高 / 实心绿底 / 20 内距）。合并为共享 `.card-cta`（`min-height --control-h-sm` 34、`--space-md` 内距、pill、实心 `--color-kk-top`、`text-sm` 600、`nowrap`），两个修饰承担差异：`--soft`（描边浅底绿字，关注钮）、`--inline`（`margin-left:auto` + `--radius-sm` + 渐变底，卡内预约钮），`is-on` 承担已关注灰态。**统一后三钮同高 34**（预约钮 32→34、两枚 40→34），实测 follow 79×34、预约 71×34（圆角 12）、商户 71×34。另两件：`c-order-detail` 的 `.demo-btn`（演示状态切换胶囊）改挂既有 `.chip`（30→28、选中态沿用 chip 的 `aria-pressed`）；`c-night-rule` 的 `.modal__close`（32 圆钮）改挂 `.head-icon` + 新增修饰 `.head-icon--chip`（`--color-paper-3` 底），实测 34×34。脱节清单 20 → **15**。
**2026-11-17 第 162 批（技师端 hero 头部回归修复）**：`technician.html` 头部崩成 `390×303`、状态胶囊 `在线接单` 竖排 `38×77`、整块内容被推下 300px。**根因不是页面被改，而是共享层基类与修饰类契约不全**：`.tt-header` 基类是 `display:flex; align-items:center`（为「左标题 + 右动作钮」的横排页头设计，`t-earnings` / `t-grab` 用这个形态），而 `.tt-header--hero` 只声明了 `position / padding / overflow`，**漏了 `display:block`** —— 于是 hero 里的 `.tt-id` / `.tt-loc` / `.tt-now` / `.tt-cta` 四个块被横排成一行，`.tt-id` 被压到只能容下头像 + 竖排状态胶囊，高度被撑到 303。修法：`.tt-header--hero { display: block; … }`，实测 `#workState` 回 74×28、`.tt-id` 358×40、`.tt-now` 358×122、`.tt-cta` 358×42（`grid-template-columns: 1.4fr 1fr`）。**新增闸门**：给基类追加修饰类时，凡基类有 `display` 而修饰类改变了子项排布方向（横排→纵向、flex→block/grid），修饰类必须**显式重声明 `display`**，不得依赖页面私有规则兜底；否则整页塌陷且不报错。
**2026-11-17 第 163 批（PC 筛选条六页合一）**：运营端 4 页（`o-alert` / `o-event` / `o-insurance` / `o-merchant-audit`）各写一遍 `.filters` + `.filters .search` + `.filters .spacer`，商户端 2 页（`m-orders` / `m-technician`）各写一遍 `.filter-bar`。**同族两种形态**：平铺行（无卡片底，chip + 搜索 + 右侧重置）与卡片式（`padding --space-md` + `1px rule` + `--radius-card` 底）。合并为 `pc.css` 共享：`.filters`（平铺行，含 `.spacer`）+ `.filters__search`（**搜索框统一 240×34**，原 4 页里 2 页 200 宽、`m-technician` 36 高）+ `.filter-bar`（卡片外壳，统一 `gap --space-sm`，原来 m-orders 12 / m-technician 8）+ `.filter-field`（表单域 label 竖排 + input 160 宽，从 `.field` 改名以避开登录页 `.field` 的同名异义）+ `.filter-bar .actions` / `.chips`。实测：`o-alert` `.filters` 650×34、`o-insurance` 650×70（chip 换行）、`filters__search` 全部 240×34、`m-orders .filter-bar` 650×156 / 5 个 filter-field / input 160、`m-technician` 650×67。
**2026-11-17 第 164 批（PC 面板修饰 / 表格索引列 / 状态标签条）**：`.page-head` / `.panel` / `.table` / `.crumbs` 已在 `pc.css` 共享，本轮清的是**挂在这些原语上的私有残渣**：① `.panel-head--pad`（`padding: var(--space-sm) var(--space-sm) 0`，m-contract / m-finance 两页逐字重复）上移；② `.table .td-index`（等宽数字列 48 宽、`--font-num`、muted，m-orders / m-technician 两页逐字重复）上移；③ `.table-wrap` 的 `margin-top` 被三页写成 **12 / 12 / 8** 两档（operator 是 8），统一收进共享 `.table-wrap` 的 `--space-md`，实测 operator 由 8 → 16；④ `.status-tabs`（segment control + 18 高计数徽标，原只有 m-orders 一页有）上移成共享组件，避免下一批页面再复制一套。实测 `m-orders` `.status-tabs` 660×59、`.count` 27×18、`.td-index` 宽 50，`m-contract` / `m-finance` `.panel-head--pad` 649×35（左内距 12）。
**2026-11-17 第 165 批（登录 hero 两页合一）**：`c-login` 与 `t-login` 各自在 `<style>` 里写了一遍 `.hero` / `.hero__wrap` / `__text` / `__hello` / `__sub` / `__art` / `__close` 共 8 条规则，**逐字完全相同**（只有文案不同：`Hello! / 欢迎来到心飞到家` 对 `师傅好 / 心飞到家技师端`）。`.hero` 这个名字在 `c-home`（首页首屏）与 `c-merchant-detail`（商户首屏图）也用着，属**同名异义**，因此不能把登录版合进 `.hero`，改为独立命名空间 `.login-hero`（8 类）上移 `app.css`，两页改挂并删净私有定义。实测两页完全一致：`.login-hero` 390×230、`__hello` 40px（`--text-display-xl`）、`__art` 150×150、`__close` 36×36，背景 `--color-login-grad` 正常渲染（`linear-gradient(165deg, oklch(0.944 0.037 168), …)`）。审计 WARN 81 → **75**。
**2026-11-17 第 166 批（空态定版）**：共享 `.empty-state`（flex 纵列居中 + `--space-2xl` 上下内距 + svg 72 + p `--text-md` + 可选 `.btn`）已在 `c-emergency-contact` / `c-message` / `c-order-list` / `c-therapist-list` 四页统一使用。本轮收掉最后一个例外：`t-grab` 的 `.empty-grab`（grid center + `--space-3xl` 内距 + svg 48 + `rule-strong` 色）结构同构、只是瘦一档，改为 `.empty-state empty-state--compact`（新增修饰：内距 `--space-3xl`、svg 48、图标色 `--color-rule-strong`），删掉私有 2 条。实测 `t-grab` 空态 390×245 / 内距 64 / svg 48×48（与改前一致），`c-message` 96×202 / 内距 48 / svg 72（未受影响）。另 `c-mine` 的 `.order-empty`（`flex` 横排迷你卡：52 图 + 标题 + 副标题胶囊 + 按钮，浅绿底）**判定为不同组件、保持页面私有** —— 它是「卡片内嵌提示」不是空屏。
**2026-11-17 第 167 批（登录输入框两页合一）**：`c-login` / `t-login` 的 `.field` / `.field + .field` / `.field input` / `::placeholder` / `:focus` 五条**逐字重复**，上移为 `.login-field`（58 高胶囊、`--radius-pill`、`--color-page-bg` 底、`--space-md` 内距、input `--text-lg` 600、框间 16 间距），两页删私有并改挂。**`field` 这个名字全站有四种语义**（登录胶囊框 / 商户端图标字段 `m-login` / 运营端密码切换 `o-login` / 表单组 `c-scene` / 刚改名的 `filter-field`），所以必须独立命名空间，不能直接共享 `.field`。实测两页一致：`.login-field` 333×58、圆角 999、间距 16、input 18px；内部 `.field__clear` 26×26 与 `.field__resend` 93×23 沿用第 153 批已上移的共享类，未再改动（子类名暂不与容器同步改名，因它们牵涉 app.css 热区锚点三处，改名收益低于风险，登记在案）。
**2026-11-17 第 168 批（PC 分页条 + C 端小节标题）**：两族逐字重复一次收掉。① `.pagination`（5 条：容器 + `.pages` 28 高方钮 + `is-on` 主色 + hover）在 `m-finance` / `m-orders` / `m-technician` **三页逐字相同**，上移 `pc.css`，三页删除。② `.sec-label`（3 条：flex + 14/700 + `--color-ink-deep`；`.req` 红点；`.sec-hint` 右对齐 12 号）在 `c-complaint` / `c-refund` / `c-review` / `c-scene` **四页逐字相同**，上移 `app.css`；顺带修正 `c-review` 私有 `.sec-label svg { width: 18px }` —— **18 不在图标三档（16/20/24）内**，统一为 `--icon-md` 20。实测：`.sec-label` 333×22 · 14/700 · 图标 20；`.pagination` m-orders 617×52 / m-finance 649×52 · 12 号字。审计 WARN 75 → **73**。
**2026-11-17 第 169 批（描述列表 / 页头副标题 / 星级）**：三族一次收掉。① `.kv`（`<dl>` 两列网格，`dt` 灰 `dd` 深）：`o-insurance` / `o-merchant-audit` 列宽 80，`o-event` 96（键文案更长），故基类取 80、`o-event` 挂 `.kv--wide` 96，`.kv dd .tag` 一并上移。② `.head-sub`（`margin-left:auto` 右对齐 12 号灰）在 `c-merchant-feed` / `c-merchant-projects` / `c-merchant-reviews` **逐字一致**。③ `.stars`：`c-merchant-reviews` / `c-review` 是 gap 4 + svg 16，`c-confirm` 是 gap 2 + svg **18（违规档位）** —— 统一为 gap `--space-2xs` + `--icon-sm` 16，`c-confirm` 星评由 18 收为 16（总宽 96 = 5×16+4×4）。实测：`o-event` 列宽 96 / `o-insurance` 80；`c-confirm` `.stars` 96×16、图标 16×16；`c-merchant-reviews` `.head-sub` 右贴边（left 451）。审计 WARN 73 → **70**。
**2026-11-17 第 170 批（履约进度统一：`.step-track`）**：`c-confirm`（验收状态，`.timeline` 三步骤）与 `c-order-detail`（订单详情，`.tl-node` 四节点）**是同一业务语义「履约进度」的两套写法**：前者 15px 描边圆点 + 1px 细线（left 7px），后者 28px 实心圆内图标 + 2px 粗线（left 13px），标题字号 13/14 两档。本轮统一为一套 `.step-track`（`__item` / `__dot` 28px 圆内图标 / `__body` / `__title` 14/600 / `__time` 12 号数字体），状态 `is-done`（实心主色 + 勾）、`is-now`（实心 + 4px 光圈 + 时钟）、`is-pending`=`is-todo`（空心灰 + 圆环）。卡片外壳同步收为 `.timeline-card`（`--inset` 用于已带 gutter 的容器）。实测两页同构：dot 28×28 / 描边 2px / 连接线 2px·left 13 / 标题 14·600 / 内容宽 333；`c-order-detail` 4 项 333×234、`c-confirm` 3 项 333×172。
**2026-11-17 第 171 批（页头 spacer 契约 + 类名闸门落地）**：① `.tt-header .spacer { flex: 1; }` 在 `t-earnings` / `t-grab` / `t-message` / `t-mine` / `t-order-detail` / `t-orders` / `t-schedule` **七页逐字重复** —— 这本是父子契约（规则三：子项 `flex:1` 要撑满，父级必须 flex），不该由页面各写一遍，上移 `app.css`。实测三页 spacer 正常撑开（144 / 235 / 121 宽），右钮贴边 485 / 528，页头高 68 / 68 / 66 不变。② 第 170 批发现的裸 `className` 坑**已做成闸门**：`scripts/ui-check.py` 增加 `check_classname_assign()`，扫描 `docs/prototypes/*.html` 里 `className = 'is-…'`（纯状态类覆盖），命中即打印「断言未通过」，`assert` 阶段直接阻断提交。当前全站 0 命中。
**2026-11-17 第 172 批（内容分区 `.section` 基类 + `.section--panel`）**：`.section` 5 页出现两种外观 —— `c-home`（推荐项目区）是纯内距无卡片（子项 `proj-row` 自己就是白卡），`c-complaint` / `c-refund` / `c-review` / `c-scene` 四页**逐字完全相同**的白卡（`margin 12 12 0 / padding 16 / paper 底 / 1px 边 / 圆角 12 / shadow-card`）。两种都不能吃掉：首页套白卡变「卡中卡」显脏，表单页去掉卡片则内容散在灰底。按规则二拆成基类 + 修饰：`.section` 只管 `margin-top` 与 `padding-inline: --page-gutter`，`.section--panel` 补卡片外观；四页挂 `class="section section--panel"`（共 17 处），五页私有定义全删。实测零视觉变化：`c-home` 390×631 / pad `0 12` / 透明底；投诉 198,99 · 366×120 / pad 16 / 白底 / 圆角 12；退款 366×190、评价 366×168、场景 366×418 与改前逐项一致。
**2026-11-17 第 173 批（登录卡与主按钮 / PC 表单三件套 / 表格列语义）**：① `.form` 与 `.login-btn` 在 c-login / t-login 各写一遍，`.form` 逐字相同可直接合；`.login-btn` 是**两套建模**——c-login 把「禁用灰态」当默认态写（`--color-login-btn` 底 + muted 字 + `not-allowed`），t-login 写的是「主色可点 + [aria-disabled=true] 灰态覆写」。两页按钮 HTML 完全一致（都带 aria-disabled），所以渲染本来就相同；统一按 t-login 的建模上移（基类主色 + 属性灰态），两页视觉都是灰态、零变化。实测两页 `.form` 198/225 · 366 宽 · pad 32 16 · 圆角 20、`.login-btn` 333×52 · 灰底 · not-allowed 完全一致。② PC 表单三件套 `.form-grid` / `.form-field` / `.form-actions`（o-marketing 与 o-rbac 各写一遍）：`.form-field` 5 条、`.form-actions` 1 条逐字相同；`.form-grid` 只差列数（2 列 vs 3 列）→ 基类 2 列 + `.form-grid--3` 修饰，`@media (max-width: 900px)` 的 1 列降级一并进 pc.css。实测 gap 16 / field 纵向 gap 4 / actions 上距 24 · gap 8。③ 三页 `.table` 的**列语义**（不是同义重复，是各写各的单元格语义）收进 pc.css：`.order-no` / `.td-amount` / `.td-rating` 合并成一条（数字字体 + 600 + tabular），`.td-count`、`.td-name`（flex + avatar 32）、`.role-col`（居中）各一条。实测样式均来自共享层、页面 style 内已无 `.table .` 定义。
**2026-11-17 第 174 批（网格族 / 演示态切换条 / 卡片小节标题）**：① `.demo-switch` 在 c-order-detail / t-order-detail / technician 三页各写一遍，两版只差 t-order-detail 多一个 `flex-wrap: wrap` → 合并上移 app.css，取带 wrap 的版本（内容不溢出时 wrap 不生效，对另两页零影响）。实测三页 gap 8 / padding `12 16 0` / wrap=wrap，高度随内容不同（40 / 83 / 43）属正常。② `.cat-grid` 是**同名异义**：c-home 是 2 列服务分类大卡（gap 12 + 左右 12 内距），c-message 是 4 列快捷入口小图标（gap 4、无内外距）→ 不合并，c-home 用共享 `.cat-grid`，c-message 改名 `.quick-grid`。实测 2 列 / gap 12 / pad 12 / 390 宽，与 4 列 / gap 4 / 341 宽。③ `.cert-grid` 一页 5 列（技师详情证书）一页 3 列（商户审核资质），且一页写 `minmax(0,1fr)` 一页写 `1fr` → 基类 3 列（统一 `minmax(0,1fr)` 防溢出）+ `.cert-grid--5`。实测 5 列 gap 8 / 3 列 gap 8。④ `.grid-main` 只差左栏比例（merchant 1.75fr / operator 1.9fr），其余（gap 16、margin-top 16、align-items start、右侧 `minmax(300px,1fr)`）完全相同 → 基类 1.75fr + `.grid-main--dash`（1.9fr）；两页各自的 `@media (max-width:1180px)` 1 列降级一并上移 pc.css（merchant 那块只含这一条，整块删除；operator 块内还有 `.charts--ops`，只删单行）。⑤ `.block` 又是**同名异义**：c-booking 是白卡（与第 172 批的 `.section--panel` 外观逐字相同）+ `.block__title` 带 3×14 绿色竖线；index 的 `.block` 只是官网面板的内容内距（`padding: 16 16 24`、无卡片外观），HTML 里写作 `class="panel block"`。做法：c-booking 的 7 个 `.block` 全换成 `section section--panel`、6 个 `.block__title` 换成 `.section__title`（新增共享元素类，含 `::before` 竖线），私有定义全删；index 的 `.block` 改名 `.panel--block` 并留在页面（官网自有修饰，不入共享层）。实测 c-booking 7 个卡片 366 宽 / pad 16 / 白底 / 圆角 12，`.section__title` 13px·700、竖线 3×14 主色。
**2026-11-17 第 175 批（侧栏详情面板 / SLA / 技师端行程时间轴）**：① `.drawer` 三页里其实是**两种东西**：m-orders 是 fixed 右侧滑出抽屉（560px、`is-on` 位移、遮罩、`.drawer__foot`），o-insurance / o-merchant-audit 是文档流里的 sticky 侧栏卡片，两块逐字相同。做法：拆开——o-* 两页整族改名 `.side-panel`（`__head` / `__body` / `__sec` / `__actions`）上移 pc.css，两页各自的 `@media (max-width:1180px){ .drawer{position:static} }` 也一并进 pc.css；m-orders 的 fixed 抽屉保留 `.drawer` 作页面私有（只此一页用，不再构成跨页重复）。实测两页 `.side-panel` 650 宽 / 圆角 12 / 白底、head pad `16 24` + `paper-2` 底 + 底边、body pad `16 24` + `max-height calc(100dvh-280px)` + `overflow auto`、actions gap 8 + 分割线 + 上内距 16，**两页完全一致**。⚠ 一处有意收敛：原 o-merchant-audit 的 `__actions` 没有 `border-top` / `padding-top`，统一后多一条分割线（与 o-insurance 对齐）。② `.sla`（SLA 剩余时长）在 o-merchant-audit / operator 逐字相同 → 上移 pc.css（`tabular-nums` + `is-late` 标红加粗）。③ `.tl__*`（`.tl__item` / `.tl__dot` / `.tl__body` / `.tl__title` / `.tl__meta`）在 t-order-detail / technician 同构，只差两处几何：第一列宽度（32 vs 52）与竖线位置（left 47 vs 68）。做法：上移 app.css，用 `--tl-lead` / `--tl-line` 两个变量，基类默认 32/47，technician 的 `.tl` 容器挂 `.tl--wide` 设 52/68；两页的状态类命名不同（`is-current` vs `is-next`、`is-pending` vs `is-rest`）→ 共享层同时兼容两套（同语义同样式），HTML 不动。实测 t-order-detail 第一列 32 / 线 left 47、5 项；technician 52 / 68、6 项；dot 均 10×10·margin-top 4、标题均 14px·600。⚠ 一处有意收敛：`.tl__meta` 的 `margin-top` 两页原为 4 与 2，统一取 4。
**2026-11-17 第 176 批（技师端卡片块 / 操作日志行 / 网格容器改名）**：① `.sheet` 三页三种东西：c-home 是底部弹层（fixed、86dvh、`is-open` 动画、`__body`/`__foot`/`__done`），t-order-detail 与 technician 是文档流白卡（margin 12 + padding 16 + 圆角 20 + shadow），technician 每张卡都上移 24。做法：后两页整族改 `.card-block`（`--raised` 表达负边距、`+ .card-block` 表达兄弟间距、`__head` 承载标题行）上移 app.css；c-home 的弹层保留 `.sheet` 私有。实测 t-order-detail 2 个卡 366 宽·margin 12·pad 16·圆角 20；technician 4 个卡第一张 `margin-top:-24px`、其余 12（`+` 规则按预期覆盖 `--raised`）；t-earnings 1 个卡同规格；`.card-block__head` 两页均 `flex`/`baseline`/gap 8。② `.feed__row` / `__text` / `__time` 在 merchant / operator 逐字相同（operator 多一条 `.tag` 右距）→ 改名 `.log-line` / `.log-text` / `.log-time` 上移；两页容器 `.feed` 内距本就不同（`margin-top 16 + padding 16` vs `padding 16 24`）→ 各自留私有 `.log-block` / `.log-panel`。实测两页日志行均 5 行、`padding 8 0`、上边框 present、12px、`.log-time` 42 宽 + 数字字体 + muted，**完全一致**。③ 三个**同名异义**容器改名隔离：c-discover 的 2 列瀑布 `.feed` → `.masonry`（实测 `columns:2` / gap 12 / pad `0 12`）；merchant 的白卡 `.flow` → `.chart-panel`；o-event 的事件流 `.flow` / `.flow__row` → `.event-flow` / `.event-flow__row`；t-earnings 的白卡 `.flow` 直接用 `.card-block`，其列表行 `.flow__row` 改 `.card-block__row`（留页面私有）。
**2026-11-17 第 177 批（登录表单字段 / 页尾按钮组 / P0 告警条 / 图表容器）**：① `.field` 三页三种语义——m-login 是 label + 左图标 input 的字段、o-login 是 label + 密码切换按钮 + 错误 hint 的字段、c-scene 是「字段块」容器（只有下边距）。不做合并，改名隔离：`.login-cell` / `.pc-login-cell` / `.form-block`，各自私有。② `.actions` 同样三义：c-wechat-login 竖排按钮组 → `.login-actions`；t-order-detail 是白卡 → 直接改用第 176 批的 `.card-block`（实测 4 个卡 366 宽·pad 16·圆角 20·margin 12）；t-schedule 横排按钮组（`.btn` flex 1 / 46 高）→ `.schedule-actions`。③ `.p0` 族（`.p0` / `__tag` / `__tag-text` / `__text` / `__sla` / `__fuse`）在 o-dispatch 与 operator 逐字相同，operator 只多 620px 以下的换行适配 → 整族上移 pc.css，把 `prefers-reduced-motion`、`max-width:900px`、`max-width:620px` 三个媒体块一并上移（o-dispatch 顺带获得 620 适配）。实测两页 `.p0` 均 48 高 / sticky / gap 16 / pad `4 24` / 告警底色 rgb(194,59,26) / fuse 5 格 / 900 下 `.p0__text` 隐藏，**完全一致**。④ `.chart` 两页内距不同（16 vs `16 24 24`）但同一组件 → 基类 16 + `.chart--wide`（operator 2 处挂修饰，实测恢复 `16 24 24`）；`.chart__axis` 逐字相同、`.chart h2`/`h3` 同字号（14·600）、`.chart svg` 同规则 → 一并上移 pc.css，页面只剩 h2/h3 的元素差异。
**2026-11-17 第 178 批（费用明细行 / 纵向列表 / 告警底按钮 / 时间线改名 / 半死样式清理）**：① `.btn[disabled]` 在 c-complaint / c-review / c-scene 三页各写一遍（`opacity: 0.4` / `0.45`），而 app.css 第 34 行早有 `.btn[disabled], .btn[aria-disabled="true"] { opacity: 0.45; cursor: not-allowed; }` —— 三页定义属**纯冗余**，直接删，视觉只差 0.4→0.45。② `.fee-row` 三页基础 7 条逐字相同，差异只有 `.is-total` 间距（12 vs 8）与合计金额色（`--color-alert-cta` vs `--color-alert`）→ **同义可合**：整族（基础 + `b` + `.is-minus` + `.is-total` + `.is-total b`）进 app.css，间距统一 `--space-sm`(12)、金额色统一 `--color-alert`（#D43D1F，白底 4.68 达标；`--color-alert-cta` 白底仅 3.26 只适合大字）。实测三页 `.fee-row` pad 4 / 13 号字 / is-total margin 12 / 金额 rgb(212,61,31) **完全一致**。③ `.list` 两页同义（flex 列 + gap 12 + 左右 12），只差 c-therapist-list 多 12 顶距 → 上移 app.css 为 **`.stack`**（避开 `list` 结构词根）+ `.stack--pad-top`；实测两页 gap 12 / padL 12 / padT 0 与 12 ✓。④ `.btn--on-alert`（o-dispatch / operator 逐字相同，`.btn` 的语义修饰）→ 上移 pc.css。⑤ `.timeline` 三页三种语义：m-orders 是 flex 列容器（配 15px 带边框 dot、6 个节点）、o-insurance 只有 `margin-top: 8`（配 8px 纯色 dot + grey/orange/red 状态色）、t-order-detail 只有 `margin-top: 12`（容器内是第 175 批的共享 `.tl__item`）→ **改名隔离**：m-orders 保留 `.timeline`/`.timeline__dot`；o-insurance → `.ledger-tl`/`.ledger-dot`；t-order-detail → `.tl-wrap`。⑥ `.tabs` 在 c-discover / c-order-list 只剩 `::-webkit-scrollbar { display: none }` 一条，两页 HTML 根本没有 `class="tabs"` 结构、app.css 也没有 `.tabs` 主定义 → **死样式，直接删**。
**2026-11-17 第 179 批（最后 13 个跨页重复类全部收口，dup 归零）**：本批全部是「同名异义」，一律改名隔离，零共享层新增：① `.profile` 族（`__avatar`/`__name`/`__stats`）——c-merchant-detail 是绿色主页卡（`--geo-profile-offset` 上移、圆头像、22px/800 名字），c-therapist-detail 是白底头部（底边、80px 方头像、18px/800 名字）→ 后者整族改 **`.detail-head*`**（实测 390 宽 / pad `24 16` / 白底 / 头像 80×80 圆角 12）。② `.hero`——c-home 是绿色渐变 + 装饰圆 + 入场动画，c-merchant-detail 是 300px 封面 → 后者改 **`.shop-cover`**（实测高 300 ✓）。③ `.guarantee`——商户详情 flex 卡片 vs c-mine 文字居中 → c-mine 改 **`.mine-note`**。④ `.ledger`——m-finance 是表格容器（6 条子规则）vs technician 是 3 列 grid → technician 改 **`.income-grid`**（实测 `124.8px 104px 104px` 三列 grid）。⑤ `.progress`——o-marketing 是 90×6 进度条 vs technician 只有 `margin-top` → technician 改 **`.progress-wrap`**。⑥ `.safe-actions`——c-confirm 横排（`.btn flex 1`）vs c-emergency-contact 竖排加内距 → 后者改 **`.safe-stack`**（实测 pad `12 12 24` / column / gap 12）。⑦ `.stage`——c-confirm 白卡 vs merchant 时间轴分段（左边线 + 首尾去线）→ merchant 改 **`.phase`**（实测 3 段 / pad `8 16` / 首段无左边线）。⑧ `.legend`——o-rbac 图例（gap 16 + 8×8 色块）vs t-schedule 图例条（gap 12 + 内距）→ 后者改 **`.legend-bar`**。⑨ `.load-more`——c-therapist-detail 纯文字 vs c-therapist-list flex + 旋转 svg → 后者改 **`.more-loading`**。⑩ `.wrap`——index 顶距 48 vs states 顶距 32 → states 改 **`.site-wrap`**。**结果：`dup` 从 21 → 0，全站跨页重复类清零。**
**2026-11-17 第 180 批（父子契约 WARN 清零）**：审计剩余 9 条 WARN 全部同型——`.btn` 在 flex 容器里写 `flex: 1` 却没有 `min-width: 0`，窄屏长文案会把兄弟按钮挤出容器（规则 3）。父容器分布在共享层（`.order-card__foot` / `.side-panel__actions`）与七个页面（`.safe-actions` / `.contact-card__actions` / `.map-foot` / `.drawer__foot` / `.detail__actions` / `.scard__acts` / `.schedule-actions`）。统一给对应 `.btn` 子规则补 `min-width: 0`。实测四组按钮仍严格等宽：c-confirm 160/160、t-schedule 111×3、c-order-detail 160/160、m-orders 252/252。

**至此三道闸门全部归零**：`audit` = **ERROR 0 · WARN 0**、`dup` = **0 个跨页重复类**、`build --check` = ✓、`assert --staged` / `assert --baseline` = 通过。跨页重复组件从 30 个（第 176 批起点 30）经 176/177/178/179/180 五批降到 0。

**补 3 个几何令牌（本批）**：`.shop-cover` 的 300px、`.detail-head__avatar` 的 80px、`.site-wrap` 的 1120px 原本是页面硬编码，改名后基线判定为「新增」→ 按 §6 补 `--geo-shop-cover: 300px` / `--geo-avatar-lg: 80px` / `--geo-site-max: 1120px` 并回填。另有 3 处图标 14px、12px 违反「图标只有 16/20/24 三档」→ 统一为 `var(--icon-sm)`。

**踩坑⑭（本批踩到）**：把 c-merchant-detail 的 `.hero` 改名 `.cover` 时，撞上 c-service-detail 已有的 `.cover`（220px + img + 渐变遮罩）→ dup 从 0 又冒出 1 个。**改名也是新增类名，必须回头跑一次 `dup` 验证有没有撞到别页同名类**，不能凭记忆判断「这个名字没人用」。最终改为 `.shop-cover` 才真正归零。

**本批的一条判断经验**：`.refund-detail .fee-row` 这种「带父容器限定的同名类覆写」也算 dup——父限定不改变它仍在给同一组件写外观的事实，共享层一旦接管就该整段删掉，而不是换个父名前缀留着。

**2026-11-17 第 181 批（C 端商户三子页补齐交互，样式零新增）**：c-merchant-feed / c-merchant-projects / c-merchant-reviews 三页此前只有静态列表（JS 各 5 行仅做 `[data-page]` 跳转，无 tab、无筛选、无加载更多、无空态）。本批补交互，**页面私有样式规则一条都没新增**，全部复用既有共享组件：

| 补齐项 | 复用组件 | 说明 |
|---|---|---|
| 分类筛选条 | `.chips--scroll` + `.chip`（`aria-pressed="true"` 选中态） | 自带上下 12 内边距 + 左右 `--page-gutter`，三页位置完全一致 |
| 加载更多 | `.more-loading`（**本批从 c-therapist-list 私有样式上移 app.css**） | 三页都要用 → 上移唯一来源，原页删私有定义 |
| 空态 | `.empty-state--compact` + `hidden` | 与 c-therapist-list 同款口径 |
| 间距收口 | `.proj-list--flush`（已有）+ **新增 `.review-list--flush`** | 筛选条已自带 12 内边距，列表须收掉上内边距才能保持「区块间距 12」 |
| 筛选行为 | **新增共享脚本 `list-filter.js`** | 三页共引一份，避免三页各写一段同构 JS |

- **partial 扩展（结构仍然同源）**：`@proj-row-deal` / `@review-card` 两个模板加**可选** `cat` 参数（`{{#if cat}} data-cat="{{cat}}"{{/if}}`——不传时不输出任何字符，其余 20 余页渲染结果完全不变，无需重新展开）。c-merchant-projects 传 `spa` / `tuina` / `foot`（tag 同步改为 SPA / 推拿 / 足疗），c-merchant-reviews 四条传 `good`。
- **实测（762×823 面板）**：三页筛选条 `x=198`（=186+12，左右各 12）✓；chips 内容底到首张卡 12 ✓；页头底到 chip 顶 12 ✓；projects 点「足疗」→ 剩 1 条、点「全部」→ 6 条；reviews 点「中评」→ 0 条 + 空态显示 + 加载更多隐藏；feed 点「优惠活动」→ 1 条。
- **踩坑⑮（`[hidden]` 对 display:flex 组件无效）**：`.proj-row` 是 `display:flex`，`item.hidden = true` 根本不会隐藏；`.more-loading` 同理。凡共享组件自带 `display` 的，用 `hidden` 控显隐**必须补一条显式 `[hidden] { display: none; }`**，否则筛选看起来「点了没反应」。
- **闸门**：audit ERROR 0 · WARN 0、dup 0、`build --check` ✓、基线 112 条不变。

**2026-11-17 第 182 批（协议三页 + 死链清零）**：
- **新增 3 页**：`c-agreement.html`（用户服务协议）/ `c-privacy.html`（隐私政策）/ `c-convention.html`（平台公约）。正文排版统一走**新增共享组件 `.doc-doc`**（h2 18/800、段落 13/行高 1.7、章节间距 24、页边距 12），三页 `<style>` 只剩 `body` 背景，零自有规则。
- **死链 7 处清零**：c-login 3（协议 / 隐私 / 公约）、c-wechat-login 2（协议 / 隐私）、c-booking 2（服务协议 / 隐私）全部接上真实页面。c-login 的链接**同时移除 `data-tip`**——该页 `[data-tip]` 处理器会 `preventDefault` 并弹 toast，留着 tip 就永远跳不走。
- **导航一致**：64 个 HTML 的 C 端 proto-bar 菜单批量补 3 行（接在「我的」之后）；index.html 增 3 张 `.screen` 卡（37 / 38 / 39），并把「用户端 App」count 由 36 屏改为 39 屏。
- **踩坑⑯（复制导航会带走 `aria-current`）**：新页 proto-bar 从 c-login 复制而来，把 c-login 自己的 `aria-current="page"` 一并带过来 → 新页出现两个当前项。批量复制导航必须**整段清掉 `aria-current` 再标自身**。
- **实测**：协议页 h2 18px/800、p 13px/20.8、页边距 12、10 章节；隐私页 7 章节且 `aria-current` 只 1 个；登录页 3 个链接 href 全指向新页、`data-tip` 为空、点击实测跳到 `c-agreement.html` ✓。
- **闸门**：71 文件 2431 规则，ERROR 0 · WARN 0；dup 0；`build --check` ✓；基线 112 条不变。

**2026-11-17 第 183 批（帮助中心 FAQ，新增共享 `.faq` 折叠组件）**：C 端此前没有任何自助帮助入口（「在线客服」全站置灰占位）。新建 `c-help.html`，承载 12 条四类常见问题（下单预约 / 支付退款 / 服务与安全 / 账号与设置），带分类筛选与空态。样式仍是全复用——筛选条 `.chips--scroll` + `.chip`、空态 `.empty-state--compact`、筛选行为 `list-filter.js`；只新增一个共享组件 `.faq`（原生 `<details>/<summary>` 折叠，零脚本），页面 `<style>` 仍只有 `body` 背景。

- 全站 66 个 HTML 的 C 端菜单在「平台公约」之后补「帮助中心」入口；index.html 增第 40 张 `.screen` 卡，用户端 count 由 39 屏改为 40 屏。
- **踩坑⑰（同一处三个连环坑）**：
  ① **`.icon` 不是全局尺寸类**——它只在各组件内部各自给 `svg` 定边长。给 `summary .icon` 直接套 `class="icon"` 会被 flex 撑成 90px 巨图，标题被压成一列竖排。凡共享层新写组件用到图标，**必须自己写 `width/height: var(--icon-*)`**。
  ② 改用 CSS 画的 chevron（`border-right` + `border-bottom` 旋转 45°）后，展开态不翻转。根因：**伪元素的 `transform` 带 `transition` 时在 flex 容器内不重绘**，箭头永远停在折叠态；去掉 `transition` 立即生效。**伪元素做状态切换一律不加过渡**。
  ③ `[open]` 属性选择器对该伪元素的触发不稳定，另用脚本监听 `toggle` 事件挂 `.is-open` 类兜底，CSS 两条规则并存（`.faq__item[open]` 与 `.faq__item.is-open`）。
- **实测**：页头底 → chip 顶 12、chip 底 → 首卡 12、卡片宽 366（390−24）、折叠态 46 高、展开态 124 高、箭头折叠 `v` / 展开 `^`、点「账号与设置」剩 2 条。
- **闸门**：72 文件 2441 规则，ERROR 0 · WARN 0；dup 0；`build --check` ✓；基线 112 条不变。

**踩坑⑬（本批踩到，是踩坑⑫的延伸解法）**：给页面类改名会连带改掉它的后代选择器（`.field .input` → `.login-cell .input`），基线按「规则原文」比对，于是这些本来存量登记过的硬编码尺寸（`40px` / `42px` / `34px` / `46px`）全变成「新增」。**解法**：这些值本来就该走令牌（§6），改名时顺手令牌化——`min-height: 40px` → `var(--control-h)`、`padding-left: 40px` → `var(--control-h)`、`padding-right: 42px` → `calc(var(--control-h-sm) + var(--space-xs))`、`34px` → `var(--control-h-sm)`、`min-height: 46px` → `var(--control-h-lg)`。既过了闸门，又把债务降了 4 处。

**踩坑⑫（本批踩到两次，代价一轮返工）**：改名要区分「被 dup 报出的那一层」与「页面私有的子类」。① 先把 t-earnings / o-event 的所有 `flow__*` 全量改名，结果基线断言按类名比对，`flow__ch` 的 28px、`flow__icon` 的 36px 换了名字就成了「新增硬编码尺寸」，一口气报 9 条 ERROR——**做法**：只改 dup 列出的那一个类名，其余私有子类保留原名（类名只是字符串，语义靠注释表达）。② `SHARED_CLASSES` 登记会污染 `STRUCTURAL_STEMS`：把 `.log-row` 登记进去后，stem 集合多出 `row`，全站 29 个 `*-row` 类被批量误判「同义组件」；`.chart-card` 同理会撞 `card`。**做法**：共享类命名避开 `list / row / card / item` 这四个后缀（本批改名 `.log-line`、`.chart-panel`）。

**方法论补充（拆分三类重复）**：本批再次印证，跨页同名类只有三种结局——①**同义可合**（`.demo-switch`、`.sla`、`.tl__*`）：上移共享层，差异做成变量或修饰类；②**同名异义需拆**（`.drawer`、`.cat-grid`、`.block`）：改名为两个语义清晰的名字，其中一个留在页面私有；③**死样式直接删**。判定时先问「两处的 DOM 结构与用途是否同一件事」，不是先看 CSS 文本差多少——`o-insurance` 和 `m-orders` 的 `.drawer` 文本重叠度很高，用途却一个是侧栏一个是抽屉。

**踩坑⑪（本批踩到）**：`SHARED_CLASSES` 登记要分清「共享层原语」与「页面私有修饰」。本批先把官网专用的 `.panel--block` 也登记了，基线断言立刻把 index.html 里它的定义判成「重复定义共享类」，报 3 条 ERROR。**判据**：只在单页出现、语义属于该页面自身的类一律不登记；登记只覆盖跨页共享的原语。

**⚠ 踩坑⑩（本批实测踩到）**：删除块级 `@media` 时若先按行删掉内部规则、再删 `@media` 行，会**留下孤立的 `}`**，浏览器静默把后续规则吞进错误作用域或整段失效。本批 o-marketing / o-rbac 的两处 `@media (max-width:900px){ .form-grid{1fr} }` 就各遗留了一个孤立 `}`（第 35 / 50 行）。**做法**：按「整块字符串」删除（先取完整块文本再 replace），删完必须校验 `<style>` 内 `{` 与 `}` 数量相等。

**同批：页头标题最后一档消失**。`t-grab` 页头用裸 `<h1>` + 页面私有 `.tt-header h1 { 20px }`，其余 7 页是 `.tt-header__title`（18px）；`t-earnings` 更怪，用 `<p class="tt-header__title">`（标签是段落）。收口：删 `t-grab` 私有规则、标题挂 `.tt-header__title`；`t-earnings` 的 `p` 改 `h1`（语义正确、字号不变）。实测三页标题统一 18px / 700 / margin 0 / 行高 21：grab 53×21、earnings 71×21、orders 71×21。

**⚠ 本批逮到一个会静默毁掉组件的真坑（写入踩坑⑨）**：`c-confirm` 与 `c-order-detail` 的演示脚本用 `el.className = 'is-todo' / 'tl-node is-now'` **整体覆盖** className —— 基类被一并抹掉，共享样式全部失效，而页面「看起来还在」（状态色还对，因为状态类还在），不报任何错。改名/上移组件后必须 `grep "className ="` 全检脚本：
- `c-confirm` 6 处 `className = 'is-todo' / 'is-done'` → `'step-track__item is-todo' / '… is-done'`；
- `c-order-detail` 2 处 `'tl-node ' + (…)` / `'tl-node is-pending'` → `'step-track__item …'`。
**规则**：脚本改状态只许 `classList.add/remove`，或写全「组件基类 + 状态类」；禁止裸 `className = '状态类'`。

`pc.css`：`.page-head`、`.kpi`、`.kpi-tape`（`--6` + 四档响应式）、`.table` / `.table-wrap`、`.panel` / `.panel__body` / `.panel-head`、`.toast`、`.topbar`、`.nav`、`.statebox`。

新增组件前先在这里登记，避免第二个来源。

## 9. 尺寸刻度（全站唯一，页面禁止写绝对值）

页面出现「这个按钮 34、那个 40，这个圆角 8、那个 10」的根因，是每个页面各自决定数值。下表是全站唯一刻度，超出即视为缺陷。

| 类别 | 允许值 | 令牌 |
|---|---|---|
| 间距 / gap / padding / margin | 2 · 4 · 6 · 8 · 10 · 12 · 16 · 24 · 32 | `--space-3xs` 2 · `--space-2xs` 4 · `--space-tight` 6 · `--space-xs` 8 · `--space-snug` 10 · `--space-sm` 12 · `--space-md` 16 · `--space-lg` 24 · `--space-xl` 32 |
| 字号 | 11 · 12 · 13 · 14 · 16 · 18 · 20 · 24 | `--text-2xs` 11 · `--text-xs` 12 · `--text-sm` 13 · `--text-md` 14 · `--text-base` 16 · `--text-lg` 18 · `--text-xl` 20 · `--text-2xl` 24 |
| 圆角 | 6 · 8 · 12 · 20 · 999 | `--radius-2xs` 6 · `--radius-xs` 8 · `--radius-sm` 12 · `--radius-lg` 20 · `--radius-pill` 999 |
| 控件高度 | 34 · 40 · 46 | `--control-h-sm` 34（卡内 CTA）· `--control-h` 40（标准按钮）· `--control-h-lg` 46（submit-bar / action-bar） |
| 图标边长 | 16 · 20 · 24 | `--icon-sm` 16（正文内嵌）· `--icon-md` 20（列表项 / 输入框前）· `--icon-lg` 24（TabBar / 空态） |
| 媒体块（封面 / 头像） | 36 · 40 · 44 · 56 · 64 · 72 · 90 | 按组件立 `--geo-*`，如 `--geo-deal-cover` 90（项目卡 · 全站唯一）· `--geo-proj-cover` 64（2026-11-17 已随 `.proj-row--home` 合并删除）· `--geo-profile-avatar` 56 |
| **页面左右边距** | **12（唯一值，禁止其它）** | `--page-gutter` 12 —— 每一页内容区左右内缩都必须等于它 |

四条判定：

1. **同类元素只允许一个值**。按钮高只在 34 / 40 / 46 里选，圆角只在 6 / 8 / 12 / 20 / 999 里选；同一页面同一类元素出现两个值 = 缺陷。
2. **刻度不够用先在 `tokens.css` 立令牌**，再在共享层引用；禁止页面内直接写数值。立令牌要注明用途与来源，不做一页一个的一次性值。
3. **单页专属几何**（逐像素对齐真机的一次性值）只能进 `--geo-<组件>-<部件>`，并在注释写明「对齐哪张真机图、原来是多少」。页面 `<style>` 里不许出现。
4. **页面左右边距只有一个值**：`--page-gutter` = 12px（2026-11-17 定版，不再改）。所有**页面级容器**——页头（`.page-head` / `.tt-header`）、内容区（各页列表 / 表单 / 滚动容器）、底部操作区（`.submit-bar` / `.action-bar`）——的左右 `padding` 与水平 `margin` 一律写 `var(--page-gutter)`。禁止 11 / 16 / 20 等其它值：此前 11 与 16 混用，换页时卡片宽 368 / 358 横跳 5px，观感就是「每页边距都不一样」。**卡片内边距不属于页面边距**，仍按 §9 间距刻度走；出血容器（`.proj-list--bleed` 等）自身左右为 0，由内部子项承担 12。
5. **图标边长只有 16 / 20 / 24 三档，22px 已废除**：2026-11-17 第 138 批把全站 20 处 `22px`（返回钮、关闭钮、功能格、状态点、安全图标、评分星、入驻图标、序号圆点、开关滑块、熔丝条、弹层按钮内边距）全部改为 `var(--icon-md)`（20）/ `var(--space-lg)`（24），硬编码基线 798→702。**新写页面一律不许出现 22px**；需要第四档先在 `tokens.css` 立令牌并在此登记。

## 10. 硬编码尺寸闸门（基线冻结，只降不升）

审计第 4 项检查扫描页面 `<style>` 的 `font-size / width / height / min-* / max-* / padding* / margin* / gap* / border-radius / flex-basis`：

- 值必须是 `var(...)`；放行 `0`、`1px` / `2px` 描边、`auto`、`100%`、`inherit`。
- 与 `scripts/style-baseline.json` 的存量指纹比对，**新增一条即 ERROR**，报错行给出文件、行号、选择器与新值。
- 共享层 `.css` 不参与——令牌本身就要写具体值。

当前基线：**702 条 / 52 页**（2026-11-17 更新；页边距令牌化 833→798，22px 清零 798→702）。清理掉一部分后刷新基线：

```bash
node scripts/audit-prototype-layout.mjs docs/prototypes --update-baseline
```

基线只许变小。数字变大 = 新增债务，必须回退，不许「先记上以后再说」。

## 11. 交付前自查（改完 UI 逐条过，缺一条就不算完成）

1. 本次新增/修改的尺寸，是不是全部 `var(--...)`？
2. 同类元素是否与已有页面同尺寸、同圆角、同字号？（拿上一张卡、上一个按钮对照）
3. 改共享组件时，是不是只动了共享文件，页面里没有同名覆盖？
4. 有没有给 `getBoundingClientRect()` / `getComputedStyle()` 实测值，响应式是否测了断点两侧？
5. 审计是否 `ERROR 0`？
6. 有没有制造第二个来源——同一组件在别的页面又写了一份？
7. 页面左右边距是不是全部 `var(--page-gutter)`？页头、内容区、底部操作栏三处都过一遍——只改其中一处，换页仍会横跳。
8. 图标是不是只写了 `<use href="#id">`，没有把 `<path>` 手抄进页面？改过的 id 是否 body 与 marker 参数（`backIcon` / `actionIcon`）两处都同步了？

## 12. 图标与可访问性单一来源（第 185 批固化）

上一批审查（2026-11-17，40 个 C 端页面）暴露的问题不是"某页少了个图标"，而是**闸门不覆盖的层没人守**：四道闸门分别管样式覆盖、尺寸基线、跨页类重名、结构 marker，全绿，但 `c-confirm` / `c-emergency-contact` 的返回箭头确实渲染空白。

### 12.1 图标唯一来源

- **定义处唯一**：`icons-sprite.inc` 是全站图标唯一出处。页面只写 `<use href="#id">`，`<svg class="sprite-defs">` 里的 `<symbol>` 由 `node scripts/build-prototypes.mjs` 按需注入 —— 页面缺哪个补哪个，与库写法漂移的用库版本覆盖，库缺 id 直接报错。
- **禁止手抄 `<path>`**：空态圆圈、加载圆弧、圆点这类图形，一律做成库里的 symbol（`i-empty` / `i-loading` / `i-dot`），页面只引用。手抄的结果就是 5 页各写一遍、改一处改五遍。
- **同形禁止多 id**：同一路径只能有一个语义 id。`i-40` 与 `i-chevron-left` 曾并存（同 path），已统一为 `i-chevron-left`；关闭图标按笔画分两档（`i-close` 2.4 / `i-close-thin` 2），色阶不同才允许拆 id。
- **改 id 要改两处**：body 里的 `<use href="#x">` 和 marker 参数里的 `"backIcon":"x"` / `"actionIcon":"x"`。只改 body，build 展开时会被 marker 参数覆盖回旧 id（`c-booking` 踩过）。
- **库文件不在 git 里**（`docs/*` 被忽略）：`icons-sprite.inc` 任何误删都没有版本可回滚。删 symbol 必须**按单行精确匹配**，禁止 `[\s\S]*?` 跨行正则 —— CRLF 下 `</symbol>\n` 不匹配会连带吞掉几十个（本批曾把 83 个打到 48 个，靠页面副本反向重建才恢复）。重建脚本见审查报告附录。

### 12.2 可访问性底线（40 页已全部达标）

| 项 | 要求 | 现状 |
|---|---|---|
| 每页一个 `<h1>` | 视觉标题是 `<div>` / `<span>` 时，在 `<main>` 首部补 `<h1 class="visually-hidden">页面名</h1>` | 40/40 |
| 输入框有名称 | 有可见 `<label>` 就隐式关联；只有 placeholder 的必须补 `aria-label` | 40/40 |
| 图片有 `alt` | 装饰图写 `alt=""` | 68/68 |
| 单一 landmark | 每页 `<main>` 唯一；多个 `<nav>` 各自 `aria-label` | 40/40 |
| 不伪造标题 | `.head-name` / `.profile__name` 这类视觉标题不再充当语义标题 | 已改 9 页 |
| 图片预留尺寸 | `<img>` 带真实像素 `width`/`height`（属性宽高比须等于原图）；或父容器已定高 + 内部 `width/height:100%;object-fit:cover` | 45 张属性 + 23 张容器兜底 |
| 筛选区语义 | 筛选机制用 `<search aria-label>`，不再包 `role="group"`；tab 切换用 `role="tablist"`，两者不混用 | 4 页 search + 1 页 tablist |

### 12.3 新增闸门（已挂进 pre-commit）

`scripts/ui-lint.sh` 现为 5 步：`assert --staged` → `assert --baseline` → `dup --staged` → **`icon`** → `build --check`。

`python scripts/ui-check.py icon` 做三向一致校验：`<use>` 引用的 id 必须同时存在于「本页 sprite」和「权威库」，并统计与库同形的重复内联图形。任一不满足即阻断提交。

```bash
node scripts/audit-prototype-layout.mjs docs/prototypes   # 应 ERROR 0 · WARN 0
node scripts/build-prototypes.mjs --check                 # 应「组件区块与 _partials 模板一致」
python scripts/ui-check.py icon                           # 应「79 symbol，重复图形 0 种，悬空引用 0 处」
python scripts/ui-check.py dup                            # 应 0 个类
```

## 13. 原型页面文件生命周期（第 186 批固化）

> **这一章是硬约束，不适用「先这样、回头再处理」。** 依据是用户在 2026-11-17 的原话：「静态原型页面禁止删除，要删除必须用户同意，写入规范里。」

### 13.1 一律禁止（未经用户同意）

对 `docs/prototypes/` 下的任何文件，尤其是 `.html` 页面：

- 删除文件（`Remove-Item` / `rm` / `git rm` / `os.remove` / `unlink`）
- 清空文件内容、把页面截断成空壳、用 `.gitignore` 或忽略规则让它"逻辑消失"
- 重命名、改扩展名、移动位置、移到别目录"归档"
- 把两个页面合并成一个、把页面拆成多个
- 批量脚本里写"顺手清理无引用文件"的分支
- 用脚本覆盖写整页时，未先备份对比（覆盖 ≠ 删除，但一次写错等于删了内容）

### 13.2 什么才算「用户同意」

同时满足以下三条才算：

1. 用户在当轮对话里**明确说出**要删的对象（点名文件名、或给出可唯一确定的筛选条件）；
2. 用户说明了删除**理由或范围**（例如「states.html 作废了，删掉」「这批 4 个中间稿删掉」）；
3. 你的理解被**确认过**——你贴出待删清单（文件数 + 文件名）后用户回复了「可以 / 删 / 确认」之类的肯定。

不算同意的情形：用户说「你看着办」「整理一下」「清理冗余」；用户此前说过一次「可以」但那是针对别的批次；沉默；只说了要「重构」「重做」某页。

### 13.3 页面确实作废了怎么办（默认做法：不删）

| 情况 | 做法 |
|---|---|
| 页面被新页面取代 | 文件保留，在页面 `<head>` 后加 `<!-- @deprecated 2026-11-17 由 c-xxx 取代 -->`，并在交付说明里告知用户 |
| 只是这一轮不想看它 | 什么都不做，不要动文件 |
| 用户确认要删 | 先 `git status --porcelain` 存证，再逐文件删，删完把清单写进批次条目；**不许批量通配符删除** |
| 页面里某个区块不想要 | 删区块可以（不改文件存在），但带 marker 的必须改 `_partials` 模板并跑 `build` |

### 13.4 脚本硬约束

任何遍历 `docs/prototypes` 的脚本（`build-prototypes.mjs`、`ui-check.py`、临时 Python 脚本）：

- **只许读写，不许删**：脚本里出现 `remove` / `unlink` / `rmtree` / `Remove-Item` / `git rm` 即视为违规，提交前必须删掉该分支。
- 覆盖写整页前，先在内存里保留原文并做 diff 统计，改动行数为 0 时不写盘。
- 处理 CRLF 文件时按单行精确匹配（`[^\n]*?`），禁止跨行 `[\s\S]*?` 贪婪匹配——2026-11-17 曾因此一次吞掉 `icons-sprite.inc` 35 个 symbol（见 §7）。
- 需要"清理"时，脚本只输出清单 + 数量，等用户确认后再另行执行。

### 13.5 复核

```bash
git status --porcelain            # 出现 D / D 前缀的条目 = 有文件被删，立刻停手并报告
git ls-files docs/prototypes '*.html' | wc -l    # 与批次记录里的页面数对照，少了就是删了
```
