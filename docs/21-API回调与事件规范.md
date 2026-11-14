# 心飞到家 · API 回调与事件规范

> 版本 v1.3　日期 2026-10-26
> 定位：第三方回调、WebSocket IM 事件、推送事件的接入规范——签名校验、入参出参格式、安全策略、测试方法。
> 依赖：[08-接口设计(API)](08–接口设计(API).md) · [15-第三方对接手册](15-第三方对接手册.md) · [10-工程规范与开发约定](10-工程规范与开发约定.md)
> 冲突裁决：本文档扩展 15-§2 微信支付对接中回调细节、§6 IM 对接中 WebSocket 事件格式；与 15/08 不冲突，仅在颗粒度上补充。若本文档入参与官方文档不一致，以微信支付/腾讯云 IM 官方文档为准，并触发本文档更新。

---

## 1. 微信支付回调

### 1.1 回调 URL 规范

```
POST https://api.xfdj.com/api/v1/common/callback/wechat-pay
```

| 参数 | 值 | 说明 |
|---|---|---|
| 域名 | `api.xfdj.com` | 公网可达，HTTPS 强制 |
| 路径 | `/api/v1/common/callback/wechat-pay` | 统一挂在 common 模块下（08 §6.1 权威） |
| 证书 | 需配置 `apiclient_key.pem` | 退款查询等子请求需要 |
| 超时 | 微信支付要求 5s 内返回 HTTP 200 | 业务逻辑需异步化处理 |

### 1.2 验签算法分步伪码

微信支付 APIv3 回调验签依赖：APIv3 Key + 随机串 + 时间戳 + 请求体 → signature。

```
WECHATPAY_API_V3_KEY = "your-apiv3-key-here"
WECHATPAY_MCH_ID     = "1234567890"
WECHATPAY_SERIAL_NO  = "A1B2C3D4E5F6..."

// 步骤 1：从回调 header 中提取关键字段
timestamp    = request.getHeader("Wechatpay-Timestamp")   // 10 位 Unix 时间戳
nonce        = request.getHeader("Wechatpay-Nonce")       // 随机串（32 字符以内）
 signatureIn = request.getHeader("Wechatpay-Signature")   // 平台签名字符串（Base64）
  serialNoIn = request.getHeader("Wechatpay-Serial")      // 平台证书序列号
 requestBody = request.getRawBody()                       // 原始请求体（未做任何反序列化）

// 步骤 2：构造待签名字符串
 message = timestamp + "\n"
         + nonce     + "\n"
         + requestBody + "\n"

// 步骤 3：按 Wechatpay-Serial 查平台证书/公钥，用 SHA256withRSA 验签
 //    ⚠️ 验签用「平台证书/公钥」+ SHA256withRSA，**不是** APIv3 Key + HMAC-SHA256
 //    （APIv3 Key 仅用于步骤 5 的 AES-256-GCM 解密 resource.ciphertext）
 platformPublicKey = platformCertManager.getPublicKey(serialNoIn)   // 平台证书公钥
 if (platformPublicKey == null) {
     throw CertificateException("不受信任的平台证书序列号: " + serialNoIn)
 }

 signatureVerifier = Signature.getInstance("SHA256withRSA")
 signatureVerifier.initVerify(platformPublicKey)                    // 公钥验平台签名
 signatureVerifier.update(message.getBytes(UTF-8))                 // message = timestamp\nnonce\nbody
 if (!signatureVerifier.verify(Base64.decode(signatureIn))) {
     throw SignatureException("回调签名验证失败（SHA256withRSA 验签不通过）")
 }

// 步骤 4：校验时间戳（防重放，容忍 ±5 分钟）
 if (abs(当前Unix时间 - timestamp) > 300) {
     throw ReplayException("回调时间戳超出容忍窗口")
 }

// 步骤 5：验签通过后，用 APIv3 Key 做 AES-256-GCM 解密 resource.ciphertext
 //    仅此步骤使用 APIv3 Key；验签（步骤 3）用的是平台证书/公钥，两者分离
 resource = AES-256-GCM.decrypt(
     key        = WECHATPAY_API_V3_KEY.getBytes(UTF-8),
     iv         = parseNonce(notification.resource.nonce),
     aad        = notification.resource.associated_data,
     ciphertext = Base64.decode(notification.resource.ciphertext)
 )
```

