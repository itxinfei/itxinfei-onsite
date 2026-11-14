# 心飞到家（xfdj）品牌 Logo 素材包

> 本文档对应「心飞到家」上门推拿 / 康养调理 O2O 平台的整套品牌标识素材。所有变体均从同一母版派生，覆盖 App、H5、微信小程序、商户后台、运营后台、官网、favicon、分享头像及工牌、服务围裙等穿戴物料；后期新增触点优先复用本包变体，不另造第二套图形。

## 一、母版身份（唯一锚点，禁止改动）

- **品牌名**：心飞到家（中文，唯一文字层级；工程代号 `xfdj`）。
- **母版结构**：实心薄荷绿正圆；圆内白色负形一形两读——上部圆润心形，心形顶部两道弧线同时构成简化屋顶坡面，底部平缓承接弧线托住整体；右侧深墨绿「心飞到家」四字横排，图形为第一层级、字标为第二层级，沿水平中线对齐。
- **造型语言**：圆润曲率、扁平双色，无渐变、阴影、描边、立体材质。
- **必须保留**：正圆外轮廓、心与屋顶共用负形、承接弧线、四字字形 / 字序 / 字腔、横向锁定关系、颜色职责、圆润曲率语言。

### Logo 用色

| 角色 | 色值 | 说明 |
|---|---|---|
| 品牌主色（图形圆底） | `#27C475` | 以项目 UI 规范为准（09 v1.15 真机主绿）；位图受抗锯齿影响略浅，设计落地取规范值 |
| 字标深墨绿 | `#084B39` | 母版实测字标色，用于「心飞到家」四字 |
| 负形白 | `#FFFFFF` | 圆内心形 / 屋顶 / 承接弧线与反白状态底色 |

> 功能色（`#FF7358` 警示 / 价格、`#FF6525` 折扣、`#27C475` 成功并入主绿同族）只用于界面状态，**不进入 Logo 本体**。

## 二、目录结构与文件清单

根目录：`docs/logo/`。共 14 份位图：**只有 favicon 三档是真正的 PNG，其余 11 份扩展名为 `.png` 但实测为 JPEG 编码**；全部为 RGB 24bpp，无 Alpha 通道。编码与留白缺陷实测见 §七，透明版见第六节待办。

> **v1.2 目录口径**：`原始母版/`、`旧版图标/`、`旧版小图标/`、`实物物料/` 是本轮之前的"原始交付档案"（含上述缺陷，只作溯源，不再进界面）；新增可落位资产在 `图形标/`、`应用图标/`、`网页/`、`小程序/`、`电脑端/`、`标签栏/`、`内容位/`、`矢量源/`、`组合标/`、`预览质检/`，共 166 件（含金三件套与 README 横幅），见 §十四。

### `原始母版/` 母版与标准组合

| 文件 | 变体 | 尺寸(px) | 用途 | 状态 |
|---|---|---|---|---|
| `原始母版/logo-master-color.png` | 平面彩色主标（横版组合） | 2364×1773 | 品牌主视觉、官网页眉、后台浅色侧边栏、H5 导航、分享卡片标头 | ready |
| `原始母版/logo-master-mono-black.png` | 黑色单色版 | 2364×1773 | 单色印刷、传真 / 复印、低反白场景 | ready |
| `原始母版/logo-master-reverse-white.png` | 白色反白版（黑底） | 2364×1773 | 深色侧边栏、品牌绿 / 深底页眉、深色登录页 | ready |
| `原始母版/hero-opening.png` | VI 首屏主视觉（16:9） | 2730×1536 | 品牌封面、VI 展示板首屏 | ready |

### `旧版图标/` 图形标与图标

| 文件 | 变体 | 尺寸(px) | 用途 | 状态 |
|---|---|---|---|---|
| `旧版图标/icon-symbol-color.png` | 独立彩色图形标（无文字） | 2048×2048 | 小程序头像、分享头像、圆形头像位 | ready（JPEG 编码 / 无 Alpha / 图形占画布 43%，落位需重出，见 §七） |
| `旧版图标/icon-symbol-small.png` | 小尺寸简化图形标 | 2048×2048 | favicon、标签、窄条等极小尺寸场景 | ready（JPEG 编码 / 无 Alpha / 图形占画布 39%；16px 实测不可辨，见 §七） |
| `旧版图标/app-icon.png` | App 圆角方形图标成品（反白图形） | 2048×2048 | 用户端 / 技师端 App 桌面图标 | ready（JPEG 编码 / 预切圆角 + 50% 白边，不合 iOS·Android 规范，须重出，见 §七） |

### `组合标/` 组合标

| 文件 | 变体 | 尺寸(px) | 用途 | 状态 |
|---|---|---|---|---|
| `组合标/lockup-horizontal.png` | 横版组合标（= 彩色母版副本） | 2364×1773 | 宽幅页眉、顶栏 | ready |
| `组合标/lockup-vertical.png` | 竖版组合标（图形在上、字标在下） | 2364×1773 | 窄高空间、竖版名片 / 门贴场景 | ready |

### `旧版小图标/` 浏览器标签图标

| 文件 | 尺寸(px) | 用途 | 状态 |
|---|---|---|---|
| `旧版小图标/favicon-16.png` | 16×16 | 浏览器标签最小档 | ready（无 Alpha，四角白；16px 细节糊化，见 §7.3） |
| `旧版小图标/favicon-32.png` | 32×32 | 浏览器标签常用档 | ready（无 Alpha，四角白） |
| `旧版小图标/favicon-48.png` | 48×48 | 书签 / 任务栏档 | ready（无 Alpha，四角白） |

### `实物物料/` 实体物料示意（仅视觉搭配，非印刷生产规范）

| 文件 | 物料 | 尺寸(px) | 用途 | 状态 |
|---|---|---|---|---|
| `实物物料/badge-id-card.png` | 员工工牌正面平稿 | 2364×1773 | 员工工牌 / 胸牌落位示意 | ready |
| `实物物料/apron-service.png` | 服务围裙穿戴示意 | 1773×2364 | 技师上门穿戴胸口标识落位 | ready |

## 三、成套触点映射

### 数字端

| 触点（工程端） | 选用文件 / 变体 | 落位与适配 | 状态 |
|---|---|---|---|
| 用户端 App 图标（xfdj-user） | `旧版图标/app-icon.png` | 圆角方形底板 + 反白图形；应用名由系统桌面显示，图标内不含文字 | 部分 ready（源图为预切圆角 + 50% 白边 + JPEG，iOS/Android 全套尺寸未出，见 §8.3） |
| 技师端 App 图标（xfdj-therapist） | `旧版图标/app-icon.png` | 与用户端**同源同图**，不造第二套图形；仅应用名不同 | 部分 ready（同上） |
| 微信小程序头像（xfdj-user） | `旧版图标/icon-symbol-color.png` | 平台圆形裁切，核心负形完整落圆内 | 待重出（无 Alpha、图形仅占 43%，圆裁后偏小，见 §7.2） |
| 分享头像 | `旧版图标/icon-symbol-color.png` | 圆形裁切，小尺寸列表可辨 | 待重出（同上） |
| 分享卡片标头 | `原始母版/logo-master-color.png` | 横版组合，浅色卡片头部 | 待出（1200×630 `og:image` 缺失，见 §8.1 W4） |
| H5 导航标识（xfdj-user） | `原始母版/logo-master-color.png` | 浅色顶栏左侧，留出横向净空 | 待落地（工程内为 unibest `logo.svg`，见 §九） |
| 商户后台登录页 / 侧边栏（xfdj-merchant） | 浅色：`原始母版/logo-master-color.png`；深色：`原始母版/logo-master-reverse-white.png` | 侧边栏顶部品牌区，深浅两态切换 | 待落地（登录页/侧栏未接品牌标识，见 §8.1 W5·W6） |
| 运营后台登录页 / 侧边栏（xfdj-admin） | 同上 | 与商户端同源 RBAC 界面，标识规则一致 | 待落地（同上） |
| 品牌官网页眉（xfdj-website） | `原始母版/logo-master-color.png` | 宽幅导航左侧，缩放保持横向锁定 | 预留（`frontend/xfdj-website` 工程尚未建立，见 12 v6.27 第 51 批结构图对齐） |
| favicon | `旧版小图标/favicon-16.png` / `32` / `48` | 由小尺寸简化标等比导出 | 部分 ready（仅 PNG 三档，无 `.ico` 打包、无 Alpha；16px 不可辨，见 §7.3 / §8.1 W1） |

### 实体物料

| 物料 | 选用文件 | 落位 | 状态 |
|---|---|---|---|
| 员工工牌 / 胸牌 | `实物物料/badge-id-card.png` | 品牌区在上部；姓名 / 岗位 / 编号 / 照片 / 二维码为占位层级 | ready（示意稿） |
| 技师服务围裙 | `实物物料/apron-service.png` | 胸口居中图形标，系带与褶皱不遮挡标识 | ready（示意稿） |
| 帆布袋（备选） | — | 待确认是否纳入实体系列 | 未生产 |

## 四、使用规则

1. **变体选用**：宽幅页眉 / 顶栏用横版组合标；深色或品牌绿底用反白版；圆形头像位用独立图形标；极小尺寸用小尺寸简化标；单色印刷用黑色单色版。
2. **安全区**：Logo 四周净空不小于图形圆半径的二分之一；安全区内不得排入文字、按钮、分割线或其他图形。最小可识别尺寸以真实载体实测为准，未实测前不低于 24px（图形标）/ 96px（横版组合）宽度。
3. **深浅底适配**：浅色底用彩色主标；深色、品牌绿或摄影底用反白版；禁止把彩色主标直接压在低对比或复杂图案上。
4. **字标归属**：Logo 内「心飞到家」为母版位图字形，不可拆字改写；界面正文、按钮、数字排版另走项目 UI 规范字体，不等同于品牌字标。
5. **同源连续性**：各端与物料只改变载体表面、透视和材料响应，不得在场景中重画字标或另造图形。

## 五、禁止项

