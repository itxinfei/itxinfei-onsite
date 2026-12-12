/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：ServiceItemService 实现：C 端查询 + 商户端 CRUD + 变更审计。
 */
package com.itxinfei.onsite.modules.catalog.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.catalog.dto.MerchantServiceCreateReq;
import com.itxinfei.onsite.modules.catalog.dto.MerchantServiceResp;
import com.itxinfei.onsite.modules.catalog.dto.MerchantServiceUpdateReq;
import com.itxinfei.onsite.modules.catalog.dto.SkuItem;
import com.itxinfei.onsite.modules.catalog.dto.UserServiceDetailResp;
import com.itxinfei.onsite.modules.catalog.dto.UserServiceItemResp;
import com.itxinfei.onsite.modules.catalog.entity.ServiceChangeLog;
import com.itxinfei.onsite.modules.catalog.entity.ServiceItem;
import com.itxinfei.onsite.modules.catalog.error.CatalogErrorCode;
import com.itxinfei.onsite.modules.catalog.mapper.CategoryMapper;
import com.itxinfei.onsite.modules.catalog.mapper.ServiceChangeLogMapper;
import com.itxinfei.onsite.modules.catalog.mapper.ServiceItemMapper;
import com.itxinfei.onsite.modules.catalog.service.ServiceItemService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

