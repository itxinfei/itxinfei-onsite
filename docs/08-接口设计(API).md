# 心飞到家 · 接口设计（API）

> 版本 v1.5　日期 2026-10-26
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
    "expiresIn": 7200,
    "isNewUser": true,
    "userId": "12345"   // 雪花 ID，出参序列化为 String（10-§2）
  }
}
```

---

### 2.2 首页

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/user/home/banners` | Banner 列表 |
| GET | `/api/v1/user/home/categories` | 服务类目树 |
| GET | `/api/v1/user/home/recommend` | 推荐技师/项目 |
| GET | `/api/v1/user/home/cities` | 已开通城市列表 |
| GET | `/api/v1/user/home/announcements` | 公告/消息 |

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

---

### 2.3 找技师（核心）

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/user/therapist/list` | LBS 技师列表（筛选/排序）|
| GET | `/api/v1/user/therapist/{id}` | 技师详情（含评价）|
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
| GET | `/api/v1/user/service/{id}` | 项目详情 |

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
    "reviewRating": 4.8
  }
}
```

---

### 2.5 下单

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/v1/user/order/calc` | 费用试算（不下单）|
| POST | `/api/v1/user/order/create` | 创建订单（冻结券；一期无储值，05 §1.3）|
| GET | `/api/v1/user/order/{orderNo}` | 订单详情 |
| GET | `/api/v1/user/order/list` | 我的订单列表（按状态筛选）|
| POST | `/api/v1/user/order/{orderNo}/cancel` | 取消订单 |
| POST | `/api/v1/user/order/{orderNo}/pay` | 发起支付 |
| POST | `/api/v1/user/order/{orderNo}/extend-confirm` | 确认加时/加项补差价（配合技师端 extend，走补差价支付单）|
| POST | `/api/v1/user/order/{orderNo}/confirm-complete` | 确认服务完成 |
| POST | `/api/v1/user/order/{orderNo}/refund-apply` | 退款申请 |
| POST | `/api/v1/user/order/{orderNo}/privacy-call` | 虚拟号拨打（隐私号 AXB，写 `privacy_number_bind`；返回临时中转号，24 码 90013）|
| GET | `/api/v1/user/order/{orderNo}/track` | 履约轨迹（含 GPS）|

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

> `eventType` 枚举（v1.5 扩为 5 值，与 §3.4 accept / §3.5 complete 上报对齐）：**0=已接单 / 1=出发 / 2=到达 / 3=服务开始 / 4=服务结束**；0 与 4 由接单/完成上报联动写入（不依赖 GPS），坐标为 null 合法。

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
| GET | `/api/v1/user/coupon/list` | 我的优惠券 |
| ~~GET~~ | ~~`/api/v1/user/balance`~~ | ~~一期不做（平台无钱包/余额，05 §1.3）；代码层面不实现~~ |
| POST | `/api/v1/user/favorite/toggle` | 收藏/取消收藏技师 |
| GET | `/api/v1/user/favorite/list` | 我的收藏技师 |
| GET | `/api/v1/user/message/unread-count` | 消息未读数（消息 Tab 红点）|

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
| POST | `/api/v1/therapist/order/{orderNo}/extend` | 发起加时/加项（生成补差价单，待用户 `extend-confirm` 确认支付后生效）|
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
| GET | `/api/v1/therapist/schedule?startDate=2026-10-27&endDate=2026-11-02` | 本周排班 |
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

## 5.12 分账触发（内部 T+1 专用）  ← §10 引用此节

> 本节为 §10 中引用但正文此前缺失的内部接口定义。本接口由 XXL-JOB 定时任务每 5 分钟自动触发（扫 `order.status=8` + `split_record.is_split_done=0`），或运营在「分账失败人工重试」时手动触发。**不暴露给 C 端 / 技师端**。

| 方法 | 路径 | 说明 | 调用方 |
|---|---|---|---|
| POST | `/api/v1/admin/order/{orderNo}/trigger-split` | **T+1 自动触发分账**（内部）；成功置 `order.status=13` + `split_record.is_split_done=2` | XXL-JOB / 运营后台"分账重试"按钮 |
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

### 7.2 IM WebSocket（可选，替代轮询）

| 事件 | 路径 | 说明 |
|---|---|---|
| 建立连接 | `wss://host/ws/im?token=xxx` | 小程序/App 用 Socket.io 或原生 WebSocket |
| 发送消息 | event: `send_message` | |
| 接收消息 | event: `new_message` | |
| 信号通知 | event: `order_signal` | 订单状态变更推送（替代小程序订阅消息）|