```java
// Java 实现（依赖 wechatpay-java SDK）
@PostMapping("/wechat-pay")  // 完整路径 /api/v1/common/callback/wechat-pay（08 §6.1 权威，无 /notify 后缀）
public Map<String, String> handleWechatPayCallback(
        @RequestHeader("Wechatpay-Signature") String signature,
        @RequestHeader("Wechatpay-Timestamp") String timestamp,
        @RequestHeader("Wechatpay-Nonce") String nonce,
        @RequestHeader("Wechatpay-Serial") String serial,
        @RequestBody String body) {

    // 构造 VerifyParam（SDK 内部完成序列号信任链 + 验签 + 时间窗口校验）
    VerificationRequest verifyReq = new VerificationRequest(body, timestamp, nonce, signature, serial);
    boolean valid = verifier.verify(verifyReq);
    if (!valid) {
        log.warn("微信回调验签失败: serial={}, timestamp={}", serial, timestamp);
        return Map.of("code", "FAIL", "message", "签名验证失败");
    }

    // 验签通过，解析业务体
    NotificationParser parser = new NotificationParser(verifier);
    Transaction tx = parser.parse(body, Transaction.class);
    callbackAppService.handlePaymentSuccess(tx);

    return Map.of("code", "SUCCESS", "message", "OK");
}
```

### 1.3 幂等回调处理流程

微信支付可能因网络抖动重复推送同一笔支付成功通知。回调处理器必须实现幂等逻辑。

```mermaid
sequenceDiagram
    participant W as 微信支付
    participant C as 回调接口<br/>(Controller)
    participant A as 回调应用服务<br/>(ApplicationService)
    participant R as Redis
    participant DB as 数据库

    W->>C: POST /api/v1/common/callback/wechat-pay (signature+body)
    C->>C: 验签（SHA256withRSA，平台证书公钥）
    alt 验签失败
        C-->>W: {code: FAIL, message: 验签失败}
    end

    C->>A: handlePaymentSuccess(tx)
    A->>R: SETNX xfdj:pay:idem:{outTradeNo} EX 86400
    alt key 已存在（重复推送）
        R-->>A: 0（已处理）
        A-->>C: {code: SUCCESS, message: OK（幂等跳过）}
        C-->>W: {code: SUCCESS}
    else key 不存在（首次推送）
        R-->>A: 1（设置成功）
        A->>DB: 查询订单 by outTradeNo
        alt 订单状态已为 PAID
            DB-->>A: 已是终态（并发覆盖读场景）
            A-->>C: {code: SUCCESS}（最终幂等）
        else
            A->>DB: 更新订单状态→PAID
            A->>DB: 写入 pay_record（支付流水）
            A-->>C: {code: SUCCESS}（处理完成）
        end
        C-->>W: {code: SUCCESS}
    end

    Note over W,R: 应答必须在 5s 内返回<br/>否则微信会重试 5 次
```

### 1.4 幂等键设计

- **Key**：`xfdj:pay:idem:{outTradeNo}`（微信支付商户订单号）
- **TTL**：`24 小时`
- 返回 `0`（key 已存在）时直接应答 `{code: SUCCESS}`，不执行后续业务逻辑。
- 若 SETNX 因 Redis 故障失败，降级策略为查库判断订单当前状态。

---

## 2. 核身回调（微信人脸 / 腾讯 CI）

### 2.1 触发时机

| 事件 | 触发条件 |
|---|---|
| 开始核身 | 技师在小程序端点击「人脸识别」，商户端调起核身 SDK |
| 核身失败 | 活体检测未通过、证件 OCR 比对失败、超时 |
| 核身成功 | 人脸 + 身份证二要素比对通过，返回标准/等级分数 |

### 2.2 入参示例 JSON

```json
{
  "SdkRequest": true,
  "CallbackCommand": "FaceVerify.Callback",
  "VerifyResult": 0,
  "LiveRate": "95",
  "Similarity": "88.5",
  "IdCard": "110***********1234",
  "Name": "张*三",
  "OrderNo": "XFKVF202610260001",
  "VerifyTime": 1729900800,
  "ErrorMsg": "",
  "IdcardNation": "",
  "VideoId": "v_xxxxx"
}
```

### 2.3 出参格式

```json
{
  "Code": "Success",
  "CallBackCommand": "FaceVerify.Callback",
  "Msg": "ok",
  "VerifyResult": 0,
  "OrderId": "XFKVF202610260001"
}
```

### 2.4 处理要点