- 禁止拉伸、倾斜、旋转、压扁 Logo；禁止交换图形与字标的颜色职责。
- 禁止修改负形语义，禁止给图形添加五官、手指、门窗、烟囱、人物肢体等细节。
- 禁止另造第二套图形、独立辅助图形 / Pattern / 装饰 Icon / 纹样系统。
- 禁止叠加渐变、投影、描边、立体材质、玻璃辉光；禁止给标准母版换色。
- 禁止在 Logo 上添加 `TM` / `®` / `©`、成立年份、城市、口号、域名、社媒账号或外文译名。
- 禁止用颜色、阴影或 Mockup 掩盖结构问题；禁止把位图预览声称为可编辑矢量母版。

## 六、待办与已知限制

1. **透明底资产（挂起，受去底工具额度限制）**：`原始母版/logo-master-transparent.png`、`旧版图标/icon-symbol-color.png` 的真实 Alpha 版本待额度恢复后，经确定性去底并在浅色 / 深色 / 品牌绿底验边（外轮廓、字腔、内部孔洞、负形、白边 / 色边、误删与残底）通过后补录。在此之前，带底位图不得作为独立图片层叠放到界面框架中，禁止用 `multiply` / `screen` 或同色底块伪装透明。
2. **位图非矢量**：当前交付均为 PNG 位图；正式印刷、大型招牌或需要无损缩放时，需另行基于母版轮廓制作矢量源稿。
3. **工牌稿限制**：`badge-id-card.png` 中二维码为示意点阵、非真实可识别码；姓名 / 职业 / 编号仅为字段占位，不含虚构员工身份，落地时替换为真实系统数据。
4. **商标状态未确认**：本包不构成商标注册证据；上线前需完成商标检索与注册。
5. **后台 / H5 / 官网界面框架**：对应触点的标识规则与选用变体已在第三节锁定，实际页面框架由前端按项目 UI 规范复用上述文件放置，不在本素材包内单独出图。
6. **备选物料**：帆布袋等其他周边未生产；确认纳入后从母版图形标按同一规则派生，不新增身份元素。

> **v1.2 补记（2026-11-14）**：上列第 1、2 条已闭环。透明底已按确定性流程重建（几何圆盘 + 母版负形重采样），产出 5 套透明变体并在白 / 深绿 / 薄荷三底逐套验边；矢量源已出（`矢量源/`，29 份，含图形标、字标、组合标、TabBar、徽标、marker、空态）；位图全部为真 PNG/真 ICO。原 `旧版图标/`、`原始母版/`、`组合标/` 下的 JPEG 伪装文件保留为"母版档案"，不再作为界面资产使用，详见 §十四。

---

## 七、资产实测核验（2026-11-14）

> 本节数字全部为工具实测（文件头字节、像素格式、内容包围盒、边缘像素采样），不是目测估计。与 §六「待办」的区别：待办 = 已知未做；本节 = 已交付但规格不合格，直接影响能不能用。

### 7.1 文件编码：11 份 `.png` 实际是 JPEG

| 目录 / 文件 | 扩展名 | 实测文件头 | 实测编码 | 结论 |
|---|---|---|---|---|
| `旧版小图标/favicon-16/32/48.png` | .png | `89 50 4E 47` | 真 PNG，24bpp | ✅ 可用（但无 Alpha，见 7.2） |
| `旧版图标/app-icon.png` | .png | `FF D8 FF EB` | **JPEG**，24bpp | ❌ App 商店/平台校验会按 PNG 头解析失败 |
| `旧版图标/icon-symbol-color.png` | .png | `FF D8 FF EB` | **JPEG**，24bpp | ❌ 同上 |
| `旧版图标/icon-symbol-small.png` | .png | `FF D8 FF EB` | **JPEG**，24bpp | ❌ 同上 |
| `组合标/lockup-horizontal.png` | .png | `FF D8 FF EB` | **JPEG**，24bpp | ❌ 界面直引后无法做透明叠放 |
| `组合标/lockup-vertical.png` | .png | `FF D8 FF EB` | **JPEG**，24bpp | ❌ 同上 |
| `原始母版/logo-master-color.png` | .png | `FF D8 FF EB` | **JPEG**，24bpp | ❌ 同上 |
| `原始母版/logo-master-mono-black.png` | .png | `FF D8 FF EB` | **JPEG**，24bpp | ❌ 同上 |
| `原始母版/logo-master-reverse-white.png` | .png | `FF D8 FF EB` | **JPEG**，24bpp | ❌ 同上 |
| `原始母版/hero-opening.png` | .png | `FF D8 FF EB` | **JPEG**，24bpp | ⚠ 仅作文档配图可用 |
| `实物物料/badge-id-card.png` | .png | `FF D8 FF EB` | **JPEG**，24bpp | ⚠ 示意稿，暂可用 |
| `实物物料/apron-service.png` | .png | `FF D8 FF EB` | **JPEG**，24bpp | ⚠ 示意稿，暂可用 |

影响：

1. **iOS App Store 上传要求真 PNG 且不含 Alpha**，`.png` 后缀的 JPEG 会被拒；Android 各商店、微信小程序素材库同样按扩展名 + 文件头双重校验。
2. 前端 `<image src="xxx.png">` 能显示（浏览器按内容嗅探），但图床/CDN、部分构建工具的图片压缩环节会按扩展名走 PNG 编码器，产出花屏或直接失败。
3. 设计工具（Figma/Sketch/PS）导入后会把它们识别成 JPEG，后续"导出 PNG"仍是 JPEG 源，缺陷会一路复制下去。
4. 只改扩展名无效。需要用真导出重出（`magick input.jpg -strip output.png` 或从母版重新导出），并逐份复验文件头。

### 7.2 无 Alpha + 大留白：图标落位会"缩一半"

| 文件 | 画布 | 实测内容包围盒 | 内容占画布宽 / 高 | 边缘像素 | 后果 |
|---|---|---|---|---|---|
| `旧版图标/app-icon.png` | 2048×2048 | 100×102（按 200 缩略） | **50% / 51%** | 圆角外纯白 `#FFFFFF` 不透明 | 装到桌面只有预期一半大；iOS 会再切一次圆角 → 双层圆角 |
| `旧版图标/icon-symbol-color.png` | 2048×2048 | 86×87 | **43% / 43%** | 四角纯白不透明 | 小程序头像圆裁后图形偏小、深色主题露白角 |
| `旧版图标/icon-symbol-small.png` | 2048×2048 | 77×77 | **39% / 39%** | 四角纯白不透明 | 同上，且放得更小 |
| `原始母版/logo-master-color.png` | 2364×1773（4:3） | 160×44 | 80% / **29%** | 白底 | 直接放页眉会上下各空一大条，看上去"字很小" |
| `组合标/lockup-vertical.png` | 2364×1773 | 89×68 | 45% / 45% | 白底 | 竖版位同样需二次裁切 |
| `旧版小图标/favicon-32.png` | 32×32 | 圆形贴边 | 100% / 100% | 四角 `#FFFFFF`（A=255） | 深色标签栏出现白方块；圆外应为透明 |

结论：**这批图是"放在白纸上的展示稿"，不是"可直接落位的界面资产"**。所有位图都要先做两步处理才能进代码：① 按内容包围盒裁掉留白；② 去白底补 Alpha（去底须用确定性工具，禁用 `multiply`/`screen` 伪装，见 §6.1）。除非改用"深色底专用反白版 + 纯色底块"这种明确接受的方案。

### 7.3 极小尺寸可辨性：16px 档不合格

- `favicon-16.png` 放大到 384px 检查：屋顶弧线与心形负形已糊成一圈，可读结果只剩"绿色环 + 白色洞"，看不出心与屋顶。
- `favicon-32.png` 放大后可辨心形 + 屋顶弧线，32px 是当前最小可用档。
- 因此 §6.3 原写"16px ready"不成立。16px 需要**专用简化稿**（去掉屋顶弧线，或把负形加粗到 ≥3px），不能靠等比缩放。

### 7.4 与原文档自述的差异（已回写状态列）

| 原描述 | 实测 | 处理 |
|---|---|---|
| `旧版图标/app-icon.png` = "App 圆角方形图标成品，ready" | 预切圆角 + 50% 白边 + JPEG 无 Alpha，不满足 iOS 满版直角无透明要求 | 状态改为"须重出" |
| `favicon` = "由小尺寸简化标等比导出，ready" | 无 Alpha 白角；16px 细节糊化 | 状态加限定，另立 7.3 |

---

## 八、图标与图片缺口清单（按端）

> **v1.2 补记**：本节是 v1.1 的"缺什么、为什么缺"台账，保留原貌以便回溯。**逐条的实际产出与落位见 §十四.10 对账表**——标 ✅ 的已有文件，标 ⚠/⛔ 的是仍不宜由品牌包代劳的项。

> 命名口径：`P0` = M1 上线前必须有，缺了会出现"空白标签 / 白块图标 / 应用商店拒收"；`P1` = M1 体验可见，可先用占位但需补；`P2` = M2/M3 或运营侧。
> 落位路径一律相对仓库根。

### 8.1 浏览器与 Web（xfdj-user / xfdj-therapist / xfdj-merchant / xfdj-admin）

| # | 资产 | 规格 | 透明 | 落位路径 | 现状 | 优先级 |
|---|---|---|---|---|---|---|
| W1 | `favicon.ico`（多尺寸打包） | ICO 内含 16/32/48 三帧，8 位或 32 位 | 需要 | `frontend/xfdj-user/favicon.ico`、`frontend/xfdj-therapist/favicon.ico`、`frontend/xfdj-admin/public/favicon.ico`、`frontend/xfdj-merchant/public/favicon.ico` | 四份均为脚手架默认图：user/therapist 是 unibest 的「U+B」标（256×256 单帧），admin/merchant 是 create-vue 默认的 Vite「V」标（32×32 单帧） | P0 |
| W2 | `favicon-32.png` / `favicon-16.png` | 32×32、16×16 PNG24 + Alpha | 需要 | 各工程 `public/`（uni-app 放根目录） | 无 | P1 |
| W3 | `apple-touch-icon.png` | 180×180 PNG，**不预切圆角、不透明** | 不需要 | `public/apple-touch-icon.png` + `<link rel="apple-touch-icon">` | 无 | P1 |
| W4 | `og:image` / 分享缩略 | 1200×630，≤300KB | 不需要 | `public/og/share-1200x630.png` + `og:title/og:image` meta | 无 | P1 |
| W5 | 后台登录页 Logo | 横版组合标，显示宽 240px，按 2x 出 480px | 需要（浅色底） | `src/assets/brand/logo-login@2x.png` | 无（登录页未接品牌） | P0 |
| W6 | 后台侧边栏品牌区 | 展开 120×32 横版；折叠 32×32 图形标 | 需要 | `src/assets/brand/sidebar-logo.png`、`sidebar-mark.png` | 无 | P0 |
| W7 | PWA `icon-192/512` + `maskable-512` | 192×192、512×512；maskable 留 80% 安全圆 | 需要 | `public/` + `manifest.webmanifest` | 无（H5 转 PWA 时补） | P2 |
| W8 | 后台空态 / 403 / 404 插画 | 宽 240–320px，SVG 优先 | 需要 | `src/assets/illustrations/` | 无 | P1 |

