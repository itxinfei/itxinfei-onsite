# 心飞到家 · 接口设计（API）

> 版本 **v1.28**　日期 2026-11-19（第 154 批：技师端 5 页对接缺口收口——§3.4 补录 `GET /api/v1/therapist/order/list`（订单中心「进行中/已完成/已取消」三 Tab 无列表契约，用户拍板补接口）；§3.6 排班查询补 `date` 单日口径与 ≤31 天区间约束注；§3.5 extend 补入参 `addMinutes`/出参字段注。接口计数 352→**353** HTTP·365→**366** 端点，表 78/WS 13/错误码 125/文档 46/Topic 19/sys_config 53 不变；以下 v1.27 为历史快照）
> **【历史快照 v1.27】**> 版本 **v1.27**　日期 2026-11-17（第 145 批：现行段旧指针校准——§5.28 data-export 07 v1.24→v1.29、§5.30 标题 07 v1.12→v1.29，纯指针刷新、正文零改动；以下 v1.26 为历史快照）
> **【历史快照 v1.26】**> 版本 **v1.26**　日期 2026-11-17（第 144 批：§9 AI 开发提示 25 v1.2→v1.12 指针校准，纯指针刷新、正文零改动；以下 v1.25 为历史快照）
> **【历史快照 v1.25】**> 版本 **v1.25**　日期 2026-11-14（**v1.25 第 72 批 O-82/O-83/O-84 收口：§4.4 补录 merchant `GET /api/v1/merchant/order/nearby-therapists`（O-83）＋ §5.4 补录 admin `GET /api/v1/admin/alerts` 运营预警中心（O-82）；§3 章头双主体留痕口径落地（O-84② 代码侧 `MERCHANT_DELEGATE=6`，07/25 注释同步）；接口计数 350→352 HTTP·363→365 端点/WS 13 不变；以下 v1.24 为历史快照）
> 版本 **v1.24**　日期 2026-11-14（**v1.24 第 71 批 O-78 收口（第 70 批登记）：§3.1 认证入驻补字段契约（sms-send / login / mini-login / face-verify 四接口，字段全部复用 §2.1 C 端口径、不新增发明字段）；§3 章头 M1 双主体拍板补「商户代操作目标技师 = `X-Therapist-Id` 参数、归属校验失败 30006」实现口径；接口计数 350 HTTP/363 端点/WS 13 全不变；以下 v1.23 为历史快照）
> 版本 **v1.23**　日期 2026-11-14（**v1.23 第 69 批 O-72 收口：运营端接口鉴权实现收口说明（7 Controller 29 处 `@SaCheckLogin` 收口 `type="admin"`、`StpAdminUtil` 下沉 xfdj-starter、`SaTokenConfig` 增 `/api/v1/admin/**` 全局兜底、新增结构门禁 `AdminApiAuthStructureTests`），§1.2「运营后台 = Bearer Token（运营账号）」口径本就正确、正文零改动、接口计数 350 HTTP/363 端点/WS13 全不变；以下 v1.22 为历史快照）
> 版本 **v1.22**　日期 2026-11-14（**v1.22 第 68 批 O-64 关闭：§5.28 加施工时序注（M1 分批，safety_event 归 xfdj-safety）；v1.21 第 67 批 P0-4：保险保费/保额改分制（`insurance_premium` 200 分、保额 service_amount*系数 分）；v1.20 P0-11 字段名/承载纠错；v1.19 第 46 批 O-38① 关闭（接口计数 350 HTTP/363 端点/WS 13 全不变，纯示例值与口径文字、零接口增删）：§2.1 mini-login 示例 `expiresIn` 7200→604800（token 绝对有效期裁准 7 天，走 application.yml 的 sa-token.timeout 框架级配置、不进 35 sys_config，实际取 StpLogic.getTokenTimeout() 动态回填，O-38① 用户拍板；01/30/32/26/27 同源「悬置 O-38」口径同步转已裁决）**；v1.18 第 44 批 O-43 关闭（接口计数 350 HTTP/363 端点/WS 13 全不变，纯副作用文字与 Redis key 合规化）：§2.7 urge 催单副作用删发明表 `order_event`（07 全库无此表），认定催单非状态事件→无库表写入，留痕＝Redis 频控 key（TTL 300s）＋订阅消息通知、不绑 MQ Topic（23 §2 无 urge 注册项）；两处频控 key 按 10 §5/AGENTS §3.9 补 `xfdj:` 前缀（C 端 `xfdj:order:urge:{orderNo}`、商户 `xfdj:order:urge:m:{orderNo}`）**；v1.17 第 36 批 O-22 闭环配套：§2.5 行512 confirm-end 留痕表名 `order_event`（07 不存在该表）纠为 `order_status_log`（event=confirm_end），与 07 v1.17 order 表补 G9 三列、25 v1.8 留痕表名纠错对齐；接口路径/入参/出参/字段与计数 **350 唯一 HTTP · 363 端点 · WS 13 全不变**，纯留痕载体文字纠错、不增不减接口**；v1.6 M2 接口补位 §5.13-§5.22 59路径·合计227HTTP含WS 236；v1.7 CS 客服系统 §5.23-§5.27 59路径+§7.2追加4WS Topic·合计286HTTP含WS 299；v1.8 技师安全中心+退款试算 6接口·合计292HTTP含WS 305；v1.9 个人中心7接口追加·合计299HTTP含WS 312；v1.10 §5.29 11接口·合计313HTTP含WS 326；v1.11 C端投诉3接口·合计316HTTP含WS 329；v1.12 B11合同快照5接口+B12资质预警2接口·合计323HTTP含WS 336；v1.13 PIPL隐私权利6接口+C端理赔1接口·合计330HTTP含WS 343；**v1.14 §9 逐项清点纠偏：唯一 HTTP 330→339 · 端点 343→352（WS 事件 13 不变）+ 技师端前缀统一 /api/v1/technician/→/api/v1/therapist/ 9 处；v1.6/v1.7/v1.8 头部级差 234/293/301 已按变更记录明细勘正为 236/299/305、6接口**；**v1.15 第 7 批裁决转正 +3 接口（§2.5 C端 urge / §4.4 商户端 urge / §2.2 home review-feed）· 唯一 HTTP 339→342 · 端点 352→355 · WS 13 不变（05 §7 ⑭⑮ 关闭）**；**v1.16 第 8 批缺口闭环 +8 接口（§5.28 C 端 user/safety/* 同构：emergency-contacts CRUD+set-default 5 + sos-alert + share-trip + current-trip）· 唯一 HTTP 342→350 · 端点 355→363 · WS 13 不变（关闭 45 §8.2 O-6，联动 05 §7 第 8 批裁决行 · 09 §6.2.6 回写）**；见文末变更记录）
> 规范：**RESTful** 优先；不适用的场景标注并说明
> 决策依据：[05-项目决策文档](05-项目决策文档.md)
> 表结构：[07-数据库表结构设计](07-数据库表结构设计.md)

---

## 1. 接口规范总览

### 1.1 URL 前缀与版本

| 端 | 前缀 | 说明 |
|---|---|---|
| C端用户 | `/api/v1/user` | 小程序/App/H5 用户端 |
| 技师端 | `/api/v1/therapist` | 技师 App |
| 商户端 | `/api/v1/merchant` | PC 后台 |
| 运营后台 | `/api/v1/admin` | PC 管理后台 |
| 公共 | `/api/v1/common` | 回调/文件/字典等 |
| 内部 RPC | `/internal/`（一期模块间方法调用/事件，不暴露公网；二期拆服务后改 RestClient + @HttpExchange）| 仅内网/网关白名单 |

### 1.2 鉴权方式

| 端 | 鉴权 | header |
|---|---|---|
| C 端 | Bearer Token（Sa-Token）| `Authorization: Bearer {token}` |
| 技师端 | Bearer Token（独立 token）| `Authorization: Bearer {token}` |
| 商户端 | Bearer Token（商户子账号）| `Authorization: Bearer {token}` |
| 运营后台 | Bearer Token（运营账号）| `Authorization: Bearer {token}` |
| 回调接口 | HMAC-SHA256 签名 | `X-Signature: {sign}` |

> **重要**：各端 token 独立发放，不可跨端使用。一期由 Sa-Token 拦截器在应用入口校验 token（二期升级 Gateway 前置校验），模块内部用注解做细粒度权限。

### 1.3 统一响应体

```json
{
  "code": 0,          // 0=成功, 非0=错误
  "message": "success",
  "data": { },        // 业务数据（对象/数组/分页）
  "traceId": "abc123" // 链路追踪 ID
}
```

### 1.4 统一错误码（唯一权威见 24，本文不再单独定义）

> **错误码唯一权威见 [24-错误码完整字典](24-错误码完整字典.md)，本文不再单独定义错误码表与分段规则**（分段与 10-§4 一致）。
>
> 24 采用 5 位分段制 `AABBB`：`10xxx` 系统级 / `20xxx` 用户端（C 端）/ `30xxx` 商户端（含技师端）/ `40xxx` 运营端 / `90xxx` 第三方对接；`0` 保留为成功（HTTP 200）；HTTP 状态码与业务码并存，前端优先判断 `code != 0`，展示文案一律取 `message`，禁止用 HTTP 状态码做业务判断。
>
> 本文各示例中出现的错误码均直接引用 24 真实码（如 `10002` 参数校验失败、`20001` 用户未登录或 token 已失效、`20007` 订单状态不允许该操作、`40001` 当前账号权限不足、`90002` 微信分账接口超时）。
>
> 旧版（≤v1.2）本文自带的 90/10/20/30/40/50/60 分段错误码表已于 v1.3 整体作废；旧码迁移映射见 24-§6.1（旧 1002→20007、旧 90001→10002、旧 90101→20001、旧 90103→40001）。

### 1.5 分页规范（如需）

GET 请求使用 **pageNum + pageSize**，响应：

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "total": 1234,
    "pageNum": 1,
    "pageSize": 20,
    "list": [ /* ... */ ]
  },
  "traceId": "abc"
}
```

---

## 2. 用户端 (C) 接口

### 2.1 启动/登录

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/v1/user/auth/mini-login` | 小程序微信一键登录 |
| POST | `/api/v1/user/auth/sms-send` | 发送短信验证码 |
| POST | `/api/v1/user/auth/mobile-login` | 手机号+验证码登录 |
| POST | `/api/v1/user/auth/wechat-bind` | 微信授权绑定 |
| POST | `/api/v1/user/auth/real-name` | 实名认证（姓名+身份证二要素校验；结果落 `user.real_name/id_card_no`，07）|
| POST | `/api/v1/user/auth/logout` | 退出登录（Sa-Token 踢下线，前端清 token）|

#### `POST /api/v1/user/auth/real-name`

```json
// Request
{ "realName": "张三", "idCardNo": "4201..." }

// Response 200
{
  "code": 0,
  "data": { "isVerified": true, "verifyType": 2 }   // 2=二要素通过；1=待人脸核身补强（敏感场景）
}
```

#### `POST /api/v1/user/auth/mini-login`

```json
// Request
{ "code": "wx_js_code", "nickname": "", "avatar": "" }

// Response 200
{
  "code": 0,
  "data": {
    "token": "eyJ...",
    "expiresIn": 604800,
    "isNewUser": true,
    "userId": "12345"   // 雪花 ID，出参序列化为 String（10-§2）
  }
}
```

> `expiresIn` 为 token 剩余有效秒数：绝对有效期裁准 **7 天＝604800 秒**，由 `application.yml` 的 `sa-token.timeout` 框架级配置统一管理（O-38① 裁决，属基础设施配置、不进 35 `sys_config`），登录响应实际值由 `StpLogic.getTokenTimeout()` 动态回填、禁止硬编码。

---

### 2.2 首页

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/user/home/banners` | Banner 列表 |
| GET | `/api/v1/user/home/categories` | 服务类目树 |
| GET | `/api/v1/user/home/recommend` | 推荐技师/项目 |
| GET | `/api/v1/user/home/cities` | 已开通城市列表 |
| GET | `/api/v1/user/home/announcements` | 公告/消息 |
| GET | `/api/v1/user/home/review-feed` | 首页评价瀑布流（**第 7 批 ⑮ 转正**：36 原「M1 静态精选」降级方案由本契约替代）|

#### `GET /api/v1/user/home/recommend?cityId=1&lat=30.5&lng=114.3&pageSize=10`

```json
{
  "code": 0,
  "data": {
    "therapists": [
      { "id": "101", "name": "张师傅", "avatar": "...", "rating": 4.8,
        "distance": 1.2, "tags": ["极速达","免出行费"],
        "services":[ {"name":"中式推拿60min","price":"21800"} ] }  // 金额单位:分，BIGINT，出参序列化为 String（10-§1）
    ],
    "services": [ /* 推荐项目 */ ]
  }
}
```

#### `GET /api/v1/user/home/review-feed?cityId=1&page=1&pageSize=10`

首页评价瀑布流（36 首页评价区数据源；第 7 批 ⑮ 裁决放行转正）。数据规则：仅审核通过评价（风控敏感词过滤，19 分级）；星级 ≥4 且文字 ≥15 字；剔除当前登录用户自己的评价；露出最小化——昵称脱敏（姓+*）+ 默认头像，**不露**订单号/地址/服务技师个人联系方式（PIPL，19 §数据分级）；排序 = 新鲜度 × 星级 × 有图加权；Redis 缓存 5min（key `home:review:feed:{cityId}:{page}`）。

```json
{
  "code": 0,
  "data": {
    "list": [
      { "reviewId": "8801", "nickname": "王*", "avatar": "...", "star": 5,
        "tags": ["手法专业", "准时到达"], "content": "...", "images": ["..."],
        "service": { "name": "中式推拿60min", "price": "21800" },
        "time": "2026-11-01 20:14:00.000" }
    ],
    "page": 1, "pageSize": 10, "total": 386
  }
}
```

> 金额单位:分，出参 String（10-§1）；评价正文经 07 `review` 表脱敏管线输出，不含 `order_no` 关联反查。

---

### 2.3 找技师（核心）

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/user/therapist/list` | LBS 技师列表（筛选/排序）|
| GET | `/api/v1/user/therapist/{id}` | 技师详情（含评价 · G11 扩展：good_review_rate / repurchase_rate / qualification_badges[] / service_promises[] / album_photos[] / video_intro）|
| GET | `/api/v1/user/therapist/{id}/services` | 技师服务项目 |
| GET | `/api/v1/user/therapist/{id}/schedule` | 技师排班可约时间 |
| GET | `/api/v1/user/therapist/search` | 技师搜索 |

#### `GET /api/v1/user/therapist/list?cityId=1&lat=30.5&lng=114.3&level=&gender=&sort=distance&pageNum=1&pageSize=20`

```json
{
  "code": 0,
  "data": {
    "total": 520,
    "pageNum": 1,
    "pageSize": 20,
    "list": [
      { "id": "101", "name": "张师傅", "avatar": "...", "gender": 1,
        "rating": 4.8, "level": 3, "distance": 1.2, "tags": ["极速达"],
        "services": [ {"serviceId":"1","name":"中式推拿","duration":60,"price":"21800"} ],
        "isFavorite": false }
    ]
  }
}
```

---

