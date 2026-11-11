# 心飞到家 · 第三方 SDK 清单与集成序列图

> 版本 v2.2　日期 2026-11-11
> 依赖：[15-第三方对接手册](15-第三方对接手册.md) · [24-错误码完整字典](24-错误码完整字典.md)
> 覆盖：SDK 总表 / 微信支付 SDK / 腾讯云 IM / 高德地图 / 微信小程序 / 内容安全 / 推送 / HTTP 客户端 / 风险缓解
> 状态：SDK 集成技术规格说明书

> **v2.2 摘要（第 46 批 · O-38① token 有效期裁决收口 · 45 v1.32）**：用户拍板 token 绝对有效期＝**7 天（604800 秒）**，走 `application.yml` 的 `sa-token.timeout` 框架级配置、不进 35 `sys_config`；§6.2 mini-login 集成序列行549 注释「O-38 悬置」转裁决口径——`expiresIn` 仍取 `StpLogic.getTokenTimeout()` 动态回填、禁止硬编码 3600/7200，超时值由 yml 统一注入而非代码字面量。O-38②③④⑤（spring-security-crypto/OkHttp/Resilience4j 依赖审批、Gradle→Maven）维持待裁。

> **v2.1 摘要（第 41 批 · O-38⑥ 包名漂移机械收口 · 45 v1.27）**：§3.2 行207 腾讯 IM UserSig 示例 `package com.xfdj.im` 对齐 13 §16 基线包名根 → `com.xinfei.xfdj.im`（子包 im 原样保留）；物理源码实测全包 `com.xinfei.xfdj.*`、裸包名零残留。同批 26/35 两文档同源漂移一并收口（详见 45 O-38⑥）。**O-38⑤ Gradle 漂移（§10.1 Groovy BOM/§10.4 license 脚本，混有待审批的 okhttp/resilience4j）与①②③④ 维持待裁，本批不触碰**。

> **v2.0 摘要（第 32 批 · O-27 闭环 + O-37 机械对齐 · 45 v1.19）**：
> ① **O-27 鉴权链重写**——§6.1 前端登录存储与 §6.2 `mini-login` 集成序列由 JWT 双令牌（accessToken+refreshToken）改为 **Sa-Token 1.46 单 token 会话**（`StpLogic.login` 发牌、Redis 持久化、无 Refresh Token、无 `/auth/refresh`），Controller 路径 `/api/v1/auth/**` 修正为四端契约前缀 `/api/v1/user/auth/**`（08 §2.1），出参严格对齐 `token/expiresIn/isNewUser/userId`；
> ② **O-37 边界对齐（纯标注，不改技术内容）**——#2/#3 腾讯云 IM 标注 **M1 全 STUB、真通道 M2/M3**（`im.phase1_scope=STUB`，35 #23）；#17 支付宝标注 **M3 后**（M1 仅 Mock 微信支付）；#22 Sentinel 标注 **M4 后、一期不引入**（一期限流走 Redisson RRateLimiter，02/13），并修正 #22/#23 失效指针「对应文档 24→15」；
> ③ token 有效期不写死字面量，悬置 45 O-38；§9 Resilience4j、§10.1 Gradle 等基线外项登记 O-38 不在本批擅改。依据 02 §4.1 / 13 §15.2+§16.1 / 08 §1.2+§2.1 / 15 / 24。

---

## 1. SDK 总表