> 一期可先用「轮询 + 微信订阅消息」，IM 深度放 P1。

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
| HTTP 接口数 | 44 | 31 | 28 | 56（§5.1-§5.12） | 9（含回调 3） | **168** |

> **当前生效计数（v1.5）= 168 唯一 HTTP 接口 + 3 个 WebSocket 事件 = 171 个服务端点入口**
>
> 计数轨迹：v1.4 实测存活 162（其中 C 端 38：40 减 2 个「代码层面不实现」的划线接口）；v1.5 新增 6 个 C 端接口（logout、real-name、privacy-call、地址 PUT/DELETE、unread-count）→ **168**。营销活动/领券/Excel 导出为 M3（09 有入口、08 暂不承载）。

### 9.2 节明细（等价矩阵，加合 = 唯一 168）

| 章节 | 说明 | 接口行数 |
|---|---|---|
| §2 用户端（C） | 2.1 登录+实名+2.2 首页+2.3 找技师+2.4 服务项目+2.5 下单+2.6 支付+2.7 跟踪+2.8 评价+2.9 个人中心 | **44**（38 存活 + v1.5 新增 6；划线 balance-pay 与 /user/balance 不计） |
| §3 技师端 | 3.1 认证入驻+3.2 入驻申请+3.3 工作台+3.4 接单+3.5 履约+3.6 排班+3.7 收入+3.8 资料管理 | **31**（其中 §3.5「履约」的 therapist/location/report 与 §7.1 为**同一接口**，计 1 行） |
| §4 商户端 | 4.1 登录与入驻+4.2 技师管理+4.3 项目管理+4.4 接单派单+4.5 订单管理+4.6 财务对账+4.7 子账号管理 | **28** |
| §5.1-§5.11 运营后台（对外） | 5.1 登录+5.2 入驻审核+5.3 用户+5.4 技师商户+5.5 派单+5.6 订单监控+5.7 财务+5.8 营销+5.9 内容审核+5.10 风控+5.11 系统管理 | **54**（5.1=3、5.2=4、5.3=4、5.4=6、5.5=4、5.6=6、5.7=5、5.8=6、5.9=4、5.10=5、5.11=8；§5.4 rate 行已改 commission-tier，数不变） |
| §5.12 分账触发（内部）| trigger-split + split-status（**不暴露给 C 端/技师端**） | **2** |
| §6 公共 | 6.1 支付/退款/分账回调（3）+6.2 文件上传（2）+6.3 字典+城市（2）+6.4 地图逆地理+地址搜索（2） | **9** |
| **合计**（按唯一接口行） | | **168** |

> 校验：§2(44) + §3(31) + §4(28) + §5(54+2=56) + §6(9) = **168 唯一 HTTP 接口** ✓（§7.1 location/report 与 §3.5 同一接口，已在 §3 去重计 31 中，不重复计入）
>
> 其它文档同步清单（v1.5：164→168）：00-README / 01-需求 / 11-开发计划 / 12-文件管理 / 17-测试策略 / 18-灰度发布（13 已无计数引用）

---

## 10. 接口与状态机关联

| order.status | 可调用接口（对齐 25-§2.2） | 触发方 |
|---|---|---|
| 0 待支付 | cancel、pay | C端/系统（超时 15min 自动取消→12）；0→1 实际由 wechat-pay 回调驱动（§6.1，25 §2.1）|
| 1 待接单 | assign、reassign、reject（商户拒单→12）、grab、force-assign（运营强制指派 1→2）、cancel（C 端按 25 §4.3 分档退→12）| 商户/技师/运营/系统（10min 未接单自动取消→12，全款退+赠券）|
| 2 已派单 | accept（指派单确认 2→2 自环）、reject（技师拒接→回 1 待接单池）、depart、reassign、cancel | 技师/商户/C端 |
| 3 技师出发 | arrive | 技师/系统（超 60min 未到→9 售后中）|
| 4 已到达 | start | 技师 |
| 5 服务中 | complete、extend、extend-confirm（用户确认加时补差，5→5 生效）| 技师/C端 |
| 6 待评价 | confirm-complete、review-submit、refund-apply | C端/系统（48h 未评自动 5 星好评→7）|
| 7 已完成 | refund-apply（售后）、trigger-settle（RocketMQ 定时消息 T+1：24h 无售后申请自动 7→8，XXL-Job 每 5min 扫表兜底）| C端/系统自动 |
| 8 待分账 | trigger-split（成功→13）、refund-apply（售后冻结分账→9）；分账失败**保持 8** 并挂 MANUAL 人工队列 | 系统/运营/C端 |
| 9 售后中 | refund-audit（退款审核通过→10）、complaint-handle（resolve 部分退款→回 8 / 全额退款→10 / 恢复→7）、force-stop（服务异常终止，适用 5/6→9）| 运营 |
| 10 退款中 | wechat-refund-callback（回调成功→11）| 系统（微信回调）|
| 11 已退款 | — 终态 | — |
| 12 已取消 | — 终态 | — |
| 13 已分账 | complaint-handle（售后成立→9，佣金冲正 rollback）| 运营 |