### 2.4 服务项目

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/user/service/list` | 服务项目列表（按类目/商户）|
| GET | `/api/v1/user/service/{id}` | 项目详情（含 `sku_list` 多时长档位 · G12）|

#### `GET /api/v1/user/service/{id}`

```json
{
  "code": 0,
  "data": {
    "id": "1",
    "name": "中式全身推拿",
    "description": "…",
    "durationMin": 60,
    "price": "21800",          // 金额单位:分，BIGINT，出参序列化为 String（10-§1）
    "originalPrice": "26800",  // 单位:分
    "travelFeeType": 1,
    "travelFeeRule": {"base":1500,"perKm":200,"freeThreshold":3},  // base/perKm 单位:分；freeThreshold 单位:km
    "images": ["..."],
    "tags": ["肩颈重点","深度放松"],
    "therapistCount": 42,
    "reviewRating": 4.8,
    "sku_list": [               // G12 多时长 SKU · 默认["60/90/120"]三档
      {"dur":60,  "price":"21800", "label":"60分钟", "isDefault":true},
      {"dur":90,  "price":"29800", "label":"90分钟"},
      {"dur":120, "price":"36800", "label":"120分钟"}
    ]
  }
}
```

---

### 2.5 下单

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/v1/user/order/calc` | 费用试算（不下单 · 入参含 `duration_minutes` + `scene_type` 影响出行费加价）|
| POST | `/api/v1/user/order/create` | 创建订单（入参含 `duration_minutes` 时长 + `scene_type` 服务场景：1家庭/2酒店/3写字楼/4医院/5其他（**第 7 批冲突①裁决：以 14.sql 种子 code 1-5 · id80-84 为唯一带号**）；酒店场景 `hotel_name`/`room_no` 必填 · 07 §2.15 service.durations JSON 载入 + 字典 service_scene=14 id80-84；出参含 `orderNo`+`payAmount`+`insurance_premium`保费 200（分））|
| GET | `/api/v1/user/order/{orderNo}` | 订单详情 |
| GET | `/api/v1/user/order/list` | 我的订单列表（按状态筛选）|
| POST | `/api/v1/user/order/{orderNo}/cancel` | 取消订单（返回 `refundAmount` 试算，按 [07 `refund_rule`](07-数据库表结构设计.md) 档位 + [01 §4.1](01-需求规格说明书.md) 四档退款阈值）|
| POST | `/api/v1/user/order/{orderNo}/pay` | 发起支付 |
| POST | `/api/v1/user/order/{orderNo}/extend-confirm` | 确认加时/加项补差价（配合技师端 extend，走补差价支付单）|
| POST | `/api/v1/user/order/{orderNo}/confirm-complete` | 确认服务完成（6→6 确认自环·**仅留痕**，见 25 §2.1 行126；与 confirm-start/confirm-end 语义区分：本接口不迁移状态）|
| POST | `/api/v1/user/order/{orderNo}/refund-apply` | 退款申请（返回 `refundAmount` 试算，按 [07 `refund_rule`](07-数据库表结构设计.md) 档位 + [01 §4.1](01-需求规格说明书.md) 四档退款阈值）|
| POST | `/api/v1/user/order/{orderNo}/privacy-call` | 虚拟号拨打（隐私号 AXB，写 `privacy_number_bind`；返回临时中转号，24 码 90013）|
| GET | `/api/v1/user/order/{orderNo}/track` | 履约轨迹（含 GPS）|
| POST | `/api/v1/user/order/{orderNo}/urge` | 催单（**第 7 批 ⑭ 转正**；仅通知+留痕，零状态迁移）|

#### `POST /api/v1/user/order/create`

```json
// Request
{
  "serviceId": "1",
  "therapistId": "101",     // 可选（指定技师）；雪花 ID 统一以 String 传输（10-§2）
  "appointTime": "2026-10-27 14:30:00.000",
  "addressId": "1001",
  "userRemark": "肩颈重点按摩",
  "couponId": "5001"        // 可选
}

// Response 200
{
  "code": 0,
  "data": {
    "orderNo": "XF202610260001",
    "amount": "21800",        // 以下金额字段单位均为:分，BIGINT，出参序列化为 String（10-§1）
    "travelFee": "1800",
    "discountAmount": "2000",
    "payAmount": "21600",
    "status": 0,
    "payDeadline": "2026-10-26 15:00:00.000"
  }
}
```

---

### 2.6 支付

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/v1/user/pay/wechat-jsapi` | 微信支付（JSAPI 统一下单）|
| ~~POST~~ | ~~`/api/v1/user/pay/balance-pay`~~ | ~~一期不做（平台无钱包/储值，05 §1.3）；代码层面不实现~~ |
| GET | `/api/v1/user/pay/status?orderNo=xxx` | 查询支付状态 |

#### `POST /api/v1/user/pay/wechat-jsapi`

```json
// Request
{ "orderNo": "XF202610260001" }

// Response 200 - 返回微信支付 JSAPI 所需参数
{
  "code": 0,
  "data": {
    "appId": "wx...",
    "timeStamp": "1698300000",
    "nonceStr": "abc123",
    "package": "prepay_id=wx...",
    "signType": "RSA",
    "paySign": "..."
  }
}
```

> **分工说明**：§2.5 `POST /user/order/{orderNo}/pay` 为**业务入口**（校验订单状态 0、创建/冻结支付记录），本接口为**通道下单**（换取 prepay 参数）；订单 0→1 的状态迁移由 §6.1 `/common/callback/wechat-pay` 回调驱动（25 §2.1），两个接口都不直接改状态。
>
> **M1 Mock 通道（05 §7 终裁）**：一期走 MockSplitChannel/MockPayChannel 实现——本接口返回 Mock 收银台跳转参数（模拟支付成功/失败），回调走 `/api/v1/common/callback/wechat-pay` 的 Mock 模式（复用同一验签/幂等/状态推进代码路径）；M2 切换真实微信收付通（15 §8 拆分 M1/M2 联调清单）。

---

### 2.7 订单跟踪与履约

#### `GET /api/v1/user/order/{orderNo}/track`

```json
{
  "code": 0,
  "data": {
    "orderNo": "XF202610260001",
    "status": 5,
    "therapist": { "id":"101", "name":"张师傅","avatar":"...","mobile_mask":"138****1234" },
    "tracks": [
      {"eventType":0,"eventLabel":"技师已接单","longitude":null,"latitude":null,"image":null,"time":"2026-10-27 14:10:00.000"},
      {"eventType":1,"eventLabel":"技师出发","longitude":114.30,"latitude":30.50,"image":null,"time":"2026-10-27 14:20:00.000"},
      {"eventType":2,"eventLabel":"技师到达","longitude":114.31,"latitude":30.51,"image":"...","time":"2026-10-27 14:35:00.000"},
      {"eventType":3,"eventLabel":"服务开始","longitude":114.31,"latitude":30.51,"image":"...","time":"2026-10-27 14:40:00.000"},
      {"eventType":4,"eventLabel":"服务结束","longitude":114.31,"latitude":30.51,"image":"...","time":"2026-10-27 15:40:00.000"}
    ],
    "currentLocation": {"longitude":114.31,"latitude":30.51}
  }
}
```

> `eventType` 枚举（v1.8 扩为 6 值，与 §3.4 accept / §3.5 complete / §5.28 一键报警对齐）：**0=已接单 / 1=出发 / 2=到达 / 3=服务开始 / 4=服务结束 / 9=报警态**；0 与 4 由接单/完成上报联动写入（不依赖 GPS），坐标为 null 合法；9 = 技师端 sos-alert 写入（M2 安全中心 G2 关闭）。

#### `POST /api/v1/user/order/{orderNo}/urge`

C 端催单（第 7 批 ⑭ 裁决放行转正；复刻东郊到家支付后催接单/催到店动作，**零状态迁移**）。

- **状态校验**：仅 `status ∈ [1 待接单, 3 技师出发]`（25 §1.1 权威命名）可催；0 未支付、4/5/6 服务已进行无需催——非法状态返回 `20007`（24-§3）。
- **频控**：同一订单 **1 次/5 分钟**——Redis `SETNX xfdj:order:urge:{orderNo} TTL 300s`（key 遵 10 §5 与 AGENTS §3.9 的 `xfdj:` 前缀规范、强制 TTL 300s），超限返回 `10004 接口限流`（24）。
- **副作用（v1.18 O-43 关闭：催单非状态事件，无库表写入）**：不写任何库表——urge 为零状态迁移（25 §2 无对应转换边、07 order_status_log 的 event 枚举无 urge 值），既不入 order_status_log 自环，07 全库亦无 `order_event` 表（原 v1.15 表述系发明表名，本版删除）；催单留痕即上行 Redis 频控 key（TTL 300s 自然过期）。通知动作＝订阅消息推送受理商户，已派单（状态 2/3）同步通知技师（M1 订阅消息 Mock 口径；M2 IM 通道接入后并行走 IM）。23 §2 注册的 19 个 Topic 无 urge 专属项，本动作不绑定 MQ Topic、不发明事件枚举。
- **响应**：`{ "code": 0, "data": { "urgeCount": 2, "nextUrgeAfterSec": 180 } }`

**商户侧催技师**：`POST /api/v1/merchant/order/{orderNo}/urge`（§4.4）——商户催技师接单/出发/到店，状态域 `status ∈ [2 已派单, 3 技师出发]`，频控与响应结构同口径（key 区分主体 `xfdj:order:urge:m:{orderNo}`，同遵 10 §5 的 `xfdj:` 前缀与 TTL 规范）；通知对象=技师。两端动作均不影响 SLA 计算与分账。

---

### 2.8 评价

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/v1/user/review/submit` | 提交评价 |
| GET | `/api/v1/user/review/list` | 我的评价列表 |
| POST | `/api/v1/user/review/{id}/reply` | 追评 |

#### `POST /api/v1/user/review/submit`

```json
// Request
{
  "orderId": "10001",
  "overallRating": 5,
  "skillRating": 5,
  "serviceRating": 5,
  "punctualRating": 4,
  "content": "手法很好，准时",
  "images": ["..."],
  "tags": ["手法专业","准时"],
  "isAnonymous": false
}

// Response 200 { "code":0, "message":"评价成功" }
```

---

### 2.9 个人中心

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/user/profile` | 个人资料 |
| PUT | `/api/v1/user/profile` | 修改个人资料 |
| GET | `/api/v1/user/address/list` | 地址簿 |
| POST | `/api/v1/user/address/create` | 新建地址 |
| PUT | `/api/v1/user/address/{id}` | 编辑地址 |
| DELETE | `/api/v1/user/address/{id}` | 删除地址 |
| POST | `/api/v1/user/address/{id}/set-default` | **设默认地址**（G5：取消原默认 + 本条置默认原子操作，保证唯一默认；下单页/地址簿高亮标记）|
| GET | `/api/v1/user/footprint/list` | **足迹列表**（G4：浏览记录分页 · 30天 · 项目/技师浏览时间 + 来源 · 支持按类型过滤 project/technician）|
| POST | `/api/v1/user/footprint` | **足迹上报**（G4：type=project/technician + targetId + 浏览时长秒 · 幂等 key = userId+type+targetId+date · 30天 TTL）|
| DELETE | `/api/v1/user/footprint/{id}` | **足迹删除**（G4：单条删除 · 用户自删浏览记录 · id 属于本人）|
| GET | `/api/v1/user/notification/list` | **通知列表**（G14：分页 · 类型筛选 [售后/系统/活动/工单/退款] · 已读/未读状态 · 跳转链接）|
| PUT | `/api/v1/user/notification/read-all` | **全部已读**（G14：批量标记所有通知为已读）|
| GET | `/api/v1/user/notification/unread-count` | **未读计数**（G14：Tab 角标红点数字 · 含各类型分组计数 [售后/系统/活动/工单/退款]）|
| GET | `/api/v1/user/coupon/list` | 我的优惠券 |
| ~~GET~~ | ~~`/api/v1/user/balance`~~ | ~~一期不做（平台无钱包/余额，05 §1.3）；代码层面不实现~~ |
| POST | `/api/v1/user/favorite/toggle` | 收藏/取消收藏技师 |
| GET | `/api/v1/user/favorite/list` | 我的收藏技师 |
| GET | `/api/v1/user/message/unread-count` | 消息未读数（消息 Tab 红点）|
| POST | `/api/v1/user/privacy/data-export` | **PIPL 数据可携权**（19 §7 GDPR/PIPL：异步导出用户全量数据包（订单+地址+浏览+IM快照）→ ZIP 加密链接推送至用户消息中心 · 24h 内有效 · 限 7天/次 · 写 `audit_queue`（request_type=data_export，07 v1.29 PIPL 三表之一））| C端个人中心 |
| POST | `/api/v1/user/privacy/account-deactivate` | **PIPL 账户注销权**（19 §7：状态校验（无进行中的订单/无售后/无余额）→ 进入冷静期 14天 → 期满自动清除实名+PII → 依据《个保法》第47条不可逆删除；冷静期内登录即恢复）| C端个人中心 |
| GET | `/api/v1/user/privacy/data-summary` | **PIPL 个人信息查阅权**（19 §7：返回用户持有的全部个人信息摘要（实名+手机+地址数+订单数+浏览记录数+IM会话数） · 可查阅副本 · 非批量导出）| C端个人中心 |
| PUT | `/api/v1/user/privacy/consent-revoke` | **PIPL 撤回同意权**（19 §7：撤回营销推送/画像分析/位置采集等授权 → 即时生效 → 推送服务停止个性化推送 → 写 consent_log 审计 · 不影响基础服务）| C端个人中心 |
| DELETE | `/api/v1/user/privacy/delete-data` | **PIPL 删除权**（19 §7：删除指定范围的个人数据（浏览记录/地址/IM记录）· 不影响已进行订单的法律保留 · 写 deletion_log 审计 · 30天软删除）| C端个人中心 |
| POST | `/api/v1/user/privacy/profile-edit-request` | **PIPL 更正权**（19 §7：提交个人资料更正请求（手机号/姓名变更需重新人脸核 · 地址修改走 §2.3 address PUT）· 写 audit_queue 人工审核 · 3工作日处置）| C端个人中心 |

---

## 3. 技师端接口

> **M1 代操作拍板（05 §7）**：M1 无独立技师 App，本章接口路径**保持 `/api/v1/therapist/*` 不变**，但鉴权放宽为**双主体**——技师本人 token，或**所属商户主账号/被授权子账号 token**（商户端代操作履约：§3.4 接单、§3.5 履约四步、§3.6 排班均可由商户端代调，09 §4.4 有对应按钮组）。M2 技师 App 上线后收窄为技师端专用。各接口须在 `order_status_log` 记录实际操作主体（operatorType=THERAPIST/MERCHANT_DELEGATE）。

### 3.1 认证入驻

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/v1/therapist/auth/sms-send` | 发送验证码 |
| POST | `/api/v1/therapist/auth/login` | 手机号登录 |
| POST | `/api/v1/therapist/auth/face-verify` | 调起人脸核身 |
| POST | `/api/v1/therapist/auth/mini-login` | 小程序登录 |

> **M1 双主体实现口径**（08 §3 章头拍板落地）：技师端登录态 = `StpLogic("therapist")`，loginId = `therapist.id`；商户代操作不走本节登录，而以商户 token + `X-Therapist-Id` 指定**目标技师**（归属校验失败 30006）。认证接口免登录态（`SaTokenConfig` 全局拦截器排除 `/api/v1/therapist/auth/**`）。

#### `POST /api/v1/therapist/auth/sms-send`

```json
// Request（复用 §2.1 sms-send 口径）
{ "mobile": "138****0000" }

// Response 200
{ "code": 0, "data": null }
```

> M1 Mock：验证码写 Redis（`xfdj:sms:code:therapist:{mobile}`，与 C 端 key 隔离），不下发真实短信（11 Week2）。

#### `POST /api/v1/therapist/auth/login`

```json
// Request（复用 §2.1 mobile-login 口径）
{ "mobile": "138****0000", "code": "123456" }

// Response 200
{
  "code": 0,
  "data": {
    "token": "eyJ...",
    "expiresIn": 604800,
    "isNew": false,
    "therapistId": "12345"
  }
}
```

> 账号载体 = `therapist` 表；按 `mobile` 查询（07 §2 该列无唯一约束，M1 取首条），无记录则创建 `status=0` 待审核草稿（`city_id=0`/`gender=0`/`name` 占位）并返回 `isNew=true`，入驻信息经 §3.2 补全。`therapistId` 出参序列化为 String（10-§2）；`expiresIn` 取 `StpLogic.getTokenTimeout()` 动态回填。

#### `POST /api/v1/therapist/auth/mini-login`

```json
// Request（复用 §2.1 mini-login 口径）
{ "code": "wx_js_code", "nickname": "", "avatar": "" }

// Response 200
{ "code": 0, "data": { "token": "eyJ...", "expiresIn": 604800, "isNew": true, "therapistId": "12345" } }
```

> M1 Mock：code 直接派生 openid，不调真实微信 API；未绑手机号时 mobile 用 `t`+雪花 ID 临时占位（同 §2.1 口径）。

#### `POST /api/v1/therapist/auth/face-verify`

```json
// Request（复用 §2.1 real-name 二要素字段）
{ "realName": "张三", "idCardNo": "4201..." }

// Response 200
{ "code": 0, "data": { "isVerified": true, "verifyType": 2 } }
```

> M1 Mock：不调真实人脸通道，二要素通过即回写 `therapist.auth_face=1`；真实核身通道 M2 接入。

---

### 3.2 入驻申请

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/v1/therapist/onboarding/submit` | 提交入驻申请（个体/企业绑定）|
| GET | `/api/v1/therapist/onboarding/status` | 查询入驻审核状态 |
| POST | `/api/v1/therapist/onboarding/quality/{qualType}` | 上传单个资质证照 |

#### `POST /api/v1/therapist/onboarding/submit`

```json
// Request
{
  "name": "张师傅",
  "gender": 1,
  "mobile": "138xxxx1234",
  "idCard": "加密身份证号",
  "cityId": 1,
  "merchantId": null,        // 企业商户技师绑定商户ID；个体商户为 null
  "serviceRadius": 5,
  "intro": "10年推拿经验...",
  "skills": "肩颈调理,腰椎保养",
  "qualificationIds": ["1001", "1002", "1003"]  // 已上传资质记录 ID（雪花 ID，String 数组）
}

// Response 200
{ "code": 0, "data": { "therapistId": "101", "status": 0 } }
```

---

### 3.3 工作台

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/therapist/workbench` | 工作台数据（今日单量、收入、待办）|
| POST | `/api/v1/therapist/online` | 上线（接单）|
| POST | `/api/v1/therapist/offline` | 下线（停止接单）|

#### `GET /api/v1/therapist/workbench`

```json
{
  "code": 0,
  "data": {
    "todayOrders": 3,
    "todayIncome": "45600",   // 金额单位:分，BIGINT，出参序列化为 String（10-§1）
    "pendingOrders": 1,
    "monthOrders": 68,
    "monthIncome": "892000",  // 单位:分
    "rating": 4.8,
    "notifications": [ /* 待处理消息 */ ]
  }
}
```

---

### 3.4 接单

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/therapist/order/new-pool` | 抢单池（可抢订单列表）|
| GET | `/api/v1/therapist/order/dispatch-list` | 指派给我的订单 |
| GET | `/api/v1/therapist/order/list?status=&page=1&pageSize=20` | 我的订单列表（分页 · `status` 可空=全部 · 仅返回本技师订单 · 出参 `PageResult<DispatchOrderResp>`；订单中心「进行中/已完成/已取消」三 Tab 复用）|
| POST | `/api/v1/therapist/order/{orderNo}/accept` | 接单（指派单确认）|
| POST | `/api/v1/therapist/order/{orderNo}/grab` | 抢单（从抢单池抢）|
| POST | `/api/v1/therapist/order/{orderNo}/reject` | 拒单 |