### 8.2 微信小程序（xfdj-user）

| # | 资产 | 规格 | 透明 | 落位 / 载体 | 现状 | 优先级 |
|---|---|---|---|---|---|---|
| M1 | 小程序头像 | 144×144（建议 256×256），≤2MB，平台自动圆裁 | 不透明即可 | 微信公众平台后台，不进代码 | 无（可用 `icon-symbol-color`，但圆裁后图形偏小） | P0 |
| M2 | 转发分享图 | 5:4，建议 800×640（≤200KB） | 不需要 | `src/static/share/share-5x4.png`，`onShareAppMessage.imageUrl` | 无 | P1 |
| M3 | TabBar 图标（原生方案） | 81×81 PNG（按 2x 出 162×162），选中态另出 | 需要 | `src/static/tabbar/{home,order,msg,me}{,-active}.png` | 现有 7 张为 unibest 示例图，且 tab 结构与 09 §1.2 不一致 | P0 |
| M4 | TabBar 图标（自定义方案，当前 `custom:true`） | 48×48 PNG 或 iconfont 字 | 需要 | `src/static/tabbar/` 或 `src/style/iconfont.css` | 同上 | P0 |
| M5 | 启动/加载页品牌图 | 750×1624，图形标居中（或纯色 + 图形标） | 需要 | `src/static/launch/` | 无 | P1 |
| M6 | 客服会话头像 / 订阅消息头像 | 按公众平台规格（≥144×144） | 不透明 | 后台配置 | 无 | P2 |
| M7 | 小程序码 / 海报模板 | 750×1334 | — | 服务端生成（37 行 842 M1 选做 P1） | 无 | P2 |

### 8.3 App 安装包（xfdj-user / xfdj-therapist · uni-app App-Plus）

| # | 资产 | 规格 | 说明 | 现状 | 优先级 |
|---|---|---|---|---|---|
| A1 | iOS `appstore` | 1024×1024 PNG，**满版、直角、无 Alpha** | 当前 `旧版图标/app-icon.png` 有 50% 白边且预切圆角，须重出 | 仅 1 张不符合规格的源 | P0 |
| A2 | iOS iPhone 图标 8 档 | 120×120、180×180、40×40、60×60、58×58、87×87、80×80、120×120 | `manifest.json` 已列 8 键，缺真实图 | 目录里是 unibest 图 | P0 |
| A3 | iOS iPad 图标 8 档 | 76×76、152×152、167×167、20×20、40×40、29×29、58×58、40×40、80×80 | 同上 | 同上 | P1（iPad 不主推） |
| A4 | Android 密度图标 5 档 | **48×48（mdpi）**、72×72、96×96、144×144、192×192 | `manifest.json` 的 `icons.android` **只配了 4 档，缺 mdpi 48**，低密度机型会用默认图 | 目录 17 张均为 unibest | P0 |
| A5 | Android 自适应图标（可选但推荐） | 前景层 432×432（108dp 画板，内容落 66dp 安全区）+ 背景层纯 `#27C475` | Android 8+ 会裁成各种形状，现单层图被裁会切到心形 | 无 | P1 |
| A6 | Android 通知栏小图标 | 24dp（72×72 / 96×96）**纯白单色、透明底** | 5.0+ 强制单色，彩色图会变成白方块 | 无 | P1 |
| A7 | 应用商店主图 | Google Play 512×512；国内商店 216×216 或 512×512（华为/小米/OPPO/vivo/应用宝） | 与 A1 可共用源，但需另存不透明 PNG | 无 | P1 |
| A8 | 启动图 Splash | iOS 1125×2436 / 1242×2688 等；Android 12+ 用 `windowSplashScreen`（图标 + 背景色）；`manifest.json` 的 `splashscreen` 已开启但**没有任何图** | 冷启动会是系统白屏 | 无 | P0 |
| A9 | 鸿蒙图标 | 216×216（或 1024×1024 供打包工具裁切） | `app-harmony`、`mp-harmony` 的 `distribute` 均为空 | 无 | P2 |

汇总：**iOS 16 个尺寸 + Android 5 个密度 + 1 张商店图 + 1 个通知图标 + 1 套启动图，当前一张都没有按品牌出**。目录里那 17 张是 unibest 模板产物。

### 8.4 PC 后台共用（merchant / admin）

除 8.1 的 W1/W5/W6 外，还缺：

| # | 资产 | 规格 | 现状 |
|---|---|---|---|
| P1 | 浏览器 `theme-color` | `#27C475` | 未配（移动端 Safari 地址栏仍为默认色） |
| P2 | 表格/列表空态插画 | 200×160，SVG 优先 | 无，`el-table` 空态用默认文案 |
| P3 | 数据看板 KPI 卡图标 | 20×20 线性、`currentColor` | 无（40 §工作台 6 KPI 带） |

### 8.5 内容与运营类图片（四端共用）

| # | 资产 | 规格 | 依据 | 现状 |
|---|---|---|---|---|
| C1 | 用户默认头像 | 200×200 灰色剪影，圆形安全区 | 30 §9「平台统一灰色剪影」 | 有 `default-avatar.png`（560B，unibest 占位），需重出 |
| C2 | 技师默认头像 / 封面 | 头像 200×200；列表 80dp、详情 120dp | 09 §1.3 | 无 |
| C3 | 服务项目默认图 | 4:3，800×600 | 36 首页金刚区/项目卡 | 无 |
| C4 | 空状态插画 5 张 | 240×240：无技师、无订单、无消息、无地址、网络错误 | 09 §9「空状态插画 + 引导按钮」 | 无 |
| C5 | 等级 / 徽标 | 新人灰 / 资深蓝 / 专家紫 / 金牌金 4 枚，48×48 | 09 §1.2 | 无 |
| C6 | 地图 marker | 技师位置、用户位置 2 枚，32×40 | 37 实时追踪 | 无 |
| C7 | 分享海报模板 | 750×1334 | 37 行 842（M1 选做 P1） | 无 |
| C8 | 首页 Banner 占位 | 750×320 | 36 / 35 `HOMEPAGE` JSON | 无 |

### 8.6 矢量源与可编辑稿（全缺）

| # | 资产 | 用途 | 现状 |
|---|---|---|---|
| V1 | `logo-master.svg` | 母版矢量，界面缩放、印刷前置 | 无（全库唯一 SVG 是前端 unibest 的 `logo.svg`） |
| V2 | `icon-symbol.svg` | 图形标矢量，派生所有小尺寸 | 无 |
| V3 | `lockup-h.svg` / `lockup-v.svg` | 组合标矢量 | 无 |
| V4 | `app-icon.svg`（1080 画板，内容占 84% 安全区） | 一次性导出 iOS/Android 全部尺寸 | 无 |
| V5 | TabBar 图标 SVG 集 | 24 网格、2px 线性，选中/未选中各一套 | 无 |
| V6 | 空状态插画 SVG | C4 的可编辑源 | 无 |

没有矢量源，后面每加一个新分辨率都要从 JPEG 位图重采样，边缘会越来越脏——这是当前资产最该先补的一项。

### 8.7 不是图、但会导致"找不到图"的配置缺口

| # | 问题 | 位置 | 影响 |
|---|---|---|---|
| G1 | `manifest.json` 的 `name` 仍是 `unibest` | `frontend/xfdj-user/src/manifest.json`、`xfdj-therapist` 同 | App 名/小程序名/关于页标题都可能是模板名 |
| G2 | `pages.json` 的 `navigationBarTitleText: "unibest"`、`tabBar.selectedColor: "#018d71"` | `frontend/xfdj-*/src/pages.json` | 未选中/选中色与品牌 `#27C475` 不一致，TabBar 图标配色会按错色出 |
| G3 | `index.html` 标题 `%VITE_APP_TITLE%` 未注入 / `Vite App` | 四工程 `index.html` | 浏览器标签文字不是品牌名 |
| G4 | Tab 数量口径不一致：09 §1.2 写「4 Tab：首页、订单、消息、我的」，`pages.json` 是 3 个（首页/关于/我的），`tabbar/config.ts` 只有 2 个 | 见左 | **不知道要出几套图标**，需先定稿再出图 |
| G5 | 官网 `frontend/xfdj-website` 未建工程，但本 README §三 仍列官网触点 | 12 v6.27 | 官网那套 旧版小图标/og 图暂时无处安放 |

---

## 九、前端现状对照（可直接替换的清单）

| 路径 | 现状实测 | 应替换为 | 备注 |
|---|---|---|---|
| `frontend/xfdj-user/favicon.ico` | 256×256 单帧，U+B 模板图，14,575B | W1（16/32/48 三帧） | 与 therapist 同一文件（SHA256 `A2681D93…`） |
| `frontend/xfdj-therapist/favicon.ico` | 同上 | W1 | 同源 |
| `frontend/xfdj-admin/public/favicon.ico` | 32×32 单帧，create-vue 默认 Vite「V」标，4,286B | W1 | 与 merchant 同源（SHA256 `DB74AB0B…`） |
| `frontend/xfdj-merchant/public/favicon.ico` | 同上 | W1 | 同源 |
| `frontend/xfdj-{user,therapist}/src/static/app/icons/*.png` | 17 张，1024×1024 为 unibest 绿底 U+橙 B 图标 | A1–A4 全套品牌图，文件名保持不变即可覆盖 | `manifest.json` 路径已指向此处 |
| `frontend/xfdj-{user,therapist}/src/static/logo.svg` | unibest 红/绿 logo（1,654B） | V1/V2 派生 | 首页 `pages/index/index.vue` 直接引它 |
| `frontend/xfdj-{user,therapist}/src/static/tabbar/*.png` | 7 张：home/homeHL/personal/personalHL/example/exampleHL/scan | M3/M4 | `tabbar/config.ts` 引 home/personal 两对 |
| `frontend/xfdj-{user,therapist}/src/static/images/default-avatar.png` | 560B 占位 | C1 | 评价列表、未登录态会用 |

