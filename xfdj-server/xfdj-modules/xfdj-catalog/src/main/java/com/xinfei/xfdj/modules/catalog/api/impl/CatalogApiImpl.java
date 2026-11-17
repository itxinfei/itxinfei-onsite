/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfdj
 * 描述：CatalogApi 实现：委托 ServiceItemService，实体 → 契约 DTO（O-77）。
 */
package com.xinfei.xfdj.modules.catalog.api.impl;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import com.xinfei.xfdj.modules.catalog.api.CatalogApi;
import com.xinfei.xfdj.modules.catalog.api.dto.ServiceItemDTO;
import com.xinfei.xfdj.modules.catalog.entity.ServiceItem;
import com.xinfei.xfdj.modules.catalog.service.ServiceItemService;

/**
 * {@link CatalogApi} 实现：委托 ServiceItemService，实体 → 契约 DTO（O-77）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Service
public class CatalogApiImpl implements CatalogApi {

    private final ServiceItemService serviceItemService;

    public CatalogApiImpl(ServiceItemService serviceItemService) {
        this.serviceItemService = serviceItemService;
    }

    @Override
    public ServiceItemDTO getById(Long id) {
        return toDto(serviceItemService.getById(id));
    }

    @Override
    public ServiceItemDTO getOnSaleById(Long id) {
        return toDto(serviceItemService.getOnSaleById(id));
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