---

### 3.5 履约

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/v1/therapist/order/{orderNo}/depart` | 出发 |
| POST | `/api/v1/therapist/order/{orderNo}/arrive` | 到达（需验证地址+拍照）|
| POST | `/api/v1/therapist/order/{orderNo}/start` | 服务开始（拍照+确认）|
| POST | `/api/v1/therapist/order/{orderNo}/complete` | 服务结束（确认）|
| POST | `/api/v1/therapist/order/{orderNo}/user-confirm-end` | **用户结束验收确认**（G9：用户点击"服务完成"按钮 · 确认 end_image + 评价星级 + 场景合规（如酒店前台登记照）；与技师 complete 双签；status: 6→7 需双签完成）|
| POST | `/api/v1/user/order/{orderNo}/confirm-end` | **用户结束验收确认（C端入口）**（G9：等价于技师端透传 · C端用户提交验收确认 + 评价 + end_image；写 order_status_log（event=confirm_end，07 §2）+ 技师端"用户已验收"通知；当 technician complete 已存在时 status 6→7）**·幂等兜底：confirm_status=0 时自动补发 confirm-start(0→1)后立即 confirm-end(1→2)；confirm_status=0/1 语义等价**|
| POST | `/api/v1/user/order/{orderNo}/confirm-start` | **用户发起验收确认（C端入口）**（G9·**第 7 批冲突②裁决按 25 L122-125 唯一口径**：状态 6 内用户确认服务结果、发起验收流程 → **status: 6→6a（子态）· confirm_status 0→1**；与技师 complete 构成验收双签。**非服务开始授权**——4→5 服务开始唯一触发=技师 start（05 第 7 批⑱）；早期提案「4→5 双签/user_start_image/60s」作废）|
| POST | `/api/v1/therapist/order/{orderNo}/extend` | 发起加时/加项（生成补差价单，待用户 `extend-confirm` 确认支付后生效；入参 `addMinutes` 15–180 分钟、15 的整数倍，差价按原服务项目单价折算；出参 `orderNo`/`addMinutes`/`amount`（分，String））|
| POST | `/api/v1/therapist/location/report` | GPS 位置上报（后台定时）|

#### `POST /api/v1/therapist/order/{orderNo}/arrive`

```json
// Request
{
  "longitude": 114.31,
  "latitude": 30.51,
  "image": "base64-or-url",
  "timestamp": "2026-10-27 14:35:00.000"
}
```

#### `POST /api/v1/therapist/location/report`（后台定时，每 30s）

```json
// Request
{ "longitude": 114.31, "latitude": 30.51, "orderNo": "XF..." }
// Response: 204 No Content
```

---

### 3.6 排班

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/therapist/schedule?startDate=2026-10-27&endDate=2026-11-02` | 本周排班（单日传 `date=yyyy-MM-dd`；区间传 `startDate`+`endDate`，跨度 ≤31 天；出参统一 `List<ScheduleDayResp>`，单日返回长度 1 的数组）|
| POST | `/api/v1/therapist/schedule/batch-update` | 批量设置可约时间 |
| POST | `/api/v1/therapist/schedule/rest` | 设置休息日 |

#### `POST /api/v1/therapist/schedule/batch-update`

```json
// Request
{
  "date": "2026-10-28",
  "slots": [
    { "start": "09:00:00", "end": "12:00:00", "available": true },
    { "start": "14:00:00", "end": "22:00:00", "available": true }
  ]
}
```

---

### 3.7 收入

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/therapist/income/summary` | 收入概览（本月/累计/待结算）|
| GET | `/api/v1/therapist/income/entries` | 收支明细流水 |

> 注：无提现接口——平台不自建钱包/提现（05 §1.3），技师资金由微信侧 T+1 自动结算至绑定银行卡；收入页为只读流水展示。

---

### 3.8 资料管理

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/therapist/profile` | 我的资料 |
| PUT | `/api/v1/therapist/profile` | 修改资料（服务半径、简介等）|
| GET | `/api/v1/therapist/services` | 我的服务项目 |
| POST | `/api/v1/therapist/services/bind` | 绑定服务项目 |
| GET | `/api/v1/therapist/reviews` | 我的评价列表 |

---

## 4. 商户端接口

### 4.1 登录与入驻

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/v1/merchant/auth/register` | 商户入驻申请（merchantType=1个体/2企业）|
| POST | `/api/v1/merchant/auth/login` | 商户子账号登录 |

> **merchantType 说明**：1=个体商户（个人工作室/个体技师挂小微商户），2=企业商户（门店/机构有营业执照）。一期以个体商户为主，企业商户作为可选扩展。详见 [05-项目决策 A1](05-项目决策文档.md)。

```json
// POST /api/v1/merchant/auth/register
// Request
{
  "merchantType": 1,
  "name": "张三个人工作室",    // 企业商户填营业执照名称
  "contactPhone": "加密手机号",
  "idCard": "加密身份证号",    // 个体户为经营者身份证
  "businessLicense": null,     // 企业商户必填
  "cityId": 1,
  "address": "武汉市xx区xx路",
  "longitude": 114.30,
  "latitude": 30.50,
  "intro": "专注肩颈调理10年..."
}

// Response 200
{ "code": 0, "data": { "merchantId": "201", "status": 0 } }  // status=0待审核
```

---

### 4.2 技师管理

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/merchant/therapist/list` | 我的技师列表 |
| POST | `/api/v1/merchant/therapist/hire` | 招募/绑定技师 |
| POST | `/api/v1/merchant/therapist/{id}/fire` | 解绑技师 |
| GET | `/api/v1/merchant/therapist/{id}/detail` | 技师详情+评价 |
| POST | `/api/v1/merchant/therapist/{id}/audit` | 技师入驻审核（仅企业商户）|

---

### 4.3 项目管理

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/merchant/service/list` | 我的服务项目列表 |
| POST | `/api/v1/merchant/service/create` | 发布新服务 |
| PUT | `/api/v1/merchant/service/{id}` | 修改服务/上下架 |
| DELETE | `/api/v1/merchant/service/{id}` | 删除服务 |

---

### 4.4 接单派单

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/merchant/order/pending` | 待接单池 |
| POST | `/api/v1/merchant/order/{orderNo}/assign` | 指派技师 |
| POST | `/api/v1/merchant/order/{orderNo}/reassign` | 改派 |
| POST | `/api/v1/merchant/order/{orderNo}/reject` | 拒单 |
| POST | `/api/v1/merchant/order/{orderNo}/urge` | 催技师（**第 7 批 ⑭ 转正**；规则同 §2.7 C端催单：status∈[2,3]、1次/5min、零状态迁移）|
| GET | `/api/v1/merchant/order/nearby-therapists` | **附近可派技师**（Redis GEO 检索 · 入参 `longitude`/`latitude`/`radiusKm`（默认 5）· 出参 therapistId/name/distance/onlineStatus/level · 派单辅助、不产生状态迁移）|

#### `POST /api/v1/merchant/order/{orderNo}/assign`

```json
// Request
{ "therapistId": "101", "remark": "请准时到达" }
// Response 200 { "code":0, "message":"派单成功" }
```

---

### 4.5 订单管理

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/merchant/order/list` | 订单列表（筛选）|
| GET | `/api/v1/merchant/order/{orderNo}/detail` | 订单详情 |
| GET | `/api/v1/merchant/order/{orderNo}/track` | 履约轨迹 |

---

### 4.6 财务对账

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/merchant/finance/summary` | 经营总览 |
| GET | `/api/v1/merchant/finance/settlements` | 结算单列表 |
| GET | `/api/v1/merchant/finance/entries` | 收支流水明细 |
| GET | `/api/v1/merchant/finance/income-trend` | 收入趋势 |

---

### 4.7 子账号管理（企业商户）

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/merchant/staff/list` | 子账号列表 |
| POST | `/api/v1/merchant/staff/create` | 创建子账号 |
| PUT | `/api/v1/merchant/staff/{id}` | 修改子账号 |
| DELETE | `/api/v1/merchant/staff/{id}` | 删除子账号 |
| GET | `/api/v1/merchant/info` | 商户信息 |
| PUT | `/api/v1/merchant/info` | 修改商户信息 |

---

## 5. 运营后台接口

### 5.1 登录

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/v1/admin/auth/login` | 运营账号登录 |
| GET | `/api/v1/admin/auth/profile` | 当前账号信息 |
| GET | `/api/v1/admin/auth/permissions` | 当前账号权限菜单 |

---

### 5.2 入驻审核

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/admin/audit/merchants` | 商户审核队列 |
| POST | `/api/v1/admin/merchant/{id}/audit` | 商户审核通过/驳回 |
| GET | `/api/v1/admin/audit/therapists` | 技师审核队列 |
| POST | `/api/v1/admin/therapist/{id}/audit` | 技师审核通过/驳回 |

---

### 5.3 用户管理

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/admin/user/list` | 用户列表（多维度筛选）|
| GET | `/api/v1/admin/user/{id}/detail` | 用户画像 |
| POST | `/api/v1/admin/user/{id}/status` | 冻结/解冻用户 |
| GET | `/api/v1/admin/user/{id}/orders` | 用户订单历史 |

---

### 5.4 技师与商户管理

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/admin/therapist/list` | 全平台技师 |
| POST | `/api/v1/admin/therapist/{id}/status` | 上下线/冻结技师 |
| GET | `/api/v1/admin/therapist/{id}/stats` | 技师绩效 |
| GET | `/api/v1/admin/merchant/list` | 全平台商户 |
| POST | `/api/v1/admin/merchant/{id}/status` | 冻结/解冻商户 |
| PUT | `/api/v1/admin/commission-tier/{id}` | 调整阶梯抽佣档位（`commission_tier_rule` 三档 50/45/40，07；v1.5 替代旧 `merchant/{id}/rate`——07 无商户扁平费率列）|

#### 技师资质预警（B12 健康证到期 · XXL-Job 每日扫表 · 联动 therapist_qualification valid_until 字段）

| 方法 | 路径 | 说明 | 调用方 |
|---|---|---|---|
| GET | `/api/v1/admin/qualification/expiring` | **技师资质到期预警队列**（B12：按剩余天数 30/15/7/3/0 五档预警 · 支持筛选 qual_type（1健康证/2技能证/3身份证/4培训合格）+ 技师姓名/城市 · 排序：剩余天数升 · 前置条件：audit_status=1已通过）| 运营后台资质管理页 |
| POST | `/api/v1/admin/qualification/exempt` | **临时豁免技师资质到期下线**（B12：运营强制恢复上线技师 · 最长7天 · 一次性 · audit_log 留痕 · 豁免到期重新进入过期处置）| 运营后台资质管理页 |

> **B12 健康证到期预警规则**：①XXL-Job 每日 06:00 扫 `therapist_qualification` 表（qual_type=1 健康证 + audit_status=1）· 计算 `valid_until - NOW()` 剩余天数；②触发阈值 30/15/7/3/0 天 → 生成 notification type=4(工单) 推运营后台 + 技师站内消息提醒续证；③过期（valid_until < NOW()）自动下线技师（therapist.status=0）+ P2 运营工单；④技师端一键跳转「我的资质」上传新证 → 重新审核 → 审核通过后自动恢复上线；⑤运营可手动豁免（audit_log 留痕 · 最长 7 天）；⑥01 §4.1 规则引擎新增 qual_expiry_compliance 合规模块记录。

#### 运营预警中心（B12 三类告警实时看板 · AlertService · M1 查询型）

| 方法 | 路径 | 说明 | 调用方 |
|---|---|---|---|
| GET | `/api/v1/admin/alerts` | **运营预警看板**（11 Week4 任务 5：3 类告警规则实时计算 · `alertType` = `THERAPIST_OFFLINE` 技师离线 / `CITY_BAD_REVIEW` 城市差评率 / `MERCHANT_REFUND_RATE` 商户月退款率 · 出参 `alertType`/`priority`/`targetId`/`targetName`/`metricValue`/`threshold`/`triggeredAt` · 权限 `cs:dashboard` · 不持久化告警记录（07 无告警表）· PagerDuty 对接 M2）| 运营后台预警中心页 |

---

### 5.5 派单调度

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/admin/order/pool` | 全量待派单池 |
| POST | `/api/v1/admin/order/{orderNo}/force-assign` | 强制指派 |
| POST | `/api/v1/admin/order/{orderNo}/cancel` | 强制取消 |
| GET | `/api/v1/admin/order/stats` | 派单效率统计 |

