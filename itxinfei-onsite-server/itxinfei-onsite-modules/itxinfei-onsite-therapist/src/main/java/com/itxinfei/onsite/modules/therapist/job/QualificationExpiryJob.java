/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师资质过期每日扫描任务（08 §5.4 B12：每日 06:00）。
 */
package com.itxinfei.onsite.modules.therapist.job;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.modules.therapist.entity.Therapist;
import com.itxinfei.onsite.modules.therapist.entity.TherapistQualification;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistMapper;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistQualificationMapper;
import com.itxinfei.onsite.modules.therapist.service.impl.QualificationAlertServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RedissonClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 技师资质过期每日扫描任务（08 §5.4 B12 ①-③）。
 *
 * <p>08 契约口径：XXL-Job 每日 06:00 扫健康证（qual_type=1 + audit_status=1）；
 * 过期（valid_until &lt; 今日）自动下线技师 + 运营工单；豁免期（Redis 标记）跳过下线。
 * M1 口径：本地 @Scheduled（XXL-Job = M2 调度接入）；预警通知推送
 * （notification type=4）= M2 通知中心通道，M1 日志留痕。
 *
 * <p>07 therapist.status 枚举：0 待审核 / 1 上岗 / 2 休息 / 3 下线 / 4 冻结——
 * 自动下线置 3（08 注「status=0」为笔误，以 07 枚举为准）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@Component
public class QualificationExpiryJob {

    /** 资质类型：1 健康证（08 §5.4 B12 ① 扫表范围）。 */
    private static final int QUAL_TYPE_HEALTH = 1;

    /** 资质审核状态：1 已通过。 */
    private static final int AUDIT_STATUS_PASSED = 1;

    /** 技师状态：1 上岗 / 3 下线（07 therapist.status 枚举）。 */
    private static final int THERAPIST_STATUS_ON_DUTY = 1;
    private static final int THERAPIST_STATUS_OFFLINE = 3;

    private final TherapistQualificationMapper qualificationMapper;
    private final TherapistMapper therapistMapper;
    private final RedissonClient redissonClient;

    public QualificationExpiryJob(TherapistQualificationMapper qualificationMapper, TherapistMapper therapistMapper,
                                  RedissonClient redissonClient) {
        this.qualificationMapper = qualificationMapper;
        this.therapistMapper = therapistMapper;
        this.redissonClient = redissonClient;
    }

    /** 每日 06:00 资质过期扫描（08 §5.4 B12 ①：XXL-Job 每日 06:00，M1 本地调度同窗）。 */
    @Scheduled(cron = "0 0 6 * * ?")
    public void scan() {
        LocalDate today = LocalDate.now();
        List<TherapistQualification> expired = qualificationMapper.selectList(
                new LambdaQueryWrapper<TherapistQualification>()
                        .eq(TherapistQualification::getQualType, QUAL_TYPE_HEALTH)
                        .eq(TherapistQualification::getAuditStatus, AUDIT_STATUS_PASSED)
                        .lt(TherapistQualification::getValidUntil, today));
        if (expired.isEmpty()) {
            return;
        }

        Map<Long, List<TherapistQualification>> byTherapist = expired.stream()
                .collect(Collectors.groupingBy(TherapistQualification::getTherapistId));
        int offlined = 0;
        for (Map.Entry<Long, List<TherapistQualification>> e : byTherapist.entrySet()) {
            Long therapistId = e.getKey();
            // 豁免期跳过（08 ⑤：运营手动豁免最长 7 天，到期重新进入过期处置）
            if (redissonClient.<String>getBucket(
                    QualificationAlertServiceImpl.EXEMPT_KEY + therapistId + ":" + QUAL_TYPE_HEALTH)
                    .isExists()) {
                continue;
            }
            Therapist therapist = therapistMapper.selectById(therapistId);
            // 自动下线（08 ③）：仅上岗（1）→ 下线（3）；休息/已下线/冻结不动
            if (therapist != null && therapist.getStatus() != null
                    && therapist.getStatus() == THERAPIST_STATUS_ON_DUTY) {
                therapist.setStatus(THERAPIST_STATUS_OFFLINE);
                therapistMapper.updateById(therapist);
                offlined++;
                log.warn("[QualificationExpiryJob] 健康证过期自动下线 therapistId={} certNo={}",
                        therapistId, e.getValue().get(0).getCertNo());
            }
        }
        // 预警通知推送（notification type=4）= M2 通知中心通道，M1 日志留痕（08 ②）
        log.warn("[QualificationExpiryJob] 本轮健康证过期 {} 条 / 自动下线 {} 名技师（预警推送 M2）",
                expired.size(), offlined);
    }
}