- `VerifyResult = 0` 表示通过，需将 `therapist.face_verify_status` 更新为 `PASSED`。
- `IdCard` 和 `Name` 已在回调前由腾讯 CI 脱敏，**禁止在日志中完整打印**。
- 核身失败时不做入库记录，仅播报前端引导重试。
- 核身通过 24 小时内有效，超时需重新核身。

---

## 3. 第三方分账结果回调

### 3.1 URL

```
POST https://api.xfdj.com/api/v1/common/callback/wechat-split
```

> 回调路径以 08 §6.1 为唯一权威。

### 3.2 回调字段清单

| 字段 | 类型 | 说明 |
|---|---|---|
| `return_code` | String | SUCCESS / FAIL |
| `result_code` | String | SUCCESS / FAIL |
| `out_order_no` | String | 商户分账单号 |
| `order_id` | String | 微信分账单号 |
| `status` | String | PROCESSING / SUCCESS / FAIL / CANCEL |
| `status_change_time` | String | 状态变更时间 (rfc3339) |
| `fail_reason` | String | 失败原因枚举（status=FAIL 时非空） |
| `receivers` | Array | 分账接收方结果列表 |

```json
{
  "return_code": "SUCCESS",
  "result_code": "SUCCESS",
  "out_order_no": "XFSP202610260001",
  "order_id": "301474060520261026001",
  "status": "SUCCESS",
  "status_change_time": "2026-10-26T14:30:00+08:00",
  "fail_reason": "",
  "receivers": [
    {
      "type": "MERCHANT",
      "account": "162512345678",
      "amount": 8500,
      "description": "技师佣金分配",
      "result": "SUCCESS",
      "finish_time": "2026-10-26T14:30:01+08:00",
      "fail_reason": ""
    }
  ]
}
```

### 3.3 三种场景处理差异

| 场景 | status | 处理逻辑 |
|---|---|---|
| **资金到账** | SUCCESS | 更新 `split_record.is_split_done=2`（SUCCESS），写入 `settle_time`，推送结算通知给商户 App |
| **分账失败** | FAIL | 更新 `split_record.is_split_done=3`（FAILED），由补偿任务重试（最多 3 次，29 §5.1）；仍失败则转人工处理 |
| **分账回滚** | CANCEL | 触发资金回滚：接收方账户扣减对应金额 → 退回分账发起方；更新 `split_record.is_split_done=6`（ROLLBACK）；同步更新订单结算状态 |

补偿任务伪码：

```java
@Scheduled(fixedDelay = 300_000)
public void retryFailedSplit() {
    List<SplitRecord> failedList = splitMapper.selectList(
        new LambdaQueryWrapper<SplitRecord>()
            .eq(SplitRecord::getStatus, SplitStatus.FAILED)
            .lt(SplitRecord::getRetryCount, 3)
            .gt(SplitRecord::getNextRetryAt, Instant.now())
    );
    for (SplitRecord record : failedList) {
        try {
            wechatPayClient.profitSharingRetry(record);
            record.setRetryCount(record.getRetryCount() + 1);
            splitMapper.updateById(record);
        } catch (Exception e) {
            log.error("分账重试失败: orderNo={}, attempt={}",
                record.getOutOrderNo(), record.getRetryCount(), e);
        }
    }
}
```

---

## 4. 腾讯云 IM 回调

### 4.1 回调注册

在腾讯云 IM 控制台配置回调 URL：

```
POST https://api.xfdj.com/api/v1/common/callback/tim/{eventType}
```

### 4.2 三种回调事件处理要点

#### 4.2.1 消息发送事件（AfterSendMsg）

```json
{
  "CallbackCommand": "Group.CallbackAfterSendMsg",
  "GroupId": "@TGS#1CCCCCCCC",
  "From_Account": "therapist_001",
  "MsgSeq": 1001,
  "MsgRandom": 1729900800,
  "MsgBody": [
    {
      "MsgType": "TIMTextElem",
      "MsgContent": {
        "Text": "我到了"
      }
    }
  ]
}
```

**处理**：写 `im_message` 记录；触发内容安全审核（异步，见 §5）；不修改 `im_session` 会话状态。

#### 4.2.2 群解散事件（AfterGroupDestroyed）

```json
{
  "CallbackCommand": "Group.CallbackAfterGroupDestroyed",
  "GroupId": "@TGS#1CCCCCCCC",
  "Operator_Account": "therapist_001",
  "Type": "ChatRoom",
  "MemberList": [
    { "Member_Account": "user_88523" },
    { "Member_Account": "therapist_001" }
  ]
}
```

