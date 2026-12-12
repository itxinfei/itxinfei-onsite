/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：服务类目域对外 API（Spring Modulith 跨模块契约，13 §16.1：api = 接口 + DTO）。
 */
package com.itxinfei.onsite.modules.catalog.api;

import java.util.List;

import com.itxinfei.onsite.modules.catalog.api.dto.ServiceItemDTO;

/**
 * 服务类目域对外 API（Spring Modulith 跨模块契约，13 §16.1：api = 接口 + DTO）。
 *
 * <p>归 itxinfei-onsite-catalog 模块暴露；itxinfei-onsite-order 等其他模块下单前须经本接口校验项目
 * 上架状态与价格，不得直接注入 {@code ServiceItemMapper}（AGENTS.md §6.1 模块所有权），
 * 亦不得依赖 {@code catalog.entity.ServiceItem} 实体（O-77：契约仅暴露 DTO）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface CatalogApi {

    /**
     * 按 ID 查询项目（任意状态，含已删除）。
     *
     * @param id 项目 ID
     * @return 项目 DTO，不存在返回 null
     */
    ServiceItemDTO getById(Long id);

    /**
     * 按 ID 查询上架项目（下单前置校验用）。
     *
     * @param id 项目 ID
     * @return 项目 DTO
     * @throws com.itxinfei.onsite.modules.catalog.error.CatalogErrorCode#NOT_FOUND_OR_OFF_SALE 项目不存在或已下架
     */
    ServiceItemDTO getOnSaleById(Long id);

    /**
     * 上架服务项列表（G19 定价建议，08 §5.29：城市均价 / 商户在架项）。
     *
     * @param cityId     城市 ID（可空 = 不限城市）
     * @param merchantId 商户 ID（可空 = 不限商户）
     * @param limit      上限
     * @return 上架服务项（status=1）
     */
    List<ServiceItemDTO> listOnSale(Integer cityId, Long merchantId, int limit);
}
