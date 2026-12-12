/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：首页运营内容单测（08 §2.2 banners/cities）。
 */
package com.itxinfei.onsite.modules.catalog.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.List;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import tools.jackson.databind.ObjectMapper;
import com.itxinfei.onsite.modules.catalog.dto.BannerResp;
import com.itxinfei.onsite.modules.catalog.dto.CityResp;
import com.itxinfei.onsite.modules.catalog.entity.CityOpen;
import com.itxinfei.onsite.modules.catalog.entity.MarketingActivity;
import com.itxinfei.onsite.modules.catalog.entity.Region;
import com.itxinfei.onsite.modules.catalog.mapper.CityOpenMapper;
import com.itxinfei.onsite.modules.catalog.mapper.MarketingActivityMapper;
import com.itxinfei.onsite.modules.catalog.mapper.RegionMapper;

/**
 * 首页运营内容单测（08 §2.2 banners/cities）。
 *
 * <p>覆盖：banners 缓存命中/回源 DB+写缓存/rule_json link_url 解析（正常/空/非法 JSON）、
 * cities 缓存命中/回源 DB+内存组装/无开通城市空返回/region 缺失兜底空名/null 计数兜底 0。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class HomeContentServiceImplTest {

    private MarketingActivityMapper marketingActivityMapper;
    private CityOpenMapper cityOpenMapper;
    private RegionMapper regionMapper;
    private RedissonClient redissonClient;
    private ObjectMapper objectMapper;
    private HomeContentServiceImpl service;

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, MarketingActivity.class);
        TableInfoHelper.initTableInfo(assistant, CityOpen.class);
    }

    @BeforeEach
    void setUp() {
        marketingActivityMapper = mock(MarketingActivityMapper.class);
        cityOpenMapper = mock(CityOpenMapper.class);
        regionMapper = mock(RegionMapper.class);
        redissonClient = mock(RedissonClient.class);
        objectMapper = new ObjectMapper();
        service = new HomeContentServiceImpl(
                marketingActivityMapper, cityOpenMapper, regionMapper, redissonClient, objectMapper);
    }

    @SuppressWarnings("unchecked")
    private RBucket<String> mockBucket(String key) {
        RBucket<String> bucket = mock(RBucket.class);
        doReturn(bucket).when(redissonClient).getBucket(key);
        return bucket;
    }

    // ========== banners ==========

    @Test
    void bannersReturnsFromCache() throws Exception {
        String cached = objectMapper.writeValueAsString(List.of(
                new BannerResp("1", "https://img/banner.png", "双11活动", "https://link")));
        RBucket<String> bucket = mockBucket("itxinfei-onsite:home:banner");
        when(bucket.get()).thenReturn(cached);

        List<BannerResp> result = service.banners();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).id()).isEqualTo("1");
        assertThat(result.get(0).linkUrl()).isEqualTo("https://link");
        verify(marketingActivityMapper, never()).selectList(any());
    }

    @Test
    void bannersQueriesDbAndWritesCache() {
        RBucket<String> bucket = mockBucket("itxinfei-onsite:home:banner");
        when(bucket.get()).thenReturn(null);

        MarketingActivity activity = new MarketingActivity();
        activity.setId(1L);
        activity.setName("双11活动");
        activity.setBanner("https://img/banner.png");
        activity.setRuleJson("{\"link_url\":\"https://promo\"}");
        when(marketingActivityMapper.selectList(any())).thenReturn(List.of(activity));

        List<BannerResp> result = service.banners();

        assertThat(result).hasSize(1);
        BannerResp resp = result.get(0);
        assertThat(resp.id()).isEqualTo("1");
        assertThat(resp.imageUrl()).isEqualTo("https://img/banner.png");
        assertThat(resp.linkUrl()).isEqualTo("https://promo");
        verify(bucket).set(anyString(), eq(Duration.ofMinutes(5)));
    }

    @Test
    void bannersReturnsNullLinkUrlWhenRuleJsonBlank() {
        RBucket<String> bucket = mockBucket("itxinfei-onsite:home:banner");
        when(bucket.get()).thenReturn(null);

        MarketingActivity activity = new MarketingActivity();
        activity.setId(2L);
        activity.setName("无跳转活动");
        activity.setBanner("https://img/b.png");
        activity.setRuleJson(null);
        when(marketingActivityMapper.selectList(any())).thenReturn(List.of(activity));

        List<BannerResp> result = service.banners();

        assertThat(result.get(0).linkUrl()).isNull();
    }

    @Test
    void bannersReturnsNullLinkUrlWhenRuleJsonInvalid() {
        RBucket<String> bucket = mockBucket("itxinfei-onsite:home:banner");
        when(bucket.get()).thenReturn(null);

        MarketingActivity activity = new MarketingActivity();
        activity.setId(3L);
        activity.setName("异常活动");
        activity.setBanner("https://img/c.png");
        activity.setRuleJson("{invalid-json}");
        when(marketingActivityMapper.selectList(any())).thenReturn(List.of(activity));

        List<BannerResp> result = service.banners();

        assertThat(result.get(0).linkUrl()).isNull();
    }

    @Test
    void bannersFallsBackToDbWhenCacheCorrupted() {
        RBucket<String> bucket = mockBucket("itxinfei-onsite:home:banner");
        when(bucket.get()).thenReturn("{corrupted");

        MarketingActivity activity = new MarketingActivity();
        activity.setId(4L);
        activity.setName("活动");
        activity.setBanner("https://img/d.png");
        when(marketingActivityMapper.selectList(any())).thenReturn(List.of(activity));

        List<BannerResp> result = service.banners();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).id()).isEqualTo("4");
    }

    // ========== cities ==========

    @Test
    void citiesReturnsFromCache() throws Exception {
        String cached = objectMapper.writeValueAsString(List.of(
                new CityResp(110100, "北京市", 10, 50)));
        RBucket<String> bucket = mockBucket("itxinfei-onsite:home:cities");
        when(bucket.get()).thenReturn(cached);

        List<CityResp> result = service.cities();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).cityName()).isEqualTo("北京市");
        verify(cityOpenMapper, never()).selectList(any());
    }

    @Test
    void citiesQueriesDbAndAssembles() {
        RBucket<String> bucket = mockBucket("itxinfei-onsite:home:cities");
        when(bucket.get()).thenReturn(null);

        CityOpen bj = new CityOpen();
        bj.setCityId(110100);
        bj.setOpenStatus(1);
        bj.setMerchantCount(10);
        bj.setTherapistCount(50);
        when(cityOpenMapper.selectList(any())).thenReturn(List.of(bj));

        Region region = new Region();
        region.setId(110100);
        region.setName("北京市");
        when(regionMapper.selectBatchIds(List.of(110100))).thenReturn(List.of(region));

        List<CityResp> result = service.cities();

        assertThat(result).hasSize(1);
        CityResp resp = result.get(0);
        assertThat(resp.cityId()).isEqualTo(110100);
        assertThat(resp.cityName()).isEqualTo("北京市");
        assertThat(resp.merchantCount()).isEqualTo(10);
        assertThat(resp.therapistCount()).isEqualTo(50);
        verify(bucket).set(anyString(), eq(Duration.ofMinutes(5)));
    }

    @Test
    void citiesReturnsEmptyWhenNoOpenCities() {
        RBucket<String> bucket = mockBucket("itxinfei-onsite:home:cities");
        when(bucket.get()).thenReturn(null);
        when(cityOpenMapper.selectList(any())).thenReturn(List.of());

        List<CityResp> result = service.cities();

        assertThat(result).isEmpty();
        verify(regionMapper, never()).selectBatchIds(any());
        verify(bucket, never()).set(anyString(), any(Duration.class));
    }

    @Test
    void citiesFillsEmptyNameWhenRegionMissing() {
        RBucket<String> bucket = mockBucket("itxinfei-onsite:home:cities");
        when(bucket.get()).thenReturn(null);

        CityOpen unknown = new CityOpen();
        unknown.setCityId(999999);
        unknown.setOpenStatus(1);
        when(cityOpenMapper.selectList(any())).thenReturn(List.of(unknown));
        when(regionMapper.selectBatchIds(List.of(999999))).thenReturn(List.of());

        List<CityResp> result = service.cities();

        assertThat(result.get(0).cityName()).isEmpty();
    }

    @Test
    void citiesDefaultsNullCountsToZero() {
        RBucket<String> bucket = mockBucket("itxinfei-onsite:home:cities");
        when(bucket.get()).thenReturn(null);

        CityOpen city = new CityOpen();
        city.setCityId(110100);
        city.setOpenStatus(1);
        city.setMerchantCount(null);
        city.setTherapistCount(null);
        when(cityOpenMapper.selectList(any())).thenReturn(List.of(city));

        Region region = new Region();
        region.setId(110100);
        region.setName("北京市");
        when(regionMapper.selectBatchIds(List.of(110100))).thenReturn(List.of(region));

        List<CityResp> result = service.cities();

        assertThat(result.get(0).merchantCount()).isZero();
        assertThat(result.get(0).therapistCount()).isZero();
    }
}