一句话：**四个工程的图标位已经接好了，接的是模板图**。所以补齐方式不是"重新接一遍代码"，而是按上表路径逐张替换 + 补 8.1/8.3 里没有的位。

---

## 十、规格与导出规范

### 10.1 命名

- 位图：`<触点>-<宽>x<高>[-<状态>].<扩展名>`，例 `app-icon-1024.png`、`tabbar-home-active-81.png`、`share-800x640.png`。
- 一律小写、短横线分隔，不出现中文、空格、版本号后缀（版本靠 git 管）。
- 目录按端分：`旧版小图标/`、`应用图标/苹果/`、`应用图标/安卓/`、`小程序/`、`电脑端/`、`内容位/`、`图形标/`（矢量）。

### 10.2 格式矩阵

| 用途 | 格式 | Alpha | 色彩 | 尺寸策略 |
|---|---|---|---|---|
| 浏览器标签 | ICO（内嵌 PNG 帧） | 要 | sRGB | 16/32/48 三帧打包；另出 16/32 PNG 备用 |
| iOS 图标 | PNG | **不要** | sRGB / Display P3 | 满版 1024，直角，系统自己切圆角 |
| Android 图标 | PNG | 要（自适应前景层） | sRGB | 48–192 五密度 + 432 前景/背景 |
| 小程序图标/头像 | PNG | 要（TabBar）；头像不透明 | sRGB | 81×81（TabBar）、144×144（头像） |
| 界面内 Logo | SVG 优先，退化 PNG@2x | 要 | sRGB | 显示尺寸 ×2 导出 |
| 分享图 / og:image | PNG 或 JPG（≤300KB） | 不要 | sRGB | 1200×630；小程序 800×640 |
| 插画 | SVG 优先 | 要 | sRGB | 240–320 宽 |

### 10.3 安全区与裁切

1. iOS 图标：内容铺满画布，四周不留白；**禁止预切圆角**。
2. Android 自适应：108dp 画板，内容落中央 66dp 圆内（约 61%），四边可被系统裁掉。
3. maskable PWA：图形落中央 80% 安全圆内。
4. 小程序头像：图形直径不超过画布 80%，平台圆裁后心形与屋顶不失真。
5. favicon：图形直径占 90%，四角透明；16px 档专用简化稿。
6. 界面内 Logo：净空 ≥ 图形圆半径 1/2（§四.2）。

### 10.4 颜色

只用三色：`#27C475`（图形圆底）、`#084B39`（字标/深色外壳）、`#FFFFFF`（负形/反白底）。功能色 `#FF7358` / `#FF6525` / `#27C475`（成功并入主绿同族）不进 Logo，也不出现在图标里（§一）。

### 10.5 导出命令（可直接复制）

> v1.2 起，本包内所有资产由 §十七 的 Python 脚本生成（本机未装 ImageMagick，`magick` 不可用）。下列命令保留为"装了 IM 的机器"上的等价路径，用于外部复现或一次性修补。

```bash
# 1) 修编码：把 JPEG 内容重存为真 PNG（去掉 EXIF）
magick icon-symbol-color.png -strip icon-symbol-color.fix.png

# 2) 裁留白：按内容包围盒裁切，四周留 0
magick icon-symbol-color.fix.png -trim +repage symbol-trim.png

# 3) 去白底（确定性，逐像素阈值，不用 multiply）
magick symbol-trim.png -alpha set -fuzz 6% -fill none -draw "matte 0,0 floodfill" symbol-alpha.png

# 4) 生成 App 满版 1024（薄荷绿底 + 居中负形，无 Alpha、无圆角）
magick symbol-alpha.png -resize 819x819 -background "#27C475" -gravity center -extent 1024x1024 -alpha off app-icon-1024.png

# 5) 生成多尺寸 ICO（16/32/48 三帧）
magick favicon-48.png -define icon:auto-resize=48,32,16 favicon.ico
```

> 去底那一步务必按 §6.1 的验边流程走（外轮廓、字腔、内部孔洞、负形、白边/色边、误删/残底），验不过就不许入库。

### 10.6 入库前质检清单（8 条，逐条打勾）

- [ ] 文件头与扩展名一致（`png` 必须是 `89 50 4E 47`）
- [ ] Alpha 是否符合 10.2 矩阵（该透明的透明、该不透明的不能带 Alpha）
- [ ] 内容是否铺满（App 图标留白 ≤8%；favicon 四角透明）
- [ ] 16px / 24px / 48px 三档缩放后仍能认出心形 + 屋顶
- [ ] 浅色底、深色底、品牌绿底三种背景各验一次边
- [ ] 无白边、无色边、无残底、无 JPEG 压缩噪点
- [ ] 尺寸与文件名符合 10.1 / 前端引用路径一致
- [ ] 同源检查：与母版图形轮廓逐像素叠加偏差 ≤1px

---

## 十一、优先级与施工顺序

| 阶段 | 资产 | 为什么排这里 |
|---|---|---|
| 第 1 批（P0，1 天内可完成，全部依赖现有母版） | 修 11 份 JPEG 编码 → 裁留白/去底 → 出 `favicon.ico` ×4 工程、App 满版 1024 + iPhone 8 档 + Android 5 档（补 mdpi）、小程序头像 144、TabBar 图标（待 G4 定稿）、默认头像 C1、后台登录 + 侧栏 logo | 不做这些，浏览器标签、桌面图标、小程序头像全是模板图/白块 |
| 第 2 批（P1） | `apple-touch-icon` 180、og:image 1200×630、小程序分享 5:4、启动图（iOS/Android）、空状态 5 张、Android 通知小图标 | 体验可见，缺了不致命 |
| 第 3 批（P2 / M2） | PWA 192/512/maskable、商店主图 512/216、鸿蒙、海报模板、地图 marker、等级徽标、PC 空态插画 | 上线审核或 M2 才需要 |
| 贯穿 | V1–V6 矢量源 | 越早做，后面每新增一个尺寸越省事 |

---

## 十二、需要拍板的三件事（2026-11-14 已全部拍板）

| 问题 | 拍板结论 | 落地情况 |
|---|---|---|
| 1. Tab 到底几个 | 「尽量都设计，用不上也预留」→ 按**最大集合**出 | 首页 / 订单 / 消息 / 我的 / 关于 五套 ×2 态，共 10 张（81×81 PNG + 162 视图 SVG）。09 §1.2 的 4 Tab 直接取前四套；`pages.json` 现用的 3 Tab 取「首页 / 关于 / 我的」 |
| 2. 透明底怎么解决 | 「透明底可以多设计几套，让用户自己选」→ 一次给 5 套 | §十五 有 5 套变体与选型速查表；三色底对照图 `预览质检/qa-3bg.png` |
| 3. 官网是否纳入 M1 | **纳入 M1** | 官网所需 favicon / apple-touch / og / PWA / 字标全部按 M1 交付，见 §十六；`frontend/xfdj-website` 工程仍未创建（只出资产，不建工程） |

---

## 十三、变更记录

