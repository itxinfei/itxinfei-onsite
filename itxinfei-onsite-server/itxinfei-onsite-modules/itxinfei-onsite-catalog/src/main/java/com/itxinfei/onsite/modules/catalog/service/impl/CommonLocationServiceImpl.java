/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：公共位置服务实现（08 §6.4，M1 Mock/行政区划字典口径）。
 */
package com.itxinfei.onsite.modules.catalog.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.modules.catalog.dto.LocationSearchItem;
import com.itxinfei.onsite.modules.catalog.dto.RegeoResp;
import com.itxinfei.onsite.modules.catalog.entity.Region;
import com.itxinfei.onsite.modules.catalog.mapper.RegionMapper;
import com.itxinfei.onsite.modules.catalog.service.CommonLocationService;
import org.springframework.stereotype.Service;

/**
 * 公共位置服务实现（08 §6.4 地图/位置）。
 *
 * <p>M1 口径（11 §10：腾讯位置服务 M2）：regeo 返回占位地址 + 坐标回显；
 * search 按 region 行政区划字典（14 种子）名称模糊检索，上限 20 条。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class CommonLocationServiceImpl implements CommonLocationService {

    /** 搜索结果上限（M1 行政区划字典口径）。 */
    private static final int SEARCH_LIMIT = 20;

    /** 区划层级有效值：1 省 / 2 市 / 3 区县（07 region.level）。 */
    private static final int REGION_LEVEL_MAX = 3;

    private final RegionMapper regionMapper;

    public CommonLocationServiceImpl(RegionMapper regionMapper) {
        this.regionMapper = regionMapper;
    }

    @Override
    public RegeoResp regeo(BigDecimal longitude, BigDecimal latitude) {
        // M1 Mock：无地图 SDK（腾讯位置 M2，11 §10），占位行政区划 + 坐标回显
        return new RegeoResp("Mock省", "Mock市", "Mock区",
                "模拟地址 " + longitude + "," + latitude, longitude, latitude);
    }

    @Override
    public List<LocationSearchItem> search(String keyword) {
        String kw = keyword == null ? "" : keyword.trim();
        if (kw.isEmpty()) {
            return List.of();
        }
        List<Region> regions = regionMapper.selectList(new LambdaQueryWrapper<Region>()
                .like(Region::getName, kw)
                .eq(Region::getIsActive, 1)
                .orderByAsc(Region::getLevel)
                .last("LIMIT " + SEARCH_LIMIT));
        return regions.stream().map(this::toItem).toList();
    }

    private LocationSearchItem toItem(Region region) {
        return new LocationSearchItem(region.getId(), region.getName(), region.getLevel(),
                region.getParentId(), region.getPostalCode(), fullAddress(region));
    }

    /** 区划全路径（level 1 省/2 市/3 区县，沿 parentId 向上拼接，防环 guard 3 层）。 */
    private String fullAddress(Region region) {
        List<String> parts = new ArrayList<>();
        parts.add(region.getName());
        Region current = region;
        for (int guard = 0;
             current.getParentId() != null && current.getParentId() > 0
                     && current.getLevel() != null && current.getLevel() > 1
                     && guard < REGION_LEVEL_MAX; guard++) {
            Region parent = regionMapper.selectById(current.getParentId());
            if (parent == null) {
                break;
            }
            parts.add(0, parent.getName());
            current = parent;
        }
        return String.join("", parts);
    }
}