**处理**：禁用 `im_session.active` = `false`（标记会话过期）；推送「会话已结束」事件给两端用户（见 §6 事件推送）。

#### 4.2.3 用户离线事件（AfterUserInactive / Kickout）

```json
{
  "CallbackCommand": "C2C.CallbackAfterUserInactive",
  "From_Account": "therapist_001",
  "To_Account": "",
  "Platform": "iOS",
  "KickReason": "SameDeviceLogin"
}
```

**处理**：
- 更新 `therapist.last_offline_at = now()`。
- 若为技师端且当前处于「服务中」状态，推送预警通知给运营后台。
- `KickReason=SameDeviceLogin` 场景：若同一技师号被人异地登录，强制踢出并冻结技师账号 24h（安全风控策略）。

---

## 5. 云内容安全回调

### 5.1 回调来源

腾讯云内容安全（天御 / CMS）异步审核结果回调：

```
POST https://api.xfdj.com/api/v1/common/callback/cms/{type}
```

`type`：`image` | `text` | `video`

### 5.2 字段格式

```json
{
  "Event": "审查和检测结果详情",
  "FileId": "cms-20261026-0001",
  "JobId": "j-20261026-0001",
  "JobType": "ImagePorn",
  "Url": "https://cdn.xfdj.com/review/xxx.jpg",
  "Result": 1,
  "Confidence": 99.5,
  "Type": "Porn",
  "Label": "性感",
  "Category": "normal",
  "SubLabel": "Sexy",
  "Labels": [
    {
      "Label": "性感",
      "Confidence": 99.5,
      "SecondLabel": "",
      "ThirdLabel": ""
    },
    {
      "Label": "正常",
      "Confidence": 0.5,
      "SecondLabel": "",
      "ThirdLabel": ""
    }
  ],
  "Extra": "",
  "UpdateTime": 1729900800
}
```

### 5.3 skip / block 决策

| 字段条件 | 决策 | 处理动作 |
|---|---|---|
| `Result = 0`，`Confidence < 80` | skip（放行） | 无需处理 |
| `Result = 1`，`Confidence ≥ 95`，`Label ∈ {色情, 暴恐, 政治敏感}` | block（拦截） | 删除内容；记录审核日志；累计 3 次触发冻结用户 |
| `Result = 1`，`Confidence ≥ 80 && < 95` | skip + 人工复核 | 不展示；进入待审核队列 |
| `Result = 1`，`Type = Ads` | block（广告/导流） | 删除内容；推运营后台告警 |

---

## 6. WebSocket IM 事件规范

> ⚠ **v1.6 联动注（08 v1.6 §7.2）**：除本节的 `/ws/im` 用户-技师 IM 通道（原 3 事件）外，08 v1.6 新增 M1 派单大屏事件 `dispatch_screen`、运营后台独立通道 `/ws/admin`（`wss://host/ws/admin?token=xxx`）与 M2 5 事件：`grab_pool_update` / `activity_roi_realtime` / `cheat_detection_alert` / `city_config_change` / `experiment_rollback_alert`（WS 事件计数 3→9；08 现行头部为 **13 WS 事件**=v1.6 9 + v1.7 CS 追加 4，总端点 355=342 唯一 HTTP + 13 WS，v1.15 起以 08 §7/头部为准）。运营通道帧规范沿用本节帧格式（op/event/data/ts），事件载荷以 08 §7.2 为准，施工前在本节补帧级明细。

### 6.1 连接建立

```
wss://ws.xfdj.com/ws/im?token={BearerToken}&clientId={uuid}
```

- 连接建立后 30s 内未发送 PING，服务端主动断开连接（`CLOSE_POLICY: UNREGISTERED`）。
- Token 校验失败返回 HTTP 101 Switching Protocols 后立即 `CLOSE_AUTH(4012)` 关闭 WS。

### 6.2 13 种事件类型定义

| 事件 | direction | type 字段 | 说明 |
|---|---|---|---|
| 文字消息 | C→S / T→S | `text` | 聊天文字 |
| 图片消息 | C→S / T→S | `image` | URL 引用 CDN 地址 |
| 位置消息 | T→S | `location` | 技师实时 GPS |
| 服务开始通知 | T→S → C | `service_start` | 技师点击「开始服务」 |
| 服务结束通知 | T→S → C | `service_end` | 技师点击「结束服务 + 清洁」 |
| 服务进度 | S → C | `progress` | 服务端按分钟推「剩余 X 分钟」 |
| 评价写入 | S → C / S → T | `review_notification` | 订单评价结果推送 |
| 订单取消 | S → C / S → T | `order_cancel` | 订单取消（含原因） |
| 派单结果 | T → S / S → T | `dispatch_result` | 派单成功 / 被抢走 |
| 客服介入 | S → C + T | `customer_service` | 运营人工介入 |
| 系统广播 | S → all | `system_broadcast` | 维护公告等 |
| 心跳包 | C↔S | `ping` / `pong` | 30s 间隔 |
| 错误帧 | S → C | `error` | 逻辑错误提示（code + msg） |

