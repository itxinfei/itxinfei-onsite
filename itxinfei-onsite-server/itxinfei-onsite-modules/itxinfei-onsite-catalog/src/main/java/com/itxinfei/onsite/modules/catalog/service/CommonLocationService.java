/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：公共位置服务（08 §6.4 regeo/search，M1 Mock/行政区划字典口径）。
 */
package com.itxinfei.onsite.modules.catalog.service;

import java.math.BigDecimal;
import java.util.List;

import com.itxinfei.onsite.modules.catalog.dto.LocationSearchItem;
import com.itxinfei.onsite.modules.catalog.dto.RegeoResp;

/**
 * 公共位置服务（08 §6.4 地图/位置）。
 *
 * <p>M1 口径（11 §10：腾讯位置服务 M2）：
 * regeo 返回占位地址 + 坐标回显；search 按 region 行政区划字典名称模糊检索。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface CommonLocationService {

    /**
     * 经纬度逆地理编码（08 §6.4）。
     *
     * @param longitude 经度
     * @param latitude  纬度
     * @return 地址信息（M1 占位 + 坐标回显）
     */
    RegeoResp regeo(BigDecimal longitude, BigDecimal latitude);

    /**
     * 地址搜索（08 §6.4；M1 行政区划字典名称模糊匹配，上限 20 条）。
     *
     * @param keyword 关键词
     * @return 搜索结果列表，空关键词返回空列表
     */
    List<LocationSearchItem> search(String keyword);
}
