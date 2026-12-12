/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师-项目绑定领域服务实现（08 §3.8）。
 */
package com.itxinfei.onsite.modules.therapist.service.impl;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.modules.catalog.api.CatalogApi;
import com.itxinfei.onsite.modules.catalog.api.dto.ServiceItemDTO;
import com.itxinfei.onsite.modules.therapist.dto.ServiceBindReq;
import com.itxinfei.onsite.modules.therapist.dto.TherapistServiceResp;
import com.itxinfei.onsite.modules.therapist.entity.TherapistService;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistServiceMapper;
import com.itxinfei.onsite.modules.therapist.service.TherapistServiceBindService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 技师-项目绑定领域服务实现（08 §3.8）。
 *
 * <p>bind：逐条经 {@link CatalogApi#getOnSaleById} 校验项目存在且上架（30010），
 * 已绑定记录幂等跳过（uk_therapist_service 兜底）；customPrice 为空沿用项目默认价。
 * listBound：逐条经 {@link CatalogApi#getById} 组装项目名称/默认价/时长
 * （含已下架项目——绑定关系不因下架自动解除，C 端按 isVisible 过流）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TherapistServiceBindServiceImpl implements TherapistServiceBindService {

    private final TherapistServiceMapper therapistServiceMapper;
    private final CatalogApi catalogApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bind(Long therapistId, ServiceBindReq req) {
        // 已绑定集合（幂等跳过）
        Set<Long> boundIds = therapistServiceMapper.selectList(
                        new LambdaQueryWrapper<TherapistService>()
                                .eq(TherapistService::getTherapistId, therapistId)
                                .in(TherapistService::getServiceId, req.serviceIds()))
                .stream()
                .map(TherapistService::getServiceId)
                .collect(Collectors.toSet());

        for (Long serviceId : req.serviceIds()) {
            if (boundIds.contains(serviceId)) {
                log.info("技师项目绑定幂等跳过 therapistId={} serviceId={}", therapistId, serviceId);
                continue;
            }
            // 校验项目存在且上架（不存在/下架由 CatalogApi 抛 30010）
            catalogApi.getOnSaleById(serviceId);

            TherapistService ts = new TherapistService();
            ts.setTherapistId(therapistId);
            ts.setServiceId(serviceId);
            ts.setCustomPrice(req.customPrice());
            ts.setIsVisible(1);
            therapistServiceMapper.insert(ts);
        }
    }

    @Override
    public List<TherapistServiceResp> listBound(Long therapistId) {
        List<TherapistService> bindings = therapistServiceMapper.selectList(
                new LambdaQueryWrapper<TherapistService>()
                        .eq(TherapistService::getTherapistId, therapistId)
                        .orderByAsc(TherapistService::getCreatedAt));

        return bindings.stream()
                .map(this::toResp)
                .toList();
    }

    private TherapistServiceResp toResp(TherapistService ts) {
        ServiceItemDTO item = catalogApi.getById(ts.getServiceId());
        // M1 简化：项目被物理清理时（理论不发生，service 软删）名称兜底空串
        String name = item != null ? item.getName() : "";
        String defaultPrice = item != null && item.getPrice() != null
                ? String.valueOf(item.getPrice()) : null;
        Integer durationMin = item != null ? item.getDurationMin() : null;
        String customPrice = ts.getCustomPrice() != null
                ? String.valueOf(ts.getCustomPrice()) : null;
        // 生效价 = customPrice 非空 ? customPrice : 项目默认价
        String effectivePrice = ts.getCustomPrice() != null
                ? String.valueOf(ts.getCustomPrice()) : defaultPrice;

        return new TherapistServiceResp(
                ts.getServiceId(),
                name,
                defaultPrice,
                customPrice,
                effectivePrice,
                durationMin,
                ts.getIsVisible());
    }
}