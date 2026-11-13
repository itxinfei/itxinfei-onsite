package com.xinfei.xfdj.modules.catalog.api.impl;

import org.springframework.stereotype.Service;

import com.xinfei.xfdj.modules.catalog.api.CatalogApi;
import com.xinfei.xfdj.modules.catalog.entity.ServiceItem;
import com.xinfei.xfdj.modules.catalog.service.ServiceItemService;

/**
 * {@link CatalogApi} 实现：委托 ServiceItemService。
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
    public ServiceItem getById(Long id) {
        return serviceItemService.getById(id);
    }

    @Override
    public ServiceItem getOnSaleById(Long id) {
        return serviceItemService.getOnSaleById(id);
    }
}