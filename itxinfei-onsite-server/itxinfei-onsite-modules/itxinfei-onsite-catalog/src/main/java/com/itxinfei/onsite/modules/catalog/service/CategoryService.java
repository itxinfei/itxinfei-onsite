/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：服务类目 Service（08 §2.2 首页类目树）。
 */
package com.itxinfei.onsite.modules.catalog.service;

import java.util.List;

import com.itxinfei.onsite.modules.catalog.dto.CategoryNodeResp;

/**
 * 服务类目 Service（08 §2.2 首页类目树）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface CategoryService {

    /**
     * 查询启用类目树（两级，parent_id=0 为一级）。
     *
     * @return 按 sortOrder 升序的类目树
     */
    List<CategoryNodeResp> getCategoryTree();
}