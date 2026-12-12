/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：服务项目 Service（08 §2.4 C 端查询 + §4.3 商户端 CRUD）。
 */
package com.itxinfei.onsite.modules.catalog.service;

import java.util.List;

import com.itxinfei.onsite.modules.catalog.dto.MerchantServiceCreateReq;
import com.itxinfei.onsite.modules.catalog.dto.MerchantServiceResp;
import com.itxinfei.onsite.modules.catalog.dto.MerchantServiceUpdateReq;
import com.itxinfei.onsite.modules.catalog.dto.UserServiceDetailResp;
import com.itxinfei.onsite.modules.catalog.dto.UserServiceItemResp;
import com.itxinfei.onsite.modules.catalog.entity.ServiceItem;

/**
 * 服务项目 Service（08 §2.4 C 端查询 + §4.3 商户端 CRUD）。
 *
 * <p>商户端变更全程落 service_change_log（07 §2.4，保留 180 天）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface ServiceItemService {

    // ---- C 端（公开） ----

    /**
     * C 端项目列表（仅上架，按类目/商户/城市筛选）。
     *
     * @param categoryId 类目 ID（可空）
     * @param merchantId 商户 ID（可空）
     * @param cityId     城市 ID（可空）
     * @return 上架项目列表
     */
    List<UserServiceItemResp> listForUser(Integer categoryId, Long merchantId, Integer cityId);

    /**
     * C 端项目详情（含 sku_list 多时长档位）。
     *
     * @param id 项目 ID
     * @return 项目详情
     * @throws com.itxinfei.onsite.modules.catalog.error.CatalogErrorCode#NOT_FOUND_OR_OFF_SALE 项目不存在或已下架
     */
    UserServiceDetailResp getDetailForUser(Long id);

    // ---- 商户端 ----

    /**
     * 商户名下项目列表（含上架/下架，不含已删除）。
     *
     * @param merchantId 商户 ID
     * @return 项目列表
     */
    List<MerchantServiceResp> listByMerchant(Long merchantId);

    /**
     * 发布新服务（落 change_log CREATE）。
     *
     * @param merchantId 商户 ID
     * @param operatorId 操作人（merchant_staff.id）
     * @param req        请求体
     * @return 新项目 ID
     */
    Long create(Long merchantId, Long operatorId, MerchantServiceCreateReq req);

    /**
     * 修改服务/上下架（落 change_log EDIT / ON_SALE / OFF_SALE）。
     *
     * @param merchantId 商户 ID
     * @param operatorId 操作人
     * @param id         项目 ID
     * @param req        请求体（全字段可选，非空更新）
     */
    void update(Long merchantId, Long operatorId, Long id, MerchantServiceUpdateReq req);

    /**
     * 删除服务（软删 status=0，落 change_log DELETE）。
     *
     * @param merchantId 商户 ID
     * @param operatorId 操作人
     * @param id         项目 ID
     */
    void delete(Long merchantId, Long operatorId, Long id);

    // ---- 内部（CatalogApi 委托） ----

    /**
     * 按 ID 查询项目（任意状态）。
     *
     * @param id 项目 ID
     * @return 实体，不存在返回 null
     */
    ServiceItem getById(Long id);

    /**
     * 按 ID 查询上架项目。
     *
     * @param id 项目 ID
     * @return 实体
     * @throws com.itxinfei.onsite.modules.catalog.error.CatalogErrorCode#NOT_FOUND_OR_OFF_SALE 不存在或非上架
     */
    ServiceItem getOnSaleById(Long id);
}