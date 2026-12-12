/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师-项目绑定单测（08 §3.8）。
 */
package com.itxinfei.onsite.modules.therapist.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.modules.catalog.api.CatalogApi;
import com.itxinfei.onsite.modules.catalog.api.dto.ServiceItemDTO;
import com.itxinfei.onsite.modules.catalog.error.CatalogErrorCode;
import com.itxinfei.onsite.modules.therapist.dto.ServiceBindReq;
import com.itxinfei.onsite.modules.therapist.dto.TherapistServiceResp;
import com.itxinfei.onsite.modules.therapist.entity.TherapistService;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistServiceMapper;

/**
 * 技师-项目绑定单测（08 §3.8）。
 *
 * <p>覆盖：绑定幂等跳过、上架校验透传（30010）、列表组装
 * （名称/默认价/时长/生效价 = customPrice ?: defaultPrice）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class TherapistServiceBindServiceImplTest {

    private static final Long THERAPIST_A = 300L;
    private static final Long SVC_1 = 1001L;
    private static final Long SVC_2 = 1002L;

    private TherapistServiceMapper therapistServiceMapper;
    private CatalogApi catalogApi;
    private TherapistServiceBindServiceImpl service;

    @BeforeEach
    void setUp() {
        therapistServiceMapper = mock(TherapistServiceMapper.class);
        catalogApi = mock(CatalogApi.class);
        service = new TherapistServiceBindServiceImpl(therapistServiceMapper, catalogApi);
    }

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, TherapistService.class);
    }

    private ServiceItemDTO item(Long id, String name, Long price, Integer durationMin) {
        ServiceItemDTO item = new ServiceItemDTO();
        item.setId(id);
        item.setName(name);
        item.setPrice(price);
        item.setDurationMin(durationMin);
        item.setStatus(1);
        return item;
    }

    private TherapistService binding(Long serviceId, Long customPrice) {
        TherapistService ts = new TherapistService();
        ts.setTherapistId(THERAPIST_A);
        ts.setServiceId(serviceId);
        ts.setCustomPrice(customPrice);
        ts.setIsVisible(1);
        return ts;
    }

    // --- bind ---

    @Test
    void bindInsertsNewServices() {
        when(therapistServiceMapper.selectList(any())).thenReturn(List.of());
        when(catalogApi.getOnSaleById(SVC_1)).thenReturn(item(SVC_1, "推拿", 19900L, 60));
        when(catalogApi.getOnSaleById(SVC_2)).thenReturn(item(SVC_2, "足疗", 15900L, 45));

        service.bind(THERAPIST_A, new ServiceBindReq(List.of(SVC_1, SVC_2), null));

        verify(catalogApi).getOnSaleById(SVC_1);
        verify(catalogApi).getOnSaleById(SVC_2);
        verify(therapistServiceMapper, times(2)).insert(any(TherapistService.class));
    }

    @Test
    void bindSkipsAlreadyBoundIdempotently() {
        // SVC_1 已绑定，仅 SVC_2 需新增
        when(therapistServiceMapper.selectList(any()))
                .thenReturn(List.of(binding(SVC_1, null)));
        when(catalogApi.getOnSaleById(SVC_2)).thenReturn(item(SVC_2, "足疗", 15900L, 45));

        service.bind(THERAPIST_A, new ServiceBindReq(List.of(SVC_1, SVC_2), null));

        // 已绑定的不校验不上架、不插入
        verify(catalogApi, never()).getOnSaleById(SVC_1);
        verify(therapistServiceMapper, times(1)).insert(any(TherapistService.class));
    }

    @Test
    void bindRejectsOffSaleService() {
        when(therapistServiceMapper.selectList(any())).thenReturn(List.of());
        when(catalogApi.getOnSaleById(SVC_1))
                .thenThrow(new BusinessException(CatalogErrorCode.NOT_FOUND_OR_OFF_SALE));

        assertThatThrownBy(() -> service.bind(THERAPIST_A,
                new ServiceBindReq(List.of(SVC_1), null)))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(CatalogErrorCode.NOT_FOUND_OR_OFF_SALE));
        verify(therapistServiceMapper, never()).insert(any(TherapistService.class));
    }

    // --- listBound ---

    @Test
    void listBoundAssemblesCatalogInfo() {
        when(therapistServiceMapper.selectList(any())).thenReturn(List.of(
                binding(SVC_1, null),
                binding(SVC_2, 12800L)));
        when(catalogApi.getById(SVC_1)).thenReturn(item(SVC_1, "推拿", 19900L, 60));
        when(catalogApi.getById(SVC_2)).thenReturn(item(SVC_2, "足疗", 15900L, 45));

        List<TherapistServiceResp> resp = service.listBound(THERAPIST_A);

        assertThat(resp).hasSize(2);
        // 无自定义价 → 生效价 = 默认价
        TherapistServiceResp r1 = resp.get(0);
        assertThat(r1.serviceId()).isEqualTo(SVC_1);
        assertThat(r1.name()).isEqualTo("推拿");
        assertThat(r1.defaultPrice()).isEqualTo("19900");
        assertThat(r1.customPrice()).isNull();
        assertThat(r1.effectivePrice()).isEqualTo("19900");
        assertThat(r1.durationMin()).isEqualTo(60);
        // 有自定义价 → 生效价 = 自定义价
        TherapistServiceResp r2 = resp.get(1);
        assertThat(r2.customPrice()).isEqualTo("12800");
        assertThat(r2.effectivePrice()).isEqualTo("12800");
    }

    @Test
    void listBoundHandlesPhysicallyRemovedItem() {
        when(therapistServiceMapper.selectList(any()))
                .thenReturn(List.of(binding(SVC_1, null)));
        when(catalogApi.getById(SVC_1)).thenReturn(null);

        List<TherapistServiceResp> resp = service.listBound(THERAPIST_A);

        assertThat(resp).hasSize(1);
        assertThat(resp.get(0).name()).isEmpty();
        assertThat(resp.get(0).defaultPrice()).isNull();
        assertThat(resp.get(0).effectivePrice()).isNull();
        assertThat(resp.get(0).durationMin()).isNull();
    }
}