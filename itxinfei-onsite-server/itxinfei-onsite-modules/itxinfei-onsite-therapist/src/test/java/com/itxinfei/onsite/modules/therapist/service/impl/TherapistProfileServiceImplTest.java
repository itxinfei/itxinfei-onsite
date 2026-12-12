/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师资料单测（08 §3.8）。
 */
package com.itxinfei.onsite.modules.therapist.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.modules.therapist.dto.TherapistProfileResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistProfileUpdateReq;
import com.itxinfei.onsite.modules.therapist.entity.Therapist;
import com.itxinfei.onsite.modules.therapist.error.TherapistErrorCode;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistMapper;

/**
 * 技师资料单测（08 §3.8）。
 *
 * <p>覆盖：资料查询（不存在 → 30005）、资料部分更新（LambdaUpdateWrapper 定列）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class TherapistProfileServiceImplTest {

    private static final Long THERAPIST_A = 300L;

    private TherapistMapper therapistMapper;
    private TherapistProfileServiceImpl service;

    @BeforeEach
    void setUp() {
        therapistMapper = mock(TherapistMapper.class);
        service = new TherapistProfileServiceImpl(therapistMapper);
    }

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Therapist.class);
    }

    private Therapist sampleTherapist() {
        Therapist t = new Therapist();
        t.setId(THERAPIST_A);
        t.setName("王师傅");
        t.setSkill("推拿,足疗");
        t.setIntro("资深技师");
        t.setStatus(1);
        t.setOnlineStatus(1);
        return t;
    }

    @Test
    void getProfileReturnsTherapistDetail() {
        when(therapistMapper.selectById(THERAPIST_A)).thenReturn(sampleTherapist());
        TherapistProfileResp resp = service.getProfile(THERAPIST_A);
        assertThat(resp.name()).isEqualTo("王师傅");
        assertThat(resp.skill()).containsExactly("推拿", "足疗"); // 逗号拆分
    }

    @Test
    void getProfileRejectsMissingTherapist() {
        when(therapistMapper.selectById(THERAPIST_A)).thenReturn(null);
        assertThatThrownBy(() -> service.getProfile(THERAPIST_A))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(TherapistErrorCode.NOT_FOUND));
    }

    @Test
    void updateProfileUpdatesNonNullFields() {
        when(therapistMapper.selectById(THERAPIST_A)).thenReturn(sampleTherapist());

        service.updateProfile(THERAPIST_A,
                new TherapistProfileUpdateReq("新简介", 10, "拔罐"));

        // LambdaUpdateWrapper 定列更新：update(null, wrapper)
        verify(therapistMapper).update(isNull(), any());
    }

    @Test
    void updateProfileRejectsMissingTherapist() {
        when(therapistMapper.selectById(THERAPIST_A)).thenReturn(null);
        assertThatThrownBy(() -> service.updateProfile(THERAPIST_A,
                new TherapistProfileUpdateReq(null, null, null)))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(TherapistErrorCode.NOT_FOUND));
    }
}