---

### 5.6 订单监控

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/admin/order/list` | 全量订单（筛选）|
| GET | `/api/v1/admin/order/{orderNo}/detail` | 订单详情 |
| GET | `/api/v1/admin/order/{orderNo}/full-track` | 完整履约轨迹 |
| GET | `/api/v1/admin/refund/list` | 退款工单 |
| POST | `/api/v1/admin/refund/{id}/audit` | 退款审核 |

---

### 5.7 财务管理

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/admin/finance/dashboard` | 经营看板 |
| GET | `/api/v1/admin/finance/payments` | 支付流水 |
| GET | `/api/v1/admin/finance/splits` | 分账记录 |
| GET | `/api/v1/admin/finance/settlements` | 结算单 |
| GET | `/api/v1/admin/finance/platform-income` | 平台收入报表 |

---

### 5.8 营销管理

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/v1/admin/coupon/template/create` | 创建优惠券模板 |
| PUT | `/api/v1/admin/coupon/template/{id}` | 修改/上下架模板 |
| GET | `/api/v1/admin/coupon/templates` | 模板列表 |
| POST | `/api/v1/admin/activity/create` | 创建营销活动 |
| PUT | `/api/v1/admin/activity/{id}` | 修改/启停活动 |
| GET | `/api/v1/admin/activity/list` | 活动列表 |
| PUT | `/api/v1/admin/activity/{id}/online` | 上线活动（含定时开始） |
| PUT | `/api/v1/admin/activity/{id}/offline` | 手动下线活动 |
| GET | `/api/v1/admin/activity/{id}/roi` | 活动 ROI 实时看板 |

---

### 5.9 内容审核

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/admin/review/list` | 评价列表（筛选）|
| POST | `/api/v1/admin/review/{id}/audit` | 审核评价（隐藏/删除）|
| GET | `/api/v1/admin/complaint/list` | 投诉工单 |
| POST | `/api/v1/admin/complaint/{id}/handle` | 处理投诉 |

---

### 5.10 风控

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/admin/risk/blacklist` | 黑名单 |
| POST | `/api/v1/admin/risk/blacklist/add` | 加黑名单 |
| DELETE | `/api/v1/admin/risk/blacklist/{id}` | 移出黑名单 |
| GET | `/api/v1/admin/risk/keyword` | 敏感词库 |
| POST | `/api/v1/admin/risk/keyword/batch` | 批量更新敏感词 |

---

### 5.11 系统管理

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/admin/sys/user/list` | 运营账号列表 |
| POST | `/api/v1/admin/sys/user/create` | 创建运营账号 |
| GET | `/api/v1/admin/sys/role/list` | 角色管理 |
| PUT | `/api/v1/admin/sys/role/{id}/permissions` | 分配权限 |
| GET | `/api/v1/admin/sys/dict/{type}` | 字典值 |
| PUT | `/api/v1/admin/sys/dict/{type}/batch` | 批量更新字典 |
| GET | `/api/v1/admin/sys/log/audit` | 操作审计日志 |
| POST | `/api/v1/admin/city/open` | 开通城市 |

---

### 5.13 城市配置扩展

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/admin/city/config` | 获取城市配置（状态机/灰度/业务参数） |
| PUT | `/api/v1/admin/city/config` | 更新城市配置 |
| POST | `/api/v1/admin/city/adjust-gray` | 灰度比例推进（1%→100%，需 OWNER+PM 双审） |
| POST | `/api/v1/admin/city/emergency-toggle` | 应急开关（暴雨/疫情暂停接单） |

---

### 5.14 AI 评价反作弊

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/admin/risk/cheat-detection/list` | 命中列表（按综合评分倒序） |
| POST | `/api/v1/admin/risk/cheat-detection/{id}/judge` | 人工判定（确认作弊/误报/继续观察） |
| POST | `/api/v1/admin/risk/cheat-detection/{id}/feedback` | 反馈学习（误报→模型迭代白名单） |
| PUT | `/api/v1/admin/risk/cheat-detection/config` | 阈值/权重配置（挂 sys_config，运行时调参） |

---

### 5.15 发票管理

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/admin/finance/invoice/list` | 发票申请列表（商户/用户） |
| POST | `/api/v1/admin/finance/invoice/apply` | 提交开票申请 |
| POST | `/api/v1/admin/finance/invoice/{id}/approve` | 审批通过 → 调用百望/航天接口 |
| POST | `/api/v1/admin/finance/invoice/red-void` | 红冲（退款/金额错/错开发票） |
| POST | `/api/v1/admin/finance/invoice/ocr-recognize` | OCR 识别扫描件 → 自动填充抬头/税号/金额 |

---

### 5.16 自定义报表（BI 级联）

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/v1/admin/report/custom/save` | 保存报表配置（维度+指标+筛选+图表类型） |
| GET | `/api/v1/admin/report/custom/list` | 我的/团队报表列表 |
| GET | `/api/v1/admin/report/custom/{id}` | 报表详情（含完整配置 JSON） |
| DELETE | `/api/v1/admin/report/custom/{id}` | 删除报表 |
| POST | `/api/v1/admin/report/custom/share-link` | 生成分享链接（7d/永久，可选密码） |
| POST | `/api/v1/admin/report/custom/subscribe` | 订阅定时推送（日/周/月+收件人+PDF/PNG） |
| POST | `/api/v1/admin/report/custom/export` | 导出（CSV/Excel/PDF） |

---

### 5.17 客服智能机器人（L1 接管）

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/admin/cs-bot/rules` | 规则列表（启用/暂停/命中统计） |
| POST | `/api/v1/admin/cs-bot/rules` | 创建规则 |
| PUT | `/api/v1/admin/cs-bot/rules/{id}` | 编辑规则 |
| DELETE | `/api/v1/admin/cs-bot/rules/{id}` | 删除规则 |
| POST | `/api/v1/admin/cs-bot/rules/{id}/toggle` | 启用/暂停规则 |
| POST | `/api/v1/admin/cs-bot/rules/test` | 规则测试器（输入文本→返回命中规则+回复） |
| GET | `/api/v1/admin/cs-bot/faq` | FAQ 列表 |
| POST | `/api/v1/admin/cs-bot/faq` | 批量导入 FAQ |
| POST | `/api/v1/admin/cs-bot/faq/sync` | 同步 FAQ 到向量检索引擎 |
| GET | `/api/v1/admin/cs-bot/session/list` | 机器人+人工会话双 Tab 列表 |
| POST | `/api/v1/admin/cs-bot/session/{id}/transfer-to-human` | 转接人工 |
| GET | `/api/v1/admin/cs-bot/kpi/overview` | KPI 看板（接管率/应答时间/满意度/升级率） |

---

### 5.18 AI 派单 2.0 + 抢单大厅

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/admin/dispatch/grab-pool` | 抢单大厅列表（WS 实时推送） |
| POST | `/api/v1/admin/dispatch/grab/assign` | 技师抢单确认 |
| GET | `/api/v1/admin/dispatch/ai-config/weights` | 获取算法因子权重配置 |
| PUT | `/api/v1/admin/dispatch/ai-config/weights` | 更新因子权重（权重和须=1.0；前端校验，超限拦截） |

---

### 5.19 AB Test / 灰度实验平台

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/v1/admin/experiment/create` | 创建实验（名称/分组/流量/目标指标） |
| PUT | `/api/v1/admin/experiment/{id}` | 编辑实验（仅草稿态允许修改） |
| POST | `/api/v1/admin/experiment/{id}/start` | 启动实验（流量分流生效） |
| POST | `/api/v1/admin/experiment/{id}/stop` | 提前终止 |
| POST | `/api/v1/admin/experiment/{id}/rollback` | 回滚（护栏指标触发/手动） |
| GET | `/api/v1/admin/experiment/{id}/dashboard` | 实时看板（分组对比+p 值+显著性） |
| GET | `/api/v1/admin/experiment/list` | 实验列表 |

---

### 5.20 技师处罚批量导入 + 复训调度

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/v1/admin/technician/punish/batch-import` | CSV 批量导入处罚（模板+校验+Preview） |
| GET | `/api/v1/admin/technician/punish/template-download` | 下载处罚导入模板 |
| GET | `/api/v1/admin/technician/training/list` | 复训任务列表 |
| POST | `/api/v1/admin/technician/training/create` | 创建复训任务（4 课时+考核题 20 道） |
| POST | `/api/v1/admin/technician/training/exam-submit` | 提交考核（≥80 分通过；不通过 7 天后重考） |
| GET | `/api/v1/admin/technician/training/dashboard` | 复训统计（通过率/不通过/待补考） |

---

### 5.21 工作台自定义布局

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/admin/dashboard/widget/list` | 可用卡片库（KPI/图表/待办） |
| POST | `/api/v1/admin/dashboard/layout/save` | 保存当前布局（12 列栅格，卡片 1-12 列×1-4 行） |
| GET | `/api/v1/admin/dashboard/layout/load` | 加载我的布局 |
| GET | `/api/v1/admin/dashboard/layout/templates` | 模板列表（个人/团队默认/时间触发切换） |
| GET | `/api/v1/admin/cs/l1/radar` | CS L1 雷达图 6 维评分（含 Top10% 对标红线） |

---

### 5.22 多主体分账（预留 · 二期）

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/admin/finance/multi-ledger/list` | 多主体分账流水（PLATFORM/MERCHANT/TECH/PARTNER） |
| POST | `/api/v1/admin/finance/multi-ledger/rule` | 创建分账规则（**二期**，当前只读预留） |

> 二期落地前仅 list 可用；rule 创建需 OWNER+财务双审 + 独立资金路由引擎。

---

### 5.23 呼叫中心（Call Center · 含录音/质检/坐席管理）

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/admin/cs/call/records` | 通话记录列表（多维度筛选+分页）|
| GET | `/api/v1/admin/cs/call/records/{id}` | 通话详情（录音播放地址+ASR文本+AI质检分）|
| POST | `/api/v1/admin/cs/call/records/{id}/ai-score` | 触发/重算 AI 质检 |
| GET | `/api/v1/admin/cs/call/records/{id}/asr` | ASR 转写全文+时间戳分段 |
| GET | `/api/v1/admin/cs/call/search` | 录音全文检索（关键字+维度筛选）|
| GET | `/api/v1/admin/cs/call/queues` | 实时队列状态（技能组+排队人数+最长等）|
| GET | `/api/v1/admin/cs/call/queues/{groupId}` | 某技能组排队明细 |
| GET | `/api/v1/admin/cs/call/agents/realtime` | 所有坐席实时状态聚合 |
| GET | `/api/v1/admin/cs/call/agent/{agentId}/status-log` | 坐席状态变更日志 |
| POST | `/api/v1/admin/cs/call/agent/{agentId}/force-signoff` | 强制坐席签出（OWNER）|
| PUT | `/api/v1/admin/cs/call/agent/{agentId}/status` | 强制切换坐席状态 |
| GET | `/api/v1/admin/cs/call/dashboard` | CS 实时大屏数据源 |
| POST | `/api/v1/admin/cs/call/transfer` | 会话/电话转接 |
| POST | `/api/v1/admin/cs/call/three-way` | 三方通话 |
| POST | `/api/v1/admin/cs/call/hold` | 保持/恢复 |
| POST | `/api/v1/admin/cs/call/record-download` | 录音文件下载（L2+/OWNER）|

---

### 5.24 IVR 配置（可视化流程编辑器）

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/admin/cs/ivr/flows` | IVR 流程列表 |
| POST | `/api/v1/admin/cs/ivr/flows` | 创建 IVR 流程 |
| PUT | `/api/v1/admin/cs/ivr/flows/{id}` | 修改流程定义 |
| PUT | `/api/v1/admin/cs/ivr/flows/{id}/publish` | 发布/下线 |
| PUT | `/api/v1/admin/cs/ivr/flows/{id}/archive` | 归档（保留历史版本）|
| GET | `/api/v1/admin/cs/ivr/flows/{id}/versions` | 流程版本历史 |
| GET | `/api/v1/admin/cs/ivr/flows/{id}/simulate` | IVR 流程模拟测试 |
| POST | `/api/v1/admin/cs/ivr/nodes` | 批量创建/更新节点（CRUD）|

---

### 5.25 外呼任务（回访/召回/问卷/通知 · G17 关闭）

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/admin/cs/outbound/tasks` | 外呼任务列表 |
| POST | `/api/v1/admin/cs/outbound/tasks` | 创建外呼任务（圈选人群+时段+重试）|
| PUT | `/api/v1/admin/cs/outbound/tasks/{id}` | 编辑任务 |
| PUT | `/api/v1/admin/cs/outbound/tasks/{id}/start` | 启动任务 |
| PUT | `/api/v1/admin/cs/outbound/tasks/{id}/pause` | 暂停任务 |
| PUT | `/api/v1/admin/cs/outbound/tasks/{id}/stop` | 终止任务 |
| GET | `/api/v1/admin/cs/outbound/tasks/{id}/details` | 明细进度（已呼/接通/成交）|
| GET | `/api/v1/admin/cs/outbound/tasks/{id}/stats` | 任务指标看板（接通率/转化率/人均产能）|

---

### 5.26 培训考试（课程+题库+考试+G18 关闭）

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/admin/cs/training/courses` | 课程列表 |
| POST | `/api/v1/admin/cs/training/courses` | 创建课程 |
| PUT | `/api/v1/admin/cs/training/courses/{id}` | 修改/停用 |
| GET | `/api/v1/admin/cs/training/questions` | 题库列表（按课程+题型+难度筛选）|
| POST | `/api/v1/admin/cs/training/questions` | 新增题目 |
| PUT | `/api/v1/admin/cs/training/questions/{id}` | 修改题目 |
| GET | `/api/v1/admin/cs/training/exams` | 考试记录（坐席+课程+分数+是否通过）|
| POST | `/api/v1/admin/cs/training/exams/start` | 发起考试 |
| POST | `/api/v1/admin/cs/training/exams/{id}/submit` | 提交答卷 |
| GET | `/api/v1/admin/cs/training/exams/{id}/result` | 阅卷结果 |
| GET | `/api/v1/admin/cs/training/agents/{agentId}/progress` | 坐席学习进度 |
| GET | `/api/v1/admin/cs/training/dashboard` | 培训 KPI（完成率/通过率/待复训）|