| # | 供应商 | 产品名 | Maven / Gradle 坐标 | 版本 | 功能描述 | 关键类名 | 对应文档 | 环境依赖 |
|---|---|---|---|---|---|---|---|---|
| 1 | 微信支付 | 微信支付 V3 SDK | `com.github.wechatpay-apiv3:wechatpay-java` | 0.2.12 | 下单/回调验签/退款/分账 | `WXPayV3Client`, `RSASigner`, `AESDecryptor` | 15 §2 | 小程序/App/H5 |
| 2 | 腾讯云 | 即时通信 IM SDK | `com.tencentcloud:tencentcloud-im-sdk-java` | 1.1.18 | 【M1 仅 STUB，M2/M3 接真通道】C2C 群聊/消息回调 | `TXIMSDKManager`, `TIMUserSign` | 15 §3 | 全端 |
| 3 | 腾讯云 | IM RestAPI SDK SDK | `com.tencentcloud:tim-restapi-sdk` | 3.0.97 | 【M1 仅 STUB，M2/M3 接真通道】服务端发消息/账号导入 | `TIMRestApiService` | 15 §3 | 服务端 |
| 4 | 腾讯位置服务 | WebService API SDK | `com.tencent.map:qqmap-sdk` | 1.1.0 | 逆编码/POI 搜索/距离矩阵 | `QQMapGeoService`, `QQMapSearchService` | 15 §4.1 | 服务端 |
| 5 | 高德地图 | Android SDK | 原生: `implementation 'com.amap.api:location:6.4.7'` | 6.4.7 | 室内定位+保活上报 | `AMapLocationClient`, `UNIMapView` | 15 §4.2 | Android App |
| 6 | 高德地图 | iOS SDK | CocoaPods: `pod 'AMapLocation','3.0.0'` | 3.0.0 | 室内定位+保活上报 | `AMapLocationManager` | 15 §4.2 | iOS App |
| 7 | 高德地图 | Web API (JSAPI) | CDN `https://webapi.amap.com/maps?v=2.0` | 2.0 | 地图展示/路径规划 | `AMap.Map`, `AMap.Driving` | 15 §4.2 | H5 |
| 8 | 腾讯云 | 对象存储（COS）SDK | `com.qcloud:cos_api:5.6.227` | 5.6.227 | 文件上传/下载/缩略图 | `COSClient`, `PutObjectRequest` | 15 §7 | 服务端 |
| 9 | 阿里云 | OSS SDK | `com.aliyun.oss:aliyun-sdk-oss:3.18.1` | 3.18.1 | 生产环境对象存储 | `OSSClient`, `PutObjectRequest` | 15 §7 | 服务端 |
| 10 | MinIO | Java SDK | `io.minio:minio:8.5.17` | 8.5.17 | 开发环境对象存储 | `MinioClient` | 15 §7 | dev 环境 |
| 11 | 腾讯云 | 短信 SDK | `com.tencentcloud:api-java-sdk-sms:3.1.1139` | 3.1.1139 | 验证码 SMS | `SmsClient`, `SendSmsRequest` | 15 §6 | 服务端 |
| 12 | 阿里云 | 短信 SDK | `com.aliyun:dysmsapi20170525:2.0.24` | 2.0.24 | 备选 SMS 通道 | `Client`, `SendSmsRequest` | 15 §6 | 服务端 |
| 13 | uni-app | uni-push (DCloud) | `uni-push` 插件 | 2.0.3 | 全端离线推送 | `UniPushClient` | 15 §8 | App |
| 14 | DCloud | uni-stat 统计 | `uni-stat` 插件 | 2.0.1 | 端/小程序数据上报 | `uni-stat` | 15 §8 | 全端 |
| 15 | 腾讯 CI | 人脸核身 | 微信插件 `wx-face-detect` / Rest API | 1.0 | 活体检测+身份证 OCR | `FaceDetectClient`, `wx-face-detect` | 15 §5 | 小程序/App |
| 16 | 数美 | 图片审核 TIEBA SDK | `com.riskfender:tieba-sdk:2.3.0` | 2.3.0 | 证件图/人像内容审核 | `ContentAuditService` | 15 §8 | 服务端 |
| 17 | 微信支付 | 支付宝 SDK（备用）| `com.alipay.sdk:alipaysdk-java:4.38.157.ALL` | 4.38.157 | 【M3 后引入；M1 仅 Mock 微信支付，不接任何真实支付通道】备用支付通道 | `AlipayClient`, `AlipayTradePayRequest` | 15 §1 | 小程序/App |
| 18 | 华为 | HMS Push Kit | `com.huawei.hms:push:6.11.0.300` | 6.11.0.300 | 华为厂商通道推送 | `HmsPushClient` | 15 §8 | Android |
| 19 | 小米 | MiPush SDK | `com.xiaomi:mipush:6.0.6` | 6.0.6 | 小米厂商推送通道 | `MiPushClient` | 15 §8 | Android |
| 20 | OPPO | OPPO Push SDK | com.heytap.msp:push:3.0.0 | 3.0.0 | OPPO 厂商通道 | `HeytapPushManager` | 15 §8 | Android |
| 21 | vivo | vivo Push SDK | com.vivo.push:sdk:4.0.4 | 4.0.4 | vivo 厂商通道 | `VivoPushClient` | 15 §8 | Android |
| 22 | Spring | spring-cloud-starter-alibaba-sentinel | `com.alibaba.cloud:spring-cloud-starter-alibaba-sentinel`（M4 后随 SCA BOM 定版）| 1.8.9（02 §4.1 SCA 矩阵；旧稿 2023.0.3.2 违基线作废）| 【M4 后引入，M0–M4 不部署】熔断/限流/降级；一期不引入，限流走 Redisson RRateLimiter（02 行29/13 §14）| `SentinelProtectInterceptor` | 02 §4.1 / 13 §14 | 服务端 |
| 23 | OkHttp | HTTP 客户端 (封装) | `com.squareup.okhttp3:okhttp:4.12.0` | 4.12.0 | 统一 HTTP 底层（**清单外依赖**：未入 13 §15.2 审批清单；Boot 4 优先 RestClient/JDK HttpClient，是否引 OkHttp 施工前补审批，见 O-38）| `OkHttpClient`, `RetryInterceptor` | 13 §15.2（待审批 · O-38）| 服务端 |
| 24 | 微信支付 | JSAPI 工具包 (H5/H5App)| WeChatJS-SDK CDN: `https://res.wx.qq.com/open/js/jweixin-1.6.0.js` | 1.6.0 | 微信支付 JS 通信 | `wx.chooseWXPay`, `wx.config` | 15 §2 | H5 |
| 25 | 微信支付 | 小程序支付 | (uni-app 内置) uni.requestPayment() | N/A | 小程序端支付 | `uni.requestPayment()` | 15 §2 | 微信小程序 |

---

## 2 微信支付 SDK — 最详细

### 2.1 WXPayV3Client 全部方法对照表

| # | 公开接口方法名 | 内部核心方法名 | HTTP 方法 + 路径 | 描述 |
|---|---|---|---|---|
| 1 | `prepayForJSAPI()` | `doPrepay()` | POST `/v3/pay/transactions/jsapi` | 小程序/WAP 下单 |
| 2 | `prepayForApp()` | `doPrepay()` | POST `/v3/pay/transactions/app` | App 下单 |
| 3 | `prepayForH5()` | `doPrepay()` | POST `/v3/pay/transactions/h5` | H5 下单 |
| 4 | `prepayForNative()` | `doPrepay()` | POST `/v3/pay/transactions/native` | PC/扫码 下单 |
| 5 | `queryByOutTradeNo()` | `doQuery()` | GET `/v3/pay/transactions/out-trade-no/{out_trade_no}` | 商户单号查单 |
| 6 | `queryByTransactionId()` | `doQuery()` | GET `/v3/pay/transactions/id/{transaction_id}` | 微信单号查单 |
| 7 | `closeOrder()` | `doClose()` | POST `/v3/pay/transactions/out-trade-no/{out_trade_no}/close` | 关闭订单 |
| 8 | `refund()` | `doRefund()` | POST `/v3/refund/domestic/refunds` | 申请退款 |
| 9 | `queryRefund()` | `doQueryRefund()` | GET `/v3/refund/domestic/refunds/{out_refund_no` | 查退款单 |
| 10 | `profitSharingCreate()` | `doProfitSharing()` | POST `/v3/profitsharing/orders` | 请求分账 |
| 11 | `profitSharingQuery()` | `doQueryProfitSharing()` | GET `/v3/profitsharing/orders/{out_order_no}` | 查分账状态 |
| 12 | `profitSharingReturn()` | `doProfitSharingReturn()` | POST `/v3/profitsharing/return-orders` | 分账回退 |
| 13 | `verifyNotify()` | `doVerify()` | — (验签) | 回调签名验证 |
| 14 | `decryptNotifyResource()` | `doDecrypt()` | — (解密) | 回调资源解密 |

### 2.2 核心支付回调验签实现