### 6.3 消息帧 JSON Schema

```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "title": "XFDJ_WS_Message",
  "type": "object",
  "required": ["type", "timestamp", "seq", "payload"],
  "properties": {
    "type": {
      "type": "string",
      "enum": ["text", "image", "location", "service_start", "service_end",
               "progress", "review_notification", "order_cancel",
               "dispatch_result", "customer_service", "system_broadcast",
               "ping", "pong", "error"]
    },
       "timestamp": {
      "type": "integer",
      "description": "消息生成时的 UTC 毫秒时间戳"
    },
    "seq": {
      "type": "string",
      "description": "消息序列号（UUID），用于投递去重和有序审计"
    },
    "payload": {
      "type": "object",
      "description": "事件具体负载，结构随 type 变化"
    }
  }
}
```

**示例（技师发送文字）：**

```json
{
  "type": "text",
  "timestamp": 1729900800000,
  "seq": "550e8400-e29b-41d4-a716-446655440000",
  "payload": {
    "sessionId": "ses_20261026_001",
    "fromId": "therapist_001",
    "toId": "user_88523",
    "content": "您好，我已到达门口"
  }
}
```

### 6.4 心跳机制

```mermaid
sequenceDiagram
    participant C as 客户端
    participant S as 服务端

    C->>C: 每 30s 触发心跳定时器
    C->>S: {"type":"ping","timestamp":...,"seq":"..."}
    S->>C: {"type":"pong","timestamp":...,"seq":"..."}

    Note over C,S: 连续 3 次 ping 无 pong 响应，<br/>客户端主动断连并进入重连流程

    C->>S: ping（第 1 次）
    S--xC: 超时未响应
    C->>S: ping（第 2 次）
    S--xC: 超时未响应
    C->>S: ping（第 3 次）
    S--xC: 超时未响应
    C->>C: 关闭 WS 连接
```

### 6.5 重连退避策略（Mermaid 状态图）

```mermaid
stateDiagram-v2
    direction LR
    [*] --> Connected: 握手成功
    Connected --> Disconnected: 网络异常/超时3次ping
    Disconnected --> Reconnecting_1st: 触发重连
    Reconnecting_1st --> Connected: 成功
    Reconnecting_1st --> Reconnecting_2nd: 失败, 等待 1s
    Reconnecting_2nd --> Connected: 成功
    Reconnecting_2nd --> Reconnecting_3rd: 失败, 等待 2s
    Reconnecting_3rd --> Connected: 成功
    Reconnecting_3rd --> Reconnecting_4th: 失败, 等待 4s
    Reconnecting_4th --> Connected: 成功
    Reconnecting_4th --> Reconnecting_5th: 失败, 等待 8s
    Reconnecting_5th --> Connected: 成功
    Reconnecting_5th --> MaxRetryReached: 失败, 等待 16s
    MaxRetryReached --> Connected: 成功
    MaxRetryReached --> GiveUp: 失败, 超过 5 次
    GiveUp --> Connected: 用户手动刷新（重置计数器）
    GiveUp --> [*]

    note right of Reconnecting_1st: 退避序列: 1s
    note right of Reconnecting_2nd: 2s
    note right of Reconnecting_3rd: 4s
    note right of Reconnecting_4th: 8s
    note right of Reconnecting_5th: 16s（上限）
    note right of GiveUp: 用户可手动发起重连
```

### 6.6 服务端发消息速率限制

- 单会话每秒最多推送 50 条消息（`RATE_LIMIT = 50 msg/s`）。
- 超出限制的写入 `im_message` 缓存队列，由「漏桶算法」平滑投递。

### 6.7 离线消息兜底

WebSocket 不可达时的兜底路径：

```mermaid
flowchart LR
    A[服务端产生消息] --> B{WS 在线?}
    B -- 是 --> C[WebSocket 推送]
    B -- 否 --> D[写入 MySQL im_offline_msg]

    D --> E{用户上线?}
    E -- 否 --> F[等待]
    E -- 是 --> G[拉取离线消息]
    G --> H[标记已读 & 删除]

    C --> I[用户 ACK]
    I --> J[更新 ack_seq]

    F --> E
```