---

### 5.27 工单中心 + 三端 IM 入口（G3/B4 关闭）

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/admin/cs/tickets` | 工单列表（多维筛选）|
| POST | `/api/v1/admin/cs/tickets` | 创建工单 |
| GET | `/api/v1/admin/cs/tickets/{id}` | 工单详情（IM+录音+操作日志）|
| PUT | `/api/v1/admin/cs/tickets/{id}/accept` | 受理（90→91）|
| PUT | `/api/v1/admin/cs/tickets/{id}/evidence` | 发起举证（91→92）|
| PUT | `/api/v1/admin/cs/tickets/{id}/judge` | 裁决（92→93）|
| PUT | `/api/v1/admin/cs/tickets/{id}/execute` | 执行裁决（93→94）|
| PUT | `/api/v1/admin/cs/tickets/{id}/close` | 关闭（94→95）|
| PUT | `/api/v1/admin/cs/tickets/{id}/escalate` | 升级处理人 |
| PUT | `/api/v1/admin/cs/tickets/{id}/transfer` | 转接处理人 |
| POST | `/api/v1/admin/cs/tickets/{id}/merge` | 合并工单（30min同用户）|
| GET | `/api/v1/admin/cs/tickets/{id}/timeline` | 操作时间线 |
| GET | `/api/v1/admin/cs/tickets/{id}/satisfaction` | 满意度评价 |
| GET | `/api/v1/admin/cs/tickets/queue` | 工单分配队列 |
| GET | `/api/v1/admin/cs/tickets/stats` | 工单统计看板 |
| POST | `/api/v1/customer/cs/session` | C端创建会话 |
| GET | `/api/v1/customer/cs/session/{id}/messages` | C端历史消息 |
| POST | `/api/v1/customer/cs/session/{id}/send` | C端发消息 |
| POST | `/api/v1/customer/cs/session/{id}/rate` | C端评价会话（1-5星）|
| GET | `/api/v1/customer/cs/tickets` | C端我的工单 |
| POST | `/api/v1/customer/cs/tickets` | **C端创建工单（G3/B3 闭环）**（投诉/退款/咨询/建议 · 投诉自动关联当前订单号 · IM 会话自动创建 \| 类型/优先级字典见 14 `ticket_type`/`ticket_priority`）|
| GET | `/api/v1/customer/cs/tickets/{id}` | **C端工单详情（G3/B3 闭环）**（IM 会话消息 + 操作时间线 + 证据附件列表 · 权限：工单 owner / 平台运营）|
| POST | `/api/v1/customer/cs/tickets/{id}/attachment` | **C端上传证据附件（G3/B3 闭环）**（JPG/PNG 单文件≤10MB · MSS CDN · 写 `ticket.attachments` JSON，07 ticket 表已有该列）|
| POST | `/api/v1/therapist/cs/session` | 技师端创建会话 |
| POST | `/api/v1/merchant/cs/session` | 商户端创建会话 |

---

### 5.28 安全中心（G2 紧急联系人 + 一键报警 · 技师端 8 + C 端同构 8）

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/v1/therapist/safety/emergency-contacts` | 新增紧急联系人（上限3条，超返 400）|
| GET | `/api/v1/therapist/safety/emergency-contacts` | 我的紧急联系人列表 |
| PUT | `/api/v1/therapist/safety/emergency-contacts/{id}` | 编辑联系人 |
| DELETE | `/api/v1/therapist/safety/emergency-contacts/{id}` | 删除联系人 |
| POST | `/api/v1/therapist/safety/emergency-contacts/{id}/set-default` | 设为默认联系人 |
| POST | `/api/v1/therapist/safety/sos-alert` | **一键报警**（实时坐标+当前订单快照→创建 P0 工单 + 给默认联系人发短信）|
| POST | `/api/v1/therapist/safety/share-trip` | 行程分享（当前订单轨迹推送给默认联系人，含技师姓名/预计到达/实时位置）|
| GET | `/api/v1/therapist/safety/current-trip` | 获取当前进行中的订单（用于行程分享面板）|

> **权限映射**：紧急联系人 CRUD → `safety:contact`；一键报警 → `safety:sos`；行程分享 → `safety:share`（权限点见 14 v1.2 §7）。
>
> **一键报警流程**：①校验 status∈[2,5]（服务中订单）②写 `order_track`（eventType=9 报警态）③创建 `ticket`（type=EMERGENCY/P0 级 SLA=5min）④SMS 通知默认联系人（含技师姓名+实时坐标+最近地标）⑤回写 `cs_call_event` 进 WebSocket 推运营大屏。
>
> **施工时序（O-64 关闭）**：M1 分批——sos-alert 族 3 接口（sos-alert/share-trip/current-trip）待 order/ticket 两模块 api 契约就绪后施工；`safety_event` 表归 **xfdj-safety** 模块（独立安全域，不属 xfdj-ticket）；联系人 5 接口已施工不阻塞。

**C 端同构接口（v1.16 第 8 批补录 · 关闭 45 §8.2 O-6）**：C 端安全中心为 M1 已定页面（01 §安全 P1 · 44 §8.2-§8.3 · 09 §6.2.6 施工级线框），而 §1.2 鉴权为「按端前缀校验 token」——用户 token 无法调用 therapist 前缀路径，故补 `user` 前缀同构 8 接口。逻辑与上方技师端一致；`emergency_contact.user_id`→`user.id`（07 §2.14.4）在本族指登录用户本人，上限 3 条、默认 1 条（uk_user_default）。

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/v1/user/safety/emergency-contacts` | 新增紧急联系人（上限3条，超返 400；手机号 AES-256+KMS 加密存储）|
| GET | `/api/v1/user/safety/emergency-contacts` | 我的紧急联系人列表（展示仅姓名+关系+尾号脱敏，31 §7.1）|
| PUT | `/api/v1/user/safety/emergency-contacts/{id}` | 编辑联系人 |
| DELETE | `/api/v1/user/safety/emergency-contacts/{id}` | 删除联系人（删默认联系人需前端二次确认，09 §6.2.6）|
| POST | `/api/v1/user/safety/emergency-contacts/{id}/set-default` | 设为默认联系人（每用户最多 1 条默认）|
| POST | `/api/v1/user/safety/sos-alert` | **C 端一键报警**（校验 status∈[2,5] 同技师端流程①-⑤；长按 3s 触发 + 冷却 `safety.sos_cooldown_seconds`=120s（40 §25.3）；按 44 §8.3 SOP 短信通知**所有**紧急联系人（含实时位置短链）并自动创建 P0 工单）|
| POST | `/api/v1/user/safety/share-trip` | 行程分享（当前订单轨迹推送默认联系人：姓名+ETA+实时位置，间隔 `safety.share_interval_seconds`=300s）|
| GET | `/api/v1/user/safety/current-trip` | 获取当前进行中的订单（用于行程分享面板）|

> **C 端分流口径**：状态 6 及以后的报警走安全/客服工单链路（30 §5.2.8 · 05 第 7 批裁决⑧），**不调**本族 sos-alert；报警状态域不扩（05 ⑰ 维持 `status∈[2,5]` 唯一口径）。C 端不在 RBAC 权限点体系内，本族无 `safety:*` 权限点映射（同 §2 其余 user 接口）。参数键 `safety.*` 三项未入 35 清单/14.sql 种子 → 45 §8.2 新登记 O-11。

---

### 5.29 保险 · 夜间校验 · 行程安全 · 商户赋能（G1/G7/G21/G19 关闭）

| 方法 | 路径 | 说明 | 调用方 |
|---|---|---|---|
| POST | `/api/v1/admin/insurance/trigger` | **保险投保触发**（G1：订单支付成功后 MQ 消费本接口 · 保额=service_amount*系数（分）· 保费 200（分）落 `insurance_policy` 表 · 保单初始状态 UNDERWRITING=0 · 保险平台回调更新状态至 EFFECTIVE=1）| MQ consumer |
| GET | `/api/v1/admin/insurance/policy/{orderNo}` | **保单查询**（G1：按订单号查保单号/险种/保额/保费/状态 · 含理赔单号+金额+结论；C端用户等价 GET `/api/v1/user/insurance/policy/{orderNo}`）| 运营后台保险台账页 |
| POST | `/api/v1/admin/insurance/claim/apply` | **理赔申请**（G1：工单 type=COMPENSATION 提交后 · 生成 claim_no · 同步 insurance_policy 状态 CLAIMING=3 · 上传票据图片3张 · 保险平台回调 SETTLED=4/REJECTED=5）| 运营后台工单中心 |
| GET | `/api/v1/admin/insurance/dashboard` | **保险数据看板**（G1：今日投保/生效/理赔中/已赔付/拒赔 5口径 + 保额/保费 + 险种分布）| 运营后台保险台账页 |
| POST | `/api/v1/user/insurance/{policyNo}/claim` | **C 端用户发起理赔**（G1：用户侧报案接口 · 上传出险描述+票据图片（3张）· 生成 claim_no · 同步 insurance_policy 状态 CLAIMING=3 · 运营后台工单中心接单人工初审 → 保险平台回调 SETTLED/REJECTED · 用户端推送消息通知进度）| C端保险理赔页 |
| GET | `/api/v1/common/merchant/business-hours-check` | **营业时间校验**（G7：商户ID + 当前时段 → 是否在营业时间内；含夜间标记 night_enabled/night_start/night_end/surcharge_ratio；派单+C端下单前置校验）| C端下单前置 / 运营后台派单 |
| GET | `/api/v1/admin/order/{orderNo}/gps-trail` | **GPS 轨迹回放**（G21：订单维度 GPS 坐标序列 + 速度 + 时间戳 + 里程 · 支持时间范围筛选）| 运营后台订单详情 |
| POST | `/api/v1/admin/safety/off-route-alert` | **偏离路线预警处理**（G21：GPS 轨迹 vs 服务地址距离 > sys_config off_route_threshold_m → 安全事件工单(type=SAFETY_ALERT/P1) + WS cs_sla_alert 推送报警工作台）| 定时任务(5min) |
| GET | `/api/v1/admin/merchant/{id}/schedule-config` | **商户排班/绩效数据**（G19 第1组：技师排班出勤率 + 绩效得分 + 准时率 + 投诉率 · 日/周/月）| 运营后台（M1 代查）· 09 §6.2.9（商户自助视图 = M2） |
| GET | `/api/v1/admin/merchant/{id}/customer-retention` | **老客流失预警**（G19 第2组：30天未下单老客数 + 90天流失率 + 召回ROI · 导出流失明细）| 运营后台（M1 代查）· 09 §6.2.9（商户自助视图 = M2） |
| POST | `/api/v1/admin/merchant/{id}/pricing-suggest` | **定价建议**（G19 第3组：区域均价 + 自身评分 + 供需比 → 建议定价区间 · 采纳后更新 service.price）| 运营后台（M1 代查）· 09 §6.2.9（商户自助视图 = M2） |
| GET | `/api/v1/admin/merchant/{id}/business-report` | **商户经营报告**（G19 第4组：GMV/客单价/投诉率/评分趋势 · PDF 导出）| 运营后台（M1 代查）· 09 §6.2.9（商户自助视图 = M2） |

> **G1 保险闭环**：下单支付→MQ→insurance/trigger→保单 EFFECTIVE；出险→工单→claim/apply→CLAIMING→回调 SETTLED + 保险看板 dashboard/policy 可查。
>
> **G7 夜间规则**：business-hours-check 在 order/create 前置校验；夜间配置落 merchant.business_hours night_config JSON；25 状态机派单前营业时间校验节点。
>
> **G21 GPS 回放**：gps-trail 运营后台 5min 定时判定偏离 + P1 安全工单 + WS 经营大屏闪烁。
>
> **G19 商户赋能**：4 组接口（schedule-config/customer-retention/pricing-suggest/business-report）**第 7 批冲突⑨裁决**：路径/方法以本契约（/admin 前缀 + POST pricing-suggest + 绩效并入 schedule-config）为唯一权威；**M1 = 运营后台数据看板代查**，商户自助视图 = M2（44 §12.1 商户前缀/GET/独立绩效接口提案作废；原行注「40 §25.5」悬空已修——40 无 §25.5，视图落点 = 09 §6.2.9 赋能中心线框 + 39 商户后台 M2 规划）。

---

### 5.30 商户合同管理（B11 合同快照表 · 联动 07 v1.29 §2B merchant_contract 表）

| 方法 | 路径 | 说明 | 调用方 |
|---|---|---|---|
| GET | `/api/v1/admin/merchant/{id}/contract` | **商户合同详情**（合同编号/甲方-心飞平台/乙方-商户全称 · 签约日期+生效日期+到期日期 · 抽佣比例快照(platform_rate_snapshot)+出行费承担方(travel_fee_bearer)+券补贴承担方(coupon_subsidy_bearer)+平台补贴承担方(platform_subsidy_bearer) · 签署状态 status 0=草稿/1=生效/2=待续签/3=到期/4=终止 · 合同快照不可变 · 每次续签生成新版本+新合同号）| 运营后台商户详情 |
| POST | `/api/v1/admin/merchant/{id}/contract/draft` | **生成签约草稿**（合同编号 contract_no 自动生成 XF-CT-YYYYMMDD-NNN · PII字段加密写入 · audit_log 留痕 · status=0）| 运营后台商户入驻审批通过后 |
| POST | `/api/v1/admin/merchant/{id}/contract/sign` | **发起电子签署**（对接第三方电子签平台 · 双方签署完成后 status 1 · 合同快照PDF落MSS(signature_url) · 快照各列经 merchant_contract 行承载）| 运营后台商户入驻审批通过后 |
| GET | `/api/v1/admin/merchant/{id}/contract/pdf` | **合同 PDF 下载**（MSS CDN URL · 有效期30min · 权限：商户管理员+运营）| 商户后台 + 运营后台 |
| GET | `/api/v1/admin/merchant/{id}/contract/versions` | **合同版本历史**（合同变更全量快照 · 每版本不可变 · 含版本号+签署时间）| 运营后台商户详情 |

> **合同快照不可变原则**：一旦 status=1（已生效），任何条款修改须走"续签"流程（status=2→新合同号 version+1），原合同快照保留不可变更。

---

## 5.12 分账触发（内部 T+1 专用）  ← §10 引用此节

> 本节为 §10 中引用但正文此前缺失的内部接口定义。本接口由 **RocketMQ 定时消息主触发**（评价完成+24h 逐单投递）；XXL-Job 每 5 分钟扫表兜底补偿（扫 `order.status=8` + `split_record.is_split_done=0`）；运营可在「分账失败人工重试」时手动触发。**不暴露给 C 端 / 技师端**。

| 方法 | 路径 | 说明 | 调用方 |
|---|---|---|---|
| POST | `/api/v1/admin/order/{orderNo}/trigger-split` | **T+1 自动触发分账**（内部）；RocketMQ 定时消息主 + XXL-Job 兜底补偿 + 运营手工重试；成功置 `order.status=13` + `split_record.is_split_done=2` | RocketMQ / XXL-JOB / 运营后台"分账重试"按钮 |
| GET | `/api/v1/admin/order/{orderNo}/split-status` | 查询分账进度（含 SplitChannel 返回的 `channelSerialNo`） | 运营后台分账记录页 |

**`/trigger-split` 请求体** ：

```json
{
  "orderNo": "XF202610260001",
  "triggerSource": "CRON",
  "idempotencyKey": "split-20261026-XF202610260001-v1"
}
```

**成功响应**：

```json
{
  "code": 0,
  "data": {
    "orderNo": "XF202610260001",
    "status": 13,
    "channelSerialNo": "SPLIT20261026000042",
    "splitAmount": "10900",        // 金额单位:分，BIGINT，出参序列化为 String（10-§1）
    "platformCommission": "5450",  // 单位:分
    "splitTime": "2026-10-27 09:00:00.000"
  }
}
```

**失败响应**（按指数退避重试 → 超限进人工队列，见 20-§3.2）：

```json
{
  "code": 90019,
  "message": "分账通道调用失败：接收方余额不足（ERR_RECEIVER_BALANCE），将按指数退避重试",
  "data": {
    "retryable": true,
    "nextRetryAt": "2026-10-27 09:05:00.000",
    "failureReason": "ERR_RECEIVER_BALANCE"
  }
}
```

> v1.5：失败码由 20031 改为 **90019**（分账链路专用 90xxx 段，24 §6.2；20031 为 C 端话术码不适用本内部接口）。不可重试/超限进人工队列用 **90020**（MANUAL）。

**触发时序**（完整链路见 21-§2.4 + 23-§3.5 + 29-§5 + 11-Week5）：
1. **RocketMQ 定时消息 T+1 到点投递为主**（7→8 评价完成时投递定时消息，25 §2.1）；XXL-JOB 每 5 分钟扫 `order.status=8` 且 `split_record.is_split_done=0` 仅作**兜底**
2. RPC → 调 `OrderDomainService.triggerSplit(orderNo, idempotencyKey)`
3. 内部调 `SplitChannel.split(orderNo)`（SplitChannel 实现见 29-§4，含 WeChatSplitChannel / AgencySplitChannel）
4. 成功 → `split_record.is_split_done:=2`、`order.status:=13`（乐观锁 CAS），发 `TP_PAY_SPLIT_RESULT`（23 §2.2 权威 Topic）
5. 失败 → `split_record.is_split_done:=3`，按指数退避（5/10/20 分钟，最大 3 次），超限进人工队列

---

## 6. 公共接口

### 6.1 支付回调（外部调用本地）

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/v1/common/callback/wechat-pay` | 微信支付异步回调 |
| POST | `/api/v1/common/callback/wechat-refund` | 微信退款异步回调 |
| POST | `/api/v1/common/callback/wechat-split` | 微信分账异步回调 |