```java
@Component
@Slf4j
public class WeChatPayNotifyVerifier {

    @Value("${wechat.pay.api-v3-key}")
    private String apiV3Key;

    private final WechatPayHttpClient payHttpClient;

    public WechatPayNotifyVerifier(WechatPayHttpClient payHttpClient) {
        this.payHttpClient = payHttpClient;
    }

    /**
     * 验签 + 解密 + 转换为业务对象
     */
    public WeChatPayNotification verifyAndDecrypt(HttpServletRequest request, String body) 
            throws WechatPayException {
        // 1. 取验签头
        String timestamp = request.getHeader("Wechatpay-Timestamp");
        String nonce = request.getHeader("Wechatpay-Nonce");
        String signature = request.getHeader("Wechatpay-Signature");
        String serial = request.getHeader("Wechatpay-Serial");

        // 2. 构建验签串
        String signStr = timestamp + "\n" + nonce + "\n" + body + "\n";

        // 3. 通过 WeChatPayHttpClient 内置验签器验签
        boolean signValid = payHttpClient.verify(serial, signStr, signature);
        if (!signValid) {
            log.warn("微信支付回调验签失败 serial={}", serial);
            throw new CryptoException("WECHAT_PAY_VERIFY_FAIL", "签名验证失败");
        }

        // 4. 解析并解密
        WeChatPayNotification notification = JSON.parseObject(body, WeChatPayNotification.class);
        EncryptCertificate encryptCert = notification.getResource();

        String plaintext = new AesUtil(apiV3Key.getBytes())
            .decryptToString(
                encryptCert.getAssociatedData().getBytes(),
                encryptCert.getNonce().getBytes(),
                encryptCert.getCiphertext()
            );

        notification.setDecryptedData(plaintext);
        return notification;
    }
}
```

### 2.3 支付 → 回调 → 分账 → 退款 全流程时序图

```mermaid
sequenceDiagram
    participant MiniApp as 微信小程序
    participant API as 心飞到家后端
    participant DB as MySQL
    participant WXPay as 微信支付平台
    participant MQ as RocketMQ
    participant XXL as XXL-Job

    Note over MiniApp,XXL: === 步骤 1-3: 下单 ===
    MiniApp->>API: POST /api/v1/user/pay/wechat-jsapi<br/>{orderId, amount}
    API->>DB: SELECT order_info<br/>WHERE id=? AND status=0
    API->>WXPay: POST /v3/pay/transactions/jsapi<br/>{appid, mchid, out_trade_no, amount, notify_url}
    WXPay-->>API: {prepay_id, code_url}
    API->>DB: INSERT pay_record<br/>{status=0, out_trade_no, prepay_id}
    API-->>MiniApp: {appId, timeStamp, nonceStr, package, signType, paySign}

    Note over MiniApp,XXL: === 步骤 4-5: 支付 & 回调 ===
    MiniApp->>WXPay: wx.requestPayment(paySign)
    WXPay-->>MiniApp: 支付成功
    WXPay->>API: POST /api/v1/common/callback/wechat-pay<br/>{签名头+加密体}

    Note over MiniApp,XXL: === 步骤 6: 回调验签+解密 ===
    API->>API: verifyNotify(): SHA256withRSA<br/>验签 + AES-GCM 解密
    API->>DB: SELECT pay_record<br/>WHERE out_trade_no=? AND status=0
    alt 金额校验通过
        API->>DB: UPDATE pay_record SET status=2<br/>transaction_id=?, paid_at=?
        API->>MQ: Send 支付成功事件<br/>Topic: PAYMENT_SUCCESS
        API->>DB: UPDATE order_info<br/>SET status=1(待接单)
    else 金额不一致
        API->>DB: INSERT pay_amount_mismatch<br/>(BUG 告警)
    end
    API-->>WXPay: HTTP 200 {"code":"SUCCESS"}

    Note over MiniApp,XXL: === 步骤 7-8: 分账 ===
    MQ->>API: 消费 PAYMENT_SUCCESS<br/>延时 T+1 触发
    API->>DB: SELECT order_info<br/>status >= 8
    API->>WXPay: POST /v3/profitsharing/orders<br/>{transaction_id, receivers:[{account,amount}]}
    alt 分账成功
        WXPay-->>API: HTTP 200 {state=FISHED}
        API->>DB: UPDATE order_info<br/>SET status=13(已分账)
    else 分账失败
        API->>DB: INSERT split_retry_record<br/>retry_count++
        XXL->>XXL: 扫 split_retry_record<br/>retry_count < 3
        XXL->>API: 触发重试分账
    end

    Note over MiniApp,XXL: === 步骤 9-10: 退款 ===
    MiniApp->>API: POST /api/v1/user/order/{orderNo}/refund-apply<br/>{orderId, amount}
    API->>DB: SELECT pay_record status=2
    API->>WXPay: POST /v3/refund/domestic/refunds<br/>{out_trade_no, out_refund_no, amount}
    WXPay-->>API: HTTP 200 {refund_id, status=SUCCESS}
    API->>DB: UPDATE order_info<br/>SET status=10(退款中)→11(已退款)
    API->>WXPay: POST /v3/profitsharing/return-orders<br/>(分账回滚)
    API-->>MiniApp: 200 {refundId, status}
```

---

## 3. 腾讯云 IM SDK

> 🚧 **里程碑边界（O-37 对齐，M1 不施工）**：腾讯云 IM 真通道（含本章 UserSig 生成、SDK init/login、消息回调）属 **M2/M3**；M1 阶段 `im.phase1_scope=STUB`（35 #23、`14-初始化数据.sql` id901），四端 IM 入口全部置灰、后端只留 Stub 占位，**不得在 M1 引入本章 SDK 依赖、不得开通真实 IM 服务**。以下方法表/序列图作为 M2 施工规格保留，M1 不落地。

### 3.1 TXIMSDKManager 方法列表

| # | 方法名 | 参数 | 返回值 | 描述 |
|---|---|---|---|---|
| 1 | `getInstance()` | — | `TXIMSDKManager` | 单例获取 |
| 2 | `init(Long sdkAppId, InitConfig config)` | SDK AppId + 配置 | void | SDK 初始化（App 启动时调用一次） |
| 3 | `login(String userId, String userSig)` | IM 用户 ID + 签名 | `TIMCallback` | 登录 IM |
| 4 | `logout()` | — | `TIMCallback` | 登出 IM |
| 5 | `sendMessage(V2TIMMessage msg, String dstId)` | 消息体 + 对端用户 | `V2TIMSendCallback` | 发送 C2C 消息 |
| 6 | `createGroup(CreateGroupParam param)` | 群 ID + 成员列表 | `TIMCallback` | 创建群聊 |
| 7 | `joinGroup(String groupId)` | IM 群 ID | `TIMCallback` | 加入群聊 |
| 8 | `setMsgListener(MsgListener listener)` | 消息监听器 | void | 监听收消息 |
| 9 | `setConnListener(ConnListener listener)` | 连接监听器 | void | 监听连接状态 |
| 10 | `setSignListener(SignListener listener)` | 签名字符串监听 | void | UserSig 过期回调 |
| 11 | `getVersion()` | — | String | SDK 版本号 |
| 12 | `setLogListener(LogListener listener)` | 日志回调 | void | 调试日志 |

