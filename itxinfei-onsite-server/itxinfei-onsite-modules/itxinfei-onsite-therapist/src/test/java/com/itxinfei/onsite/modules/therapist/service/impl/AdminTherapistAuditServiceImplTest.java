/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端技师入驻审核单测（08 §5.2 通过/驳回/异常场景）。
 */
package com.itxinfei.onsite.modules.therapist.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.therapist.dto.AdminAuditReq;
import com.itxinfei.onsite.modules.therapist.dto.AdminTherapistAuditResp;
import com.itxinfei.onsite.modules.therapist.entity.Therapist;
import com.itxinfei.onsite.modules.therapist.entity.TherapistQualification;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistMapper;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistQualificationMapper;

/**
 * 运营端技师入驻审核单测（08 §5.2）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class AdminTherapistAuditServiceImplTest {

    private TherapistMapper therapistMapper;
    private TherapistQualificationMapper qualificationMapper;
    private AdminTherapistAuditServiceImpl service;

    @BeforeEach
    void setUp() {
        therapistMapper = mock(TherapistMapper.class);
        qualificationMapper = mock(TherapistQualificationMapper.class);
        service = new AdminTherapistAuditServiceImpl(therapistMapper, qualificationMapper);
    }

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Therapist.class);
        TableInfoHelper.initTableInfo(assistant, TherapistQualification.class);
    }

    private Therapist pendingTherapist() {
        Therapist t = new Therapist();
        t.setId(6001L);
        t.setName("测试技师");
        t.setMobile("13712345678");
        t.setGender(1);
        t.setLevel(1);
        t.setStatus(0);
        return t;
    }

    @Test
    void pendingListMasksMobile() {
        Page<Therapist> page = new Page<>(1, 20);
        page.setRecords(List.of(pendingTherapist()));
        page.setTotal(1);
        when(therapistMapper.selectPage(any(), any(Wrapper.class))).thenReturn(page);
        when(qualificationMapper.selectCount(any(Wrapper.class))).thenReturn(1L);

        PageResult<AdminTherapistAuditResp> result = service.pendingList(1, 20);

        assertThat(result.getList()).hasSize(1);
        assertThat(result.getList().get(0).getMobile()).isEqualTo("137****5678");
        assertThat(result.getList().get(0).getPendingQualificationCount()).isEqualTo(1);
    }

    @Test
    void auditApproveSetsTherapistOnline() {
        Therapist t = pendingTherapist();
        TherapistQualification q = new TherapistQualification();
        q.setId(1L);
        q.setTherapistId(6001L);
        q.setAuditStatus(0);
        when(therapistMapper.selectById(6001L)).thenReturn(t);
        when(qualificationMapper.selectList(any(Wrapper.class))).thenReturn(List.of(q));

        service.audit(6001L, new AdminAuditReq(true, null));

        ArgumentCaptor<Therapist> captor = ArgumentCaptor.forClass(Therapist.class);
        verify(therapistMapper).updateById(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(1);
        assertThat(q.getAuditStatus()).isEqualTo(1);
    }

    @Test
    void auditRejectKeepsStatus() {
        Therapist t = pendingTherapist();
        when(therapistMapper.selectById(6001L)).thenReturn(t);
        when(qualificationMapper.selectList(any(Wrapper.class))).thenReturn(List.of());

        service.audit(6001L, new AdminAuditReq(false, "健康证过期"));

        verify(therapistMapper, never()).updateById(any(Therapist.class));
    }

    @Test
    void auditThrowsWhenTherapistMissing() {
        when(therapistMapper.selectById(999L)).thenReturn(null);

        assertThatThrownBy(() -> service.audit(999L, new AdminAuditReq(true, "")))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("技师不存在");
    }
}