> 注：21 §4.1/§5.1 另定义 TIM `/callback/tim/{eventType}`、CMS `/callback/cms/{type}` 回调，属 M2/M3 IM/客服系统外部回调，**不计入 08 接口计数**（M1 无 IM/CS 真通道，35 #23 IM STUB）。

```json
// POST /api/v1/common/callback/wechat-pay (标准微信支付回调格式)
// 系统需验签、幂等处理后返回 acknowledged response
```

### 6.2 文件上传

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/v1/common/upload/image` | 图片上传（返回CDN URL）|
| POST | `/api/v1/common/upload/video` | 视频上传 |

### 6.3 字典公开接口

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/common/dict/{type}` | 公开字典（城市/类目/等级枚举）|
| GET | `/api/v1/common/city/open-list` | 已开通城市列表 |

### 6.4 地图/位置

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/common/location/regeo` | 经纬度逆地理编码 |
| GET | `/api/v1/common/location/search` | 地址搜索（腾讯位置）|

---

## 7. 位置上报 & 实时性

### 7.1 技师 GPS 位置上报

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/v1/therapist/location/report` | 技师位置后台定时上报 |

> **注**：该接口 QPS 高（所有在线技师每 30s 一次），需：
> - 单独限流 + Redis 缓存
> - 写入 Redis GEO（实时距离计算）+ MySQL（历史轨迹）双写
> - 不与高敏感交易接口争抢资源

### 7.2 IM WebSocket + 运营实时推送（替代轮询）

| 事件 | 路径 | 说明 |
|---|---|---|
| 建立连接 | `wss://host/ws/im?token=xxx` | 小程序/App 用 Socket.io 或原生 WebSocket |
| 建立运营后台连接 | `wss://host/ws/admin?token=xxx` | 运营后台专用通道（独立鉴权） |
| 发送消息 | event: `send_message` | C 端/技师端 IM |
| 接收消息 | event: `new_message` | C 端/技师端 IM |
| 信号通知 | event: `order_signal` | 订单状态变更推送 |
| **实时派单屏** | event: `dispatch_screen` | 派单监控大屏（10s 刷新统计数据） |
| **抢单池更新** | event: `grab_pool_update` | 抢单大厅新增/抢走（§5.18 M2） |
| **活动 ROI** | event: `activity_roi_realtime` | 活动 ROI 看板实时推进（§5.16 M2） |
| **反作弊告警** | event: `cheat_detection_alert` | 高风险命中（≥0.85）实时推送（§5.14 M2） |
| **城市配置变更** | event: `city_config_change` | 灰度推进/应急开关触发通知（§5.13 M2） |
| **实验回滚** | event: `experiment_rollback_alert` | 护栏指标触发自动回滚告警（§5.19 M2） |
| **CS 队列更新** | event: `cs_queue_update` | 技能组队列人数+最长等待（§5.23 M2）|
| **CS 坐席状态** | event: `cs_agent_status` | 坐席状态聚合（空闲/通话/小休/离线）（§5.23 M2）|
| **CS SLA 告警** | event: `cs_sla_alert` | 会话 SLA 进入黄色(<10min)/红色(<2min)（§5.27 M2）|
| **CS 呼叫事件** | event: `cs_call_event` | 呼入/呼出/挂断事件流（§5.23 M2）|

> 一期 M1：send_message / new_message / order_signal / dispatch_screen 四个事件；M2 第一批新增 5 事件（加粗标注）；M2 CS 第二批新增 4 事件（cs_queue_update / cs_agent_status / cs_sla_alert / cs_call_event）。WS 连接需带 token 鉴权，断线重连策略：指数退避（1/2/4/8 秒）+ 最大重试 5 次 → 降级轮询。

---

## 8. 接口设计约束汇总

| 约束 | 说明 |
|---|---|
| **幂等** | 支付、接单、抢单、派单必须幂等（业务键 + 唯一索引 + 防重 token）|
| **限流** | 一期：Sa-Token 拦截器 + Guava/Redisson RateLimiter（技师 GPS 上报独立限流）；二期：Sentinel 网关层 QPS 规则 |
| **鉴权** | 一期：Sa-Token 拦截器按端前缀校验 token → 模块内注解级权限；二期：Gateway(WebMvc) 前置校验 + 服务细粒度 |
| **版本** | URI 版本号（v1），不兼容变更升版本 |
| **RESTful** | 资源命名复数；HTTP 动词语义；不适用的用动词（`/calc`/ `/assign`）|
| **返回** | 统一 `code/message/data/traceId`；分页用 pageNum/pageSize |
| **跨域** | 小程序需配置 `允许域名`（公众号后台 + 小程序后台）|
| **安全** | 支付回调 HMAC 验签；用户身份信息统一脱敏（手机号/地址/身份证）|

---

## 9. 接口清单速览（按端 + 按节明细）

> v1.1 + v1.2 两次按节明细清点（§5.12 trigger-split 内部分账接口 + §7.1 位置上报接口 计入；`therapist/location/report` 在 §3.5 与 §7.1 为**同一接口**按唯一路径去重）。v1.5 复核：划线「一期不做」接口（balance-pay、/user/balance）**不计入**唯一计数。

### 9.1 按端汇总

| 端 | C 端 | 技师端 | 商户端 | 运营后台 | 公共 | 合计 |
|---|---|---|---|---|---|---|
| HTTP 接口数 | **78**（user 70 + customer 8；**v1.16 +8 C端 safety 同构**） | **42**（therapist，v1.14 前缀统一后；**v1.28 +order/list**） | **31**（merchant；**v1.25 +nearby-therapists**） | **192**（admin；**v1.25 +alerts**） | **10**（common） | **353** |