| 版本 | 日期 | 变更 |
|---|---|---|
| v1.0 | 2026-11-13 | 初版：母版、变体、触点映射、使用规则、禁止项、待办 |
| **v1.1** | **2026-11-14** | **实测核验与缺口清单入册**：① §二 头部与状态列按实测回写（14 份位图中 11 份为 JPEG 编码、全部无 Alpha）；② 新增 §七 实测核验（编码 / 留白 / 16px 可辨性 / 与原自述差异）；③ 新增 §八 缺口清单（Web 8 项、小程序 7 项、App 9 项、PC 3 项、内容 8 项、矢量 6 项、配置 5 项，含优先级）；④ 新增 §九 前端现状对照（四工程 favicon / 17 张 App 图标 / tabbar / logo.svg 均为 unibest 模板，路径可直接替换）；⑤ 新增 §十 规格与导出规范（命名、格式矩阵、安全区、导出命令、8 条质检）；⑥ 新增 §十一 三批施工顺序与 §十二 三项待拍板。作者：AI 实测 |
| **v1.2** | **2026-11-14** | **全触点资产落地（149 件）**：① 按母版重建图形标，产出 5 套透明底变体 + 2 个 2048 主图 + 圆角图标 3 档；② 出齐 iOS 13 档 / Android 5 密度 + 自适应 2 层 / 商店 5 档 / 鸿蒙 216 / 通知栏 5 档 / 启动图 4 档；③ Web 出 `favicon.ico`（16·24·32·48·64 五帧）+ PNG 8 档 + apple-touch + PWA 3 档 + og 2 张；④ 小程序头像 4 张 + 分享图 1 张；⑤ PC 字标 6 档 + 图形标 6 档；⑥ TabBar 五套 ×2 态；⑦ 内容位：默认头像 3 档、空态 6 张、等级徽标 4 枚、地图 marker 4 张；⑧ 矢量源 29 份（`矢量源/`）；⑨ §十二 三项拍板结论入表、§十五 变体选型、§十六 官网 M1、§十七 脚本与复现、§十八 遗留项。 |
| **v1.3** | **2026-11-14** | **前端接线与高级感配色**：① 四工程图标位全部替换为品牌图（favicon 4 份、App 图标 17×2、TabBar 各 10、logo/logo-mark、默认头像、apple-touch、后台 brand 目录 16 份）；② TabBar 选中色定为 `#0C6B50`、未选中 `#8A8A8A`，`tabbar/config.ts` 由 unocss 图标切到 image 图标；③ 标题与 `manifest.json` 名称改「心飞到家」；④ 新增等级徽标阶梯版与全金版（12 枚 PNG + 12 份 SVG），金色渐变只用于 UI 内容层；⑤ `uni build` H5 通过，产物与观感核验完成；⑥ 新增 §十九 接线记录。资产总数 149 → 165。 |
| **v1.4** | **2026-11-14** | **仓库头图与全量入库**：① 新增 `网页/logo-banner-1200x400.png`（深墨绿 `#084B39` 底 + 白组合标居中，`build_readme_hero.py` 生成），替换根 `README.md` 头部旧图 `docs/logo/组合标/lockup-horizontal.png`（该图为 JPEG 伪 png、带白底、内容仅占画布 80%×29%）；② 根 README 的品牌资产区从"旧 14 份原始档案"改为新资产展示（主视觉/母版、组合标、5 套透明变体、App 与 favicon、物料示意），并把透明叠放规则写进使用规则；③ 全量入库：`docs/logo/` 166 件 + `frontend/` 四工程 126 件，提交 `f3fb5e8`，文档订正提交 `ef01ef8`、`f981eb3`。 |
| **v1.5** | **2026-11-14** | **目录中文化 + README 配图独立成目录**：① 14 个资产子目录全部改中文名（`symbol→图形标`、`app→应用图标`、`web→网页`、`wechat→小程序`、`pc→电脑端`、`tabbar→标签栏`、`content→内容位`、`svg→矢量源`、`lockup→组合标`、`master→原始母版`、`icon→旧版图标`、`favicon→旧版小图标`、`merchandise→实物物料`、`preview→预览质检`；二级 `ios/android/adaptive/store/splash/notification→苹果/安卓/自适应/商店/启动图/通知栏`）；② `git mv` 改名保留历史，18 个脚本与两份 README 的路径引用同步改完，`manifest.py` 与预览脚本冒烟通过；③ 新增 `README配图/`（20 张展示副本，按展示宽度 2× 输出，由 `build_readme_images.py` 从各目录取源生成），根 README 全部图片改指此处；④ 详见 §二十。 |
| **v1.6** | **2026-11-14** | **根 README 版面重做**：① 品牌资产区 6 个展示组改用 HTML 表格（`<td align="center">` + `<sub>` 图注），图片居中、文件名与用途分两行写；② 新增三张色卡 PNG 替代 `bgcolor` 色块（渲染端对 `bgcolor`/`style` 不一致），新增四张「（深底）」预览解决白色系资产在白底页面不可见的问题；③ 正文口语化重写，压掉套话与破折号堆砌，`README配图/` 由 20 张增至 27 张；④ §二十.2 同步口径。 |
| **v1.7** | **2026-11-14** | **品牌盘底绿对齐东郊真机主绿（09 v1.15 · 05 v3.51）**：① 图形圆底 MINT `#2BD79B`→`#27C475`（RGB 39,196,117，真机首屏实测），生成脚本常量（build_assets/build_ui/build_extras/build_compose/build_notify/build_readme_hero/build_readme_images/svg_ui/trace_all/trace_svg/preview_qa/preview_qa2）与 13 份矢量源 SVG 同步；② 全量重跑构建链重出 160 件交付位图，抽验主绿像素全部为新值、旧绿清零；③ 顺带修复 v1.5 目录中文化遗留：脚本二级目录 `ios/android/adaptive/store/splash/notification` 未改中文导致重跑写盘失败，已对齐 `苹果/安卓/自适应/商店/启动图/通知栏`；④ 补齐脚本漏出的图形标 1024 五变体与 rounded 三档派生；⑤ 字标深墨绿 `#084B39`、TabBar 选中态 `#0C6B50` 按 09 保留不变；功能色口径同步 09 v1.15（价格 `#FF7358` / 折扣 `#FF6525` / 成功并入主绿同族）。 |

---

## 十四、v1.2 交付清单（166 件，全部可落位）

> §八那本"缺什么"的台账，到这里已经从"待补"变成"已有"。本节按分组给出文件、用途与 Alpha 口径；逐文件的像素、色彩模式、是否带 Alpha、体积，见 `预览质检/manifest.txt`（由 `manifest.py` 自动生成，随时可重跑）。

### 14.1 分组总览

| 分组 | 件数 | 内容 | Alpha 口径 |
|---|---|---|---|
| `图形标/` | 13 | 5 个 2048 主图（盘薄荷/盘白/负形薄荷/负形白/满版方）+ 5 套透明变体（1024）+ 圆角图标 3 档 | 除满版方外全部透明 |
| `应用图标/` | 34 | iOS 13 档、Android 5 密度、自适应 2 层、商店 5 档、启动图 4 档、通知栏 5 档 | iOS/商店/启动图**无** Alpha；Android/通知**有** |
| `网页/` | 22 | `favicon.ico`（5 帧）、favicon PNG 8 档、apple-touch、PWA 3 档、og 2 张、字标 6 档、README 横幅 1 张 | favicon 有；touch/og/PWA/横幅无 |
| `小程序/` | 5 | 头像 4 张（透明/不透明各 2 档）、分享图 1 张 | 头像两种都给，分享图不透明 |
| `电脑端/` | 12 | 字标深/浅各 3 档、图形标薄荷/白各 3 档 | 全部透明 |
| `标签栏/` | 10 | 首页/订单/消息/我的/关于 ×2 态，81×81 | 透明 |
| `内容位/` | 25 | 默认头像 3 档、空态 6 张、等级徽标 12 枚（标准 4 + 阶梯 4 + 全金 4）、地图 marker 4 张 | 透明 |
| `矢量源/` | 37 | 图形标 3、字标 2、组合标 2、TabBar 10、徽标 12、marker 2、空态 6 | 矢量（fill 自带） |
| `组合标/` | 8 | 整条字标 3 色型 + 纯字标 3 色型 + 2 份历史位图 | 前 6 份透明 |

### 14.2 图形标 `图形标/`

| 文件 | 尺寸 | 说明 |
|---|---|---|
| `master-disc_mint-2048.png` | 2048 | 薄荷盘 + 白色负形（透明底），所有小尺寸的母本 |
| `master-disc_white-2048.png` | 2048 | 白盘 + 薄荷负形（透明底） |
| `master-glyph_mint-2048.png` / `master-glyph_white-2048.png` | 2048 | 无盘，纯负形（薄荷 / 白） |
| `master-flat-2048.png` | 2048 | 满版薄荷方 + 白盘 + 薄荷负形（不透明） |
| `symbol-alpha-disc-mint-1024.png` | 1024 | §十五 变体 1 |
| `symbol-alpha-disc-white-1024.png` | 1024 | §十五 变体 2 |
| `symbol-alpha-glyph-mint-1024.png` | 1024 | §十五 变体 3 |
| `symbol-alpha-glyph-white-1024.png` | 1024 | §十五 变体 4 |
| `symbol-flat-square-mint-1024.png` | 1024 | §十五 变体 5 |
| `app-icon-rounded-1024/512/216.png` | 1024 / 512 / 216 | 圆角 22.5% + 白盘 78% 居中，四角透明 |

重建口径：圆盘用几何圆弧按覆盖率抗锯齿（**不吃**母版那圈 JPEG 模糊边），负形按"离白距离 / (离白 + 离薄荷)"求覆盖率、盘边 6px 内不计负形。负形最大半径 408.8px、盘半径 433px，安全余量 24.2px——所以无论裁成圆、圆角方还是方形，心形与屋顶弧都不会被切。

### 14.3 App 安装包 `应用图标/`

| 子目录 | 文件 | 用途 |
|---|---|---|
| `ios/` | `app-icon-{1024,180,167,152,120,87,80,76,60,58,40,29,20}.png` | iPhone + iPad 全套；**满版直角、无 Alpha**，系统自己切圆角 |
| `android/` | `app-icon-{192,144,96,72,48}.png` | 传统密度图标（**48 已补上**），圆角方 + 透明四角 |
| `adaptive/` | `app-icon-foreground-432.png` + `app-icon-background-432.png` | Android 8+ 自适应：前景白盘（占 62%）+ 背景纯 `#27C475` |
| `store/` | `app-icon-store-{1024,512,216,180,144}.png` | Google Play 512、国内商店 216、鸿蒙 216 |
| `splash/` | `splash-{1080x1920,750x1334,1242x2688,1536x2048}.png` | 薄荷底 + 白盘 + 深墨绿字标，冷启动不再白屏 |
| `notification/` | `notification-{mdpi-24,hdpi-36,xhdpi-48,xxhdpi-72,xxxhdpi-96}.png` | 纯白单色 + 透明底，图形占 84% 留系统裁切余量 |

### 14.4 Web 与官网 `网页/`

| 文件 | 尺寸 | 落位 |
|---|---|---|
| `favicon.ico` | 16/24/32/48/64 五帧 | 四工程根目录 / `public/` |
| `favicon-{256,128,96,64,48,32,24,16}.png` | 对应 | `<link rel="旧版图标">` 备用、manifest |
| `apple-touch-icon-180.png` | 180 | 不透明、不预切圆角 |
| `pwa-192.png` / `pwa-512.png` / `pwa-maskable-512.png` | 192 / 512 | `any` 用满版；`maskable` 图形缩到 62% 落安全圆 |
| `og-1200x630.png` | 1200×630 | 微信/微博/LinkedIn 分享卡 |
| `og-square-1080.png` | 1080×1080 | 朋友圈方图、小红书 |
| `logo-horizontal-{color,white}-{560,280,140}.png` | 560 / 280 / 140 宽 | 官网导航（白底用 color、深色区用 white） |
| `logo-banner-1200x400.png` | 1200×400 | 深墨绿底 + 白组合标：仓库 `README.md` 头图、官网 hero、对外介绍页页眉；饱和度与三色体系一致，浅/深主题下都不糊 |

16 / 24 / 32 三档走"光学小尺寸"通道：在目标分辨率直接算覆盖率，并把负形对比度提一档，避免细线糊成一团（对比图 `预览质检/qa-small.png`）。

### 14.5 小程序 `小程序/`

| 文件 | 尺寸 | 用途 |
|---|---|---|
| `avatar-256.png` / `avatar-144.png` | 256 / 144 | 公众平台头像（透明盘） |
| `avatar-256-opaque.png` / `avatar-144-opaque.png` | 256 / 144 | 同上，平台要求不透明时用 |
| `share-800x640.png` | 800×640 | `onShareAppMessage.imageUrl`（5:4） |

### 14.6 PC 后台 `电脑端/`

