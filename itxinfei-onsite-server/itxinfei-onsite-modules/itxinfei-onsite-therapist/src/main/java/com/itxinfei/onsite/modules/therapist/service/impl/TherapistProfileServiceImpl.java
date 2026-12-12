/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师资料管理服务实现（08 §3.8）。
 */
package com.itxinfei.onsite.modules.therapist.service.impl;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.modules.therapist.dto.TherapistProfileResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistProfileUpdateReq;
import com.itxinfei.onsite.modules.therapist.entity.Therapist;
import com.itxinfei.onsite.modules.therapist.error.TherapistErrorCode;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistMapper;
import com.itxinfei.onsite.modules.therapist.service.TherapistProfileService;

/**
 * 技师资料管理服务实现（08 §3.8）。
 *
 * <p>修改走 LambdaUpdateWrapper 定列更新，仅写非 null 字段（部分更新语义）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class TherapistProfileServiceImpl implements TherapistProfileService {

    private final TherapistMapper therapistMapper;

    public TherapistProfileServiceImpl(TherapistMapper therapistMapper) {
        this.therapistMapper = therapistMapper;
    }

    @Override
    public TherapistProfileResp getProfile(Long therapistId) {
        Therapist t = therapistMapper.selectById(therapistId);
        if (t == null) {
            throw new BusinessException(TherapistErrorCode.NOT_FOUND);
        }
        return new TherapistProfileResp(
                String.valueOf(t.getId()),
                t.getName(),
                t.getAvatar(),
                t.getGender(),
                t.getBirthYear(),
                t.getMobile(),
                t.getIntro(),
                splitSkill(t.getSkill()),
                t.getWorkYears(),
                t.getLevel(),
                t.getCityId(),
                t.getServiceRadius(),
                t.getAuthFace(),
                t.getAuthHealth(),
                t.getAuthSkill(),
                t.getOnlineStatus(),
                t.getStatus(),
                t.getGradeScore(),
                t.getRatingCount(),
                t.getTotalOrders(),
                t.getMonthOrders()
        );
    }

    @Override
    public void updateProfile(Long therapistId, TherapistProfileUpdateReq req) {
        Therapist t = therapistMapper.selectById(therapistId);
        if (t == null) {
            throw new BusinessException(TherapistErrorCode.NOT_FOUND);
        }
        LambdaUpdateWrapper<Therapist> wrapper = new LambdaUpdateWrapper<Therapist>()
                .eq(Therapist::getId, therapistId);
        if (req.intro() != null) {
            wrapper.set(Therapist::getIntro, req.intro());
        }
        if (req.serviceRadius() != null) {
            wrapper.set(Therapist::getServiceRadius, req.serviceRadius());
        }
        if (req.skill() != null) {
            wrapper.set(Therapist::getSkill, req.skill());
        }
        therapistMapper.update(null, wrapper);
    }

    /** 逗号分隔标签拆分为列表（空安全）。 */
    private List<String> splitSkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return Arrays.stream(skill.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}