离线消息 TTL：7 天。超时未 ACK 的由定时任务插入「推送兜底」并发送小程序订阅消息。

---

## 7. 推送事件规范

### 7.1 小程序订阅消息模板字段映射

| 模板编号 | 用途 | 必填 data | 字段类型 |
|---|---|---|---|
| `T001` | 订单支付成功 | `character_string1`（订单号）`amount2`（金额）`time3`（时间） | String / Amount / Time |
| `T002` | 服务即将开始 | `thing1`（技师姓名）`time2`（开始时间）`thing3`（服务项） | String / Time / String |
| `T003` | 订单即将派单 | `amount1`（预计收入）`thing2`（城市区域） | Amount / String |
| `T004` | 服务结束通知 | `character_string1`（订单号）`thing2`（服务评分链接） | String / String |
| `T005` | 评价完成 | `thing1`（技师）`name2`（用户昵称逸）`thing3`（评价内容） | String / Name / Thing |

### 7.2 uni-push App 端 payload 格式

Android payload（厂商通道直传）：

```json
{
  "title": "服务即将开始",
  "content": "您的订单【全身按摩 60min】将于 15:00 开始，技师 张师傅 正在前往",
  "payload": {
    "type": "order_remind",
    "orderId": "100230045",
    "action": "open_order_detail",
    "extra": {
      "therapistName": "张师傅",
      "serviceStartTime": 1729904400000
    }
  },
  "options": {
    "channelId": "xfdj_order_channel",
    "badge": "1",
    "sound": "default"
  }
}
```

iOS payload（APNs）：

```json
{
  "aps": {
    "alert": {
      "title": "服务即将开始",
      "body": "您的订单【全身按摩 60min】将于 15:00 开始"
    },
    "badge": 1,
    "sound": "default",
    "mutable-content": 1
  },
  "payload": {
    "type": "order_remind",
    "orderId": "100230045",
    "action": "open_order_detail"
  }
}
```

### 7.3 设备类型判别

| 请求头字段 | 取值 | 说明 |
|---|---|---|
| `X-Device-Platform` | `android` / `ios` / `harmony` | 应用层主动回传 |
| `User-Agent` | 包含 `OpenHarmony` / `HarmonyOS` | 鸿蒙判别兜底 |
| `X-App-Channel` | `AppStore` / `Tencent` / `Huawei` / `Xiaomi` | 应用商店分发 |

服务端按优先级判别：

```java
public DeviceType detectPlatform(HttpServletRequest request) {
    String platform = request.getHeader("X-Device-Platform");
    if (platform != null) {
        return DeviceType.valueOf(platform.toUpperCase());
    }
    String ua = request.getHeader("User-Agent");
    if (ua != null && ua.contains("HarmonyOS")) {
        return DeviceType.HARMONY;
    }
    if (ua != null && ua.contains("Android")) {
        return DeviceType.ANDROID;
    }
    if (ua != null && (ua.contains("iPhone") || ua.contains("iPad"))) {
        return DeviceType.IOS;
    }
    return DeviceType.UNKNOWN;
}
```

---

## 8. 回调安全

### 8.1 签名白名单

回调接口调用方固定；需在网关层配置各调用方的验签方式表（**算法按厂商区分**）：

| 调用方 | 验签算法 | 密钥/证书来源 |
|---|---|---|
| 微信支付 | **SHA256withRSA**（平台证书/公钥，按 `Wechatpay-Serial` 查）| 微信商户平台 → 平台证书（APIv3 Key 仅用于 AES-256-GCM 解密 resource，**不参与验签**，见 §1.2）|
| 腾讯云 IM | HMAC-SHA256 | IM 控制台 SDKAppKey |
| 腾讯 CI | HMAC-SHA256 | CI 控制台 Secret |
| uni-push | HMAC-SHA256 | DCloud 控制台 Push API Key |

> **口径说明**：微信支付 APIv3 回调验签为「平台证书/公钥 SHA256withRSA」，串 = `timestamp\nnonce\nbody`；早期文档误写的「APIv3 Key + HMAC-SHA256」是 P0 级错误（APIv3 Key 仅做对称解密）。其他厂商验签算法以各厂商最新文档为准，M1 落地前在 [15-第三方对接手册](15-第三方对接手册.md) 逐项核对。

