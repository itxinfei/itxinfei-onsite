/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：TherapistApi 实现：委托 TherapistMapper + Redisson GEO。
 */
package com.itxinfei.onsite.modules.therapist.api.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.redisson.api.RGeo;
import org.redisson.api.RedissonClient;
import org.redisson.api.geo.GeoPosition;
import org.redisson.api.geo.GeoOrder;
import org.redisson.api.geo.GeoSearchArgs;
import org.redisson.api.geo.GeoUnit;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.modules.therapist.api.NearbyTherapistDTO;
import com.itxinfei.onsite.modules.therapist.api.TherapistApi;
import com.itxinfei.onsite.modules.therapist.api.dto.LocationPointDTO;
import com.itxinfei.onsite.modules.therapist.api.dto.TherapistDTO;
import com.itxinfei.onsite.modules.therapist.entity.Therapist;
import com.itxinfei.onsite.modules.therapist.error.TherapistErrorCode;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistMapper;

/**
 * {@link TherapistApi} 实现：委托 TherapistMapper + Redisson GEO。
 *
 * <p>对外仅暴露契约 DTO（O-77）；实体 ↔ DTO 转换收敛在本类，模块内其它逻辑仍用实体。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class TherapistApiImpl implements TherapistApi {

    /** Redis GEO key：技师实时坐标池（GEOADD 写入，GEOSEARCH 召回）。 */
    private static final String GEO_KEY = "itxinfei-onsite:therapist:geo";

    private final TherapistMapper therapistMapper;
    private final RedissonClient redissonClient;

    public TherapistApiImpl(TherapistMapper therapistMapper, RedissonClient redissonClient) {
        this.therapistMapper = therapistMapper;
        this.redissonClient = redissonClient;
    }

    @Override
    public TherapistDTO getById(Long id) {
        return toDto(therapistMapper.selectById(id));
    }

    @Override
    public long countOnline() {
        // online_status: 0=离线 1=空闲 2=服务中 3=忙碌；在线 = >0
        return therapistMapper.selectCount(
                new LambdaQueryWrapper<Therapist>().gt(Therapist::getOnlineStatus, 0));
    }

    @Override
    public List<NearbyTherapistDTO> searchNearby(BigDecimal longitude, BigDecimal latitude, double radiusKm) {
        RGeo<String> geo = redissonClient.getGeo(GEO_KEY);
        // GEOSEARCH：中心点 + 半径，按距离升序，返回 member→distance
        Map<String, Double> memberDistances = geo.searchWithDistance(
                GeoSearchArgs.from(longitude.doubleValue(), latitude.doubleValue())
                        .radius(radiusKm, GeoUnit.KILOMETERS)
                        .order(GeoOrder.ASC));
        if (memberDistances == null || memberDistances.isEmpty()) {
            return List.of();
        }

        // 批量查技师详情，组装 DTO
        List<Long> ids = memberDistances.keySet().stream().map(Long::valueOf).toList();
        List<NearbyTherapistDTO> result = new ArrayList<>();
        for (Long id : ids) {
            Therapist t = therapistMapper.selectById(id);
            if (t == null) {
                continue;
            }
            result.add(new NearbyTherapistDTO(
                    t.getId(),
                    t.getName(),
                    BigDecimal.valueOf(memberDistances.get(String.valueOf(id))),
                    t.getOnlineStatus(),
                    t.getLevel()
            ));
        }
        return result;
    }

    @Override
    public void updateRating(Long therapistId, int overallRating) {
        // 原子增量平均由 TherapistMapper.updateRating 单 SQL 承载（避免并发读改写丢失）
        therapistMapper.updateRating(therapistId, overallRating);
    }

    @Override
    public List<Long> listIdsByCity(Integer cityId) {
        // 仅在岗技师（status=1）的评价才入首页 feed（07 §2.4 status 语义）
        return therapistMapper.selectList(
                        new LambdaQueryWrapper<Therapist>()
                                .select(Therapist::getId)
                                .eq(Therapist::getCityId, cityId)
                                .eq(Therapist::getStatus, 1))
                .stream()
                .map(Therapist::getId)
                .toList();
    }

    @Override
    public List<TherapistDTO> listTopRatedByCity(Integer cityId, int limit) {
        // M1 简化：grade_score 降序取前 N（推荐算法 M2 补，36 §3.1）
        List<Therapist> therapists = therapistMapper.selectList(
                new LambdaQueryWrapper<Therapist>()
                        .eq(Therapist::getStatus, 1)
                        .eq(cityId != null, Therapist::getCityId, cityId)
                        .orderByDesc(Therapist::getGradeScore)
                        .last("LIMIT " + limit));
        return therapists.stream().map(this::toDto).toList();
    }

    @Override
    public void reportLocation(Long therapistId, BigDecimal longitude, BigDecimal latitude) {
        // GEOADD：member=therapistId(String)，坐标池供 searchNearby 召回（M1 Mock，无 MySQL 双写）
        RGeo<String> geo = redissonClient.getGeo(GEO_KEY);
        geo.add(longitude.doubleValue(), latitude.doubleValue(), String.valueOf(therapistId));
    }

    @Override
    public LocationPointDTO getLatestLocation(Long therapistId) {
        // GEOPos：取该技师最新上报坐标（G21 偏离巡检，08 §5.29；Redisson 4.8 用 pos(V...)）
        RGeo<String> geo = redissonClient.getGeo(GEO_KEY);
        String member = String.valueOf(therapistId);
        GeoPosition pos = geo.pos(member).get(member);
        if (pos == null) {
            return null;
        }
        return new LocationPointDTO(BigDecimal.valueOf(pos.getLongitude()), BigDecimal.valueOf(pos.getLatitude()));
    }

    @Override
    public void updateOnlineStatus(Long therapistId, Integer onlineStatus) {
        Therapist therapist = therapistMapper.selectById(therapistId);
        if (therapist == null) {
            throw new BusinessException(TherapistErrorCode.NOT_FOUND);
        }
        // 仅上岗状态（status=1）允许上下线操作（07 §2.4：0待审核/2休息/3下线/4冻结 均不可接单）
        if (therapist.getStatus() != 1) {
            throw new BusinessException(TherapistErrorCode.MERCHANT_PERMISSION_DENIED);
        }
        therapistMapper.update(null, new LambdaUpdateWrapper<Therapist>()
                .eq(Therapist::getId, therapistId)
                .set(Therapist::getOnlineStatus, onlineStatus));
    }

    /** 实体 → 契约 DTO，null 安全。 */
    private TherapistDTO toDto(Therapist therapist) {
        if (therapist == null) {
            return null;
        }
        TherapistDTO dto = new TherapistDTO();
        BeanUtils.copyProperties(therapist, dto);
        return dto;
    }
}