| 文件 | 尺寸 | 落位 |
|---|---|---|
| `logo-horizontal-light-{480,240,120}.png` | 480 / 240 / 120 宽 | 浅色侧栏、登录卡片（彩色字标） |
| `logo-horizontal-deep-{480,240,120}.png` | 同上 | 深墨绿侧栏（反白字标） |
| `logo-mark-{mint,white}-{64,40,32}.png` | 64 / 40 / 32 | 侧栏折叠态、浏览器内标签 |

### 14.7 TabBar `标签栏/`

`tab-{home,order,message,profile,about}{,-active}.png`，81×81。未选中 `#8A8A8A`、选中 `#0C6B50`（已按 2026-11-14 拍板落地，前端 `tabbar/config.ts` 的 `color`/`selectedColor` 同步为此值）。选 `#0C6B50` 而非 `#1CAC7C` 的原因：`#1CAC7C` 压在 `#27C475` 上只有 2.1:1，细线图标会糊；`#0C6B50` 在品牌绿上 3.0:1、在白底上 6.8:1，且与字标 `#084B39` 同一色系。

### 14.8 内容与运营位 `内容位/`

| 文件 | 尺寸 | 对应 |
|---|---|---|
| `default-avatar-{200,120,80}.png` | 200 / 120 / 80 | C1 用户默认头像（30 §9 灰色剪影）；120/80 覆盖 09 §1.3 的 80dp / 120dp |
| `empty-{order,address,message,search,network,generic}.png` | 600×400 | C4 空态插画（09 §9） |
| `level-badge-{1,2,3,4}.png` | 96×96 | C5 等级徽标标准版：薄荷单色，星数=等级，48×48 直接降采样 |
| `level-badge-tier-{1,2,3,4}.png` | 96×96 | 阶梯版：灰 `#9AA0A6` → 薄荷 `#27C475` → 深墨绿 `#084B39` → 金（`#F2D27A`→`#B8860B` 竖向渐变）。越高级越沉，颜色本身承担"等级"信息 |
| `level-badge-gold-{1,2,3,4}.png` | 96×96 | 全金版：统一土豪金渐变，用于金牌技师、年度荣誉、付费会员等"要贵气"的场合 |
| `marker-{default,active}-{64,32}.png` | 64×80 / 32×40 | C6 地图 marker（技师 / 选中） |

> 金三件套的口径：金只作**内容层的高级感**，不进 Logo、不进 TabBar、不做正文强调（§一 三色制仍成立）。渐变只用于徽标这类 UI 内容，属 §五"禁止给 Logo 叠加渐变"的例外，已在 §十八-4 记录原因。

### 14.9 矢量源 `矢量源/`

| 文件 | 用途 |
|---|---|
| `icon-symbol.svg` / `icon-symbol-glyph.svg` / `icon-symbol-glyph-white.svg` | 图形标（盘+负形 / 纯负形薄荷 / 纯负形白） |
| `wordmark.svg` / `wordmark-white.svg` | 独立字标，深墨绿 / 白 |
| `lockup-horizontal.svg` / `lockup-horizontal-white.svg` | 组合标（圆盘负形用 mask 挖空，不是画一块白） |
| `tab-{home,order,message,profile,about}{,-active}.svg` | TabBar 矢量（162 视图，直接缩放到任意尺寸） |
| `level-badge{,-tier,-gold}-{1..4}.svg` / `marker-{default,active}.svg` | 徽标（标准/阶梯/全金）与 marker 矢量，金版用 linearGradient |
| `empty-{order,address,message,search,network,generic}.svg` | 空态插画矢量 |

图形标与字标是"轮廓追踪 + RDP 简化"得到的真路径（不是嵌位图），生成后用 Chrome 无头截图逐份回验，与 PNG 版同形；节点数量：图形标 2 条轮廓 / 314 点，字标 11 条轮廓 / 474 点。

### 14.10 §八 缺口逐条对账

| 缺口 | 状态 | 对应文件 / 说明 |
|---|---|---|
| W1 `favicon.ico` ×4 工程 | ✅ | `网页/favicon.ico`（5 帧），四工程同名文件直接覆盖 |
| W2 `favicon-16/32.png` | ✅ | `网页/favicon-16.png`、`-32.png`（另有 24/48/64/96/128/256） |
| W3 `apple-touch-icon` | ✅ | `网页/apple-touch-icon-180.png` |
| W4 `og:image` | ✅ | `网页/og-1200x630.png`、`网页/og-square-1080.png` |
| W5 登录页 Logo | ✅ | `电脑端/logo-horizontal-light-{240,480}.png` |
| W6 侧栏品牌区 | ✅ | 展开 `电脑端/logo-horizontal-*-{120,240}.png`；折叠 `电脑端/logo-mark-*-{32,40}.png` |
| W7 PWA 192/512/maskable | ✅ | `网页/pwa-192.png`、`网页/pwa-512.png`、`网页/pwa-maskable-512.png` |
| W8 后台空态 / 403 / 404 插画 | ⚠ 部分 | 复用 `内容位/empty-*.png`（600×400）与同名 SVG；PC 专用的 240×320 竖版未单独出，需裁切或后续补 |
| M1 小程序头像 | ✅ | `小程序/avatar-{256,144}{,-opaque}.png` |
| M2 转发分享图 5:4 | ✅ | `小程序/share-800x640.png` |
| M3 TabBar 原生方案 | ✅ | `标签栏/tab-*.png`（81×81，含选中态） |
| M4 TabBar 自定义方案 | ✅ | 同图 + `矢量源/tab-*.svg`，48×48 由前端按 `customTabbarList` 缩放 |
| M5 启动/加载页品牌图 | ✅ | `应用图标/启动图/splash-{750x1334,1080x1920,…}.png`（750×1624 可由 750×1334 居中裁） |
| M6 客服会话头像 | ✅ | 复用 `小程序/avatar-256-opaque.png` |
| M7 小程序码 / 海报模板 | ⛔ 不出 | 由服务端按用户维度生成，属动态产物，不进本包 |
| A1 iOS appstore 1024 | ✅ | `应用图标/苹果/app-icon-1024.png` |
| A2 iOS iPhone 8 档 | ✅ | `应用图标/苹果/` 13 档覆盖全部 16 键 |
| A3 iOS iPad 档 | ✅ | 同上（76/152/167/20/29/40/58/80 全含） |
| A4 Android 5 密度（含 mdpi 48） | ✅ | `应用图标/安卓/app-icon-{48,72,96,144,192}.png` |
| A5 Android 自适应 | ✅ | `应用图标/自适应/` 前景 + 背景 |
| A6 通知栏小图标 | ✅ | `应用图标/通知栏/*-{24,36,48,72,96}.png` |
| A7 商店主图 512 / 216 | ✅ | `应用图标/商店/app-icon-store-{512,216}.png`（另出 1024/180/144） |
| A8 启动图 | ✅ | `应用图标/启动图/` 4 档 |
| A9 鸿蒙 216 | ✅ | `应用图标/商店/app-icon-store-216.png` |
| P1 `theme-color` | ⛔ 非图 | 前端 `<meta name="theme-color" content="#27C475">`，见 §十六 片段 |
| P2 表格空态插画 200×160 | ⚠ 部分 | 复用 `内容位/empty-generic`，未出 PC 专用比例 |
| P3 KPI 卡图标 20×20 | ⛔ 未出 | 属功能图标集（40 工作台 6 卡），不在品牌包内，建议并入 wot-ui 图标库统一出 |
| C1 用户默认头像 | ✅ | `内容位/default-avatar-200.png`（+120/80） |
| C2 技师默认头像 | ✅ | 同 C1，前端按 80dp / 120dp 取两档 |
| C3 服务项目默认图 800×600 | ⛔ 未出 | 4:3 服务卡占位需运营选图或设计出图，本包不臆造业务图 |
| C4 空态插画 5 张 | ✅ | `内容位/empty-*` 出了 6 张（多一张 `empty-search`） |
| C5 等级徽标 4 枚 | ✅ | `内容位/level-badge-{1..4}.png` 96×96 标准版；另补 `level-badge-tier-{1..4}`（灰→薄荷→深绿→金）与 `level-badge-gold-{1..4}`（全金）两套高级感变体，见 §十四.8 |
| C6 地图 marker 2 枚 | ✅ | `内容位/marker-{default,active}-{64,32}.png` |
| C7 分享海报模板 750×1334 | ⛔ 未出 | 海报含动态二维码/价格，属服务端合成模板，需另立设计任务 |
| C8 首页 Banner 占位 750×320 | ⛔ 未出 | 运营位图由内容侧出，品牌包只提供 Logo 层 |
| V1 `logo-master.svg` | ✅ | `矢量源/lockup-horizontal.svg`（组合标）+ `矢量源/icon-symbol.svg` + `矢量源/wordmark.svg`，三者拼起来即母版矢量 |
| V2 `icon-symbol.svg` | ✅ | `矢量源/icon-symbol.svg` |
| V3 `lockup-h.svg` / `lockup-v.svg` | ⚠ 部分 | 横版已出；竖版（图形在上、字标在下）需按 `lockup-vertical.png` 重排，本轮未出 |
| V4 `app-icon.svg` | ✅ 等效 | 由 `矢量源/icon-symbol.svg` + 满版方底色构成，导出脚本见 §十七 |
| V5 TabBar SVG 集 | ✅ | `矢量源/tab-*.svg` 10 份 |
| V6 空态插画 SVG | ✅ | `矢量源/empty-*.svg` 6 份 |
| G1 `manifest.json` 名仍是 unibest | ⛔ 前端改配置 | 不属图像资产 |
| G2 `selectedColor #018d71` | ⛔ 前端改配置 | 建议改 `#27C475` 或加深色，见 §十四.7 提醒 |
| G3 `index.html` 标题未注入 | ⛔ 前端改配置 | 品牌名 `心飞到家` |
| G4 Tab 数量口径 | ✅ 已解 | 按最大集合出 5 套，取用哪几套由前端定，见 §十二 |
| G5 官网工程未建 | ✅ 已解 | 官网纳入 M1，资产已备（§十六），工程仍待创建 |

---

## 十五、透明底 5 套变体：怎么选

五种构成，不是五个色号——差异在"盘与负形的明暗职责"，用错会直接导致图形消失。