> **AI 开发提示（对齐 25 v1.2，共 14 态 0-13）**：6→7 评价完成后，7→8 由 **RocketMQ 定时消息 T+1** 触发（24h 无售后申请自动进入；6 待评价 48h 超时由系统自动 5 星好评）；8→13 由 `[POST /api/v1/admin/order/{orderNo}/trigger-split]`（内部分账接口，见 §5.12）成功触发；8→9 由售后申请 `refund-apply` 触发（冻结分账）；9→8 部分退款回环（佣金按退款后金额重算）；13→9 售后回退走 `rollback()` 佣金冲正；**分账失败保持 8** 并挂 MANUAL 人工队列（分账运维失败≠售后事件，绝不自动降级）。每个状态转换必须在 `order_status_log` 留痕；非法状态转换返回错误码 `20007`（订单状态不允许该操作，24-§3）。

---

## 修订记录

| 版本 | 日期 | 说明 |
|---|---|---|
| v1.3 | 2026-10-26 | 设计文档冲突全量修复第 2 批：①§1.4 错误码表整体作废，改为唯一引用 24-错误码完整字典（旧码迁移映射见 24-§6.1；§10 旧码 1002→20007）；②全文 JSON 示例雪花 ID 字段 String 化（C-15）；③金额字段统一单位「分」+ BIGINT、出参序列化为 String（C07/C-23），含 originalPrice/travelFeeRule/splitAmount 等；④业务单号前缀 XD→XF（C23，§5.12）；⑤§10 状态机对齐 25 v1.2：14 态 0-13、7→8 RocketMQ 定时消息 T+1（24h 无售后自动进入）、6 态 48h 自动 5 星好评、8→13 trigger-split 成功、9 态 complaint-handle 部分退款回环、13→9 售后佣金冲正回退、分账失败保持 8 挂 MANUAL 人工队列；⑥时间示例统一 yyyy-MM-dd HH:mm:ss.SSS；⑦§9 接口计数复核仍为 166（无变化） |
| v1.4 | 2026-10-26 | 删除技师端 `POST /api/v1/therapist/income/withdraw` 与商户端 `POST /api/v1/merchant/finance/withdraw` 两个提现接口（平台无钱包/提现体系，05 §1.3；资金由微信侧 T+1 自动结算）；接口计数 166→**164**（§3 技师 32→31、§4 商户 29→28），00/01/11/12/17/18 六文档同步；§3.7 收入节补无提现说明 |
| v1.5 | 2026-10-26 | 第 5 批交叉审查（09×08 双向对照 + 三角一致性）：①**计数纠偏**：划线「一期不做」接口不计入，实测存活 162；新增 6 个 C 端接口（auth/logout、auth/real-name、order/{orderNo}/privacy-call 虚拟号、address/{id} PUT+DELETE、message/unread-count）→ **168**（§9 全表重算，§9.2 明细 4 处同步）；②§3 章头补 M1 商户端代操作双主体鉴权拍板注（05 §7）；③§2.7 track 事件扩 5 值（0=已接单/4=服务结束）；④§2.6 补 pay/wechat-jsapi 分工 + M1 Mock 通道说明；⑤§5.4 rate→commission-tier/{id}（对齐 07 无商户扁平费率列）；⑥§5.12 失败示例 20031→90019（24 §6.2 分账专用段）+ topic_order_split_done→TP_PAY_SPLIT_RESULT；⑦§10 状态机补 accept/reject 自环与回池、force-assign、C 端状态 1 取消、refund-audit、force-stop |

---
