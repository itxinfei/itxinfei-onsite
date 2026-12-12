/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师入驻领域服务实现（08 §3.2）。
 */
package com.itxinfei.onsite.modules.therapist.service.impl;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.therapist.dto.OnboardingStatusResp;
import com.itxinfei.onsite.modules.therapist.dto.OnboardingSubmitReq;
import com.itxinfei.onsite.modules.therapist.dto.OnboardingSubmitResp;
import com.itxinfei.onsite.modules.therapist.dto.QualificationUploadReq;
import com.itxinfei.onsite.modules.therapist.dto.QualificationUploadResp;
import com.itxinfei.onsite.modules.therapist.entity.Therapist;
import com.itxinfei.onsite.modules.therapist.entity.TherapistQualification;
import com.itxinfei.onsite.modules.therapist.error.TherapistErrorCode;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistMapper;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistQualificationMapper;
import com.itxinfei.onsite.modules.therapist.service.TherapistOnboardingService;

import lombok.RequiredArgsConstructor;

/**
 * 技师入驻领域服务实现（08 §3.2）。
 *
 * <p>入驻流程：upload（建草稿/挂资质）→ submit（补全信息）→ status（查进度）。
 * 草稿记录 status=0、name 占位「待完善」，submit 后仍为 0 待商户/平台审核。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class TherapistOnboardingServiceImpl implements TherapistOnboardingService {

    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final String DRAFT_NAME = "待完善";

    private final TherapistMapper therapistMapper;
    private final TherapistQualificationMapper qualificationMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public QualificationUploadResp uploadQualification(Long therapistId, Integer qualType, QualificationUploadReq req) {
        if (qualType == null || qualType < 1 || qualType > 4) {
            throw new ParamException("资质类型取值非法，须为 1-4");
        }
        LocalDate validFrom = LocalDate.parse(req.validFrom(), DATE_FMT);
        LocalDate validUntil = LocalDate.parse(req.validUntil(), DATE_FMT);
        if (!validUntil.isAfter(validFrom)) {
            throw new ParamException("有效期截止必须晚于起始");
        }

        // 首次上传：创建草稿技师记录；已有 ID：校验存在
        Long ownerId = therapistId;
        if (ownerId == null) {
            Therapist draft = new Therapist();
            draft.setName(DRAFT_NAME);
            draft.setMobile("");
            draft.setStatus(0);
            draft.setOnlineStatus(0);
            draft.setLevel(1);
            therapistMapper.insert(draft);
            ownerId = draft.getId();
        } else {
            getTherapistOrThrow(ownerId);
        }

        TherapistQualification qual = new TherapistQualification();
        qual.setTherapistId(ownerId);
        qual.setQualType(qualType);
        qual.setCertNo(req.certNo());
        qual.setCertImage(req.certImage());
        qual.setValidFrom(validFrom);
        qual.setValidUntil(validUntil);
        qual.setAuditStatus(0);
        qualificationMapper.insert(qual);

        return new QualificationUploadResp(String.valueOf(qual.getId()), 0, ownerId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OnboardingSubmitResp submit(Long therapistId, OnboardingSubmitReq req) {
        if (therapistId == null) {
            throw new ParamException("缺少技师身份标识，请先上传资质获取草稿");
        }
        Therapist therapist = getTherapistOrThrow(therapistId);
        // 仅待审核/下线（驳回重提）状态允许提交
        if (therapist.getStatus() != null && therapist.getStatus() != 0 && therapist.getStatus() != 3) {
            throw new BusinessException(TherapistErrorCode.ALREADY_BOUND,
                    "当前状态不允许重复提交入驻申请");
        }

        therapist.setName(req.name());
        therapist.setGender(req.gender());
        therapist.setMobile(req.mobile());
        therapist.setIdCardNo(req.idCard());
        therapist.setCityId(req.cityId());
        therapist.setMerchantId(req.merchantId());
        therapist.setServiceRadius(req.serviceRadius());
        therapist.setIntro(req.intro());
        therapist.setSkill(req.skills());
        therapist.setStatus(0);
        therapistMapper.updateById(therapist);

        // 绑定资质：校验归属一致（防绑定他人资质）
        if (req.qualificationIds() != null && !req.qualificationIds().isEmpty()) {
            bindQualifications(therapistId, req.qualificationIds());
        }

        return new OnboardingSubmitResp(String.valueOf(therapistId), 0);
    }

    @Override
    public OnboardingStatusResp getStatus(Long therapistId) {
        Therapist therapist = getTherapistOrThrow(therapistId);
        List<TherapistQualification> quals = qualificationMapper.selectList(
                new LambdaQueryWrapper<TherapistQualification>()
                        .eq(TherapistQualification::getTherapistId, therapistId)
                        .orderByAsc(TherapistQualification::getQualType));

        List<OnboardingStatusResp.QualificationItem> qualItems = quals.stream()
                .map(q -> new OnboardingStatusResp.QualificationItem(
                        String.valueOf(q.getId()),
                        q.getQualType(),
                        q.getAuditStatus(),
                        q.getValidUntil() == null ? null : q.getValidUntil().format(DATE_FMT)))
                .toList();

        return new OnboardingStatusResp(
                String.valueOf(therapist.getId()),
                therapist.getName(),
                therapist.getMobile(),
                therapist.getCityId(),
                therapist.getMerchantId(),
                therapist.getStatus(),
                null,
                therapist.getCreatedAt() == null ? null : therapist.getCreatedAt().format(DATETIME_FMT),
                qualItems);
    }

    private Therapist getTherapistOrThrow(Long therapistId) {
        Therapist therapist = therapistMapper.selectById(therapistId);
        if (therapist == null) {
            throw new BusinessException(TherapistErrorCode.NOT_FOUND);
        }
        return therapist;
    }

    private void bindQualifications(Long therapistId, List<String> qualificationIds) {
        Set<Long> qualIdSet = qualificationIds.stream()
                .map(Long::valueOf)
                .collect(Collectors.toSet());
        List<TherapistQualification> quals = qualificationMapper.selectBatchIds(qualIdSet);
        if (quals.size() != qualIdSet.size()) {
            throw new ParamException("存在无效的资质记录 ID");
        }
        for (TherapistQualification qual : quals) {
            if (!therapistId.equals(qual.getTherapistId())) {
                throw new ParamException("资质记录归属不一致，禁止绑定他人资质");
            }
        }
    }
}