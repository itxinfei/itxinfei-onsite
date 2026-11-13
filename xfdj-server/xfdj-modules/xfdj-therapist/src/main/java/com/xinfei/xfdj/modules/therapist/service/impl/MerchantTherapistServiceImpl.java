package com.xinfei.xfdj.modules.therapist.service.impl;

import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xinfei.xfdj.common.error.BusinessException;
import com.xinfei.xfdj.common.error.ParamException;
import com.xinfei.xfdj.modules.therapist.dto.MerchantTherapistResp;
import com.xinfei.xfdj.modules.therapist.dto.TherapistAuditReq;
import com.xinfei.xfdj.modules.therapist.entity.Therapist;
import com.xinfei.xfdj.modules.therapist.error.TherapistErrorCode;
import com.xinfei.xfdj.modules.therapist.mapper.TherapistMapper;
import com.xinfei.xfdj.modules.therapist.service.MerchantTherapistService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 商户端技师管理领域服务实现（08 §4.2）。
 *
 * <p>所有操作以 merchantId 隔离：跨商户/个体技师抛 30006。
 * 审核状态机：待审核(0) → 通过=上岗(1) / 驳回=下线(3)。
 * DDL 无 audit_remark 列，审核备注 M1 仅记日志，M2 视需要加列。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MerchantTherapistServiceImpl implements MerchantTherapistService {

    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final TherapistMapper therapistMapper;

    @Override
    public List<MerchantTherapistResp> listByMerchant(Long merchantId) {
        List<Therapist> therapists = therapistMapper.selectList(
                new LambdaQueryWrapper<Therapist>()
                        .eq(Therapist::getMerchantId, merchantId)
                        .orderByDesc(Therapist::getCreatedAt));

        return therapists.stream()
                .map(this::toResp)
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long merchantId, Long therapistId, TherapistAuditReq req) {
        Therapist therapist = therapistMapper.selectById(therapistId);
        if (therapist == null) {
            throw new BusinessException(TherapistErrorCode.NOT_FOUND);
        }
        // 归属校验：个体技师（merchantId=null）商户无权审核
        if (!merchantId.equals(therapist.getMerchantId())) {
            throw new BusinessException(TherapistErrorCode.MERCHANT_PERMISSION_DENIED);
        }
        // 状态机：仅待审核(0)可审核
        if (therapist.getStatus() == null || therapist.getStatus() != 0) {
            throw new ParamException("仅待审核状态的技师可执行审核操作，当前状态：" + therapist.getStatus());
        }
        // 驳回时备注必填
        if (Boolean.FALSE.equals(req.approved())
                && (req.auditRemark() == null || req.auditRemark().isBlank())) {
            throw new ParamException("驳回时审核备注必填");
        }

        therapist.setStatus(Boolean.TRUE.equals(req.approved()) ? 1 : 3);
        therapistMapper.updateById(therapist);

        log.info("技师审核完成 merchantId={} therapistId={} approved={} remark={}",
                merchantId, therapistId, req.approved(), req.auditRemark());
    }

    private MerchantTherapistResp toResp(Therapist t) {
        return new MerchantTherapistResp(
                t.getId(),
                t.getName(),
                t.getMobile(),
                t.getStatus(),
                t.getOnlineStatus(),
                t.getLevel(),
                t.getTotalOrders() == null ? 0L : t.getTotalOrders().longValue(),
                t.getGradeScore() == null ? null : t.getGradeScore().toPlainString(),
                t.getCreatedAt() == null ? null : t.getCreatedAt().format(DATETIME_FMT));
    }
}