### 3.2 UserSig 计算（服务端 Java 实现）

```java
package com.xinfei.xfdj.im;

import org.apache.commons.codec.binary.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.zip.Deflater;

/**
 * 腾讯云 IM UserSig 生成器
 * 参考: https://cloud.tencent.com/document/document/2694
 */
@Slf4j
@Component
public class TimUserSigGenerator {

    /**
     * 生成指定用户的 IM 登录 UserSig
     * @param userId IM 用户标识（内部用户 ID 字符串化）
     * @param expireDays 签名有效期（推荐 180 天）
     * @return IM 登录 Token
     */
    public String genUserSig(String userId, int expireDays) {
        try {
            long now = System.currentTimeMillis() / 1000;
            long expire = now + (long) expireDays * 86400;

            // 1. 构建明文 TLS
            String tlsText = "TLS.identifier:" + userId + "\n"
                    + "TLS.sdkappid:" + getSdkAppId() + "\n"
                    + "TLS.time:" + now + "\n"
                    + "TLS.expire:" + expire + "\n";

            // 2. HMAC-SHA256 签名
            Mac mac = Mac.getInstance("HmacSHA256");
            // 注意：此处 key 为 IM Key 原始字符串（非 secretId/secretKey）
            byte[] key = getImKey().getBytes(StandardCharsets.UTF_8);
            mac.init(new SecretKeySpec(key, "HmacSHA256"));
            byte[] rawSig = mac.doFinal(tlsText.getBytes(StandardCharsets.UTF_8));

            // 3. 拼装 JSON + Base64(压缩后)
            String json = "{\"TLS.ver\": \"2.0\""
                    + ",\"TLS.identifier\": \"" + userId + "\""
                    + ",\"TLS.sdkappid\": " + getSdkAppId()
                    + ",\"TLS.time\": " + now
                    + ",\"TLS.expire\": " + expire
                    + ",\"TLS.sig\": \"" + Base64.encodeBase64String(rawSig) + "\""
                    + "}";

            // 4. Base64(Deflate 压缩 + UTF-8)
            Deflater compressor = new Deflater(Deflater.DEFAULT_COMPRESSION);
            compressor.setInput(json.getBytes(StandardCharsets.UTF_8));
            compressor.finish();

            byte[] buffer = new byte[4096];
            int compressedSize = compressor.deflate(buffer);
            compressor.end();

            return Base64.encodeBase64String(buffer, 0, compressedSize);

        } catch (Exception e) {
            log.error("IM UserSig 生成失败 userId={}", userId, e);
            throw new CryptoException("IM_SIG_GEN_FAIL", e);
        }
    }

    @Value("${tencent.im.key}")
    private String imKey;

    @Value("${tencent.im.sdk-app-id}")
    private Long sdkAppId;

    private String getImKey() { return imKey; }
    private Long getSdkAppId() { return sdkAppId; }
}
```

### 3.3 消息收发流程图

```mermaid
sequenceDiagram
    participant U1 as 用户 A (客户端)
    participant TIM as 腾讯云 IM
    participant API as 心飞到家 IM Proxy
    participant U2 as 用户 B (客户端)
    participant DB as MySQL
    participant CMS as 内容安全

    Note over U1,CMS: === 发送端流程 ===
    U1->>API: POST /api/v1/im/gen-usersig<br/>{userId: "user_a"}
    API->>API: genUserSig("user_a", 180)<br/>HMAC-SHA256 + Deflate
    API-->>U1: {userSig, sdkAppId, expireAt}

    U1->>TIM: TIMLogin(user_a, userSig)
    TIM-->>U1: SUCCESS
    U1->>TIM: SendMessage(文本/图片/订单卡片)
    TIM->>API: /api/v1/im/callback/msg<br/>消息+发送者信息
    API->>CMS: AuditText(content)
    CMS-->>API: {hit:false, labels:[]}
    API->>DB: INSERT im_message_log<br/>{msg_id, from_user, to_user, content, audit_result}
    API-->>TIM: ACK

    Note over U1,CMS: === 接收端流程 ===
    U2->>TIM: TIMLogin(user_b, userSigB)
    U2->>TIM: SetMsgListener(onRecvNewMessage)
    TIM->>U2: onRecvNewMessage(V2TIMMessage)
    U2-->>U2: 渲染消息气泡

    Note over U1,CMS: === 敏感词/审核兜底 ===
    alt 命中敏感内容
        API->>DB: INSERT, audit_result=BLOCK
        API->>TIM: 调用 REST API 撤回消息<br/>/v4/openim/msgrecall
        API-->>U1: {code: 90023, msg: "内容审核未通过，消息已拦截"}
    end
```

---

## 4. 腾讯位置服务 SDK

### 4.1 API 调用示例

```java
@Service
public class TencentMapService {

    private static final String BASE_URL = "https://apis.map.qq.com";
    private String apiKey;

    /**
     * 逆地理编码 — 经纬度 → 详细地址
     */
    public RegeoResult regeo(double lat, double lng) {
        String url = String.format("%s/ws/geocoder/v1/?location=%f,%f&key=%s&get_poi=0",
                BASE_URL, lat, lng, apiKey);
        return restClient.get(url, RegeoResult.class);
    }

    /**
     * POI 搜索 — 关键词 + 城市
     */
    public PoiSearchResult searchPoi(String keyword, String city) {
        String url = String.format("%s/ws/place/v1/search?keyword=%s&boundary=region(%s,0)&key=%s",
                apiKey, keyword, city, apiKey);
        return restClient.get(url, PoiSearchResult.class);
    }

    /**
     * 距离矩阵 — 派单范围计算（多源->多目标）
     */
    public DistanceMatrixResult distanceMatrix(String fromLocations, String toLocations, String mode) {
        // mode: driving/walking
        String url = String.format("%s/ws/distance/v1/matrix?mode=%s&from=%s&to=%s&key=%s",
                apiKey, mode, fromLocations, toLocations, apiKey);
        return restClient.get(url, DistanceMatrixResult.class);
    }
}
```

### 4.2 Key 的 Referer 白名单配置

在腾讯位置服务控制台 → 应用管理 → Key 管理 → 勾选 key → 设置安全策略：

| 白名单项 | 值 | 说明 |
|---|---|---|
| 域名白名单 | `*.xfdj.com` | 防止他人盗用 Key |
| API 白名单 | 启用 | 仅允许配置的接口列表调用 |
| Refer 校验 | 严格校验 | 拒绝无 Referer 头请求 |
| 并发限制 | 50 QPS/Key | 超 50 QPS 返回 429 |