### 8.2 IP 白名单

```yaml
# application-security.yml
callback:
  ip-whitelist:
    wechat-pay:
      - "101.226.0.0/16"
      - "101.227.0.0/16"
      - "140.207.0.0/16"
      - "163.177.0.0/16"
    tencent-cloud:
      - "119.29.0.0/16"
      - "182.254.0.0/16"
      - "203.205.0.0/16"
    uni-push:
      - "52.80.0.0/16"
```

> IP 白名单为**辅助防线**，HMAC 签名校验为**主防线**。网关路由层按 IP 段拦截，服务层按签名鉴权。

### 8.3 重试策略（指数退避）

```java
@Component
public class CallbackRetryPolicy {

    private static final int MAX_RETRY = 5;
    private static final long INITIAL_BACKOFF_MS = 1_000L;
    private static final double BACKOFF_MULTIPLIER = 2.0;

    /**
     * 计算第 n 次重试的等待时间
     * n = 1 → 1s; n = 2 → 2s; n = 3 → 4s; n = 4 → 8s; n = 5 → 16s
     */
    public long calculateDelay(int retryCount) {
        if (retryCount >= MAX_RETRY) {
            return -1; // 不再重试
        }
        return (long) (INITIAL_BACKOFF_MS * Math.pow(BACKOFF_MULTIPLIER, retryCount - 1));
    }
}
```

### 8.4 失败死信告警

| 条件 | 告警方式 | 通知人 |
|---|---|---|
| 单次回调处理失败 | ERROR 日志 + traceId | 自动创建 ONES bug |
| 同一调用方 5 分钟内失败 ≥ 10 次 | ONES 高优工单 + 企微群告警 | 后端值班 + Tech Lead |
| 回调连续失败超过 MAX_RETRY | 死信写 `mq_dead_letter` 表 | 运营介入核查 |
| 资金类回调分账失败累计超 1h | 电话告警 | 财务 + Tech Lead |

---

## 9. 回调测试

### 9.1 内网打洞配置（frp / ngrok）

**frp 配置（推荐 frp，稳定性更优）：**

```ini
# frps.ini (部署在公网中转服务器)
[common]
bind_port = 7000
vhost_https_port = 443
token = your-frp-token

# frpc.ini (本地开发机)
[common]
server_addr = your-frp-server.com
server_port = 7000
token = your-frp-token

[web]
type = http
local_port = 8080
custom_domains = dev-callback.xfdj.com

[https]
type = tcp
local_port = 443
remote_port = 8443
```

**ngrok 备选方案：**

```bash
ngrok http --domain=dev-callback.xfdj.com 8080
```

| 工具 | 优点 | 缺点 |
|---|---|---|
| frp | 自托管，域名固定，中转带宽可控 | 需自备公网中转服务器 |
| ngrok | 即用型，支持 TCP/HTTP | 免费版域名随机变更 |

### 9.2 Postman 回调模拟

**微信支付回调模拟步骤：**

1. 新建 Collection → 添加 Request → Method `POST`
2. URL：`https://dev-callback.xfdj.com/api/v1/common/callback/wechat-pay`
3. Headers：

| Key | Value |
|---|---|
| `Content-Type` | `application/json` |
| `Wechatpay-Signature` | `{本地计算的 SHA256withRSA 值}` |
| `Wechatpay-Timestamp` | `{当前 10 位 Unix 时间戳}` |
| `Wechatpay-Nonce` | `{随机 UUID}` |
| `Wechatpay-Serial` | `{平台证书序列号}` |

4. Body（raw / JSON）：见下方模拟数据

```json
{
  "id": "EV-20261026143000-001",
  "create_time": "2026-10-26T14:30:00+08:00",
  "resource_type": "encrypt-resource",
  "event_type": "TRANSACTION.SUCCESS",
  "summary": "支付成功",
  "resource": {
    "original_type": "transaction",
    "algorithm": "AEAD_AES_256_GCM",
    "ciphertext": "xxx-encrypted-payload",
    "associated_data": "transaction",
    "nonce": "abcd1234"
  }
}
```

### 9.3 签名算法单元测试用例

