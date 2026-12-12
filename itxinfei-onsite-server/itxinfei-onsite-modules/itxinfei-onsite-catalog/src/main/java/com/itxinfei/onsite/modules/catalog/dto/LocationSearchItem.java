/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：地址搜索列表项（08 §6.4 common/location/search，M1 行政区划字典口径）。
 */
package com.itxinfei.onsite.modules.catalog.dto;

/**
 * 地址搜索列表项（08 §6.4 common/location/search）。
 *
 * <p>M1 口径：无地图 SDK，按 region 行政区划字典名称模糊检索（11 §10 腾讯位置 M2）；
 * fullAddress 为省市区拼接全路径。
 *
 * @param regionId    行政区划 ID
 * @param name        区划名称
 * @param level       层级：1 省 / 2 市 / 3 区县
 * @param parentId    父级区划 ID
 * @param postalCode  邮编
 * @param fullAddress 省市区全路径
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record LocationSearchItem(
        Integer regionId,
        String name,
        Integer level,
        Integer parentId,
        String postalCode,
        String fullAddress
) {
}
