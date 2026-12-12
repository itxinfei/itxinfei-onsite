/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端技师浏览领域服务实现（08 §2.3，45 矩阵 C4）。
 */
package com.itxinfei.onsite.modules.therapist.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.catalog.api.CatalogApi;
import com.itxinfei.onsite.modules.catalog.api.dto.ServiceItemDTO;
import com.itxinfei.onsite.modules.therapist.api.NearbyTherapistDTO;
import com.itxinfei.onsite.modules.therapist.api.TherapistApi;
import com.itxinfei.onsite.modules.therapist.dto.ScheduleDayResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistDetailResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistListItemResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistServiceResp;
import com.itxinfei.onsite.modules.therapist.entity.Therapist;
import com.itxinfei.onsite.modules.therapist.entity.TherapistService;
import com.itxinfei.onsite.modules.therapist.error.TherapistErrorCode;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistMapper;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistServiceMapper;
import com.itxinfei.onsite.modules.therapist.service.TherapistBrowseService;
import com.itxinfei.onsite.modules.therapist.service.TherapistScheduleService;
import com.itxinfei.onsite.modules.therapist.service.TherapistServiceBindService;
import com.itxinfei.onsite.modules.user.api.UserApi;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * C 端技师浏览领域服务实现（08 §2.3，45 矩阵 C4）。
 *
 * <p>列表 services 批量组装：当页 therapistId 一次 IN 查 therapist_service，
 * serviceId 去重后逐条 {@link CatalogApi#getById}（Map 缓存，M1 数据量可接受；
 * M2 补 CatalogApi.listByIds 批量契约——注释留痕）。
 *
 * <p>sort=distance：{@link TherapistApi#searchNearby} GEO 召回（M1 固定半径 50km
 * 覆盖单城，坐标池为空时退化为空列表）→ 内存过滤 → 手动分页。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TherapistBrowseServiceImpl implements TherapistBrowseService {

    /** GEO 召回固定半径（km）；M1 单城运营 50km 覆盖，M2 按城市配置化（35 sys_config）。 */
    private static final double GEO_RADIUS_KM = 50.0;

    /** 列表卡片内嵌服务条数上限（08 §2.3 示例 services 数组，详情走独立接口）。 */
    private static final int CARD_SERVICE_LIMIT = 3;

    private final TherapistMapper therapistMapper;
    private final TherapistServiceMapper therapistServiceMapper;
    private final TherapistApi therapistApi;
    private final TherapistServiceBindService bindService;
    private final TherapistScheduleService scheduleService;
    private final CatalogApi catalogApi;
    private final UserApi userApi;

    // ==================== 列表 ====================

    @Override
    public PageResult<TherapistListItemResp> list(Integer cityId, BigDecimal lat, BigDecimal lng,
                                                  Integer level, Integer gender, String sort,
                                                  int pageNum, int pageSize, Long userId) {
        // sort=distance 且有坐标 → GEO 召回路径
        if ("distance".equals(sort) && lat != null && lng != null) {
            return listByGeo(cityId, lat, lng, level, gender, pageNum, pageSize, userId);
        }
        // DB 分页路径（rating/orders/无坐标 distance）
        LambdaQueryWrapper<Therapist> wrapper = new LambdaQueryWrapper<Therapist>()
                .eq(Therapist::getStatus, 1)
                .eq(cityId != null, Therapist::getCityId, cityId)
                .eq(level != null, Therapist::getLevel, level)
                .eq(gender != null, Therapist::getGender, gender);
        if ("orders".equals(sort)) {
            wrapper.orderByDesc(Therapist::getTotalOrders);
        } else {
            // 默认 + sort=rating（无坐标时 distance 退化 rating）
            wrapper.orderByDesc(Therapist::getGradeScore);
        }
        Page<Therapist> page = therapistMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return assemblePage(page.getRecords(), page.getTotal(), pageNum, pageSize, userId, null);
    }

    /**
     * GEO 召回路径：searchNearby → 内存过滤（status/cityId/level/gender）→ 距离升序 → 手动分页。
     */
    private PageResult<TherapistListItemResp> listByGeo(Integer cityId, BigDecimal lat, BigDecimal lng,
                                                        Integer level, Integer gender,
                                                        int pageNum, int pageSize, Long userId) {
        List<NearbyTherapistDTO> nearby = therapistApi.searchNearby(lng, lat, GEO_RADIUS_KM);
        if (nearby.isEmpty()) {
            return PageResult.of(0, pageNum, pageSize, Collections.emptyList());
        }
        // 批量查实体（内存过滤需完整字段）
        Map<Long, Therapist> entityMap = therapistMapper.selectBatchIds(
                        nearby.stream().map(NearbyTherapistDTO::therapistId).toList())
                .stream()
                .collect(Collectors.toMap(Therapist::getId, t -> t));

        // 过滤 + 距离映射
        Map<Long, BigDecimal> distanceMap = new HashMap<>();
        List<Therapist> filtered = new ArrayList<>();
        for (NearbyTherapistDTO n : nearby) {
            Therapist t = entityMap.get(n.therapistId());
            if (t == null || t.getStatus() == null || t.getStatus() != 1) {
                continue;
            }
            if (cityId != null && !cityId.equals(t.getCityId())) {
                continue;
            }
            if (level != null && !level.equals(t.getLevel())) {
                continue;
            }
            if (gender != null && !gender.equals(t.getGender())) {
                continue;
            }
            filtered.add(t);
            distanceMap.put(t.getId(), n.distance());
        }
        // searchNearby 已按距离升序，过滤保序
        int total = filtered.size();
        int from = Math.max(0, (pageNum - 1) * pageSize);
        int to = Math.min(total, from + pageSize);
        List<Therapist> pageItems = from < total ? filtered.subList(from, to) : Collections.emptyList();
        return assemblePage(pageItems, total, pageNum, pageSize, userId, distanceMap);
    }

    // ==================== 详情 ====================

    @Override
    public TherapistDetailResp detail(Long id, Long userId) {
        Therapist t = therapistMapper.selectById(id);
        if (t == null || t.getStatus() == null || t.getStatus() != 1) {
            throw new BusinessException(TherapistErrorCode.NOT_FOUND);
        }
        boolean favorite = isFavorite(userId, id);
        return new TherapistDetailResp(
                String.valueOf(t.getId()),
                t.getName(),
                t.getAvatar(),
                t.getGender(),
                t.getBirthYear(),
                t.getIntro(),
                splitSkill(t.getSkill()),
                t.getWorkYears(),
                t.getLevel(),
                t.getGradeScore(),
                t.getRatingCount() == null ? 0 : t.getRatingCount(),
                t.getTotalOrders() == null ? 0 : t.getTotalOrders(),
                t.getMonthOrders() == null ? 0 : t.getMonthOrders(),
                t.getOnlineStatus(),
                Integer.valueOf(1).equals(t.getAuthFace()),
                Integer.valueOf(1).equals(t.getAuthHealth()),
                Integer.valueOf(1).equals(t.getAuthSkill()),
                favorite);
    }

    // ==================== 服务项目 ====================

    @Override
    public List<TherapistServiceResp> listServices(Long id) {
        // C 端仅 isVisible=1
        return bindService.listBound(id).stream()
                .filter(s -> Integer.valueOf(1).equals(s.isVisible()))
                .toList();
    }

    // ==================== 排班 ====================

    @Override
    public ScheduleDayResp listSchedule(Long id, String date) {
        // 复用技师端排班查询（08 §3.6 同构），C 端仅读
        return scheduleService.getSchedules(id, date);
    }

    // ==================== 搜索 ====================

    @Override
    public PageResult<TherapistListItemResp> search(String keyword, Integer cityId,
                                                    int pageNum, int pageSize, Long userId) {
        LambdaQueryWrapper<Therapist> wrapper = new LambdaQueryWrapper<Therapist>()
                .eq(Therapist::getStatus, 1)
                .eq(cityId != null, Therapist::getCityId, cityId)
                .and(w -> w.like(Therapist::getName, keyword)
                        .or()
                        .like(Therapist::getSkill, keyword))
                .orderByDesc(Therapist::getGradeScore);
        Page<Therapist> page = therapistMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return assemblePage(page.getRecords(), page.getTotal(), pageNum, pageSize, userId, null);
    }

    // ==================== 组装 ====================

    /**
     * 批量组装卡片分页：services 一次 IN 查 + serviceId 去重逐条查项目（Map 缓存）。
     *
     * @param therapists  当页技师实体
     * @param distanceMap 距离映射（GEO 路径），null 表示无距离
     */
    private PageResult<TherapistListItemResp> assemblePage(List<Therapist> therapists, long total,
                                                           int pageNum, int pageSize,
                                                           Long userId, Map<Long, BigDecimal> distanceMap) {
        if (therapists.isEmpty()) {
            return PageResult.of(total, pageNum, pageSize, Collections.emptyList());
        }
        // 收藏集合（一次查）
        Set<Long> favoriteIds = userId != null
                ? new HashSet<>(userApi.listFavoriteTherapistIds(userId))
                : Collections.emptySet();

        // 批量查绑定关系（一次 IN）
        List<Long> ids = therapists.stream().map(Therapist::getId).toList();
        List<TherapistService> allBindings = therapistServiceMapper.selectList(
                new LambdaQueryWrapper<TherapistService>()
                        .eq(TherapistService::getIsVisible, 1)
                        .in(TherapistService::getTherapistId, ids)
                        .orderByAsc(TherapistService::getCreatedAt));
        Map<Long, List<TherapistService>> bindingsByTherapist = allBindings.stream()
                .collect(Collectors.groupingBy(TherapistService::getTherapistId));

        // serviceId 去重 → 逐条查项目（Map 缓存，M1 简化；M2 补批量 Api）
        Set<Long> serviceIds = allBindings.stream()
                .map(TherapistService::getServiceId)
                .collect(Collectors.toSet());
        Map<Long, ServiceItemDTO> itemCache = new HashMap<>();
        for (Long sid : serviceIds) {
            itemCache.put(sid, catalogApi.getById(sid));
        }

        List<TherapistListItemResp> list = therapists.stream()
                .map(t -> toCard(t, favoriteIds, distanceMap,
                        bindingsByTherapist.getOrDefault(t.getId(), List.of()),
                        itemCache))
                .toList();
        return PageResult.of(total, pageNum, pageSize, list);
    }

    private TherapistListItemResp toCard(Therapist t, Set<Long> favoriteIds,
                                         Map<Long, BigDecimal> distanceMap,
                                         List<TherapistService> bindings,
                                         Map<Long, ServiceItemDTO> itemCache) {
        List<TherapistListItemResp.ServiceBrief> services = bindings.stream()
                .limit(CARD_SERVICE_LIMIT)
                .map(ts -> {
                    ServiceItemDTO item = itemCache.get(ts.getServiceId());
                    String name = item != null ? item.getName() : "";
                    Integer duration = item != null ? item.getDurationMin() : null;
                    String price = ts.getCustomPrice() != null
                            ? String.valueOf(ts.getCustomPrice())
                            : (item != null && item.getPrice() != null ? String.valueOf(item.getPrice()) : null);
                    return new TherapistListItemResp.ServiceBrief(
                            String.valueOf(ts.getServiceId()), name, duration, price);
                })
                .toList();

        BigDecimal distance = distanceMap != null ? distanceMap.get(t.getId()) : null;
        return new TherapistListItemResp(
                String.valueOf(t.getId()),
                t.getName(),
                t.getAvatar(),
                t.getGender(),
                t.getGradeScore(),
                t.getLevel(),
                distance,
                splitSkill(t.getSkill()),
                services,
                favoriteIds.contains(t.getId()));
    }

    private boolean isFavorite(Long userId, Long therapistId) {
        return userId != null && userApi.listFavoriteTherapistIds(userId).contains(therapistId);
    }

    /** skill 逗号分隔 → 标签列表；空值返回空列表。 */
    private List<String> splitSkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.stream(skill.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}