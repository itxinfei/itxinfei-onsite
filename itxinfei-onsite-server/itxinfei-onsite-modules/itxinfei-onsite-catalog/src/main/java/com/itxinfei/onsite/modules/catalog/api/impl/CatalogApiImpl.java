/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：CatalogApi 实现：委托 ServiceItemService，实体 → 契约 DTO（O-77）。
 */
package com.itxinfei.onsite.modules.catalog.api.impl;

import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.modules.catalog.api.CatalogApi;
import com.itxinfei.onsite.modules.catalog.api.dto.ServiceItemDTO;
import com.itxinfei.onsite.modules.catalog.entity.ServiceItem;
import com.itxinfei.onsite.modules.catalog.mapper.ServiceItemMapper;
import com.itxinfei.onsite.modules.catalog.service.ServiceItemService;

/**
 * {@link CatalogApi} 实现：委托 ServiceItemService，实体 → 契约 DTO（O-77）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class CatalogApiImpl implements CatalogApi {

    /** 服务项上架状态（07 service_item.status：0 删除 / 1 上架 / 2 下架）。 */
    private static final int STATUS_ON_SALE = 1;

    private final ServiceItemService serviceItemService;
    private final ServiceItemMapper serviceItemMapper;

    public CatalogApiImpl(ServiceItemService serviceItemService, ServiceItemMapper serviceItemMapper) {
        this.serviceItemService = serviceItemService;
        this.serviceItemMapper = serviceItemMapper;
    }

    @Override
    public ServiceItemDTO getById(Long id) {
        return toDto(serviceItemService.getById(id));
    }

    @Override
    public ServiceItemDTO getOnSaleById(Long id) {
        return toDto(serviceItemService.getOnSaleById(id));
    }

    @Override
    public List<ServiceItemDTO> listOnSale(Integer cityId, Long merchantId, int limit) {
        // G19 定价建议（08 §5.29）：城市均价样本 / 商户在架项
        LambdaQueryWrapper<ServiceItem> wrapper = new LambdaQueryWrapper<ServiceItem>()
                .eq(ServiceItem::getStatus, STATUS_ON_SALE);
        if (cityId != null) {
            wrapper.eq(ServiceItem::getCityId, cityId);
        }
        if (merchantId != null) {
            wrapper.eq(ServiceItem::getMerchantId, merchantId);
        }
        wrapper.orderByAsc(ServiceItem::getId).last("LIMIT " + limit);
        return serviceItemMapper.selectList(wrapper).stream().map(this::toDto).toList();
    }

    /** 实体 → DTO，null 安全。 */
    private ServiceItemDTO toDto(ServiceItem item) {
        if (item == null) {
            return null;
        }
        ServiceItemDTO dto = new ServiceItemDTO();
        BeanUtils.copyProperties(item, dto);
        return dto;
    }
}