```java
@SpringBootTest
class WechatPayCallbackVerifierTest {

    @Value("${wechat.pay.api-v3-key}")
    private String apiKey;

    private Verifier verifier;

    @BeforeEach
    void setUp() {
        // 加载商户私钥 + 平台证书
        PrivateKey merchantKey = PemUtil.loadPrivateKey(
            new FileInputStream("src/test/resources/certs/wechatpay/apiclient_key.pem"));
        X509Certificate platformCert = PemUtil.loadCertificate(
            new FileInputStream("src/test/resources/certs/wechatpay/wechatpay_cert.pem"));
        verifier = new RSAVerifier(platformCert, merchantKey);
    }

    @Test
    @DisplayName("正常回调：合法签名验证通过")
    void verify_validSignature_returnsTrue() {
        String timestamp = String.valueOf(Instant.now().getEpochSecond());
        String nonce = UUID.randomUUID().toString().replace("-", "");
        String body = readFile("mock/payment-success-notify.json");

        String message = timestamp + "\n" + nonce + "\n" + body + "\n";
        String signature = signWithPlatformPrivateKey(message);

        // assert 签名验证结果 = true
        VerificationRequest req = new VerificationRequest(body, timestamp, nonce, signature, "test_serial");
        boolean result = verifier.verify(req);
        assertTrue(result, "合法签名应通过验证");
    }

    @Test
    @DisplayName("篡改请求体：验签失败")
    void verify_tamperedBody_returnsFalse() {
        String timestamp = String.valueOf(Instant.now().getEpochSecond());
        String nonce = "0000000000000000";  // 固定
        String originalBody = "{\"out_order_no\":\"XFSP202610260001\"}";
        String signedMessage = timestamp + "\n" + nonce + "\n" + originalBody + "\n";
        String signature = signWithPlatformPrivateKey(signedMessage);

        // 篡改 body
        String tamperedBody = originalBody.replace("0001", "9999");
        VerificationRequest req = new VerificationRequest(tamperedBody, timestamp, nonce, signature, "test_serial");
        boolean result = verifier.verify(req);
        assertFalse(result, "篡改的 body 应验签失败");
    }

    @Test
    @DisplayName("时间戳超时（>5min）：验签失败")
    void verify_expiredTimestamp_returnsFalse() {
        String expiredTimestamp = String.valueOf(Instant.now().getEpochSecond() - 600); // 10分钟前过期
        String nonce = UUID.randomUUID().toString().replace("-", "");
        String body = "{}";
        String signedMessage = expiredTimestamp + "\n" + nonce + "\n" + body + "\n";
        String signature = signWithPlatformPrivateKey(signedMessage);

        VerificationRequest req = new VerificationRequest(body, expiredTimestamp, nonce, signature, "test_serial");
        boolean result = verifier.verify(req);
        assertFalse(result, "超时时间戳应验签失败");
    }

    private String signWithPlatformPrivateKey(String message) {
        try {
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initSign(merchantPrivateKey);
            signature.update(message.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(signature.sign());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
```

---

## 变更记录

| 版本 | 日期 | 变更 |
|---|---|---|
| v1.0 | 2026-10-26 | 初版：覆盖微信支付回调、核身回调、分账回调、IM 回调、内容安全回调、WebSocket IM 事件、推送事件、回调安全、回调测试 |
| v1.1 | 2026-10-26 | 回调路径对齐 08 §6.1 权威口径（去掉 `/wechat-pay/notify` 后缀，统一为 `/api/v1/common/callback/wechat-pay`）|
| v1.2 | 2026-10-26 | **P0 验签算法纠正**：① §1.2 验签伪码重写——步骤 3 由「APIv3 Key + HMAC-SHA256」改为「平台证书/公钥 + SHA256withRSA」，APIv3 Key 移至步骤 5 仅做 AES-256-GCM 解密 resource.ciphertext；② §1.3 mermaid 验签节点改 SHA256withRSA；③ §8.1 签名白名单表区分算法（微信支付=SHA256withRSA，其他厂商=HMAC-SHA256），补口径说明注；④ §9.2 Postman 模拟同步纠正算法与路径 |
| v1.3 | 2026-11-14 | **第 67 批审查修复（P1-8/P1-13，无新业务口径）**：①§3.2-3.3 分账回调字段 `split_record.status=SETTLED/settled_at`→`is_split_done=2/settle_time`、`status=FAILED`+`retry_queue`→`is_split_done=3`（重试归 29 §5.1）、`rollback_record`→`is_split_done=6`（对齐 07 split_record 真实字段）；②§1.3 幂等 key `idempotent:{outTradeNo}`→`xfdj:pay:idem:{outTradeNo}`（AGENTS §3.9 前缀）。表数 78/接口 350/363/WS13/错误码 122/Topic 19/sys_config 53 全不变。联动 45 §8 O-70、05 §7 |
