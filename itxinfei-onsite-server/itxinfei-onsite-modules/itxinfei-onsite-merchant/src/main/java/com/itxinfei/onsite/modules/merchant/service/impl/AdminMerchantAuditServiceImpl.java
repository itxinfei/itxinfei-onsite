/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端商户入驻审核服务实现（08 §5.2）。
 */
package com.itxinfei.onsite.modules.merchant.service.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.merchant.dto.AdminAuditReq;
import com.itxinfei.onsite.modules.merchant.dto.AdminMerchantAuditResp;
import com.itxinfei.onsite.modules.merchant.entity.Merchant;
import com.itxinfei.onsite.modules.merchant.entity.MerchantQualification;
import com.itxinfei.onsite.modules.merchant.mapper.MerchantMapper;
import com.itxinfei.onsite.modules.merchant.mapper.MerchantQualificationMapper;
import com.itxinfei.onsite.modules.merchant.service.AdminMerchantAuditService;

/**
 * 运营端商户入驻审核服务实现（08 §5.2）。
 *
 * <p>审核口径：通过（approved=true）→ 资质 audit_status 全部置 1 + 主表 status 0→1；
 * 驳回（approved=false）→ 待审资质 audit_status 置 2 + audit_remark，主表维持 0 待重新提交。
 * 状态变更写 SLF4J 上下文日志留痕（audit_log service 归 admin 模块，不跨模块直调）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class AdminMerchantAuditServiceImpl implements AdminMerchantAuditService {

    private static final Logger log = LoggerFactory.getLogger(AdminMerchantAuditServiceImpl.class);

    private final MerchantMapper merchantMapper;
    private final MerchantQualificationMapper qualificationMapper;

    public AdminMerchantAuditServiceImpl(MerchantMapper merchantMapper,
                                         MerchantQualificationMapper qualificationMapper) {
        this.merchantMapper = merchantMapper;
        this.qualificationMapper = qualificationMapper;
    }

    @Override
    public PageResult<AdminMerchantAuditResp> pendingList(int page, int pageSize) {
        Page<Merchant> result = merchantMapper.selectPage(
                new Page<>(page, pageSize),
                new LambdaQueryWrapper<Merchant>().eq(Merchant::getStatus, 0)
                        .orderByAsc(Merchant::getCreatedAt));
        var list = result.getRecords().stream().map(m -> {
            long pending = qualificationMapper.selectCount(new LambdaQueryWrapper<MerchantQualification>()
                    .eq(MerchantQualification::getMerchantId, m.getId())
                    .eq(MerchantQualification::getAuditStatus, 0));
            return new AdminMerchantAuditResp(
                    String.valueOf(m.getId()),
                    m.getMerchantName(),
                    m.getMerchantType(),
                    maskMobile(m.getMobile()),
                    m.getContactName(),
                    m.getCityId(),
                    m.getStatus(),
                    (int) pending,
                    m.getCreatedAt());
        }).toList();
        return PageResult.of(result.getTotal(), page, pageSize, list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long merchantId, AdminAuditReq req) {
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw new ParamException("商户不存在");
        }
        // 更新待审资质结论
        List<MerchantQualification> pending = qualificationMapper.selectList(
                new LambdaQueryWrapper<MerchantQualification>()
                        .eq(MerchantQualification::getMerchantId, merchantId)
                        .eq(MerchantQualification::getAuditStatus, 0));
        for (MerchantQualification q : pending) {
            q.setAuditStatus(req.approved() ? 1 : 2);
            q.setAuditRemark(req.auditRemark());
            qualificationMapper.updateById(q);
        }
        // 通过 → 主表 status 0→1；驳回 → 维持 0
        if (req.approved()) {
            Merchant update = new Merchant();
            update.setId(merchantId);
            update.setStatus(1);
            update.setAuditRemark(req.auditRemark());
            merchantMapper.updateById(update);
        }
        log.info("[运营端商户审核] merchantId={} approved={} 资质数={}", merchantId, req.approved(), pending.size());
    }

    /** 手机号脱敏：前 3 + **** + 后 4。 */
    private String maskMobile(String mobile) {
        if (mobile == null || mobile.length() < 7) {
            return mobile;
        }
        return mobile.substring(0, 3) + "****" + mobile.substring(mobile.length() - 4);
    }
}
