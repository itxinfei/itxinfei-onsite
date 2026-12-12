/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：服务项目单测（08 §4.3 商户端 CRUD + 变更审计；08 §2.2 C 端查询）。
 */
package com.itxinfei.onsite.modules.catalog.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.catalog.dto.MerchantServiceCreateReq;
import com.itxinfei.onsite.modules.catalog.dto.UserServiceDetailResp;
import com.itxinfei.onsite.modules.catalog.entity.ServiceChangeLog;
import com.itxinfei.onsite.modules.catalog.entity.ServiceItem;
import com.itxinfei.onsite.modules.catalog.error.CatalogErrorCode;
import com.itxinfei.onsite.modules.catalog.mapper.CategoryMapper;
import com.itxinfei.onsite.modules.catalog.mapper.ServiceChangeLogMapper;
import com.itxinfei.onsite.modules.catalog.mapper.ServiceItemMapper;

import tools.jackson.databind.ObjectMapper;

/**
 * 服务项目单测（08 §4.3 商户端 CRUD + 变更审计；08 §2.2 C 端查询）。
 *
 * <p>覆盖：C 端详情（不存在/下架/正常）、商户创建（类目校验 + 审计落日志）、
 * 商户越权防护（跨商户操作 → ParamException）、软删 + 审计。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class ServiceItemServiceImplTest {

    private static final Long MERCHANT_A = 10L;
    private static final Long MERCHANT_B = 20L;
    private static final Long ITEM_ID = 1L;

    private ServiceItemMapper serviceItemMapper;
    private ServiceChangeLogMapper changeLogMapper;
    private CategoryMapper categoryMapper;
    private ServiceItemServiceImpl service;

    @BeforeEach
    void setUp() {
        serviceItemMapper = mock(ServiceItemMapper.class);
        changeLogMapper = mock(ServiceChangeLogMapper.class);
        categoryMapper = mock(CategoryMapper.class);
        service = new ServiceItemServiceImpl(serviceItemMapper, changeLogMapper,
                categoryMapper, new ObjectMapper());
    }

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, ServiceItem.class);
    }

    /** 商户 A 的上架项目。 */
    private ServiceItem onSaleItem() {
        ServiceItem item = new ServiceItem();
        item.setId(ITEM_ID);
        item.setMerchantId(MERCHANT_A);
        item.setCategoryId(1);
        item.setName("全身推拿");
        item.setDurationMin(60);
        item.setPrice(12800L);
        item.setStatus(1);
        return item;
    }

    // ==================== C 端查询 ====================

    @Test
    void detailForUserRejectsMissing() {
        when(serviceItemMapper.selectById(ITEM_ID)).thenReturn(null);
        assertThatThrownBy(() -> service.getDetailForUser(ITEM_ID))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(CatalogErrorCode.NOT_FOUND_OR_OFF_SALE));
    }

    @Test
    void detailForUserRejectsOffSale() {
        ServiceItem offSale = onSaleItem();
        offSale.setStatus(2); // 下架
        when(serviceItemMapper.selectById(ITEM_ID)).thenReturn(offSale);
        assertThatThrownBy(() -> service.getDetailForUser(ITEM_ID))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(CatalogErrorCode.NOT_FOUND_OR_OFF_SALE));
    }

    @Test
    void detailForUserReturnsOnSaleItem() {
        when(serviceItemMapper.selectById(ITEM_ID)).thenReturn(onSaleItem());
        UserServiceDetailResp resp = service.getDetailForUser(ITEM_ID);
        assertThat(resp.name()).isEqualTo("全身推拿");
        assertThat(resp.price()).isEqualTo("12800");
        assertThat(resp.skuList()).hasSize(1);
    }

    @Test
    void getOnSaleByIdRejectsOffSale() {
        ServiceItem offSale = onSaleItem();
        offSale.setStatus(0); // 已删除
        when(serviceItemMapper.selectById(ITEM_ID)).thenReturn(offSale);
        assertThatThrownBy(() -> service.getOnSaleById(ITEM_ID))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(CatalogErrorCode.NOT_FOUND_OR_OFF_SALE));
    }

    // ==================== 商户端创建 ====================

    @Test
    void createRejectsMissingCategory() {
        when(categoryMapper.selectById(99)).thenReturn(null);
        MerchantServiceCreateReq req = new MerchantServiceCreateReq(
                99, 0, "足疗", null, null, null, 60, 9800L, null, 1, null, null);
        assertThatThrownBy(() -> service.create(MERCHANT_A, 1L, req))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("类目不存在");
        verify(serviceItemMapper, never()).insert(any(ServiceItem.class));
    }

    @Test
    void createInsertsItemAndWritesAuditLog() {
        when(categoryMapper.selectById(1)).thenReturn(new com.itxinfei.onsite.modules.catalog.entity.Category());
        MerchantServiceCreateReq req = new MerchantServiceCreateReq(
                1, 0, "足疗", "缓解疲劳", null, null, 60, 9800L, 12800L, 1, null, null);

        Long id = service.create(MERCHANT_A, 1L, req);

        verify(serviceItemMapper).insert(any(ServiceItem.class));
        verify(changeLogMapper).insert(any(ServiceChangeLog.class)); // CHANGE_CREATE=1 审计
    }

    // ==================== 商户端越权防护 ====================

    @Test
    void updateRejectsForeignMerchant() {
        when(serviceItemMapper.selectById(ITEM_ID)).thenReturn(onSaleItem()); // 归属 MERCHANT_A
        assertThatThrownBy(() -> service.update(MERCHANT_B, 2L, ITEM_ID,
                new com.itxinfei.onsite.modules.catalog.dto.MerchantServiceUpdateReq(
                        null, null, "改名", null, null, null, null, null, null,
                        null, null, null, null)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("无权操作");
        verify(serviceItemMapper, never()).updateById(any(ServiceItem.class));
    }

    @Test
    void deleteRejectsForeignMerchant() {
        when(serviceItemMapper.selectById(ITEM_ID)).thenReturn(onSaleItem());
        assertThatThrownBy(() -> service.delete(MERCHANT_B, 2L, ITEM_ID))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("无权操作");
    }

    @Test
    void deleteSoftDeletesAndWritesAuditLog() {
        when(serviceItemMapper.selectById(ITEM_ID)).thenReturn(onSaleItem());
        service.delete(MERCHANT_A, 1L, ITEM_ID);
        verify(serviceItemMapper).updateById(any(ServiceItem.class)); // status=0 软删
        verify(changeLogMapper).insert(any(ServiceChangeLog.class)); // CHANGE_DELETE=5 审计
    }
}