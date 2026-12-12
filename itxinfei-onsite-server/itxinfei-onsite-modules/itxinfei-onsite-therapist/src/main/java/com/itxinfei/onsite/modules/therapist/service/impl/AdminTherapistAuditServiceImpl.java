/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端技师入驻审核服务实现（08 §5.2）。
 */
package com.itxinfei.onsite.modules.therapist.service.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.therapist.dto.AdminAuditReq;
import com.itxinfei.onsite.modules.therapist.dto.AdminTherapistAuditResp;
import com.itxinfei.onsite.modules.therapist.entity.Therapist;
import com.itxinfei.onsite.modules.therapist.entity.TherapistQualification;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistMapper;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistQualificationMapper;
import com.itxinfei.onsite.modules.therapist.service.AdminTherapistAuditService;

/**
 * 运营端技师入驻审核服务实现（08 §5.2）。
 *
 * <p>审核口径：通过 → 资质 audit_status 全部置 1 + 主表 status 0→1（上岗）；
 * 驳回 → 待审资质 audit_status 置 2，主表维持 0 待重新提交。
 * 资质表与主表均无 remark 列，审核备注随 SLF4J 日志留痕。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class AdminTherapistAuditServiceImpl implements AdminTherapistAuditService {

    private static final Logger log = LoggerFactory.getLogger(AdminTherapistAuditServiceImpl.class);

    private final TherapistMapper therapistMapper;
    private final TherapistQualificationMapper qualificationMapper;

    public AdminTherapistAuditServiceImpl(TherapistMapper therapistMapper,
                                          TherapistQualificationMapper qualificationMapper) {
        this.therapistMapper = therapistMapper;
        this.qualificationMapper = qualificationMapper;
    }

    @Override
    public PageResult<AdminTherapistAuditResp> pendingList(int page, int pageSize) {
        Page<Therapist> result = therapistMapper.selectPage(
                new Page<>(page, pageSize),
                new LambdaQueryWrapper<Therapist>().eq(Therapist::getStatus, 0)
                        .orderByAsc(Therapist::getCreatedAt));
        var list = result.getRecords().stream().map(t -> {
            long pending = qualificationMapper.selectCount(new LambdaQueryWrapper<TherapistQualification>()
                    .eq(TherapistQualification::getTherapistId, t.getId())
                    .eq(TherapistQualification::getAuditStatus, 0));
            return new AdminTherapistAuditResp(
                    String.valueOf(t.getId()),
                    t.getName(),
                    t.getGender(),
                    maskMobile(t.getMobile()),
                    t.getLevel(),
                    t.getMerchantId(),
                    t.getStatus(),
                    (int) pending,
                    t.getCreatedAt());
        }).toList();
        return PageResult.of(result.getTotal(), page, pageSize, list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long therapistId, AdminAuditReq req) {
        Therapist therapist = therapistMapper.selectById(therapistId);
        if (therapist == null) {
            throw new ParamException("技师不存在");
        }
        List<TherapistQualification> pending = qualificationMapper.selectList(
                new LambdaQueryWrapper<TherapistQualification>()
                        .eq(TherapistQualification::getTherapistId, therapistId)
                        .eq(TherapistQualification::getAuditStatus, 0));
        for (TherapistQualification q : pending) {
            q.setAuditStatus(req.approved() ? 1 : 2);
            qualificationMapper.updateById(q);
        }
        if (req.approved()) {
            Therapist update = new Therapist();
            update.setId(therapistId);
            update.setStatus(1);
            therapistMapper.updateById(update);
        }
        log.info("[运营端技师审核] therapistId={} approved={} 资质数={} remark={}",
                therapistId, req.approved(), pending.size(), req.auditRemark());
    }

    /** 手机号脱敏：前 3 + **** + 后 4。 */
    private String maskMobile(String mobile) {
        if (mobile == null || mobile.length() < 7) {
            return mobile;
        }
        return mobile.substring(0, 3) + "****" + mobile.substring(mobile.length() - 4);
    }
}
