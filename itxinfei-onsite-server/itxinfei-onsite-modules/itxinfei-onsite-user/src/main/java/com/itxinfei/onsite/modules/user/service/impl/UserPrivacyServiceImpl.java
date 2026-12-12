/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：PIPL 隐私权利服务实现（08 §2.9 privacy · 19 §7，O-65 M1 全六接口）。
 */
package com.itxinfei.onsite.modules.user.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.user.dto.AccountDeactivateResp;
import com.itxinfei.onsite.modules.user.dto.ConsentRevokeReq;
import com.itxinfei.onsite.modules.user.dto.ConsentStatusResp;
import com.itxinfei.onsite.modules.user.dto.DataExportResp;
import com.itxinfei.onsite.modules.user.dto.DataSummaryResp;
import com.itxinfei.onsite.modules.user.dto.DeleteDataResp;
import com.itxinfei.onsite.modules.user.dto.ProfileEditReq;
import com.itxinfei.onsite.modules.user.dto.ProfileEditResp;
import com.itxinfei.onsite.modules.user.entity.AuditQueue;
import com.itxinfei.onsite.modules.user.entity.ConsentLog;
import com.itxinfei.onsite.modules.user.entity.DeletionLog;
import com.itxinfei.onsite.modules.user.entity.Notification;
import com.itxinfei.onsite.modules.user.entity.User;
import com.itxinfei.onsite.modules.user.entity.UserAddress;
import com.itxinfei.onsite.modules.user.entity.UserFootprint;
import com.itxinfei.onsite.modules.user.error.UserErrorCode;
import com.itxinfei.onsite.modules.user.mapper.AuditQueueMapper;
import com.itxinfei.onsite.modules.user.mapper.ConsentLogMapper;
import com.itxinfei.onsite.modules.user.mapper.DeletionLogMapper;
import com.itxinfei.onsite.modules.user.mapper.NotificationMapper;
import com.itxinfei.onsite.modules.user.mapper.UserAddressMapper;
import com.itxinfei.onsite.modules.user.mapper.UserFootprintMapper;
import com.itxinfei.onsite.modules.user.mapper.UserMapper;
import com.itxinfei.onsite.modules.user.port.OrderStatsPort;
import com.itxinfei.onsite.modules.user.service.UserPrivacyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * PIPL 隐私权利服务实现（08 §2.9 privacy · 19 §7，O-65 M1 全六接口）。
 *
 * <p>M1 简化决策留痕：
 * <ul>
 *   <li>delete-data：user_footprint/user_address 无 deleted 列，M1 即时物理删除
 *       （deletion_log.status=2 已物理删除）；M2 如需两阶段软删须扩表加列。</li>
 *   <li>delete-data scope=3（IM 记录）：M1 无 IM 模块，跳过不报错；M2 IM 接入后补。</li>
 *   <li>profile-edit-request：SLA 按自然日 +3 天，工作日计算 M2 补；
 *       人脸核 M1 Mock 通道，faceVerifyToken 非空即放行。</li>
 *   <li>consent-revoke：consent_status JSON 以 String 承载（同 Order.addressSnapshot 模式），
 *       NULL 视为全部授予（默认态）。</li>
 *   <li>data-summary：实名/手机脱敏返回（30 §9.7 惯例）；IM 会话数 M1 无 IM 模块恒 0，M2 补。</li>
 *   <li>data-export：M1 Mock 通道——受理即生成 Mock 下载链接推送消息中心（notification type=2 系统），
 *       audit_queue.status 置 1 可下载；真实 ZIP 打包/对象存储 M2 补。限频 7 天/次走条件插入原子仲裁
 *       （INSERT...SELECT WHERE NOT EXISTS，见 AuditQueueMapper）；链接 24h 过期翻 status=2 的定时任务
 *       M1 无、M2 待补（sla_deadline 已落过期点，M1 Mock 链接在定时任务落地前实际有效）。</li>
 *   <li>account-deactivate：无余额校验——平台无钱包体系（05 §1.3），user 表无 balance 列，M1 天然满足；
 *       冷静期内登录恢复逻辑归 auth 模块（M2 补登录侧 cancel_status=1 拦截+恢复）。</li>
 * </ul>
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class UserPrivacyServiceImpl implements UserPrivacyService {

    /** consent_type → consent_status JSON 键（07 v1.24：1 营销/2 画像/3 位置）。 */
    private static final Map<Integer, String> CONSENT_TYPE_KEYS = Map.of(
            1, "marketing", 2, "profile", 3, "location");

    /** 更正权 SLA 天数（19 §5.1：3 工作日；M1 按自然日计算，工作日 M2 补）。 */
    private static final int PROFILE_EDIT_SLA_DAYS = 3;

    /** audit_queue.request_type=4 数据导出（08 v1.20：data-export 写 audit_queue；07 v1.24 扩枚举）。 */
    private static final int REQUEST_TYPE_DATA_EXPORT = 4;

    /** 导出状态：1=可下载（19 §7 L293；M1 Mock 受理即完成置此值；0 处理中由条件插入 SQL 落库）。 */
    private static final int EXPORT_STATUS_DOWNLOADABLE = 1;

    /** 数据导出限频间隔天数（19 §7 L293：限 7 天/次）。 */
    private static final int EXPORT_INTERVAL_DAYS = 7;

    /** 导出链接有效时长小时数（08 §2.9：24h 内有效）。 */
    private static final int EXPORT_LINK_TTL_HOURS = 24;

    /** 注销冷静期天数（19 §7：14 天冷静期，期内登录即恢复）。 */
    private static final int COOLING_PERIOD_DAYS = 14;

    /** user.cancel_status=1 冷静期（07 v1.24：0 正常/1 冷静期/2 已注销）。 */
    private static final int CANCEL_STATUS_COOLING = 1;

    /** user.cancel_status=2 已注销（07 v1.24）。 */
    private static final int CANCEL_STATUS_DEACTIVATED = 2;

    /** notification.recipient_type=1 用户（07 行898）。 */
    private static final int RECIPIENT_TYPE_USER = 1;

    /** notification.type=2 系统（G14 五类：1 售后/2 系统/3 活动/4 工单/5 退款）。 */
    private static final int NOTIFICATION_TYPE_SYSTEM = 2;

    private final UserMapper userMapper;
    private final ConsentLogMapper consentLogMapper;
    private final DeletionLogMapper deletionLogMapper;
    private final AuditQueueMapper auditQueueMapper;
    private final UserFootprintMapper userFootprintMapper;
    private final UserAddressMapper userAddressMapper;
    private final NotificationMapper notificationMapper;
    private final OrderStatsPort orderStatsPort;
    private final ObjectMapper objectMapper;

    public UserPrivacyServiceImpl(UserMapper userMapper,
                                  ConsentLogMapper consentLogMapper,
                                  DeletionLogMapper deletionLogMapper,
                                  AuditQueueMapper auditQueueMapper,
                                  UserFootprintMapper userFootprintMapper,
                                  UserAddressMapper userAddressMapper,
                                  NotificationMapper notificationMapper,
                                  OrderStatsPort orderStatsPort,
                                  ObjectMapper objectMapper) {
        this.userMapper = userMapper;
        this.consentLogMapper = consentLogMapper;
        this.deletionLogMapper = deletionLogMapper;
        this.auditQueueMapper = auditQueueMapper;
        this.userFootprintMapper = userFootprintMapper;
        this.userAddressMapper = userAddressMapper;
        this.notificationMapper = notificationMapper;
        this.orderStatsPort = orderStatsPort;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ConsentStatusResp consentRevoke(Long userId, ConsentRevokeReq req, String ip) {
        User user = requireUser(userId);
        Map<String, Integer> consentMap = parseConsentStatus(user.getConsentStatus());
        for (Integer type : req.consentTypes()) {
            String key = CONSENT_TYPE_KEYS.get(type);
            if (key == null) {
                throw new ParamException("授权类型非法：" + type + "（仅支持 1 营销/2 画像/3 位置）");
            }
            consentMap.put(key, 0);
            ConsentLog log = new ConsentLog();
            log.setUserId(userId);
            log.setConsentType(type);
            log.setAction(2);
            log.setIp(ip);
            consentLogMapper.insert(log);
        }
        User update = new User();
        update.setId(userId);
        update.setConsentStatus(toJson(consentMap));
        userMapper.updateById(update);
        return new ConsentStatusResp(
                consentMap.get("marketing"), consentMap.get("profile"), consentMap.get("location"));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DeleteDataResp deleteData(Long userId, List<Integer> scopes) {
        requireUser(userId);
        if (scopes == null || scopes.isEmpty()) {
            throw new ParamException("删除范围不能为空（1 浏览/2 地址/3 IM）");
        }
        String requestId = UUID.randomUUID().toString().replace("-", "");
        List<Integer> deletedScopes = new ArrayList<>();
        for (Integer scope : scopes) {
            switch (scope) {
                case 1 -> {
                    userFootprintMapper.delete(new LambdaQueryWrapper<UserFootprint>()
                            .eq(UserFootprint::getUserId, userId));
                    deletedScopes.add(scope);
                    writeDeletionLog(userId, scope, requestId);
                }
                case 2 -> {
                    userAddressMapper.delete(new LambdaQueryWrapper<UserAddress>()
                            .eq(UserAddress::getUserId, userId));
                    deletedScopes.add(scope);
                    writeDeletionLog(userId, scope, requestId);
                }
                case 3 -> {
                    // IM 记录：M1 无 IM 模块，无数据可删，跳过（M2 IM 接入后补）
                }
                default -> throw new ParamException(
                        "删除范围非法：" + scope + "（仅支持 1 浏览/2 地址/3 IM）");
            }
        }
        return new DeleteDataResp(requestId, deletedScopes);
    }

    @Override
    public ProfileEditResp profileEditRequest(Long userId, ProfileEditReq req) {
        requireUser(userId);
        if ((req.requestType() == 1 || req.requestType() == 2)
                && (req.faceVerifyToken() == null || req.faceVerifyToken().isBlank())) {
            throw new BusinessException(UserErrorCode.FACE_VERIFY_FAILED);
        }
        AuditQueue audit = new AuditQueue();
        audit.setUserId(userId);
        audit.setRequestType(req.requestType());
        audit.setRequestBody(toJson(Map.of("oldValue", req.oldValue(), "newValue", req.newValue())));
        audit.setStatus(0);
        audit.setSlaDeadline(LocalDateTime.now().plusDays(PROFILE_EDIT_SLA_DAYS));
        auditQueueMapper.insert(audit);
        return new ProfileEditResp(String.valueOf(audit.getId()), audit.getSlaDeadline());
    }

    @Override
    public DataSummaryResp dataSummary(Long userId) {
        User user = requireUser(userId);
        long addressCount = userAddressMapper.selectCount(new LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId));
        long orderCount = orderStatsPort.countByUserId(userId);
        long footprintCount = userFootprintMapper.selectCount(new LambdaQueryWrapper<UserFootprint>()
                .eq(UserFootprint::getUserId, userId));
        // IM 会话数：M1 无 IM 模块恒 0，M2 IM 接入后补（19 §7 L292 摘要含 IM 会话数）
        return new DataSummaryResp(
                maskName(user.getRealName()),
                maskMobile(user.getMobile()),
                addressCount,
                orderCount,
                footprintCount,
                0L);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DataExportResp dataExport(Long userId) {
        requireUser(userId);
        LocalDateTime now = LocalDateTime.now();
        // 写 audit_queue（request_type=4 数据导出，08 v1.20；status=0 处理中，sla_deadline 承载链接 24h 过期点）
        // 限频 7 天/次（19 §7 L293）：条件插入原子仲裁，避免 check-then-insert 并发竞态
        long auditId = IdWorker.getId();
        int inserted = auditQueueMapper.insertExportIfNotRateLimited(auditId, userId,
                toJson(Map.of("scope", "all", "format", "zip")),
                now.plusHours(EXPORT_LINK_TTL_HOURS), now.minusDays(EXPORT_INTERVAL_DAYS));
        if (inserted == 0) {
            AuditQueue last = auditQueueMapper.selectOne(new LambdaQueryWrapper<AuditQueue>()
                    .eq(AuditQueue::getUserId, userId)
                    .eq(AuditQueue::getRequestType, REQUEST_TYPE_DATA_EXPORT)
                    .orderByDesc(AuditQueue::getCreatedAt)
                    .last("LIMIT 1"));
            throw new ParamException("数据导出限 " + EXPORT_INTERVAL_DAYS + " 天 1 次，上次申请时间："
                    + (last != null && last.getCreatedAt() != null ? last.getCreatedAt() : now));
        }
        // M1 Mock 通道：受理即生成 Mock 下载链接推送消息中心（notification type=2 系统，08 §2.9）
        String downloadUrl = "https://mss.itxinfei-onsite.local/export/" + auditId + ".zip";
        Notification notification = new Notification();
        notification.setRecipientType(RECIPIENT_TYPE_USER);
        notification.setRecipientId(userId);
        notification.setType(NOTIFICATION_TYPE_SYSTEM);
        notification.setTitle("个人信息导出包已生成");
        notification.setBody("您的全量数据导出包已生成，下载链接 " + EXPORT_LINK_TTL_HOURS
                + " 小时内有效：" + downloadUrl);
        notification.setLink(downloadUrl);
        notification.setIsRead(0);
        notificationMapper.insert(notification);
        // M1 Mock：受理即完成，状态置 1 可下载（19 §7 L293；真实 ZIP 打包 M2 补）
        AuditQueue update = new AuditQueue();
        update.setId(auditId);
        update.setStatus(EXPORT_STATUS_DOWNLOADABLE);
        auditQueueMapper.updateById(update);
        return new DataExportResp(String.valueOf(auditId), EXPORT_STATUS_DOWNLOADABLE);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AccountDeactivateResp accountDeactivate(Long userId) {
        User user = requireUser(userId);
        // 终态守卫：已注销（cancel_status=2）拒绝重复申请，防止旧 token 未失效时反复调用
        // 后推 deactivate_at、拖延 14 天冷静期后的 30 天物理删除窗口（PIPL §47，O-65 审查 W1）
        if (user.getCancelStatus() != null && user.getCancelStatus() == CANCEL_STATUS_DEACTIVATED) {
            throw new ParamException("账户已注销，无需重复申请");
        }
        // 幂等：已在冷静期直接返回当前冷静期信息（重复点击不重置起点）
        if (user.getCancelStatus() != null && user.getCancelStatus() == CANCEL_STATUS_COOLING
                && user.getDeactivateAt() != null) {
            return new AccountDeactivateResp(CANCEL_STATUS_COOLING,
                    user.getDeactivateAt(),
                    user.getDeactivateAt().plusDays(COOLING_PERIOD_DAYS));
        }
        // 校验：无进行中订单（含待支付，OrderStatsPort.hasActiveByUserId，19 §7 L297）
        if (orderStatsPort.hasActiveByUserId(userId)) {
            throw new ParamException("存在进行中的订单，无法注销（请先完成或取消所有订单）");
        }
        // 校验：无进行中售后/退款（OrderStatsPort.hasProcessingRefundByUserId）
        if (orderStatsPort.hasProcessingRefundByUserId(userId)) {
            throw new ParamException("存在进行中的售后/退款，无法注销（请先处理完毕）");
        }
        // 校验：无余额——平台无钱包体系（05 §1.3），user 表无 balance 列，M1 天然满足
        LocalDateTime now = LocalDateTime.now();
        User update = new User();
        update.setId(userId);
        update.setCancelStatus(CANCEL_STATUS_COOLING);
        update.setDeactivateAt(now);
        userMapper.updateById(update);
        return new AccountDeactivateResp(CANCEL_STATUS_COOLING, now, now.plusDays(COOLING_PERIOD_DAYS));
    }

    // ===== 内部方法 =====

    /** 写删除审计日志（M1：物理删除即完成，status=2）。 */
    private void writeDeletionLog(Long userId, Integer scope, String requestId) {
        DeletionLog log = new DeletionLog();
        log.setUserId(userId);
        log.setDeleteScope(scope);
        log.setRequestId(requestId);
        log.setStatus(2);
        log.setPhysicalDeleteAt(LocalDateTime.now());
        deletionLogMapper.insert(log);
    }

    /** 查用户，不存在抛 20001（登录态引用了不存在用户，视为 token 失效）。 */
    private User requireUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(UserErrorCode.TOKEN_INVALID);
        }
        return user;
    }

    /** 解析 consent_status JSON；NULL/空/解析失败均回退默认全部授予（19 §5.1 默认态）。 */
    private Map<String, Integer> parseConsentStatus(String json) {
        Map<String, Integer> defaults = new LinkedHashMap<>();
        defaults.put("marketing", 1);
        defaults.put("profile", 1);
        defaults.put("location", 1);
        if (json == null || json.isBlank()) {
            return defaults;
        }
        try {
            Map<String, Integer> parsed = objectMapper.readValue(json,
                    new TypeReference<LinkedHashMap<String, Integer>>() {});
            // 合并默认键，防止历史数据缺键
            defaults.putAll(parsed);
            return defaults;
        } catch (JacksonException e) {
            return defaults;
        }
    }

    /** 序列化为 JSON 字符串。 */
    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JacksonException e) {
            throw new IllegalStateException("JSON 序列化失败", e);
        }
    }

    /**
     * 实名脱敏（30 §9.7 惯例：李*明）。
     *
     * <p>两字保留姓 + *；三字及以上保留首尾，中间以 * 代替；空/单字返回原值。
     */
    private String maskName(String name) {
        if (name == null || name.length() <= 1) {
            return name;
        }
        if (name.length() == 2) {
            return name.charAt(0) + "*";
        }
        return name.charAt(0) + "*".repeat(name.length() - 2) + name.charAt(name.length() - 1);
    }

    /**
     * 手机号脱敏（13 安全惯例：138****1234）。
     *
     * <p>保留前 3 后 4，中间以 * 代替；不足 8 位无法保留首尾而不泄露全号，
     * 按位全掩（防脏数据/短号场景 PII 泄露，O-65 审查 S3）；null 返回 null。
     */
    private String maskMobile(String mobile) {
        if (mobile == null || mobile.length() < 8) {
            return mobile == null ? null : "*".repeat(mobile.length());
        }
        return mobile.substring(0, 3) + "****" + mobile.substring(mobile.length() - 4);
    }
}