---

## 5. 高德地图 SDK（App 端）

### 5.1 初始化配置（uni-app manifest.json）

```json
{
  "plugins": {
    "amap": {
      "__plugin_info__": {
        "name": "高德地图SDK",
        "version": "1.0.0",
        "provider": "amap-uniapp-plugin",
        "platforms": ["android", "ios"]
      }
    }
  },
  "app-plus": {
    "distribute": {
      "sdkConfigs": {
        "maps": {
          "amap": {
            "appkey_android": "YOUR_AMAP_ANDROID_KEY",
            "appkey_ios": "YOUR_AMAP_IOS_KEY"
          }
        }
      }
    }
  }
}
```

### 5.2 实时定位 + 坐标上报 Redis GEO 流程

```mermaid
sequenceDiagram
    participant App as 技师 Android/iOS App
    participant AMap as 高德定位 SDK
    participant Fore as Foreground Service
    participant API as 心飞到家 API
    participant Redis as Redis

    App->>AMap: AMapLocationClient.startLocation()<br/>高精度模式(1-3s/次)
    AMap-->>App: onLocationChanged(lat, lng, accuracy, bearing, speed)
    App->>App: 过滤：accuracy < 50m<br/>过滤：speed > 5m/s（乘车）
    
    alt 坐标变化超 30m 或超 30s
        Fore->>App: Timer TASK (系统保活)
        App->>App: 脱敏处理（精度降到约 11m）
        App->>API: POST /api/v1/location/report<br/>{lat, lng, speed, accuracy}
        API->>API: 校验 token + 订单状态
        API->>Redis: GEOADD therapist_geo {lng, lat, therapistId}
        API->>Redis: SET therapist_geo:{id}:meta<br/>{speed, accuracy, reportedAt=now, ttl=60s}
        API-->>App: 200 OK
    end

    Note over Redis,App: === 派单召回场景 ===
    Redis->>Redis: GEORADIUS<br/>therapist_geo {lng} {lat} 5 km<br/>ASC COUNT 20 WITHDIST
    Redis-->>API: [{id, dist(km)}, ...]
```

---

## 6. 微信小程序 SDK

### 6.1 三大核心 API

#### uni.login（获取 code）

```javascript
// utils/auth.js
export async function login() {
  const { code } = await uni.login({ provider: 'weixin' });
  const response = await uni.request({
    url: `${process.env.VUE_APP_API_BASE}/api/v1/user/auth/mini-login`, // 四端前缀 /user/（08 §2.1）
    method: 'POST',
    data: { code }
  });
  // Sa-Token 单 token 会话（08 §2.1 出参 token/expiresIn/isNewUser/userId）：
  // 无 refreshToken、无 /auth/refresh；token 到期后端返 20001，前端重新 wx.login 静默续登
  const { token, expiresIn, isNewUser, userId } = response.data;
  uni.setStorageSync('token', token);
  return { token, expiresIn, isNewUser, userId };
}
```

#### uni.getUserProfile（获取用户信息）

```javascript
// pages/profile/index.vue
async function getUserProfile() {
  const { userInfo } = await uni.getUserProfile({
    desc: '用于完善会员资料',
    lang: 'zh_CN'
  });
  await uni.request({
    url: `${process.env.VUE_APP_API_BASE}/api/v1/users/me/profile`,
    method: 'PUT',
    data: { nickname: userInfo.nickName, avatar: userInfo.avatarUrl },
    header: { Authorization: `Bearer ${uni.getStorageSync('token')}` }
  });
}
```

#### uni.requestPayment（发起支付）

```javascript
// 步骤 1：先调后端 prepay 接口
async function payOrder(orderId) {
  const { data } = await uni.request({
    url: `${process.env.VUE_APP_API_BASE}/api/v1/user/pay/wechat-jsapi`,
    method: 'POST',
    data: { orderId },
    header: { Authorization: `Bearer ${token}` }
  });

  // 步骤 2：唤起微信支付界面
  await uni.requestPayment({
    provider: 'wxpay',
    timeStamp: data.timeStamp,
    nonceStr: data.nonceStr,
    package: data.package,
    signType: 'RSA',
    paySign: data.paySign,
    success: () => { /* 支付成功，轮询后端支付状态 */ },
    fail: (err) => { uni.showToast({ title: '支付失败' }); }
  });
}
```

### 6.2 JSCode2Session 后端实现

```java
@RestController
@RequestMapping("/api/v1/user/auth")   // 四端前缀 /user/（08 §2.1）；鉴权归 Sa-Token，落 module-auth（13 §16.1）
public class MiniProgramAuthController {

    @Value("${wechat.mini-app.appid}")
    private String appId;

    @Value("${wechat.mini-app.secret}")
    private String appSecret;

    private static final String CODE2SESSION_URL =
        "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code";

    @PostMapping("/mini-login")
    public AuthResponse login(@RequestBody MiniLoginRequest request) {
        // 1. 调用微信 jscode2session
        String url = String.format(CODE2SESSION_URL, appId, appSecret, request.getCode());
        JsCode2SessionResponse wxResp = restClient.get(url, JsCode2SessionResponse.class);

        if (wxResp.getErrcode() != null && wxResp.getErrcode() != 0) {
            throw new BizException(ErrorCode.WX_CODE2SESSION_FAIL, wxResp.getErrmsg());
        }

        String openid = wxResp.getOpenid();
        String unionid = wxResp.getUnionid();
        String sessionKey = wxResp.getSessionKey();  // 不存储，不返回前端

        // 2. 查询或创建内部用户（服务同时给出是否新用户标记）
        User user = userService.findOrCreateByWxOpenid(openid, unionid);

        // 3. Sa-Token 登录发牌：user 端独立 StpLogic（多端会话隔离），会话经 SaTokenDao 落 Redis（xfdj:auth: 前缀）
        //    不再签发 JWT、不生成 refreshToken、无 /auth/refresh（08 无此契约）
        StpUserUtil.login(user.getId());
        StpLogic stpLogic = StpUserUtil.stpLogic();
        String token = stpLogic.getTokenValue();
        long expiresIn = stpLogic.getTokenTimeout();   // 实际剩余秒数回填，禁止硬编码 3600/7200；超时由 application.yml sa-token.timeout=604800（7 天，O-38① 裁决）统一配置

        // 单 token 出参，严格对齐 08 §2.1；userId 雪花 ID 序列化为 String（AGENTS §3.8）
        return AuthResponse.builder()
                .token(token)
                .expiresIn(expiresIn)
                .isNewUser(user.isNewUser())
                .userId(String.valueOf(user.getId()))
                .build();
    }

    @Data
    static class JsCode2SessionResponse {
        private String openid;
        private String sessionKey;
        private String unionid;
        private Integer errcode;
        private String errmsg;
    }
}
```

