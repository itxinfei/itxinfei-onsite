/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端营销管理服务单测（08 §5.8；模板创建/编辑、活动上下线、不存在兜底、字段投影）。
 */
package com.itxinfei.onsite.modules.catalog.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.catalog.dto.ActivityOnlineReq;
import com.itxinfei.onsite.modules.catalog.dto.ActivityReq;
import com.itxinfei.onsite.modules.catalog.dto.CouponTemplateReq;
import com.itxinfei.onsite.modules.catalog.dto.CouponTemplateResp;
import com.itxinfei.onsite.modules.catalog.entity.CouponTemplate;
import com.itxinfei.onsite.modules.catalog.entity.MarketingActivity;
import com.itxinfei.onsite.modules.catalog.mapper.CouponTemplateMapper;
import com.itxinfei.onsite.modules.catalog.mapper.MarketingActivityMapper;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * 运营端营销管理服务单测（08 §5.8；模板创建/编辑、活动上下线、不存在兜底、字段投影）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class AdminMarketingServiceImplTest {

    private CouponTemplateMapper couponTemplateMapper;
    private MarketingActivityMapper marketingActivityMapper;
    private AdminMarketingServiceImpl service;

    /** MP Lambda 缓存初始化。 */
    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, CouponTemplate.class);
        TableInfoHelper.initTableInfo(assistant, MarketingActivity.class);
    }

    @BeforeEach
    void setUp() {
        couponTemplateMapper = mock(CouponTemplateMapper.class);
        marketingActivityMapper = mock(MarketingActivityMapper.class);
        service = new AdminMarketingServiceImpl(couponTemplateMapper, marketingActivityMapper);
    }

    /** 正常：创建模板落库 07 列，返回雪花 ID（String）。 */
    @Test
    void createCouponTemplatePersistsFieldsAndReturnsId() {
        when(couponTemplateMapper.insert(any(CouponTemplate.class))).thenAnswer(inv -> {
            inv.getArgument(0, CouponTemplate.class).setId(500L);
            return 1;
        });

        String id = service.createCouponTemplate(couponTemplateReq(1));

        assertThat(id).isEqualTo("500");
        ArgumentCaptor<CouponTemplate> captor = ArgumentCaptor.forClass(CouponTemplate.class);
        verify(couponTemplateMapper).insert(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("新人券");
        assertThat(captor.getValue().getValue()).isEqualTo(1000L);
        assertThat(captor.getValue().getStatus()).isEqualTo(1);
    }

    /** 异常：编辑不存在的模板 → ParamException(10002) 兜底。 */
    @Test
    void updateCouponTemplateNotFoundThrowsParamException() {
        when(couponTemplateMapper.selectById(404L)).thenReturn(null);

        assertThatThrownBy(() -> service.updateCouponTemplate(404L, couponTemplateReq(1)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("优惠券模板不存在");
    }

    /** 正常：上线活动 → status=1，含定时开始则同步 start_time 列。 */
    @Test
    void onlineActivitySetsRunningAndStartTime() {
        when(marketingActivityMapper.selectById(1L)).thenReturn(new MarketingActivity());
        LocalDateTime start = LocalDateTime.of(2026, 11, 20, 10, 0);

        service.onlineActivity(1L, new ActivityOnlineReq(start));

        ArgumentCaptor<MarketingActivity> captor = ArgumentCaptor.forClass(MarketingActivity.class);
        verify(marketingActivityMapper).updateById(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(1);
        assertThat(captor.getValue().getStartTime()).isEqualTo(start);
    }

    /** 正常：手动下线活动 → status=3（暂停，07 §2.8 列注释）。 */
    @Test
    void offlineActivitySetsPaused() {
        when(marketingActivityMapper.selectById(2L)).thenReturn(new MarketingActivity());

        service.offlineActivity(2L);

        ArgumentCaptor<MarketingActivity> captor = ArgumentCaptor.forClass(MarketingActivity.class);
        verify(marketingActivityMapper).updateById(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(3);
    }

    /** 异常：下线不存在的活动 → ParamException(10002) 兜底。 */
    @Test
    void offlineActivityNotFoundThrowsParamException() {
        when(marketingActivityMapper.selectById(404L)).thenReturn(null);

        assertThatThrownBy(() -> service.offlineActivity(404L))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("营销活动不存在");
    }

    /** 正常：模板列表投影（ID / 金额 String 出参，10 §1/§2）。 */
    @Test
    void couponTemplatesProjectsIdAndAmountAsString() {
        CouponTemplate template = new CouponTemplate();
        template.setId(500L);
        template.setName("新人券");
        template.setType(1);
        template.setValue(1000L);
        template.setMinAmount(5000L);
        template.setStatus(1);
        Page<CouponTemplate> page = new Page<>(1, 20);
        page.setRecords(List.of(template));
        page.setTotal(1L);
        doReturn(page).when(couponTemplateMapper).selectPage(any(), any());

        PageResult<CouponTemplateResp> result = service.couponTemplates(null, 1, 20);

        assertThat(result.getTotal()).isEqualTo(1L);
        assertThat(result.getList()).hasSize(1);
        CouponTemplateResp resp = result.getList().get(0);
        assertThat(resp.id()).isEqualTo("500");
        assertThat(resp.value()).isEqualTo("1000");
        assertThat(resp.minAmount()).isEqualTo("5000");
    }

    /** 构造模板入参（字段取自 07 §2.8 可写列）。 */
    private CouponTemplateReq couponTemplateReq(int status) {
        return new CouponTemplateReq("新人券", 1, 1000L, 5000L, 1, null,
                100, 1, 30, null, null, 1, status);
    }

    /** 编译期锚定活动请求 DTO 字段齐备（防止构造参数漂移）。 */
    @Test
    void activityReqFieldsAreComplete() {
        LocalDateTime now = LocalDateTime.now();
        ActivityReq req = new ActivityReq("双11", 1, "banner.png", "{}", now, now.plusDays(1), 0);
        assertThat(req.status()).isZero();
    }
}
