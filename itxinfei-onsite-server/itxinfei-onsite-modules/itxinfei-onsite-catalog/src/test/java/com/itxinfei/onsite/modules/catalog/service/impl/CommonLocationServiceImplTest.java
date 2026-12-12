/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：公共位置服务单测（08 §6.4 common/location regeo/search，M1 Mock）。
 */
package com.itxinfei.onsite.modules.catalog.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.onsite.modules.catalog.dto.LocationSearchItem;
import com.itxinfei.onsite.modules.catalog.dto.RegeoResp;
import com.itxinfei.onsite.modules.catalog.entity.Region;
import com.itxinfei.onsite.modules.catalog.mapper.RegionMapper;

/**
 * 公共位置服务单测（08 §6.4 地图/位置，M1 Mock/行政区划字典口径）。
 *
 * <p>覆盖：regeo 占位地址 + 坐标回显；search 空关键词/null 不查库、命中映射与
 * fullAddress 三级拼接、父级缺失 break、level=1 停止上溯。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class CommonLocationServiceImplTest {

    private RegionMapper regionMapper;
    private CommonLocationServiceImpl service;

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Region.class);
    }

    @BeforeEach
    void setUp() {
        regionMapper = mock(RegionMapper.class);
        service = new CommonLocationServiceImpl(regionMapper);
    }

    // ========== regeo ==========

    @Test
    void regeoReturnsMockAddressAndEchoesCoordinates() {
        BigDecimal longitude = new BigDecimal("116.397128");
        BigDecimal latitude = new BigDecimal("39.916527");

        RegeoResp resp = service.regeo(longitude, latitude);

        assertThat(resp.province()).isEqualTo("Mock省");
        assertThat(resp.city()).isEqualTo("Mock市");
        assertThat(resp.district()).isEqualTo("Mock区");
        assertThat(resp.address()).contains("模拟地址");
        assertThat(resp.longitude()).isEqualByComparingTo(longitude);
        assertThat(resp.latitude()).isEqualByComparingTo(latitude);
        // regeo 为纯 Mock 占位，不触达 region 表
        verify(regionMapper, never()).selectList(any());
    }

    // ========== search ==========

    @Test
    void searchReturnsEmptyWithoutQueryingDbWhenKeywordBlank() {
        List<LocationSearchItem> result = service.search("   ");

        assertThat(result).isEmpty();
        verify(regionMapper, never()).selectList(any());
    }

    @Test
    void searchReturnsEmptyWithoutQueryingDbWhenKeywordNull() {
        List<LocationSearchItem> result = service.search(null);

        assertThat(result).isEmpty();
        verify(regionMapper, never()).selectList(any());
    }

    @Test
    void searchMapsHitsAndJoinsFullAddressAcrossThreeLevels() {
        Region district = region(110105, 110100, "朝阳区", 3, "100000");
        Region city = region(110100, 110000, "北京市", 2, "100000");
        Region province = region(110000, 0, "北京市", 1, "100000");
        when(regionMapper.selectList(any())).thenReturn(List.of(district));
        when(regionMapper.selectById(110100)).thenReturn(city);
        when(regionMapper.selectById(110000)).thenReturn(province);

        List<LocationSearchItem> result = service.search("朝阳");

        assertThat(result).hasSize(1);
        LocationSearchItem item = result.get(0);
        assertThat(item.regionId()).isEqualTo(110105);
        assertThat(item.name()).isEqualTo("朝阳区");
        assertThat(item.level()).isEqualTo(3);
        assertThat(item.parentId()).isEqualTo(110100);
        assertThat(item.postalCode()).isEqualTo("100000");
        // 沿 parentId 向上拼出「北京市北京市朝阳区」（省级同名时也拼接）
        assertThat(item.fullAddress()).isEqualTo("北京市" + "北京市" + "朝阳区");
    }

    @Test
    void searchStopsUpstreamWhenParentMissing() {
        Region district = region(110105, 110100, "朝阳区", 3, "100000");
        when(regionMapper.selectList(any())).thenReturn(List.of(district));
        when(regionMapper.selectById(110100)).thenReturn(null);

        List<LocationSearchItem> result = service.search("朝阳");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).fullAddress()).isEqualTo("朝阳区");
    }

    @Test
    void searchKeepsOnlyOwnNameForTopLevelRegion() {
        Region province = region(110000, 0, "北京市", 1, "100000");
        when(regionMapper.selectList(any())).thenReturn(List.of(province));

        List<LocationSearchItem> result = service.search("北京");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).fullAddress()).isEqualTo("北京市");
        verify(regionMapper, never()).selectById(any());
    }

    /** 构造测试用行政区划（含测试数据脱敏口径：区划码为公开国标码）。 */
    private Region region(Integer id, Integer parentId, String name, Integer level, String postalCode) {
        Region region = new Region();
        region.setId(id);
        region.setParentId(parentId);
        region.setName(name);
        region.setLevel(level);
        region.setPostalCode(postalCode);
        region.setIsActive(1);
        return region;
    }
}