| # | 变体 | 文件（1024） | 构成 | 适合 | 不要用 |
|---|---|---|---|---|---|
| 1 | 薄荷盘 · 白负形 | `图形标/symbol-alpha-disc-mint-1024.png` | 薄荷实心圆 + 白心/白屋顶 | 浅色底、深色底、薄荷底以外的任意底；浏览器标签栏、App 内页、小程序头像透明版 | 品牌绿 `#27C475` 底（盘与底同色，只剩白色负形） |
| 2 | 白盘 · 薄荷负形 | `图形标/symbol-alpha-disc-white-1024.png` | 白实心圆 + 薄荷心/薄荷屋顶 | 深墨绿侧栏、品牌绿底、深灰底、照片上 | 纯白底（盘消失，只剩薄荷图形） |
| 3 | 纯薄荷负形 | `图形标/symbol-alpha-glyph-mint-1024.png` | 无盘，只有古今形本体 | 白 / 米 / 浅灰底的页眉、水印、印刷单色 | 薄荷 / 绿 / 深色底 |
| 4 | 纯白负形 | `图形标/symbol-alpha-glyph-white-1024.png` | 无盘，白色本体 | 深墨绿、黑、深蓝、深色照片上的浮标 | 浅色底 |
| 5 | 满版方 | `图形标/symbol-flat-square-mint-1024.png` | 薄荷满版 + 白盘 + 薄荷负形 | iOS、应用商店、旧版 Android、微信头像不透明位 | 需要透明叠放的位置 |

**选型速查**

| 场景 | 用哪套 | 理由 |
|---|---|---|
| 浏览器标签（浅色标签栏） | 1 + 16/24/32 光学稿 | 有盘才有边界，浅底上不飘 |
| 浏览器标签（深色标签栏） | 2 | 白盘在深底上做"灯"，图形仍是薄荷 |
| iOS / 商店 / 鸿蒙 | 5 | 必须满版、不透明、直角 |
| Android 8+ 自适应 | 前景 2 + 背景纯 `#27C475` | 系统按形状裁切，前景只留盘 |
| Android 传统图标 | `app-icon-rounded-*`（由 2 派生） | 圆角方自带"App 壳" |
| 小程序头像 | 5（或 1，平台圆裁） | 微信会圆裁，满版更稳 |
| PC 深墨绿侧栏 | 2 / 深色字标版 | 白盘可读性最好 |
| PC 白侧栏、登录卡片 | 1 / 彩色字标 | 盘定边界，字标补语义 |
| 官网深色首屏 | 2 + `logo-horizontal-white` | 深底反白 |
| 官网白底导航 | 1 + `logo-horizontal-color` | 常规主用法 |
| 印刷单色 / 烫金 | 3 或 4（按底色互换） | 单色版只保留本体 |
| 深色通知栏 | `应用图标/通知栏/*` | 系统强制单色，只能用纯白 |

三底对照图：`预览质检/qa-3bg.png`（白 / `#084B39` / `#27C475`）。逐套看：盘边无白描边、无灰边、无心形内部杂色，才算过。

---

## 十六、官网纳入 M1：资产与落位

官网（`frontend/xfdj-website`，vite-ssg）工程尚未创建，本轮只出资产、不建工程。工程一旦初始化，按下表拷入即可：

| 资产 | 目标路径 | 引用方式 |
|---|---|---|
| `网页/favicon.ico` | `public/favicon.ico` | 默认 `<link rel="旧版图标" href="/favicon.ico">` |
| `网页/favicon-32.png`、`-16.png` | `public/` | `<link rel="旧版图标" sizes="32x32" type="image/png">` |
| `网页/apple-touch-icon-180.png` | `public/apple-touch-icon.png` | `<link rel="apple-touch-icon" href="/apple-touch-icon.png">` |
| `网页/og-1200x630.png` | `public/og-1200x630.png` | `og:image`（建议绝对地址） |
| `网页/og-square-1080.png` | `public/og-square-1080.png` | 朋友圈/小红书投放 |
| `网页/pwa-{192,512}.png`、`pwa-maskable-512.png` | `public/` | `manifest.webmanifest` |
| `网页/logo-horizontal-color-{560,280,140}.png` | `src/assets/brand/` | 白底导航 |
| `网页/logo-horizontal-white-{560,280,140}.png` | `src/assets/brand/` | 深色首屏 |
| `矢量源/lockup-horizontal.svg`、`矢量源/wordmark.svg`、`矢量源/icon-symbol.svg` | `src/assets/brand/` | 需要无损缩放时优先用 SVG |

`index.html` 头部建议（可直接粘）：

```html
<link rel="旧版图标" href="/favicon.ico" sizes="any">
<link rel="旧版图标" type="image/png" sizes="32x32" href="/favicon-32.png">
<link rel="旧版图标" type="image/png" sizes="16x16" href="/favicon-16.png">
<link rel="apple-touch-icon" sizes="180x180" href="/apple-touch-icon.png">
<meta name="theme-color" content="#27C475">
<meta property="og:image" content="https://<正式域名>/og-1200x630.png">
<meta property="og:image:width" content="1200">
<meta property="og:image:height" content="630">
<meta name="twitter:card" content="summary_large_image">
```

**文档口径要补一笔**：12 v6.27（第 51 批）已把未建的 `frontend/xfdj-website` 从结构图删除，与本次"官网纳入 M1"的拍板相反。按 12 的修订程序，需要在 12 的结构图恢复该工程并在 05 §7 记一条裁决（建议行文：`2026-11-14 官网纳入 M1：frontend/xfdj-website 恢复为 M1 范围，仅承担官网展示，不含交易与后台能力`）。这条不改，后面会有人在"12 说没有官网、11 说 M1 有官网"之间打架。

---

## 十七、生成脚本与复现

全部资产由脚本确定性生成，不靠手工导图，也不依赖 ImageMagick（本机未装）。

| 脚本 | 作用 | 产物 |
|---|---|---|
| `build_assets.py` | 母版重建：几何圆盘 + 负形重采样 → 5 个 2048 主图 → 各端图标 | `图形标/`、`应用图标/ios`、`应用图标/android`、`应用图标/adaptive`、`应用图标/store`、`网页/favicon*`、`网页/pwa*` |
| `build_extras.py` | 白底/黑底母版去底，拆出整条字标与纯字标 | `组合标/`、`电脑端/`、`网页/logo-horizontal-*`、`小程序/avatar-*` |
| `build_compose.py` | 版式合成：OG、方图、小程序分享、启动图 | `网页/og-*`、`小程序/share-*`、`应用图标/启动图/*` |
| `build_readme_hero.py` | 仓库头图：深墨绿底 + 白组合标 1200×400（另出 b/c 候选供比对） | `网页/logo-banner-1200x400.png`、`预览质检/readme-hero-{a,b,c}.png` |
| `build_readme_images.py` | 根 README 展示图：从各资产目录取源，按展示宽度 2× 输出到配图目录；另出三张色卡、四张白色系资产的深底预览 | `README配图/*.png`（27 张） |
| `build_ui.py` | 界面图标位绘制（线宽 6@162 统一） | `标签栏/`、`内容位/` |
| `build_notify.py` | 通知栏单色图标 | `应用图标/通知栏/*` |
| `trace_svg.py` | 轮廓追踪 + RDP 简化内核，出图形标与字标 SVG | `矢量源/icon-symbol*`、`矢量源/wordmark*` |
| `trace_all.py` | 组合标 SVG（负形用 mask 挖空）+ 空态 SVG | `矢量源/lockup-*`、`矢量源/empty-*` |
| `svg_ui.py` | 按绘制坐标直接写几何 SVG（比描位图干净） | `矢量源/tab-*`、`矢量源/level-badge-*`、`矢量源/marker-*` |
| `preview_qa.py` / `preview_qa2.py` | 三色底对照、极小尺寸放大、物料拼图 | `预览质检/qa-*.png` |
| `preview_badges.py` / `preview_tabbar_states.py` | 徽标三套（标准/阶梯/全金）与 TabBar 两态配色对照 | `预览质检/qa-badges.png`、`qa-tabbar-states.png` |
| `manifest.py` | 盘点全量文件（尺寸/模式/Alpha/体积） | `预览质检/manifest.txt` |
| `measure.py` | 母版几何测量（包围盒、中线色段） | 控制台输出 |

执行顺序（有依赖，别跳）：

```powershell
cd D:\MyCode\xfdj\docs\logo
python build_assets.py
python build_extras.py
python build_compose.py
python build_ui.py
python build_notify.py
python trace_svg.py
python trace_all.py
python svg_ui.py
python preview_qa.py; python preview_qa2.py; python preview_badges.py; python preview_tabbar_states.py
python manifest.py > preview\manifest.txt
```

依赖只有 Pillow（本机 13.0.0）。曾试 `potracer`/`numpy` 走贝塞尔追踪，2048 分辨率下单次追踪超过十分钟，已弃用——现用的轮廓追踪是纯 Python、按像素边界走，单份 1 秒内完成。

---

## 十八、还剩下的（需要人拍板或需要设计）

| # | 事项 | 状态 |
|---|---|---|
| 1 | 前端替换 | ✅ 已执行 2026-11-14，四工程图标位全部换成品牌图，明细与验证见 §十九 |
| 2 | 竖版组合标（V3 的后半） | ⛔ 未出：需要一个"图形在上、字标在下"的排版稿；现有 `组合标/lockup-vertical.png` 仍是 JPEG 位图，不直接可用 |
| 3 | TabBar 选中色 | ✅ 已定 `#0C6B50`（未选中 `#8A8A8A`），图标与 `selectedColor` 已同步 |
| 4 | 等级徽标配色 | ✅ 已定：标准版（薄荷单色）+ 阶梯版（灰→薄荷→深绿→金）+ 全金版，共 12 枚 + 12 份 SVG。金色只作内容层高级感，不进 Logo |
| 5 | PC 专用空态、KPI 图标、服务项目占位图、首页 Banner、分享海报模板 | ⛔ 仍缺（见 §十四.10 标 ⛔ 与 ⚠ 的几项）：属运营图 / 功能图标范畴，需内容侧或图标库配合，本包不臆造 |
| 6 | 字标矢量的人工复核 | ⚠ 建议：`矢量源/wordmark.svg` 已简化到 474 点，常规尺寸（≤560px 宽）无差异；上户外大牌或印刷前，建议在设计工具里按母版重描笔画收口 |
| 7 | 商标 | ⛔ 素材齐≠商标可用，上线前仍需检索与注册（§六.4 维持不变） |
| 8 | 官网工程 | ⛔ `frontend/xfdj-website` 仍未创建；资产与 meta 片段已备（§十六），建工程时一次性拷入 |