---

## 7. 内容安全 SDK

### 7.1 图片审核 API

```java
@Service
public class ImageContentAuditService {

    private static final String TIEBA_AUDIT_URL = "https://tieba.baidu.com/antibot/imageAudit";

    /**
     * 图片审核 — 技师入驻/评价图片
     * @param imageUrl 待审核图片 URL
     * @return 审核结果
     */
    public ImageAuditResult auditImage(String imageUrl) {
        AuditRequest req = AuditRequest.builder()
                .imgUrl(imageUrl)
                .type(100)       // 100=通用图片 200=名片
                .userId("system")
                .build();

        ImageAuditResult result = tiebaClient.imageAudit(req);

        if (result.getConclusionType() == 2) {
            log.warn("图片审核拒绝: imageUrl={}, labels={}", imageUrl, result.getLabels());
            // 自动标记 + 人工复核队列
            auditRepository.flagForManualReview(imageUrl, result.getLabels());
        }
        return result;
    }
}
```

### 7.2 文本审核 API

```java
/**
 * IM 消息文本审核 + 评价内容审核
 */
@Service
public class TextContentAuditService {

    private static final int MAX_TEXT_LENGTH = 2000;

    public TextAuditResult auditText(String text, AuditScene scene) {
        if (text == null || text.length() > MAX_TEXT_LENGTH) {
            return TextAuditResult.block("TEXT_TOO_LONG");
        }

        AuditRequest req = AuditRequest.builder()
                .content(text)
                .type(scene == AuditScene.IM ? 2 : 1)  // 1=评价 2=IM
                .build();

        TextAuditResult result = tiebaClient.textAudit(req);

        return switch (result.getConclusionType()) {
            case 1 -> TextAuditResult.pass(result.getLabels());
            case 2 -> TextAuditResult.block(result.getLabels());
            case 3 -> TextAuditResult.manualReview(result.getLabels());
            default -> TextAuditResult.block("UNKNOWN_LABEL");
        };
    }
}
```

### 7.3 审核结果 Enum

```java
public enum AuditConclusion {
    PASS(1, "审核通过"),
    BLOCK(2, "命中规则 - 拦截"),
    MANUAL_REVIEW(3, "疑似 - 人工复核"),
    TIMEOUT(4, "审核超时 - 放行待查");

    private final int code;
    private final String description;
}

public enum AuditLabel {
    PORN("porn", "色情"),
    VIOLENCE("violence", "暴力恐怖"),
    POLITICS("politics", "政治敏感"),
    AD("ad", "广告灌水"),
    PROFANITY("profanity", "低俗辱骂"),
    MINOR("minor", "未成年人"),
    FRAUD("fraud", "虚假诈骗");
    // ...
}
```

---

## 8. 推送 SDK

### 8.1 uni-push 初始化流程

```javascript
// 小程序/App 推送初始化
export function initPush() {
  try {
    const push = uni.requireNativePlugin('uniPush');
    push.initListener({
      onPushNotificationClick: (res) => {
        // 点击通知 → 跳转订单详情
        const payload = JSON.parse(res.content);
        uni.navigateTo({ url: `/pages/order/detail?id=${payload.orderId}` });
      },
      onPushReceiveMessage: (res) => {
        const payload = JSON.parse(res.content);
        uni.vibrateShort({});
        // 只在 App 显示角标
        push.setBadgeNumber(1);
      }
    });
    return { success: true };
  } catch (e) {
    console.warn('非 App 环境，推送不可用');
    return { success: false };
  }
}
```

### 8.2 厂商推送集成 Checklist（流程图）

```mermaid
flowchart TB
    A[启用 uni-push] --> B{选择厂商通道}
    
    B --> C[华为 HMS Push]
    B --> D[小米 MiPush]
    B --> E[OPPO Push]
    B --> F[vivo Push]
    
    C --> G1[华为开发者联盟<br/>申请 App ID<br/>下载 agconnect-services.json]
    D --> G2[小米开放平台<br/>申请 App ID + Secret<br/>下载 import]
    E --> G3[OPPO 开放平台<br/>创建应用<br/>获取 appKey + masterSecret]
    F --> G4[vivo 开放平台<br/>获取 appId + appKey + appSecret]
    
    G1 --> H[证书/密钥上传<br/>uniCloud 后台配置]
    G2 --> H
    E --> H
    F --> H
    
    H --> I[uni-app manifest.json<br/>配置厂商 push 参数]
    
    I --> J[云打包<br/>HBuilderX → 云打包]
    
    J --> K[真机测试<br/>adb shell cmd notification post]
    
    K --> L{收到通知?}
    L -- Yes --> M[✅ 通道调通]
    L -- No --> N[检查: 证书 / appId / channelId / 系统通知权限]
    N --> K
    
    style A fill:#a9dfbf
    style M fill:#a9dfbf
    style N fill:#f9e79f
```

| 厂商 | Android 版本适配要求 | 关键坑 |
|---|---|---|
| 华为 | HMS Core 4.0+ | EMUI 11+ 需静态注册 PushActivity |
| 小米 | MIUI 10+ | 自定义通知主题需 push 配置 vivo |
| OPPO | ColorOS 5.0+ | 深色模式通知 channel 需单独配置 |
| vivo | Funtouch OS 9+ | 省电模式下推送延迟可达 30 分钟 |

---

## 9. 统一 HTTP 客户端规范

### 9.1 整体架构

```mermaid
flowchart LR
    subgraph 业务层
        S1[支付 Service] --> RC
        S2[IM Service] --> RC
        S3[LBS Service] --> RC
        S4[通知 Service] --> RC
    end

    subgraph RestClient 统一层
        RC{Route by target}
        RC -->|外部第三方| EX[External RestClient<br/>外部第三方<br/>超时 3s 限流 100/s]
        RC -->|内部 GW| GW[Internal RestClient<br/>内部微服务<br/>超时 500ms 熔断 50%]
    end
```

### 9.2 HttpClientConfig.java

