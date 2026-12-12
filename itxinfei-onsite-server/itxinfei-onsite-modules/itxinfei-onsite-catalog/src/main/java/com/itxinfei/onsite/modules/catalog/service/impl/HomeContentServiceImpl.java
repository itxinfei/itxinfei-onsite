/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：首页运营内容领域服务实现（08 §2.2 banners/cities）。
 */
package com.itxinfei.onsite.modules.catalog.service.impl;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.itxinfei.onsite.modules.catalog.dto.BannerResp;
import com.itxinfei.onsite.modules.catalog.dto.CityResp;
import com.itxinfei.onsite.modules.catalog.entity.CityOpen;
import com.itxinfei.onsite.modules.catalog.entity.MarketingActivity;
import com.itxinfei.onsite.modules.catalog.entity.Region;
import com.itxinfei.onsite.modules.catalog.mapper.CityOpenMapper;
import com.itxinfei.onsite.modules.catalog.mapper.MarketingActivityMapper;
import com.itxinfei.onsite.modules.catalog.mapper.RegionMapper;
import com.itxinfei.onsite.modules.catalog.service.HomeContentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 首页运营内容领域服务实现（08 §2.2 banners/cities）。
 *
 * <p>静态数据 Redis 5min 缓存（36 §3.4；RBucket<String> + JSON 惯例，
 * 同 ReviewServiceImpl.feed）；缓存 key 前缀 {@code itxinfei-onsite:home:}（10 §8 规约）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HomeContentServiceImpl implements HomeContentService {

    private static final String BANNER_CACHE_KEY = "itxinfei-onsite:home:banner";
    private static final String CITIES_CACHE_KEY = "itxinfei-onsite:home:cities";
    private static final long CACHE_TTL_MINUTES = 5;
    private static final int BANNER_LIMIT = 5;

    private final MarketingActivityMapper marketingActivityMapper;
    private final CityOpenMapper cityOpenMapper;
    private final RegionMapper regionMapper;
    private final RedissonClient redissonClient;
    private final ObjectMapper objectMapper;

    @Override
    public List<BannerResp> banners() {
        RBucket<String> bucket = redissonClient.getBucket(BANNER_CACHE_KEY);
        String cached = bucket.get();
        if (cached != null && !cached.isBlank()) {
            List<BannerResp> fromCache = parseList(cached, BannerResp.class);
            if (fromCache != null) {
                return fromCache;
            }
        }
        // 进行中（status=1 且在有效期）且 banner 图非空，按创建时间降序取前 5（36 §2.2 轮播 3-5 张）
        LocalDateTime now = LocalDateTime.now();
        List<MarketingActivity> activities = marketingActivityMapper.selectList(
                new LambdaQueryWrapper<MarketingActivity>()
                        .eq(MarketingActivity::getStatus, 1)
                        .isNotNull(MarketingActivity::getBanner)
                        .le(MarketingActivity::getStartTime, now)
                        .ge(MarketingActivity::getEndTime, now)
                        .orderByDesc(MarketingActivity::getCreatedAt)
                        .last("LIMIT " + BANNER_LIMIT));
        List<BannerResp> list = activities.stream().map(this::toBannerResp).toList();
        bucket.set(writeJson(list), Duration.ofMinutes(CACHE_TTL_MINUTES));
        return list;
    }

    @Override
    public List<CityResp> cities() {
        RBucket<String> bucket = redissonClient.getBucket(CITIES_CACHE_KEY);
        String cached = bucket.get();
        if (cached != null && !cached.isBlank()) {
            List<CityResp> fromCache = parseList(cached, CityResp.class);
            if (fromCache != null) {
                return fromCache;
            }
        }
        List<CityOpen> opened = cityOpenMapper.selectList(
                new LambdaQueryWrapper<CityOpen>()
                        .eq(CityOpen::getOpenStatus, 1)
                        .orderByAsc(CityOpen::getCityId));
        if (opened.isEmpty()) {
            return List.of();
        }
        // 批量查 region 取城市名（内存组装，避免 SQL join）
        List<Integer> cityIds = opened.stream().map(CityOpen::getCityId).toList();
        Map<Integer, Region> regionMap = regionMapper.selectBatchIds(cityIds).stream()
                .collect(Collectors.toMap(Region::getId, Function.identity()));
        List<CityResp> list = opened.stream()
                .map(c -> new CityResp(
                        c.getCityId(),
                        regionMap.containsKey(c.getCityId()) ? regionMap.get(c.getCityId()).getName() : "",
                        c.getMerchantCount() == null ? 0 : c.getMerchantCount(),
                        c.getTherapistCount() == null ? 0 : c.getTherapistCount()))
                .toList();
        bucket.set(writeJson(list), Duration.ofMinutes(CACHE_TTL_MINUTES));
        return list;
    }

    // ==================== 内部方法 ====================

    private BannerResp toBannerResp(MarketingActivity a) {
        return new BannerResp(
                String.valueOf(a.getId()),
                a.getBanner(),
                a.getName(),
                parseLinkUrl(a.getRuleJson()));
    }

    /**
     * 从 rule_json 解析 link_url（36 §2.2 点击跳转）；解析失败返回 null，
     * 前端兜底跳转 /pkg/pages/activity/index。
     */
    private String parseLinkUrl(String ruleJson) {
        if (ruleJson == null || ruleJson.isBlank()) {
            return null;
        }
        try {
            JsonNode node = objectMapper.readTree(ruleJson);
            JsonNode link = node.get("link_url");
            return link != null && !link.isNull() ? link.asText() : null;
        } catch (Exception e) {
            log.warn("rule_json 解析 link_url 失败，返回 null 由前端兜底：{}", e.getMessage());
            return null;
        }
    }

    private String writeJson(List<?> list) {
        try {
            return objectMapper.writeValueAsString(list);
        } catch (Exception e) {
            log.warn("缓存序列化失败，跳过写入：{}", e.getMessage());
            return "[]";
        }
    }

    private <T> List<T> parseList(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, clazz));
        } catch (Exception e) {
            log.warn("缓存反序列化失败，回源 DB：{}", e.getMessage());
            return null;
        }
    }
}