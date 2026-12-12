/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师资质预警服务实现（08 §5.4 B12，Redis 豁免标记）。
 */
package com.itxinfei.onsite.modules.therapist.service.impl;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.admin.api.AuditLogApi;
import com.itxinfei.onsite.modules.therapist.dto.QualificationExemptReq;
import com.itxinfei.onsite.modules.therapist.dto.QualificationExemptResp;
import com.itxinfei.onsite.modules.therapist.dto.QualificationExpiringItem;
import com.itxinfei.onsite.modules.therapist.dto.QualificationExpiringResp;
import com.itxinfei.onsite.modules.therapist.entity.Therapist;
import com.itxinfei.onsite.modules.therapist.entity.TherapistQualification;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistMapper;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistQualificationMapper;
import com.itxinfei.onsite.modules.therapist.service.QualificationAlertService;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;

/**
 * 技师资质预警服务实现（08 §5.4 B12）。
 *
 * <p>M1 口径：
 * <ul>
 *   <li>预警窗口：有效期至 [今日-7 天, 今日+30 天]（30 天预警窗 + 已过期 7 天处置余量），
 *       前置条件 audit_status=1（08 契约）；</li>
 *   <li>豁免 = Redis 限时标记（itxinfei-onsite: 前缀，10 §5；最长 7 天、一次性 SETNX 拒绝重复），
 *       豁免期每日扫描（QualificationExpiryJob）跳过下线，到期重新进入过期处置（08 ⑤）；</li>
 *   <li>预警通知推送（notification type=4）= M2 通知中心通道，M1 日志留痕。</li>
 * </ul>
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class QualificationAlertServiceImpl implements QualificationAlertService {

    /** 资质审核状态：1 已通过（08 B12 前置条件）。 */
    private static final int AUDIT_STATUS_PASSED = 1;

    /** 预警窗口（天）：30 天预警 + 已过期 7 天处置余量（M1 口径）。 */
    private static final int ALERT_WINDOW_DAYS = 30;
    private static final int RECENT_EXPIRED_WINDOW_DAYS = 7;

    /** 豁免上限/默认天数（08：最长 7 天）。 */
    private static final int EXEMPT_MAX_DAYS = 7;
    private static final int EXEMPT_DEFAULT_DAYS = 7;

    /** 豁免 Redis key 前缀（itxinfei-onsite: 前缀，10 §5）。 */
    public static final String EXEMPT_KEY = "itxinfei-onsite:qual:exempt:";

    private final TherapistQualificationMapper qualificationMapper;
    private final TherapistMapper therapistMapper;
    private final RedissonClient redissonClient;
    private final AuditLogApi auditLogApi;

    public QualificationAlertServiceImpl(TherapistQualificationMapper qualificationMapper,
                                         TherapistMapper therapistMapper, RedissonClient redissonClient,
                                         AuditLogApi auditLogApi) {
        this.qualificationMapper = qualificationMapper;
        this.therapistMapper = therapistMapper;
        this.redissonClient = redissonClient;
        this.auditLogApi = auditLogApi;
    }

    @Override
    public QualificationExpiringResp expiring(Integer qualType, String therapistName, Integer cityId) {
        LocalDate today = LocalDate.now();
        List<TherapistQualification> quals = qualificationMapper.selectList(
                new LambdaQueryWrapper<TherapistQualification>()
                        .eq(TherapistQualification::getAuditStatus, AUDIT_STATUS_PASSED)
                        .isNotNull(TherapistQualification::getValidUntil)
                        .ge(TherapistQualification::getValidUntil, today.minusDays(RECENT_EXPIRED_WINDOW_DAYS))
                        .le(TherapistQualification::getValidUntil, today.plusDays(ALERT_WINDOW_DAYS))
                        .eq(qualType != null, TherapistQualification::getQualType, qualType)
                        .orderByAsc(TherapistQualification::getValidUntil));

        Set<Long> therapistIds = quals.stream()
                .map(TherapistQualification::getTherapistId).collect(Collectors.toSet());
        Map<Long, Therapist> therapistById = new HashMap<>();
        if (!therapistIds.isEmpty()) {
            for (Therapist t : therapistMapper.selectBatchIds(therapistIds)) {
                therapistById.put(t.getId(), t);
            }
        }

        List<QualificationExpiringItem> items = new ArrayList<>();
        for (TherapistQualification q : quals) {
            Therapist t = therapistById.get(q.getTherapistId());
            if (t == null) {
                continue;
            }
            if (cityId != null && !cityId.equals(t.getCityId())) {
                continue;
            }
            if (therapistName != null && !therapistName.isBlank()
                    && (t.getName() == null || !t.getName().contains(therapistName))) {
                continue;
            }
            int remainingDays = (int) ChronoUnit.DAYS.between(today, q.getValidUntil());
            items.add(new QualificationExpiringItem(String.valueOf(q.getId()), String.valueOf(t.getId()),
                    t.getName(), t.getCityId(), q.getQualType(), q.getCertNo(), q.getValidUntil(),
                    remainingDays, levelOf(remainingDays), t.getStatus()));
        }
        // 排序：剩余天数升序（08 契约）
        items.sort(Comparator.comparingInt(QualificationExpiringItem::remainingDays));
        return new QualificationExpiringResp(items.size(), items);
    }

    @Override
    public QualificationExemptResp exempt(QualificationExemptReq req) {
        if (req == null || req.therapistId() == null || req.qualType() == null) {
            throw new ParamException("therapistId/qualType 必填");
        }
        long therapistId = Long.parseLong(req.therapistId());
        int days = req.days() == null || req.days() <= 0
                ? EXEMPT_DEFAULT_DAYS : Math.min(req.days(), EXEMPT_MAX_DAYS);

        // 前置：资质记录已通过审核（08 B12）
        Long count = qualificationMapper.selectCount(new LambdaQueryWrapper<TherapistQualification>()
                .eq(TherapistQualification::getTherapistId, therapistId)
                .eq(TherapistQualification::getQualType, req.qualType())
                .eq(TherapistQualification::getAuditStatus, AUDIT_STATUS_PASSED));
        if (count == null || count == 0) {
            throw new ParamException("资质记录不存在或未通过审核");
        }

        // 一次性：豁免生效中拒绝重复（08：最长 7 天 · 一次性）
        RBucket<String> bucket = redissonClient.getBucket(EXEMPT_KEY + therapistId + ":" + req.qualType());
        if (!bucket.setIfAbsent("1", Duration.ofDays(days))) {
            throw new ParamException("豁免生效中，不可重复豁免（一次性）");
        }

        auditLogApi.record("qualification.exempt", "therapist_qualification",
                therapistId + ":" + req.qualType(), Map.of("days", String.valueOf(days)));
        return new QualificationExemptResp(req.therapistId(), req.qualType(), LocalDateTime.now().plusDays(days));
    }

    /** 预警档位（08 §5.4 B12：30/15/7/3/0 五档；≤0 含已过期归 0 档）。 */
    static int levelOf(int remainingDays) {
        if (remainingDays <= 0) {
            return 0;
        }
        if (remainingDays <= 3) {
            return 3;
        }
        if (remainingDays <= 7) {
            return 7;
        }
        if (remainingDays <= 15) {
            return 15;
        }
        return 30;
    }
}