```java
@Configuration
public class HttpClientConfig {

    @Bean("externalRestClient")
    public RestClient externalRestClient() {
        return new RestClient(RestClientConfig.builder()
                .baseUrl(null) // 动态 URL
                .connectTimeout(Duration.ofSeconds(2))
                .readTimeout(Duration.ofSeconds(5))
                .writeTimeout(Duration.ofSeconds(3))
                .maxConnections(200)
                .maxConnectionsPerRoute(50)
                .retryPolicy(new DefaultRetryPolicy(3, Duration.ofMillis(500)))
                .rateLimiter(RateLimiterConfig.custom()
                        .limitForPeriod(100)      // 100 req/s
                        .limitRefreshPeriod(Duration.ofSeconds(1))
                        .timeoutDuration(Duration.ofSeconds(2))
                        .build())
                .circuitBreaker(CircuitBreakerConfig.custom()
                        .failureRateThreshold(50) // 50% 失败率熔断
                        .slowCallRateThreshold(80) // 80% 慢调用熔断
                        .slowCallDurationThreshold(Duration.ofSeconds(3))
                        .waitDurationInOpenState(Duration.ofSeconds(30))
                        .permittedNumberOfCallsInHalfOpenState(10)
                        .slidingWindowSize(20)
                        .build())
                .interceptors(List.of(
                        new TraceIdInterceptor(),           // 链路追踪
                        new MetricsInterceptor(),           // Prometheus 指标
                        new LoggingInterceptor(Level.INFO)  // 结构化日志
                ))
                .build());
    }

    @Bean("internalRestClient")
    public RestClient internalRestClient() {
        return new RestClient(RestClientConfig.builder()
                .baseUrl(null)
                .connectTimeout(Duration.ofMillis(300))
                .readTimeout(Duration.ofSeconds(1))
                .maxConnections(500)
                .maxConnectionsPerRoute(200)
                .retryPolicy(new DefaultRetryPolicy(2, Duration.ofMillis(100)))
                .circuitBreaker(CircuitBreakerConfig.custom()
                        .failureRateThreshold(30)
                        .waitDurationInOpenState(Duration.ofSeconds(15))
                        .slidingWindowSize(50)
                        .build())
                .interceptors(List.of(new TraceIdInterceptor(), new MetricsInterceptor()))
                .build());
    }
}
```

### 9.3 使用示例

```java
@Service
public class WeChatPaymentService {

    @Resource(name = "externalRestClient")
    private RestClient externalClient;

    public PrepayResponse prepayForJSAPI(PrepayRequest request) {
        return externalClient.post("https://api.mch.weixin.qq.com/v3/pay/transactions/jsapi")
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .header("Wechatpay-Serial", mchSerialNo)
                .header("Wechatpay-Timestamp", String.valueOf(timestamp))
                .header("Wechatpay-Nonce", nonce)
                .header("Wechatpay-Signature", sign(request))
                .body(request)
                .execute()
                .handle(PrepayResponse.class);
    }
}
```

---

## 10. SDK 风险缓解

### 10.1 SDK 版本锁定（BOM 锁定规则）

```groovy
// build.gradle 根项目 BOM 锁定规则
dependencyResolutionManagement {
    versionCatalog {
        register('wechatBom', 'com.github.wechatpay-apiv3:wechatpay-java-bom:0.2.12')
		register('tencentBom', 'com.tencentcloud:tencentcloud-sdk-java-bom:3.1.1139')
	    }
    resolutionStrategy {
        failOnVersionConflict()
        force 'com.squareup.okhttp3:okhttp:4.12.0'
        force 'org.bouncycastle:bcprov-jdk15to18:1.78'
        force 'com.google.code.gson:gson:2.11.0'
        force 'io.github.resilience4j:resilience4j-spring-boot3:2.2.0'
    }

    // 禁止引入的 License 包
    dependencies {
        modules {
            module("org.json:json") {
                replacedBy("com.vaadin.external.google:android-json", "GPL 禁止")
            }
            module("org.apache.xmlgraphics:batik-css") {
                reject("LGPL 污染风险")
            }
        }
    }
}
```

### 10.2 供应商接口变更监测

```yaml
# scripts/sdk-api-monitor.yml
apiVersion: monitoring.coreos.com/v1
kind: PrometheusRule
metadata:
  name: sdk-api-change-alert
  labels:
    severity: warning
spec:
  groups:
    - name: SDK API 变更监测
      rules:
        - alert: WeChatPayAPIBreakingChange
          expr: count(wechatpay_http_response_total{status="403"}) / count(wechatpay_http_response_total) > 0.1
          for: 5m
          labels:
            severity: P1
            team: payment
          annotations:
            summary: "微信支付 API 返回 403 比例超 10%，疑似接口变更或证书过期"
            
        - alert: TencentIMAPIChange
          expr: rate(tim_api_fail_total{code=~"20001|20009"}[5m]) > 5
          for: 3m
          labels:
            severity: P2
            team: im
          annotations:
            summary: "腾讯云 IM 鉴权告警，疑似 SDK Key 或 UserSig 算法变更"
```

### 10.3 降级路径

| 主通道 | 故障现象 | 兜底方案 |
|---|---|---|
| 微信支付 | 返回 SYSTEMERROR | 降级 → 支付宝支付（H5/小程序） |
| 微信支付 | 回调 3 次失败 | XXL-Job 补单 + 人工对账 |
| 腾讯云 IM | 连接超时 | 降级 → 站内消息+短信通知 |
| 高德定位 | 定位失败 | 降级 → 腾讯位置服务；再失败 → 用户手动输入 |
| 腾讯云 SMS | 发送超时 | 切换 → 阿里云 SMS（10s 内完成） |
| 内容安全 | API 超时 5s | 放行 → 后台异步扫描 + 人工打标 |
| 小米推送 | 通道无响应 | 走 uni-push 公共通道兜底 |

### 10.4 License 兼容性扫描

```bash
# CI Pipeline 加入 License 扫描（禁止 GPL 污染开源仓库）
# 工具: license-checker 或 FOSSA

#!/bin/bash
# scripts/license-scan.sh（Java / Gradle 项目 License 扫描）
# 工具: license-gradle-plugin 或 FOSSA CLI

# 方式 1：生成依赖 License 报告
./gradlew generateLicenseReport

# 方式 2：解析报告并校验白名单/黑名单
ALLOWED_LICENSES="MIT,Apache-2.0,BSD-2-Clause,BSD-3-Clause,ISC,Unicode-DFS-2016,EPL-2.0"
FORBIDDEN_LICENSES="GPL-2.0,GPL-3.0,AGPL-3.0,LGPL-2.1,LGPL-3.0,SSPL-1.0"

# 解析 build/reports/dependencies/license-report.csv
while IFS=',' read -r artifact license; do
    license_clean=$(echo "$license" | tr -d '"' | xargs)
    if echo ",$FORBIDDEN_LICENSES," | grep -q ",$license_clean,"; then
        echo "❌ FORBIDDEN: $artifact → $license_clean"
        exit 1
    fi
    echo "✅ $artifact → $license_clean"
done < <(tail -n +2 build/reports/dependencies/license-report.csv)

# 白名单（商业友好 License）
ALLOWED_LICENSES="MIT,Apache-2.0,BSD-2-Clause,BSD-3-Clause,ISC,Unicode-DFS-2016,EPL-2.0"

# 黑名单（禁止带 Copyleft 的 License）
FORBIDDEN_LICENSES="GPL-2.0,GPL-3.0,AGPL-3.0,LGPL-2.1,LGPL-3.0,SSPL-1.0"
```