---

## 十九、前端接线记录（2026-11-14 已执行）

### 19.1 改了哪些文件

| 工程 | 文件 | 动作 |
|---|---|---|
| `xfdj-user` / `xfdj-therapist` | `favicon.ico` | 换成品牌 ICO（16·24·32·48·64 五帧） |
| 同上 | 根目录新增 `favicon-16.png` / `favicon-32.png` / `favicon-48.png` | 供 `<link rel="旧版图标">` 多尺寸声明 |
| 同上 | `src/static/app/icons/{20,29,40,58,60,76,80,87,120,152,167,180,1024}x*.png` | iOS 档（RGB 无 Alpha，满版直角） |
| 同上 | `src/static/app/icons/{48 未配置,72,96,144,192}.png` 中的 72/96/144/192 | Android 密度档（RGBA 圆角方、四角透明） |
| 同上 | `src/static/tabbar/{home,homeHL,personal,personalHL}.png` + 新增 `order/-HL`、`message/-HL`、`about/-HL` | 5 套图标就位（`order`/`message` 为 09 四 Tab 方案预留） |
| 同上 | `src/static/logo.svg` | 换成组合标矢量（1882×510，透明底） |
| 同上 | 新增 `src/static/logo-mark.svg` | 方形图形标（viewBox 1024，盘占满画布），首页 hero 用 |
| 同上 | 新增 `src/static/apple-touch-icon.png` | H5 的 `apple-touch-icon`（`static/app/` 会被 uni 构建忽略，必须放在 `static/` 根） |
| 同上 | 新增 `src/static/app/splash/*.png` | 750×1334 / 1080×1920 启动图入包（`manifest` 的 splash 配置待打包时接） |
| 同上 | `src/static/images/default-avatar.png` | 换成品牌灰剪影 200×200 |
| 同上 | `src/pages/index/index.vue` | 首页从 unibest 演示文案改为品牌首页（图形标 + 心飞到家 + 一句定位） |
| 同上 | `src/tabbar/config.ts` | `color` `#8A8A8A`、`selectedColor` `#0C6B50`；三个 tab 的 `iconType` 由 `unocss` 改为 `image`，指向 `home/personal/about` 的 PNG 对 |
| 同上 | `src/pages.config.ts`、`src/pages.json`、`src/manifest.json` | `navigationBarTitleText`、`tabBar` 配色、`name` 全部改为「心飞到家」 |
| 同上 | `env/.env` | `VITE_APP_TITLE` 由 `unibest` 改为 `心飞到家` |
| 同上 | `index.html` | 补 favicon 多尺寸、apple-touch、`theme-color #27C475` |
| `xfdj-admin` / `xfdj-merchant` | `public/favicon.ico` | 换成品牌 ICO |
| 同上 | `public/favicon-16/32/48.png`、`public/apple-touch-icon.png` | 新增 |
| 同上 | `index.html` | 标题改为「心飞到家 · 运营后台 / 商户后台」，补图标声明与 `theme-color` |
| 同上 | 新增 `src/assets/brand/`（16 份） | 字标 6 档、图形标 6 档、4 份 SVG，供侧栏与登录页引用（页面接入待 UI 施工） |

### 19.2 验证结果

- **两个 App 工程 `uni build`（H5）均通过**：`DONE Build complete.`，无缺失资源告警。
- **两个后台工程 `vite build` 均通过**：`✓ built`（仅有模板固有的 chunk >500KB 提示，与本次改动无关）；`dist/` 内 `favicon.ico`（5774B）、`favicon-16/32/48.png`、`apple-touch-icon.png` 全部落地。
- 产物核对（App 端）：`dist/build/h5/assets/favicon-BOpxFoul.ico`、`favicon-32-*.png`、`favicon-16-*.png` 均已生成并被 `index.html` 正确引用；`static/apple-touch-icon.png` 已进包（5396B）；`static/tabbar/` 13 张全部进包。
- 真机观感：Chrome 无头 390×844 截图确认——首页图形标为薄荷盘 + 白色心屋负形，标题「心飞到家」深墨绿，TabBar 首页选中为深绿线稿、我的为灰色线稿，文字与图标同色。
- 校验脚本：逐个打开替换后的 74 个文件核对文件头与像素格式，PNG 头全部为 `89 50 4E 47`、iOS 档无 Alpha、Android 档带 Alpha，0 个异常。
- **已提交**：`f3fb5e8 chore: 补齐四端品牌图标资产并完成前端接线`（暂存 335 个文件：`docs/logo/` 209、四工程 126；逐目录 `git add`，未夹带本轮之外的 docs/后端改动）。本机 git 在 `D:\Program Files\Git\cmd\git.exe`，未加入当前 shell 的 PATH，调用时需写全路径。

### 19.3 已知副作用与注意

1. **`static/app/` 在 H5 构建被忽略**：uni-app 会打印「已忽略静态资源目录：static/app/」。App 打包（app-plus）仍从该目录取图标，H5 侧不受影响；但任何要在网页里引用的图（如 apple-touch）必须放 `static/` 根，已按此调整。
2. **「关于」Tab 仅 admin 角色可见**（`roles: ['admin']` 是模板遗留配置），普通用户界面只看到「首页 / 我的」。若要按 09 §1.2 的四 Tab（首页 / 订单 / 消息 / 我的），需先建 `pages/order`、`pages/message` 两个页面再改 `customTabbarList`——图标已备好。
3. **未跑 App 端打包**：`manifest.json` 的 iOS/Android 图标路径已指向新图，但真机打包与商店提审不在本轮范围；启动图仍需在打包配置里显式接入。
4. **后台页面尚未引用品牌图**：`src/assets/brand/` 只是把文件就位，侧栏、登录页的 `<img>` 接入属 UI 施工，未在本次改动。`theme-color` 与标题已生效。
5. **模板遗留图未删**：`src/static/tabbar/example.png`、`exampleHL.png`、`scan.png` 三张是 unibest 示例（100×100 / 120×120），当前没有任何配置引用，留着不影响构建；确认不用可随 `pages-demo` 一并清掉。

---

## 二十、目录命名与 README 配图（v1.5）

### 20.1 中文目录对照

资产目录全部用中文名，旧名只保留在 v1.2–v1.4 的历史记录里，不再出现在任何脚本或文档中。

| 现名 | 旧名 | 装什么 |
|---|---|---|
| 图形标/ | symbol/ | 5 个 2048 母本 + 5 套 1024 透明变体 + 圆角图标 3 档 |
| 应用图标/ | pp/ | iOS／安卓／自适应／商店／启动图／通知栏六个子目录 |
| 网页/ | web/ | favicon 全套、apple-touch、PWA、og、官网字标、README 横幅 |
| 小程序/ | wechat/ | 小程序头像 4 张 + 分享图 |
| 电脑端/ | pc/ | 后台字标 6 档 + 图形标 6 档 |
| 标签栏/ | 	abbar/ | 首页/订单/消息/我的/关于 ×2 态 |
| 内容位/ | content/ | 默认头像、空态、等级徽标、地图 marker |
| 矢量源/ | svg/ | 37 份 SVG（图形标、字标、TabBar、徽标、marker、空态） |
| 组合标/ | lockup/ | 整条字标 3 色型 + 纯字标 3 色型 |
| 原始母版/ | master/ | v1.2 之前的原始交付档（有缺陷，只作溯源） |
| 旧版图标/、旧版小图标/ | icon/、avicon/ | 同上，旧档案 |
| 实物物料/ | merchandise/ | 工牌、围裙等实体落位示意 |
| 预览质检/ | preview/ | 质检拼图与 manifest.txt |

二级目录：应用图标/{苹果,安卓,自适应,商店,启动图,通知栏}。

改名用 git mv 完成，历史可追溯；18 个脚本内的路径常量、manifest.py 的分组名、两份 README 的表格与正文全部同步。

### 20.2 README配图

根 README.md 展示的所有图片都放在 docs/logo/README配图/，共 27 张。**它们是从各目录取源生成的展示副本，不是新资产**：

- 按展示宽度 2× 输出（横幅 1200、组合标 400、图形标 120、favicon 保持原尺寸），避免 README 加载 2048 母本；
- 文件名与正文顺序一致（品牌横幅.png、母版-*、组合标-*、图形标-*、图标-*、徽标-阶梯金牌、小图标-16/32/48、物料-*）；
- 另有三张色卡（色卡-品牌主色/字标深墨绿/负形白，480×240，粗体字），用来代替 HTML `bgcolor` 展示品牌色——README 渲染端对 `bgcolor`/`style` 的处理不一致，图比色块稳；
- 另有四张深底预览（母版-白盘、组合标-横版反白、图形标-白盘薄荷负形、图形标-白负形，文件名带「（深底）」）：白色系资产铺在白底页面上看不见，合成到深墨绿 `#084B39` 上再展示；
- 改母本后执行 python build_readme_images.py 即可全部重出，不用手工导图；
- 这 27 张**不计入 166 件资产**（manifest.py 只扫资产目录），避免两个口径打架。

引用约定：正文/文档里提到资产用中文目录路径（如 图形标/master-disc_mint-2048.png）；只有 README 的 <img src> 指向 README配图/。

### 20.3 与旧台账的命名差异

§八 的 W5/W6 两行写的是"拟用文件名"，实际落位时按 v1.3 的目录口径落地，两者不完全同名，以**实际文件为准**：

| §八 拟用 | 实际落位 |
|---|---|
| `src/assets/brand/logo-login@2x.png` | `src/assets/brand/logo-horizontal-light-480.png`（登录页 2× 用，浅色底） |
| `src/assets/brand/sidebar-logo.png` / `sidebar-mark.png` | `src/assets/brand/logo-horizontal-{light,deep}-{120,240,480}.png` 与 `logo-mark-{mint,white}-{32,40,64}.png` |

后台 16 份实际清单：字标 6 档（light/deep × 120/240/480）、图形标 6 档（mint/white × 32/40/64）、SVG 4 份（`icon-symbol.svg`、`lockup-horizontal.svg`、`lockup-horizontal-white.svg`、`wordmark.svg`）。
