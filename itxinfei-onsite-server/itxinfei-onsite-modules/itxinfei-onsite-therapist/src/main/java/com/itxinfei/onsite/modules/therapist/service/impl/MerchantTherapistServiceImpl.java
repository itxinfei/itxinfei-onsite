/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户端技师管理领域服务实现（08 §4.2）。
 */
package com.itxinfei.onsite.modules.therapist.service.impl;

import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.therapist.dto.MerchantTherapistResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistAuditReq;
import com.itxinfei.onsite.modules.therapist.dto.TherapistHireReq;
import com.itxinfei.onsite.modules.therapist.entity.Therapist;
import com.itxinfei.onsite.modules.therapist.error.TherapistErrorCode;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistMapper;
import com.itxinfei.onsite.modules.therapist.service.MerchantTherapistService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 商户端技师管理领域服务实现（08 §4.2）。
 *
 * <p>所有操作以 merchantId 隔离：跨商户/个体技师抛 30006。
 * 审核状态机：待审核(0) → 通过=上岗(1) / 驳回=下线(3)。
 * DDL 无 audit_remark 列，审核备注 M1 仅记日志，M2 视需要加列。
 *
 * @author itxinfei-onsite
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

        // CAS：WHERE status=0 防并发重复审核（M1 审查修复）
        int targetStatus = Boolean.TRUE.equals(req.approved()) ? 1 : 3;
        Therapist update = new Therapist();
        update.setStatus(targetStatus);
        int rows = therapistMapper.update(update, new LambdaUpdateWrapper<Therapist>()
                .eq(Therapist::getId, therapistId)
                .eq(Therapist::getStatus, 0));
        if (rows != 1) {
            throw new ParamException("技师状态已变更，请刷新后重试: " + therapistId);
        }

        log.info("技师审核完成 merchantId={} therapistId={} approved={} remark={}",
                merchantId, therapistId, req.approved(), req.auditRemark());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void hire(Long merchantId, TherapistHireReq req) {
        Therapist existing = therapistMapper.selectOne(
                new LambdaQueryWrapper<Therapist>().eq(Therapist::getMobile, req.mobile()));
        if (existing != null) {
            // 已绑定任意商户（含本商户重复绑定）→ 30004
            if (existing.getMerchantId() != null) {
                throw new BusinessException(TherapistErrorCode.ALREADY_BOUND);
            }
            // 个体技师（merchantId=null）→ 绑定本商户，置待审核
            existing.setMerchantId(merchantId);
            existing.setName(req.name());
            existing.setStatus(0);
            therapistMapper.updateById(existing);
            log.info("技师绑定商户成功 merchantId={} therapistId={}", merchantId, existing.getId());
            return;
        }
        // 不存在 → 新建技师（绑定本商户，待审核）
        Therapist therapist = new Therapist();
        therapist.setMobile(req.mobile());
        therapist.setName(req.name());
        therapist.setMerchantId(merchantId);
        therapist.setStatus(0);
        therapistMapper.insert(therapist);
        log.info("技师新建并绑定商户成功 merchantId={} therapistId={}", merchantId, therapist.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void fire(Long merchantId, Long therapistId) {
        Therapist therapist = requireMerchantTherapist(merchantId, therapistId);
        therapist.setMerchantId(null);
        therapist.setStatus(3);
        therapistMapper.updateById(therapist);
        log.info("技师解绑商户成功 merchantId={} therapistId={}", merchantId, therapistId);
    }

    @Override
    public MerchantTherapistResp detail(Long merchantId, Long therapistId) {
        Therapist therapist = requireMerchantTherapist(merchantId, therapistId);
        return toResp(therapist);
    }

    /** 归属校验：技师不存在抛 30005，非本商户抛 30006。 */
    private Therapist requireMerchantTherapist(Long merchantId, Long therapistId) {
        Therapist therapist = therapistMapper.selectById(therapistId);
        if (therapist == null) {
            throw new BusinessException(TherapistErrorCode.NOT_FOUND);
        }
        if (!merchantId.equals(therapist.getMerchantId())) {
            throw new BusinessException(TherapistErrorCode.MERCHANT_PERMISSION_DENIED);
        }
        return therapist;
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