---

## 附录 A：SDK 仓库目录结构参考

```
src/
├── main/java/com/xfdj/
│   ├── config/
│   │   ├── WechatPayConfig.java        # 微信支付 SDK 配置
│   │   ├── TencentIMConfig.java        # 腾讯云 IM SDK 配置
│   │   ├── AMapConfig.java             # 高德地图 SDK 配置
│   │   ├── CosClientConfig.java        # 腾讯云 COS 配置
│   │   ├── HttpClientConfig.java       # 统一 HTTP 客户端（§9.2）
│   │   └── SmsConfig.java              # 短信 SDK 配置
│   ├── client/
│   │   ├── WXPayV3Client.java          # 微信支付 V3 完整方法（§2.1）
│   │   ├── TimUserSigGenerator.java    # IM UserSig 生成器（§3.2）
│   │   ├── ImageAuditClient.java       # 内容安全客户端（§7.1）
│   │   └── CosStorageClient.java       # 对象存储客户端
│   └── controller/
│       └── MiniProgramAuthController.java  # 小程序登录 + code2session（§6.2）
└── test/
    └── java/com/xfdj/mocks/
        ├── MockWeChatPayService.java
        └── MockTXIMService.java
```

---

## 附录 B：引用文档

| 文档 | 关联章节 |
|---|---|
| [02-技术选型与架构设计](02-技术选型与架构设计.md) | §4.1 Sa-Token 1.46 终裁、Sentinel 1.8.9 M4 后、Redisson 限流器 |
| [08-接口设计(API)](08-接口设计(API).md) | §1.2 四端前缀/Bearer、§2.1 mini-login 单 token 出参契约 |
| [13-AI 编程规约（大厂级）](13-AI编程规约(大厂级).md) | §15.2 已审批依赖清单、§16.1 module-auth/starter 落点 |
| [15-第三方对接手册](15-第三方对接手册.md) | §2-§11 对接总览、支付、IM、LBS、核身、SMS、存储、推送、Checklist |
| [24-错误码完整字典](24-错误码完整字典.md) | 全量 SDK 调用错误码映射（网络错误、业务错误、支付错误） |

---

## 变更记录

| 版本 | 日期 | 批次 | 变更摘要 |
|---|---|---|---|
| v1.0 | 2026-10-28 | — | 初版 |
| v2.0 | 2026-11-10 | 第 32 批（O-27 闭环 + O-37 对齐）| **主版本升级**。**O-27 鉴权链重写**：①§6.1 前端 `login()` 由 accessToken+refreshToken 双令牌改 Sa-Token 单 token，存储键 `access_token/refresh_token` → `token`，URL `/api/v1/auth/mini-login` → `/api/v1/user/auth/mini-login`（四端前缀，08 §2.1）；②§6.2 `MiniProgramAuthController` 路径 `/api/v1/auth` → `/api/v1/user/auth`，删除 `jwtService.generateAccessToken/RefreshToken`，改 `StpUserUtil.login` + `StpLogic.getTokenValue/getTokenTimeout`，`AuthResponse` 删 refreshToken、出参对齐 `token/expiresIn/isNewUser/userId`（userId 转 String），expiresIn 取实际剩余秒数不硬编码。**O-37 机械对齐（不改技术内容）**：③总表 #2/#3 腾讯 IM 标 M1 STUB/M2 真通道、§3 章首加 `im.phase1_scope=STUB` 警示；④#17 支付宝标 M3 后（M1 仅 Mock 微信支付）；⑤#22 Sentinel 标 M4 后/M0–M4 不部署、版本 2023.0.3.2 改正为 02 钉版 1.8.9、失效指针 24→02 §4.1/13 §14，一期限流改指 Redisson RRateLimiter；⑥#23 OkHttp 实测未入 13 §15.2 审批清单，指针改 13 §15.2 并标清单外待审批。**登记 O-38 不在本批擅改**：§9 Resilience4j 熔断限流（一期单体进程内、与 Redisson 限流职责重叠）、§10.1 Gradle（项目实际 Maven）、#23 OkHttp 清单外依赖、附录 A 包名 `com.xfdj` 与 13 基线 `com.xinfei.xfdj` 漂移、token 有效期定值。 |
| v2.1 | 2026-11-11 | 第 41 批（O-38⑥ 机械收口）| **包名漂移对齐 13 §16 基线，纯包名根替换、零技术内容变更**：§3.2 行207 UserSig 生成器示例 `package com.xfdj.im` → `package com.xinfei.xfdj.im`（子包 im 原样保留，不发明新子包）；物理 `xfdj-server` 源码实测全部 `com.xinfei.xfdj.*`、裸包名零残留。同批同源漂移收口：26 号 3 处（security.crypto 包名、logback conversionRule/logger）、35 号 1 处（infrastructure.config 包名）。v2.0 变更行内 `com.xfdj` 历史登记文字按判例纪律保留不回写。**O-38⑤ Gradle（§10.1/§10.4 两段示例，含待审批 okhttp/resilience4j）及①②③④ 维持待裁** |
| v2.2 | 2026-11-11 | 第 46 批（O-38① 裁决收口）| **token 有效期定值落裁，SDK 集成技术内容零变更、不引入清单外依赖**：§6.2 mini-login 集成序列行549 注释「禁止硬编码 3600/7200（O-38 悬置）」转裁决口径——超时由 `application.yml` 的 `sa-token.timeout=604800`（7 天，O-38① 裁决）统一配置，`expiresIn` 仍取 `StpLogic.getTokenTimeout()` 动态回填、禁代码字面量。O-38②（spring-security-crypto）③（OkHttp 4.12.0）④（Resilience4j 2.2.0）依赖审批、⑤ Gradle→Maven 重写维持待裁。联动 08 v1.19、26 v2.2、01 v1.24、30 v1.9、32 v1.6、45 v1.32、05 v3.25 |