> **当前生效计数（v1.28）= 353 个唯一 HTTP 接口 + 13 个 WebSocket 事件 = 366 个服务端点入口**（v1.28 第 154 批 +1：therapist `GET /api/v1/therapist/order/list`；v1.25 第 72 批 O-82/O-83 关闭 +2：admin `GET /api/v1/admin/alerts` ＋ merchant `GET /api/v1/merchant/order/nearby-therapists`；v1.16 第 8 批 O-6 关闭 +8：§5.28 C 端 user/safety/* 同构接口；v1.15 第 7 批裁决转正 +3：C端 urge + 商户端 urge + home/review-feed；v1.14 逐项清点基线 339/352——旧 §9 明细累计格长期少记 9 行，实测正文 METHOD 行去重 339，原 330 作废；端别交叉 78+42+31+192+10 = 353 ✓）
>
> 计数轨迹：v1.4 实测存活 162；v1.5 新增 6 → 168；v1.6 M2 补位 59 → 227（含 WS 236）；v1.7 M2 CS 第二批补位 59 → 286（含 WS 299）；v1.8 技师安全中心+退款试算 6接口+§2.5升级 → 292（含 WS 305）；v1.9 个人中心+7（地址设默认1+足迹3+通知3）→ 299（含 WS 312）；v1.10 §5.29 保险/夜间/GPS/商户赋能 11接口 + §3.5 user-confirm-end + §2.5 confirm-start/end + §2.5 user/insurance/policy = +14 → 313（含 WS 326）；v1.11 B3 闭环 +3 C端投诉工单接口（POST创建/GET详情/POST附件）→ 316（含 WS 329）；**v1.13 PIPL 隐私权利 6 + C端理赔 1 · 323→330 · 联动 14 v1.4 新增5字典 + 19 §7 PIPL**；**v1.14 全文正文 METHOD 行 grep/awk 逐项重清点（含去重 `therapist/location/report` §3.5↔§7.1）→ 唯一 339 · 含 WS 端点 352 · 纠偏 330→339**（历史级差 227/286/292/299/313/316/323 各 HTTP 值经逐节复核，差额集中于旧 §9.2 分节行的累计式少记，本次起 §9.2 改为逐节实测值，累计格作废）；**v1.15 第 7 批裁决转正 +3（§2.5 C端 urge + §4.4 商户端 urge + §2.2 home/review-feed）→ 唯一 342 · 含 WS 端点 355**。

### 9.2 节明细（正文方法行实测矩阵，加合 = 唯一 353；v1.14 起改逐节实测，历史累计格作废）

| 章节 | 说明 | 接口行数（唯一） |
|---|---|---|
| §2 用户端（C） | 2.1 登录+实名 6 + 2.2 首页 6（**v1.15 +review-feed**）+ 2.3 找技师 5（**G11 详情追加**）+ 2.4 服务项目 2（**G12 sku_list**）+ 2.5 下单 12（**G6 scene_type/duration_minutes** + G9 **confirm-start/confirm-end**；**v1.15 +urge**；§2.7 跟踪行载于 §2.5 表内）+ 2.6 支付 2 + 2.8 评价 3 + 2.9 个人中心 23（G5 设默认 1 + G4 足迹 3 + G14 通知 3 + address/coupon 等 + v1.13 PIPL 六权利 6） | **59** |
| §3 技师端 | 3.1 认证入驻 4 + 3.2 入驻申请 3 + 3.3 工作台 3 + 3.4 接单 6（**v1.28 +order/list**）+ 3.5 履约 9（含 G9 用户端 confirm-start/confirm-end 2 行——user 前缀计入 C 端；location/report 与 §7.1 同一接口，按唯一路径归本节计 1）+ 3.6 排班 3 + 3.7 收入 2 + 3.8 资料管理 5 | **35** |
| §4 商户端 | 4.1-4.7（**v1.15 §4.4 +urge**；**v1.25 §4.4 +nearby-therapists**） | **30** |
| §5.1-§5.11 运营后台（M1 基线） | 5.1 登录 3 + 5.2 入驻审核 4 + 5.3 用户管理 4 + 5.4 技师与商户管理 9（含 **§5.4 补充 B12 资质预警 expiring/exempt 2** ＋ **v1.25 运营预警中心 alerts 1**）+ 5.5 派单调度 4 + 5.6 订单监控 5 + 5.7 财务管理 5 + 5.8 营销管理 9（**含 §5.8 活动扩展 online/offline/roi 3**）+ 5.9 内容审核 4 + 5.10 风控 5 + 5.11 系统管理 8 | **60** |
| §5.12 分账触发（内部 T+1） | trigger-split + split-status | **2** |
| §5.13-§5.22 运营后台（M2 扩展-第一批） | 4+4+5+7+12+4+7+6+5+2 全 10 模块 | **56** |
| §5.23 运营后台-CS 呼叫中心 | call/records+search+queues+agents+transfer+3way+hold+download | **16** |
| §5.24 运营后台-CS IVR 配置 | ivr/flows(CRUD+publish+archive+versions+simulate+nodes) | **8** |
| §5.25 运营后台-CS 外呼任务 | outbound/tasks(CRUD+start+pause+stop+details+stats) | **8** |
| §5.26 运营后台-CS 培训考试 | training/courses+questions+exams+agents+dashboard | **12** |
| §5.27 工单中心 + 三端 IM 入口（G3/B4） | admin 15（tickets 7态6操作+merge+timeline+satisfaction+queue+stats）+ customer 8（C端工单/创建/附件，B3 v1.11）+ therapist cs/session 1 + merchant cs/session 1 | **25** |
| §5.28 安全中心（G2 关闭） | therapist/safety/* 8（emergency-contacts CRUD+set-default + sos-alert + share-trip + current-trip；v1.14 起前缀统一 therapist）+ **user/safety/* 同构 8（v1.16 第 8 批 O-6 补录）** | **16** |
| §5.29 保险/夜间/GPS/商户赋能（G1/G7/G21/G19 关闭） | admin 10 + user 理赔 1（v1.13）+ common business-hours-check 1（G7） | **12** |
| §5.30 商户合同管理（B11 关闭） | contract 详情/草稿/电子签署/PDF/版本历史 | **5** |
| §6 公共接口 | 6.1 支付回调 3 + 6.2 文件上传 2 + 6.3 字典 2 + 6.4 地图/位置 2 | **9** |
| §7.1 技师 GPS 位置上报 | 与 §3.5 location/report 同一接口，去重后计 0 | **0（去重）** |
| **合计** | 59+35+30+60+2+56+16+8+8+12+25+16+12+5+9+0 = | **353** |

> 校验：59+35+30+60+2+56+16+8+8+12+25+16+12+5+9 = **353 唯一 HTTP 接口** ✓（v1.14 基线 grep/awk 逐行实测 339，v1.15 第 7 批 +3，v1.16 第 8 批 +8，v1.25 第 72 批 +2，v1.28 第 154 批 +1；`therapist/location/report` §3.5↔§7.1 同一接口去重计 1；划线「一期不做」2 行不计入；与 §9.1 端别交叉 78+42+31+192+10 = 353 ✓）。历史累计式（51+7+3+1…=323/330 诸式）因分节归属错位与少记 9 行作废，纠偏见文末 v1.14 变更记录。

> 其它文档同步清单（v1.12：313→323）：00-README / 12-文件管理 / 07 v1.12 / 33 / 40 已联动同步

---

## 10. 接口与状态机关联

| order.status | 可调用接口（对齐 25-§2.2） | 触发方 |
|---|---|---|
| 0 待支付 | cancel、pay | C端/系统（超时 15min 自动取消→12）；0→1 实际由 wechat-pay 回调驱动（§6.1，25 §2.1）|
| 1 待接单 | assign、reassign、reject（商户拒单→12）、grab、force-assign（运营强制指派 1→2）、urge（C端催单，§2.7）、cancel（C 端按 25 §4.3 分档退→12）| 商户/技师/运营/系统（10min 未接单自动取消→12，全款退+赠券）|
| 2 已派单 | accept（指派单确认 2→2 自环）、reject（技师拒接→回 1 待接单池）、depart、reassign、urge（C端+商户催技师）、cancel | 技师/商户/C端 |
| 3 技师出发 | arrive、urge（C端+商户催技师） | 技师/系统（超 60min 未到→9 售后中）|
| 4 已到达 | start | 技师 |
| 5 服务中 | complete、extend、extend-confirm（用户确认加时补差，5→5 生效）| 技师/C端 |
| 6 待用户确认(G9) | confirm-start(→6a)、confirm-end(→7 · 幂等兜底：confirm_status=0 时自动补发 confirm-start 0→1)、confirm-timeout(24h·→7)、refund-apply | C端/系统（24h 未确认自动通过→7）|
| 7 已完成 | refund-apply（售后）、trigger-settle（RocketMQ 定时消息 T+1：24h 无售后申请自动 7→8，XXL-Job 每 5min 扫表兜底）| C端/系统自动 |
| 8 待分账 | trigger-split（成功→13）、refund-apply（售后冻结分账→9）；分账失败**保持 8** 并挂 MANUAL 人工队列 | 系统/运营/C端 |
| 9 售后中 | refund-audit（退款审核通过→10）、complaint-handle（resolve 部分退款→回 8 / 全额退款→10 / 恢复→7）、force-stop（服务异常终止，适用 5/6→9）| 运营 |
| 10 退款中 | wechat-refund-callback（回调成功→11）| 系统（微信回调）|
| 11 已退款 | — 终态 | — |
| 12 已取消 | — 终态 | — |
| 13 已分账 | complaint-handle（售后成立→9，佣金冲正 rollback）| 运营 |

> **AI 开发提示（对齐 25 v1.13，共 14 态 0-13）**：6 待用户确认(G9)→7 由 confirm-end(用户主动·幂等兜底)+confirm-timeout(24h系统触发)完成；7→8 由 **RocketMQ 定时消息 T+1** 触发（24h 无售后申请自动进入）；G9 验收通过后 48h 未评由系统自动 5 星好评→7(已完成·评价附属)；8→13 由 `[POST /api/v1/admin/order/{orderNo}/trigger-split]`（内部分账接口，见 §5.12）成功触发；8→9 由售后申请 `refund-apply` 触发（冻结分账）；9→8 部分退款回环（佣金按退款后金额重算）；13→9 售后回退走 `rollback()` 佣金冲正；**分账失败保持 8** 并挂 MANUAL 人工队列（分账运维失败≠售后事件，绝不自动降级）。每个状态转换必须在 `order_status_log` 留痕；非法状态转换返回错误码 `20007`（订单状态不允许该操作，24-§3）。

---

## 修订记录

| 版本 | 日期 | 说明 |
|---|---|---|
| v1.28 | 2026-11-19 | **第 154 批 技师端 5 页对接缺口收口（用户拍板补接口；+1 唯一 HTTP：352→353 · 端点 365→366 · WS 13 不变）**：①§3.4 新增 `GET /api/v1/therapist/order/list?status=&page=&pageSize=`——38 §3.3 订单中心「进行中/已完成/已取消」三 Tab 原无数据源（§3.4 仅有 `new-pool`=status 1 与 `dispatch-list`=status 2），复用 `DispatchOrderResp` 出参、仅返回本技师订单、`PageResult` 分页，后端 `DispatchService#listByTherapist` + `TherapistOrderController#list` 同步实现；②§3.6 排班查询补 `date` 单日口径与 `startDate`+`endDate` ≤31 天区间约束注（无新端点，`getScheduleRange` 已实现）；③§3.5 extend 补入参 `addMinutes`（15–180、15 的整数倍）与出参 `orderNo`/`addMinutes`/`amount` 字段注（无新端点）；④§9.1 端别 therapist 41→**42**、合计 352→**353**，§9.2 §3 行 34→**35**、合计/校验式 353 ✓，生效行 366 端点。联动 45 §8 O-96（含收入页「今日/本周」无契约、技师端无登录页/登出契约等 4 项待裁登记） |
| v1.27 | 2026-11-17 | **第 145 批现行段旧指针校准（无新接口/新表/新错误码/新参数，计数全不变）**：§5.28 data-export 07 v1.24→v1.29、§5.30 标题 07 v1.12→v1.29 机械校准为现行。联动 05 §7、45 §8.2 O-91 |
| v1.26 | 2026-11-17 | **第 144 批现行段旧指针校准（无新接口/表/错误码/参数，接口计数 352 HTTP/365 端点/WS13 全不变）**：§9 AI 开发提示「对齐 25 v1.2，共 14 态 0-13」→「对齐 25 v1.12」。纯指针刷新、正文零改动。（v1.5–v1.25 均未单列变更行） |
| v1.3 | 2026-10-26 | 设计文档冲突全量修复第 2 批：①§1.4 错误码表整体作废，改为唯一引用 24-错误码完整字典（旧码迁移映射见 24-§6.1；§10 旧码 1002→20007）；②全文 JSON 示例雪花 ID 字段 String 化（C-15）；③金额字段统一单位「分」+ BIGINT、出参序列化为 String（C07/C-23），含 originalPrice/travelFeeRule/splitAmount 等；④业务单号前缀 XD→XF（C23，§5.12）；⑤§10 状态机对齐 25 v1.2：14 态 0-13、7→8 RocketMQ 定时消息 T+1（24h 无售后自动进入）、6 态 48h 自动 5 星好评、8→13 trigger-split 成功、9 态 complaint-handle 部分退款回环、13→9 售后佣金冲正回退、分账失败保持 8 挂 MANUAL 人工队列；⑥时间示例统一 yyyy-MM-dd HH:mm:ss.SSS；⑦§9 接口计数复核仍为 166（无变化） |
| v1.4 | 2026-10-26 | 删除技师端 `POST /api/v1/therapist/income/withdraw` 与商户端 `POST /api/v1/merchant/finance/withdraw` 两个提现接口（平台无钱包/提现体系，05 §1.3；资金由微信侧 T+1 自动结算）；接口计数 166→**164**（§3 技师 32→31、§4 商户 29→28），00/01/11/12/17/18 六文档同步；§3.7 收入节补无提现说明 |
| v1.5 | 2026-10-26 | 第 5 批交叉审查（09×08 双向对照 + 三角一致性）：①**计数纠偏**：划线「一期不做」接口不计入，实测存活 162；新增 6 个 C 端接口（auth/logout、auth/real-name、order/{orderNo}/privacy-call 虚拟号、address/{id} PUT+DELETE、message/unread-count）→ **168**（§9 全表重算，§9.2 明细 4 处同步）；②§3 章头补 M1 商户端代操作双主体鉴权拍板注（05 §7）；③§2.7 track 事件扩 5 值（0=已接单/4=服务结束）；④§2.6 补 pay/wechat-jsapi 分工 + M1 Mock 通道说明；⑤§5.4 rate→commission-tier/{id}（对齐 07 无商户扁平费率列）；⑥§5.12 失败示例 20031→90019（24 §6.2 分账专用段）+ topic_order_split_done→TP_PAY_SPLIT_RESULT；⑦§10 状态机补 accept/reject 自环与回池、force-assign、C 端状态 1 取消、refund-audit、force-stop |
| v1.6 | 2026-10-26 | **M2 接口补位（对齐 40-§19-§20 M2 短板修复）**：①§5.8 活动扩展 3 接口（online/offline/roi）；②新增 §5.13-§5.22 共 10 模块 56 接口（城市配置扩展 4/AI 反作弊 4/发票 5/自定义报表 7/客服机器人 12/派单 2.0 4/AB Test 7/处罚复训 6/工作台布局 5/多主体分账 2）；③§9.1 运营后台 56→115、合计 168→**227** 唯一 HTTP；④§9.2 节明细加 §5.8 活动扩展(+3)+§5.13-§5.22 M2(+56) 两行，校验公式全改 227；⑤§7.2 WebSocket 推扩展为「IM + 运营实时推送」，新增运营后台独立通道 ws/admin + M1 派单大屏事件 dispatch_screen + M2 5 事件（grab_pool_update/activity_roi_realtime/cheat_detection_alert/city_config_change/experiment_rollback_alert）+ 断线重连指数退避策略；⑥WS 事件计数 3→9；⑦40-§20 补录差异标注 $comment（08 已存在的活动/评价/投诉/风控敏感词/城市开通路径不再重复计数） |
| v1.7 | 2026-10-26 | **M2 CS 客服系统接口补位（对齐 41-客服系统能力升级 + 07 v1.9 11 新表 + G3/G17/G18/B4 关闭）**：①新增 §5.23 呼叫中心 16 接口（call/records+search+queues+agents+transfer+3way+hold+download+cs/call/dashboard）；②新增 §5.24 IVR 配置 8 接口（ivr/flows CRUD+publish/archive/versions+simulate+nodes）；③新增 §5.25 外呼任务 8 接口（outbound/tasks CRUD+start/pause/stop+details+stats·G17 关闭）；④新增 §5.26 培训考试 12 接口（training/courses+questions+exams+agents+dashboard·G18 关闭）；⑤新增 §5.27 工单中心 15 接口（tickets 7态6操作+merge+timeline+satisfaction+queue+stats·G3 关闭）+ 三端 IM 入口 7 接口（C端4+技师1+商户1+工单中心1·B4 关闭）；⑥§9.1 运营后台 115→**169**/合计 227→**286** 唯一 HTTP / WS 事件 9→**13**（合计 299 端点）；⑦§7.2 追加 4 CS WS Topic（cs_queue_update/cs_agent_status/cs_sla_alert/cs_call_event）；⑧§9.2 节明细追加 §5.23-§5.27 五行 + 三端IM 三行，校验公式 286 |
| v1.8 | 2026-10-27 | **G2 技师安全中心 + G8 退款规则产品化（+6 新接口路径，+8 行计数 · 286→292 · 联动 07 v1.10 + 40 §25 + 25 v1.5 §2）**：①新增 §5.28 技师端安全中心 8 接口（safety/emergency-contacts CRUD+set-default + 一键报警 sos-alert + 行程分享 share-trip + 当前订单 current-trip · G2 关闭）；②§2.5 cancel/refund-apply 升级出参 `refundAmount` 试算（按 07 v1.10 `refund_rule` 规则表档位 + 01 §4.1 四档阈值 · G8 关闭）；③§9.1 技师端 31→40（+8 安全中心 +1 IM）/ 合计 286→**292** / WS 13→**13**（合计 305 端点）；④§9.2 节明细追加 §5.28 行（+8），校验公式 292；⑤§10 状态机补 eventType=9 报警态（对齐 25 v1.5 §2） |
| **v1.9** | **2026-10-27** | **G4 足迹 + G5 地址设默认 + G14 消息中心 C端（+7接口 · 292→299 · 联动 30个人中心入口 + 14 notification_type字典种子 + 09/36 UI映射）**：①§2.9 个人中心新增 7 接口——address/{id}/set-default 设默认地址（G5）+ footprint/list+POST 上报+DELETE 删除 足迹3接口（G4 · 30天TTL · 幂等key=userId+type+targetId+date · memory不落库 + 项目/技师浏览记录）+ notification/list+read-all+unread-count 通知3接口（G14 · 5类 [售后/系统/活动/工单/退款] · 角标红点分组计数）；②§9.1 用户端 44→**51**（+7个人中心）/ 合计 292→**299** / WS 13 不变（合计 312 端点）；③§9.2 §2 行数 44→51，校验公式 299；④对齐 14 v1.2 §3 `notification_type` 字典种子（6类：after_sale/system/activity/ticket/refund/announce；**现行 5 类，announce 已移除，见 08 §2.9 notification/list/ 07 notification 行956**）；⑤联动 30 个人中心入口 + 09/36 通知中心页 UI 映射 |
| **v1.10** | **2026-10-27** | **G1 保险 + G6 场景 + G7 夜间 + G9 验收双确认 + G11 技师丰富 + G12 多时长 SKU + G21 行程安全 + G19 商户赋能（+14接口 · 299→313 · 联动 07 v1.11 + 40 §25.4-§25.7 + 25 v1.6 + 01 v1.7 + 31 v1.3 + 36 §5）**：①新增 §5.29 保险/夜间校验/行程安全/商户赋能 11 接口……|
| **v1.11** | **2026-10-27** | **B3 闭环：补 C 端投诉工单 3 接口（+3 · 313→316）**：①§5.27 工单中心追加——`POST /customer/cs/tickets`（C端创建 · 投诉/退款/咨询/建议 · 投诉自动关联当前订单号 · IM 会话自动创建）+ `GET /customer/cs/tickets/{id}`（工单详情 · IM+时间线+附件 · owner/运营鉴权）+ `POST /customer/cs/tickets/{id}/attachment`（证据附件 · JPG/PNG≤10MB · MSS CDN）；②§9.1 用户端 55→**58**/合计 313→**316**（WS 329 端点）；③§9.2 CS行 +7，校验 316 |
| **v1.13** | **2026-10-29** | **PIPL 隐私权利 6 接口 + C端理赔 1 接口（+7接口 · 323→330 · 联动 19 §7 PIPL + G1 保险闭环 + 14 新增 safety_event_type/priority/insurance_type/status/refund_audit_level 字典）**：①新增 §2.9 C端 `POST /api/v1/user/privacy/data-export` 数据可携权 + `POST account-deactivate` 账户注销权 + `GET data-summary` 查阅权 + `PUT consent-revoke` 撤回同意权 + `DELETE delete-data` 删除权 + `POST profile-edit-request` 更正权（PIPL/GDPR 六项权利一次到位）；②新增 §5.29 `POST /api/v1/user/insurance/{policyNo}/claim` C端用户发起理赔（G1 用户侧报案）；③§9.1 计数 323→**330**（端点 336→343 · WS 事件 13 不变；后经查 v1.14 逐项清点纠偏为 339/352）；④§9.2 追加 §2.9(+6)+§5.29(+1)，校验 330 |
| **v1.14** | **2026-11-04** | **§9 计数表崩坏纠偏 + 技师端前缀统一（330→339 · 343→352 · 联动 07 v1.14 + 25 v1.7 + 05 §1.1 therapist 权威前缀裁决）**：①**逐项清点方法**：awk 扫正文 L76-1246 全部 METHOD 表格行（`^\|(GET\|POST\|PUT\|DELETE\|PATCH)\|`）共 340 行，METHOD+PATH 全局去重后 **339**（唯一重复 `POST /api/v1/therapist/location/report` 为 §3.5↔§7.1 同一接口）；划线「一期不做」2 行（balance-pay/user/balance）天然不入式；§8 无方法行。②旧 §9 崩坏现场：§9.1 合计格 323 与同表生效行 330/343 并存矛盾，§9.2 合计式实加 341、校验式实加 347、标题「唯一 286」三处互斥——**判定累计式分节归属长期漂移少记 9 行，以实测 339 为准纠偏**（+9 集中于 §5.1-§5.11 基线 54+3→实测 59、§5.27 15→25、§2 51→57 等分节行少记/双记）；§9.1 重写为端别实测（68+41+29+191+10=339 ✓）、§9.2 改为逐节实测矩阵（57+34+28+59+2+56+16+8+8+12+25+8+12+5+9=339 ✓）；生效行 339 HTTP + 13 WS = **352 端点**；头部同步 330/343→339/352。③头部 v1.6/v1.7/v1.8 级差勘正 234/293/301→**236/299/305**、v1.8「8接口」→「6接口」——以变更记录明细与 WS 链（v1.6 期 WS=9，v1.7 +4→13，此后恒 13）交叉验证为准。④技师端前缀统一：§5.27 cs/session 1 行 + §5.28 safety 8 行，共 **9 处 `/api/v1/technician/`→`/api/v1/therapist/`**（05 号曾裁决 tech 前缀作废、§1.1 权威前缀 therapist；admin 侧 `/api/v1/admin/technician/punish|training` 6 行为运营后台资源名，与 07 表 technician_punish/technician_training 对齐，**不改**）；改名后去重清点仍 339 无碰撞。⑤L1334 v1.13 行「WS 336 端点不变」口径修正为「端点 336→343 · WS 事件 13 不变」并加纠偏注。⑥§5.28 sos-alert「创建 P0 工单」为 25 v1.7 报警分流拆分的权威依据（25 侧 9d 行同步 SOS→P0 / GPS偏离→P1） |
| **v1.15** | **2026-11-04** | **第 7 批裁决转正：05 §7 待办⑭⑮补契约关闭（+3 唯一 HTTP：339→342 · 端点 352→355 · WS 13 不变）**：①§2.5 新增 C端 `POST /api/v1/user/order/{orderNo}/urge` 催单（规则详块载 §2.7：status∈[1,3]、同订单 1次/5min Redis SETNX 超限 10004、写 order_event+通知商户/技师、零状态迁移）；②§4.4 新增商户端 `POST /api/v1/merchant/order/{orderNo}/urge` 催技师（status∈[2,3]、同频控、key 前缀区分主体）；③§2.2 新增 `GET /api/v1/user/home/review-feed` 首页评价瀑布流（36 第 6 批「M1 静态精选」降级方案由正式契约替代；星级≥4+≥15字+敏感词过滤+昵称脱敏最小露出+Redis 5min）；④§10 状态×接口矩阵 1/2/3 行追加 urge；⑤§9.1/§9.2/生效行/计数轨迹同步 342/355（端别 70+41+30+191+10 ✓、节明细 59+34+29+… ✓）；⑥联动 05 §7 第 7 批裁决行（⑭⑮补契约关闭、⑯⑰⑱不放行/维持现口径关闭）与 30/36/37/39 引用回改；⑦**第 7 批冲突闭环（05 §7 续裁决行 ①-⑪）**：§2.5 create 行 scene_type 带号纠偏 0-4/id96-100→**1-5/id80-84**（对齐 14.sql 种子）；§3.5 confirm-start 语义按 25 纠偏为 **6→6a 验收发起**（早期 4→5/60s 提案作废）；§5.29 G19 四接口调用方列「商户后台 · 40 §25.5」悬空修复→**运营后台 M1 代查 · 09 §6.2.9（商户自助 M2）**（计数与端点不变）|
| **v1.16** | **2026-11-04** | **第 8 批缺口闭环：O-6 处置——补录 C 端安全中心同构契约（+8 唯一 HTTP：342→350 · 端点 355→363 · WS 13 不变）**：①§5.28 标题改「安全中心（技师端 8 + C 端同构 8）」，追加 `user` 前缀 8 接口（emergency-contacts POST/GET/PUT/DELETE/set-default 5 + sos-alert + share-trip + current-trip）——依据：01 §安全 P1 · 44 §8.2 C 端安全中心一级页 · 09 §6.2.6 M1 施工级线框五行 ⚠ 契约待补；08 §1.2「按端前缀校验 token」使用户 token 无法调 therapist 路径，同构补录为唯一合规解（§5.29 C 端等价理赔接口同判例）；②写表口径沿用 07 `emergency_contact.user_id`→`user.id`（本表用户/技师共用，C 端族指登录用户本人），上限 3 条/默认 1 条 uk_user_default 不变；③sos-alert 状态域维持 ⑰ `status∈[2,5]` 不扩，短信接收人按 44 §8.3 C 端 SOP=所有联系人（技师端=默认联系人，两端用途差异非冲突）；分流注明确状态 6+ 走 30 §5.2.8 工单链路不调本族；④§9.1 端别 C 端 70→**78**、合计 342→**350**、生效行 355→**363**；§9.2 §5.28 行 8→**16**、校验式 342→350 ✓；头部同步；⑤联动 05 §7 第 8 批裁决行（O-6 关闭 + 第 1 批待办⑦ C 端 SOS 缺口一并收口）、09 §6.2.6 路径列回写转正、45 §8.2 O-6 关闭 + O-11 新登记（`safety.sos_cooldown_seconds`/`sos_grace_seconds`/`share_interval_seconds` 三参数 40 §25.3 有默认值但未入 35 清单/14.sql 种子） |
| **v1.17** | **2026-11-10** | **O-22 闭环配套（仅留痕表名文字纠错 · 接口计数 350 HTTP/363 端点/WS 13 全不变 · 第 36 批）**：§2.5 行512 `POST /user/order/{orderNo}/confirm-end` 副作用原写「写 `order_event`」，但 07 全库无 order_event 表（发明表名），纠为 **写 `order_status_log`（event=confirm_end，07 §2）**——G9 验收双确认 6→6a→7 的留痕统一归 order_status_log（07 v1.17 已补 event 枚举 confirm_start/confirm_end/confirm_timeout 与 order 表三列 confirm_status/confirm_start_time/confirm_end_time）；confirm_status 字段契约（0未确认/1用户确认中/2用户已确认/3超时默认通过、幂等兜底 0→1→2）与路径、入参、出参一律不变。**遗留另登记 O-43**：行351 urge 催单副作用同样引用 `order_event`（type=urge），因 urge 零状态迁移、是否入 order_status_log 自环留痕属 G9 域外独立设计判断，本批不动、待裁。联动 07 v1.17、25 v1.8、45 v1.22、05 v3.15 |
| **v1.18** | **2026-11-11** | **O-43 关闭（45 §8.2 台账 · 第 44 批 · 接口计数 350 HTTP/363 端点/WS 13 全不变 · 零接口增删）**：用户拍板方案②——认定 urge 催单非状态事件、不入状态日志。①§2.7 副作用删发明表 `order_event`（type=urge；07 全库无此表，25 §2 零状态迁移无对应转换边、order_status_log 的 event 枚举无 urge 值），改为**无库表写入**：催单留痕＝Redis 频控 key（TTL 300s 自然过期）＋订阅消息通知（受理商户；已派单状态 2/3 同步通知技师；M1 订阅消息 Mock 口径、M2 IM 接入后并行），23 §2 注册的 19 个 Topic 无 urge 项故不绑 MQ Topic、不发明事件枚举；②两处频控 key 合规化补 `xfdj:` 前缀（AGENTS §3.9、10 §5 强制前缀＋TTL）：C 端 `order:urge:{orderNo}`→`xfdj:order:urge:{orderNo}`、商户 `order:urge:m:{orderNo}`→`xfdj:order:urge:m:{orderNo}`（保留 `m` 主体区分设计，TTL 300s 即 1 次/5min 频控不变）；③路径/入参/出参/状态域 [1,3] 与 [2,3]/错误码（20007、10004）/urgeCount·nextUrgeAfterSec 响应一律不变。v1.17 行自登记的「遗留另登记 O-43……待裁」本批关闭。联动 45 v1.30、05 v3.23、00/12 v6.20 |
| **v1.19** | **2026-11-11** | **O-38① 关闭（45 §8.2 台账 · 第 46 批 · 接口计数 350 HTTP/363 端点/WS 13 全不变 · 零接口增删）**：用户拍板 token 绝对有效期＝7 天（604800 秒）、走 `application.yml` 的 `sa-token.timeout` 框架级配置（不进 35 `sys_config`）。①§2.1 mini-login 响应示例 `expiresIn` 7200→604800 并补注「实际取 `StpLogic.getTokenTimeout()` 动态回填、禁硬编码」；②字段名/类型/路径/出入参一律不变，仅示例数值与说明文字。历史「7 天（01/30）vs 2 小时（32、本示例旧值 7200）」两歧收口为 7 天。联动 01 v1.24、26/27 v2.2、30 v1.9、32 v1.6、45 v1.32、05 v3.25、00/12 v6.22 |
| **v1.20** | **2026-11-14** | **第 67 批审查修复（P0-11 字段名/承载纠错，无接口增删/计数不变）**：①§5.27 工单附件「写 ticket_attachment 关联表（07 v1.9 DDL 已含）」→「写 `ticket.attachments` JSON，07 ticket 表已有该列」（07 全库无 ticket_attachment 表）；②§2.9 data-export「写 request_id + status」→「写 `audit_queue`（request_type=data_export，07 v1.24 PIPL 三表之一）」；③§5.30 合同快照字段名对齐 07 merchant_contract——`taking_rate/coupon_subsidy_share/platform_subsidy/contract_snapshot_json`→`platform_rate_snapshot/coupon_subsidy_bearer/platform_subsidy_bearer`（PDF 落 `signature_url`）。接口计数 350 HTTP/363 端点/WS13 全不变。联动 45 §8 O-70、05 §7 |
| **v1.22** | **2026-11-14** | **第 68 批 O-64 关闭（用户拍板甲案，无接口增删/计数不变）**：§5.28 一键报警流程后加「施工时序」注——M1 分批（sos-alert 族 3 接口待 order/ticket api 就绪后施工）、`safety_event` 表归 **xfdj-safety** 模块（独立安全域，不属 xfdj-ticket）、联系人 5 接口已施工不阻塞。接口计数 350 HTTP/363 端点/WS13 全不变。联动 05 §7、45 §8.2 O-64 转 ✅ |
| **v1.21** | **2026-11-14** | **第 67 批 P0-4 保险金额分制收口**：§2.2 创建订单出参 `insurance_premium` 保费 ¥2→200（分）；§5.29 投保触发「保额=service_amount*系数 · 保费¥2」→「保额=service_amount*系数（分）· 保费 200（分）」（对齐 07 v1.26 insurance_policy BIGINT 分）。接口计数 350 HTTP/363 端点/WS13 全不变。联动 45 §8 O-70、05 §7 |
| **v1.23** | **2026-11-14** | **第 69 批 O-72 收口（运营端接口鉴权实现收口说明，无接口增删/计数不变）**：§1.2 鉴权口径「运营后台 = Bearer Token（运营账号，`/api/v1/admin/**`）」本就正确，本次架构审查发现的是实现层缺陷——order/catalog/ticket 三模块 7 个运营 Controller 共 29 处 `@SaCheckLogin` 误用默认 C 端登录态（`StpUtil`），致任意 C 端用户可越权访问运营接口。代码侧修法：`StpAdminUtil` 下沉 xfdj-starter、29 处收口 `@SaCheckLogin(type="admin")`、`SaTokenConfig` 增 `/api/v1/admin/**` 全局兜底拦截、新增结构门禁 `AdminApiAuthStructureTests`。**本文件正文零改动**，接口计数 350 HTTP/363 端点/WS13 全不变。联动 05 v3.46、45 v1.53 |
| **v1.24** | **2026-11-14** | **第 71 批 O-77~O-81 架构审查第二批收口（O-78 配套：§3.1 认证入驻补契约＋§3 双主体实现口径；O-79 路径对齐说明；无接口增删/计数不变）**：①§3.1 认证入驻补 4 接口契约（`sms-send`/`login`/`mini-login`/`face-verify`，字段全部复用 §2.1 C 端口径、不新增发明字段）；②§3 章头 M1 双主体拍板补「商户代操作目标技师 = `X-Therapist-Id` 参数、归属校验失败 30006」实现口径（对齐 05 §7 第 71 批 O-78）；③O-79 代码路径与本文档对齐 6 处（`/schedules`·`/dispatch-list`·`/new-pool`·`/quality/{qualType}`·`/{orderNo}/detail`·`/customer/cs/tickets`），admin `GET /api/v1/admin/alerts` 与 merchant `GET /api/v1/merchant/order/nearby-therapists` 2 处代码路径未被本文档收录、按 AGENTS §3.1 登记 45 §8.2 O-82/O-83 待裁（本文件不擅自增录）；④接口计数 350 HTTP/363 端点/WS13 全不变。联动 45 v1.55、05 v3.48 |
| **v1.25** | **2026-11-14** | **第 72 批 O-82/O-83/O-84 收口（用户全选甲案：补契约 + 扩枚举 + 补 GEH；+2 唯一 HTTP：350→352 · 端点 363→365 · WS 13 不变）**：①**O-82**：§5.4 新增「运营预警中心」子块补录 `GET /api/v1/admin/alerts`（11 Week4 任务 5 三类告警实时看板 · `alertType`=THERAPIST_OFFLINE/CITY_BAD_REVIEW/MERCHANT_REFUND_RATE · 出参 7 字段 · 权限 `cs:dashboard` · 不持久化告警记录（07 无告警表）· PagerDuty 对接 M2）；②**O-83**：§4.4 补录 `GET /api/v1/merchant/order/nearby-therapists`（Redis GEO 检索 · 入参 `longitude`/`latitude`/`radiusKm`（默认 5）· 出参 `therapistId`/`name`/`distance`/`onlineStatus`/`level` · 派单辅助、零状态迁移）；③**O-84②**：§3 章头「M1 双主体」留痕口径落地——`order_status_log.operator_type` 扩枚举 **`6=MERCHANT_DELEGATE`**（07 v1.28 行602/行2001、25 v1.12 附录A 同步注释；代码 `OperatorType` + `FulfillmentServiceImpl`/`DispatchServiceImpl` 技师侧 7 处 `fire` 按 `TherapistContext.isMerchantDelegate()` 传值：代操作记 `MERCHANT_DELEGATE`+商户 ID，技师本人仍记 `THERAPIST`+技师 ID）；④**O-84①**：GEH 补 `NotLoginException`→20001/401（`AuthErrorCode`，common pom provided 引 `sa-token-core`）——**本文件正文零改动**（08 §1.2/24 §3 口径本就正确，属实现层缺陷）；⑤§9.1 端别商户 30→**31**、运营 191→**192**、合计 350→**352**、生效行 363→**365**；§9.2 §4 行 29→**30**、§5.1-§5.11 行 59→**60**、校验式 352 ✓。联动 45 v1.56、05 v3.49、00/12 v6.45、07 v1.28、25 v1.12 |

---
