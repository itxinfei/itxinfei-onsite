/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：首页运营内容领域服务（08 §2.2 banners/cities，45 矩阵 C2）。
 */
package com.itxinfei.onsite.modules.catalog.service;

import java.util.List;

import com.itxinfei.onsite.modules.catalog.dto.BannerResp;
import com.itxinfei.onsite.modules.catalog.dto.CityResp;

/**
 * 首页运营内容领域服务（08 §2.2 banners/cities，45 矩阵 C2）。
 *
 * <p>Banner 数据源 marketing_activity（36 §3.1）；城市数据源 city_open join region。
 * 静态数据 Redis 5min 缓存（36 §3.4，key 前缀 {@code itxinfei-onsite:home:}）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface HomeContentService {

    /**
     * 首页 Banner 列表（08 §2.2 GET /api/v1/user/home/banners）。
     *
     * <p>进行中（status=1 且在有效期）且 banner 图非空的活动，取前 5 条。
     *
     * @return Banner 列表，空返回空列表
     */
    List<BannerResp> banners();

    /**
     * 已开通城市列表（08 §2.2 GET /api/v1/user/home/cities）。
     *
     * @return 城市列表，空返回空列表
     */
    List<CityResp> cities();
}