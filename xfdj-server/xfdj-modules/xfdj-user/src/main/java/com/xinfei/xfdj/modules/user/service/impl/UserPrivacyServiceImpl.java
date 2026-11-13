package com.xinfei.xfdj.modules.user.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xinfei.xfdj.common.error.BusinessException;
import com.xinfei.xfdj.common.error.ParamException;
import com.xinfei.xfdj.modules.user.dto.ConsentRevokeReq;
import com.xinfei.xfdj.modules.user.dto.ConsentStatusResp;
import com.xinfei.xfdj.modules.user.dto.DeleteDataResp;
import com.xinfei.xfdj.modules.user.dto.ProfileEditReq;
import com.xinfei.xfdj.modules.user.dto.ProfileEditResp;
import com.xinfei.xfdj.modules.user.entity.AuditQueue;
import com.xinfei.xfdj.modules.user.entity.ConsentLog;
import com.xinfei.xfdj.modules.user.entity.DeletionLog;
import com.xinfei.xfdj.modules.user.entity.User;
import com.xinfei.xfdj.modules.user.entity.UserAddress;
import com.xinfei.xfdj.modules.user.entity.UserFootprint;
import com.xinfei.xfdj.modules.user.error.UserErrorCode;
import com.xinfei.xfdj.modules.user.mapper.AuditQueueMapper;
import com.xinfei.xfdj.modules.user.mapper.ConsentLogMapper;
import com.xinfei.xfdj.modules.user.mapper.DeletionLogMapper;
import com.xinfei.xfdj.modules.user.mapper.UserAddressMapper;
import com.xinfei.xfdj.modules.user.mapper.UserFootprintMapper;
import com.xinfei.xfdj.modules.user.mapper.UserMapper;
import com.xinfei.xfdj.modules.user.service.UserPrivacyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * PIPL 隐私权利服务实现（08 §2.9 privacy · 19 §7，O-65 M1 先行三接口）。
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
 * </ul>
 *
 * @author xfdj
 * @since 1.0.0
 */
@Service
public class UserPrivacyServiceImpl implements UserPrivacyService {

    /** consent_type → consent_status JSON 键（07 v1.24：1 营销/2 画像/3 位置）。 */
    private static final Map<Integer, String> CONSENT_TYPE_KEYS = Map.of(
            1, "marketing", 2, "profile", 3, "location");

    /** 更正权 SLA 天数（19 §5.1：3 工作日；M1 按自然日计算，工作日 M2 补）。 */
    private static final int PROFILE_EDIT_SLA_DAYS = 3;

    private final UserMapper userMapper;
    private final ConsentLogMapper consentLogMapper;
    private final DeletionLogMapper deletionLogMapper;
    private final AuditQueueMapper auditQueueMapper;
    private final UserFootprintMapper userFootprintMapper;
    private final UserAddressMapper userAddressMapper;
    private final ObjectMapper objectMapper;

    public UserPrivacyServiceImpl(UserMapper userMapper,
                                  ConsentLogMapper consentLogMapper,
                                  DeletionLogMapper deletionLogMapper,
                                  AuditQueueMapper auditQueueMapper,
                                  UserFootprintMapper userFootprintMapper,
                                  UserAddressMapper userAddressMapper,
                                  ObjectMapper objectMapper) {
        this.userMapper = userMapper;
        this.consentLogMapper = consentLogMapper;
        this.deletionLogMapper = deletionLogMapper;
        this.auditQueueMapper = auditQueueMapper;
        this.userFootprintMapper = userFootprintMapper;
        this.userAddressMapper = userAddressMapper;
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
        } catch (JsonProcessingException e) {
            return defaults;
        }
    }

    /** 序列化为 JSON 字符串。 */
    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("JSON 序列化失败", e);
        }
    }
}