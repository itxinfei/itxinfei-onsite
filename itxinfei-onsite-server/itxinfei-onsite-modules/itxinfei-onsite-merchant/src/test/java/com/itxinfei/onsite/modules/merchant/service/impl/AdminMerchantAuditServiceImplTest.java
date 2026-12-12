/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端商户入驻审核单测（08 §5.2 通过/驳回/队列/异常场景）。
 */
package com.itxinfei.onsite.modules.merchant.service.impl;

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
import com.itxinfei.onsite.modules.merchant.dto.AdminAuditReq;
import com.itxinfei.onsite.modules.merchant.dto.AdminMerchantAuditResp;
import com.itxinfei.onsite.modules.merchant.entity.Merchant;
import com.itxinfei.onsite.modules.merchant.entity.MerchantQualification;
import com.itxinfei.onsite.modules.merchant.mapper.MerchantMapper;
import com.itxinfei.onsite.modules.merchant.mapper.MerchantQualificationMapper;

/**
 * 运营端商户入驻审核单测（08 §5.2）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class AdminMerchantAuditServiceImplTest {

    private MerchantMapper merchantMapper;
    private MerchantQualificationMapper qualificationMapper;
    private AdminMerchantAuditServiceImpl service;

    @BeforeEach
    void setUp() {
        merchantMapper = mock(MerchantMapper.class);
        qualificationMapper = mock(MerchantQualificationMapper.class);
        service = new AdminMerchantAuditServiceImpl(merchantMapper, qualificationMapper);
    }

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Merchant.class);
        TableInfoHelper.initTableInfo(assistant, MerchantQualification.class);
    }

    private Merchant pendingMerchant() {
        Merchant m = new Merchant();
        m.setId(5001L);
        m.setMerchantName("测试商户");
        m.setMerchantType(2);
        m.setMobile("13912345678");
        m.setStatus(0);
        return m;
    }

    @Test
    void pendingListMasksMobileAndCountsQualifications() {
        Page<Merchant> page = new Page<>(1, 20);
        page.setRecords(List.of(pendingMerchant()));
        page.setTotal(1);
        when(merchantMapper.selectPage(any(), any(Wrapper.class))).thenReturn(page);
        when(qualificationMapper.selectCount(any(Wrapper.class))).thenReturn(2L);

        PageResult<AdminMerchantAuditResp> result = service.pendingList(1, 20);

        assertThat(result.getList()).hasSize(1);
        assertThat(result.getList().get(0).getMobile()).isEqualTo("139****5678");
        assertThat(result.getList().get(0).getPendingQualificationCount()).isEqualTo(2);
    }

    @Test
    void auditApproveUpdatesQualificationsAndMerchantStatus() {
        Merchant m = pendingMerchant();
        MerchantQualification q = new MerchantQualification();
        q.setId(1L);
        q.setMerchantId(5001L);
        q.setAuditStatus(0);
        when(merchantMapper.selectById(5001L)).thenReturn(m);
        when(qualificationMapper.selectList(any(Wrapper.class))).thenReturn(List.of(q));

        service.audit(5001L, new AdminAuditReq(true, "资料齐全"));

        ArgumentCaptor<Merchant> mCaptor = ArgumentCaptor.forClass(Merchant.class);
        verify(merchantMapper).updateById(mCaptor.capture());
        assertThat(mCaptor.getValue().getStatus()).isEqualTo(1);
        assertThat(q.getAuditStatus()).isEqualTo(1);
        verify(qualificationMapper).updateById(q);
    }

    @Test
    void auditRejectKeepsMerchantStatus() {
        Merchant m = pendingMerchant();
        MerchantQualification q = new MerchantQualification();
        q.setId(1L);
        q.setMerchantId(5001L);
        q.setAuditStatus(0);
        when(merchantMapper.selectById(5001L)).thenReturn(m);
        when(qualificationMapper.selectList(any(Wrapper.class))).thenReturn(List.of(q));

        service.audit(5001L, new AdminAuditReq(false, "证照模糊"));

        verify(merchantMapper, never()).updateById(any(Merchant.class));
        assertThat(q.getAuditStatus()).isEqualTo(2);
    }

    @Test
    void auditThrowsWhenMerchantMissing() {
        when(merchantMapper.selectById(999L)).thenReturn(null);

        assertThatThrownBy(() -> service.audit(999L, new AdminAuditReq(true, "")))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("商户不存在");
    }
}