/**
 * {@link ServiceItemService} 实现：C 端查询 + 商户端 CRUD + 变更审计。
 *
 * <p>商户端变更全程落 service_change_log（07 §2.4，保留 180 天）：
 * 1 CREATE / 2 EDIT / 3 ON_SALE / 4 OFF_SALE / 5 DELETE。
 * 删除为软删（status=0），进行中订单原价保护（11 Week3）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ServiceItemServiceImpl implements ServiceItemService {

    // change_type（07 §2.4 service_change_log.change_type）
    private static final int CHANGE_CREATE = 1;
    private static final int CHANGE_EDIT = 2;
    private static final int CHANGE_ON_SALE = 3;
    private static final int CHANGE_OFF_SALE = 4;
    private static final int CHANGE_DELETE = 5;

    // operator_role：商户端操作固定 1 MERCHANT
    private static final int ROLE_MERCHANT = 1;

    // status：0 删除 / 1 上架 / 2 下架
    private static final int STATUS_ON_SALE = 1;

    /** 归属模式（07 service.merchant_mode）：1 PLATFORM 平台自营 / 2 MERCHANT 商户自营。 */
    private static final int MERCHANT_MODE_PLATFORM = 1;
    private static final int MERCHANT_MODE_SELF = 2;

    private final ServiceItemMapper serviceItemMapper;
    private final ServiceChangeLogMapper changeLogMapper;
    private final CategoryMapper categoryMapper;
    private final ObjectMapper objectMapper;

    // ===== C 端（公开） =====

    @Override
    public List<UserServiceItemResp> listForUser(Integer categoryId, Long merchantId, Integer cityId) {
        LambdaQueryWrapper<ServiceItem> wrapper = new LambdaQueryWrapper<ServiceItem>()
                .eq(ServiceItem::getStatus, STATUS_ON_SALE)
                .eq(categoryId != null, ServiceItem::getCategoryId, categoryId)
                .eq(merchantId != null, ServiceItem::getMerchantId, merchantId)
                // 城市筛选：匹配指定城市或全国（cityId=0）
                .and(cityId != null, w -> w.eq(ServiceItem::getCityId, cityId)
                        .or().eq(ServiceItem::getCityId, 0))
                .orderByDesc(ServiceItem::getCreatedAt);
        return serviceItemMapper.selectList(wrapper).stream()
                .map(this::toUserItemResp)
                .toList();
    }

    @Override
    public UserServiceDetailResp getDetailForUser(Long id) {
        ServiceItem item = serviceItemMapper.selectById(id);
        if (item == null || !Integer.valueOf(STATUS_ON_SALE).equals(item.getStatus())) {
            throw new BusinessException(CatalogErrorCode.NOT_FOUND_OR_OFF_SALE);
        }
        return toUserDetailResp(item);
    }

    // ===== 商户端 =====

    @Override
    public List<MerchantServiceResp> listByMerchant(Long merchantId) {
        return serviceItemMapper.selectList(
                        new LambdaQueryWrapper<ServiceItem>()
                                .eq(ServiceItem::getMerchantId, merchantId)
                                .ne(ServiceItem::getStatus, 0)
                                .orderByDesc(ServiceItem::getCreatedAt))
                .stream()
                .map(this::toMerchantResp)
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(Long merchantId, Long operatorId, MerchantServiceCreateReq req) {
        // 校验类目存在且启用
        if (categoryMapper.selectById(req.categoryId()) == null) {
            throw new ParamException("类目不存在: " + req.categoryId());
        }
        ServiceItem item = new ServiceItem();
        item.setCategoryId(req.categoryId());
        item.setCityId(req.cityId() != null ? req.cityId() : 0);
        item.setMerchantId(merchantId);
        // O-111 乙案：商户发布即「商户自营」，显式语义不再依赖 merchant_id 是否为空推断
        item.setMerchantMode(MERCHANT_MODE_SELF);
        item.setName(req.name());
        item.setDescription(req.description());
        item.setCoverImage(req.coverImage());
        item.setImages(toJson(req.images()));
        item.setDurationMin(req.durationMin());
        item.setPrice(req.price());
        item.setOriginalPrice(req.originalPrice());
        item.setTravelFeeType(req.travelFeeType() != null ? req.travelFeeType() : 1);
        item.setTravelFeeRule(req.travelFeeRule());
        item.setTags(joinTags(req.tags()));
        item.setStatus(STATUS_ON_SALE);
        serviceItemMapper.insert(item);
        writeChangeLog(item.getId(), CHANGE_CREATE, null, item, operatorId);
        return item.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long merchantId, Long operatorId, Long id, MerchantServiceUpdateReq req) {
        ServiceItem before = requireOwned(merchantId, id);

        ServiceItem patch = new ServiceItem();
        patch.setId(id);
        patch.setCategoryId(req.categoryId());
        patch.setCityId(req.cityId());
        patch.setName(req.name());
        patch.setDescription(req.description());
        patch.setCoverImage(req.coverImage());
        if (req.images() != null) {
            patch.setImages(toJson(req.images()));
        }
        patch.setDurationMin(req.durationMin());
        patch.setPrice(req.price());
        patch.setOriginalPrice(req.originalPrice());
        patch.setTravelFeeType(req.travelFeeType());
        patch.setTravelFeeRule(req.travelFeeRule());
        if (req.tags() != null) {
            patch.setTags(joinTags(req.tags()));
        }
        patch.setStatus(req.status());
        serviceItemMapper.updateById(patch);

        // 回查完整 after 快照落审计
        ServiceItem after = serviceItemMapper.selectById(id);
        int changeType = resolveChangeType(before.getStatus(), req.status());
        writeChangeLog(id, changeType, before, after, operatorId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long merchantId, Long operatorId, Long id) {
        ServiceItem before = requireOwned(merchantId, id);
        ServiceItem patch = new ServiceItem();
        patch.setId(id);
        patch.setStatus(0);
        serviceItemMapper.updateById(patch);
        writeChangeLog(id, CHANGE_DELETE, before, null, operatorId);
    }

    // ===== 内部（CatalogApi 委托） =====

    @Override
    public ServiceItem getById(Long id) {
        return serviceItemMapper.selectById(id);
    }

    @Override
    public ServiceItem getOnSaleById(Long id) {
        ServiceItem item = serviceItemMapper.selectById(id);
        if (item == null || !Integer.valueOf(STATUS_ON_SALE).equals(item.getStatus())) {
            throw new BusinessException(CatalogErrorCode.NOT_FOUND_OR_OFF_SALE);
        }
        return item;
    }

    // ===== 内部方法 =====

    /** 查商户名下未删除项目，不存在或越权抛异常。 */
    private ServiceItem requireOwned(Long merchantId, Long id) {
        ServiceItem item = serviceItemMapper.selectById(id);
        if (item == null || Integer.valueOf(0).equals(item.getStatus())) {
            throw new BusinessException(CatalogErrorCode.NOT_FOUND_OR_OFF_SALE);
        }
        if (!merchantId.equals(item.getMerchantId())) {
            throw new ParamException("无权操作此服务项目");
        }
        return item;
    }

    /** 变更类型判定：上下架状态迁移优先，否则 EDIT。 */
    private int resolveChangeType(Integer beforeStatus, Integer afterStatus) {
        if (afterStatus != null && !afterStatus.equals(beforeStatus)) {
            return afterStatus == STATUS_ON_SALE ? CHANGE_ON_SALE : CHANGE_OFF_SALE;
        }
        return CHANGE_EDIT;
    }

    /** 落审计日志（snapshot 为实体 JSON 字符串，序列化失败不阻断主流程）。 */
    private void writeChangeLog(Long serviceId, int changeType,
                                ServiceItem before, ServiceItem after, Long operatorId) {
        ServiceChangeLog logEntry = new ServiceChangeLog();
        logEntry.setServiceId(serviceId);
        logEntry.setChangeType(changeType);
        logEntry.setOperatorId(operatorId);
        logEntry.setOperatorRole(ROLE_MERCHANT);
        logEntry.setSnapshotBefore(toJsonString(before));
        logEntry.setSnapshotAfter(toJsonString(after));
        changeLogMapper.insert(logEntry);
    }

    private String toJsonString(ServiceItem item) {
        if (item == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(item);
        } catch (Exception e) {
            log.warn("ServiceItem JSON 序列化失败: id={}", item.getId(), e);
            return null;
        }
    }

    /** List<String> → JSON 数组字符串（images 列，JSON 类型）。 */
    private String toJson(List<String> list) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(list);
        } catch (Exception e) {
            log.warn("images JSON 序列化失败", e);
            return null;
        }
    }

    /** JSON 数组字符串 → List<String>。 */
    private List<String> parseImages(String imagesJson) {
        if (imagesJson == null || imagesJson.isBlank()) {
            return List.of();
        }
        try {
            var node = objectMapper.readTree(imagesJson);
            List<String> result = new ArrayList<>();
            node.forEach(n -> result.add(n.asText()));
            return result;
        } catch (Exception e) {
            log.warn("images JSON 解析失败: {}", imagesJson, e);
            return List.of();
        }
    }

    /** List → 逗号分隔（tags 列，VARCHAR 逗号分隔）。 */
    private String joinTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return null;
        }
        return String.join(",", tags);
    }

    /** 逗号分隔 → List。 */
    private List<String> splitTags(String tags) {
        if (tags == null || tags.isBlank()) {
            return List.of();
        }
        return Arrays.stream(tags.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    // ===== DTO 组装 =====

    private UserServiceItemResp toUserItemResp(ServiceItem item) {
        return new UserServiceItemResp(
                String.valueOf(item.getId()),
                item.getName(),
                item.getCoverImage(),
                item.getDurationMin(),
                String.valueOf(item.getPrice()),
                item.getOriginalPrice() != null ? String.valueOf(item.getOriginalPrice()) : null,
                splitTags(item.getTags()));
    }

    private UserServiceDetailResp toUserDetailResp(ServiceItem item) {
        // M1：service 表无 durations JSON 列，从 durationMin/price 派生单档 SKU（isDefault=true）；
        // M2 加 durations 列后切多档（44 §11）。
        List<SkuItem> skuList = List.of(new SkuItem(
                item.getDurationMin(),
                String.valueOf(item.getPrice()),
                item.getDurationMin() + "分钟",
                true));
        return new UserServiceDetailResp(
                String.valueOf(item.getId()),
                item.getName(),
                item.getDescription(),
                item.getDurationMin(),
                String.valueOf(item.getPrice()),
                item.getOriginalPrice() != null ? String.valueOf(item.getOriginalPrice()) : null,
                item.getTravelFeeType(),
                item.getTravelFeeRule(),
                parseImages(item.getImages()),
                splitTags(item.getTags()),
                0,      // therapistCount：M1 无聚合数据源，M2 接入 therapist_service 统计后回填
                null,   // reviewRating：M1 无聚合数据源，M2 接入 review 统计后回填
                skuList);
    }

    private MerchantServiceResp toMerchantResp(ServiceItem item) {
        return new MerchantServiceResp(
                String.valueOf(item.getId()),
                item.getCategoryId(),
                item.getCityId(),
                item.getName(),
                item.getDescription(),
                item.getCoverImage(),
                parseImages(item.getImages()),
                item.getDurationMin(),
                String.valueOf(item.getPrice()),
                item.getOriginalPrice() != null ? String.valueOf(item.getOriginalPrice()) : null,
                item.getTravelFeeType(),
                item.getTravelFeeRule(),
                splitTags(item.getTags()),
                item.getStatus(),
                item.getCreatedAt(),
                item.getUpdatedAt());
    }
}