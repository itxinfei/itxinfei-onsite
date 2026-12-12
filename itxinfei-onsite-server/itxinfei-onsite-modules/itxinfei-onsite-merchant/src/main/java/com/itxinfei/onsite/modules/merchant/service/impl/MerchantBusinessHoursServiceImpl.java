/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：营业时间校验服务实现（08 §5.29 G7）。
 */
package com.itxinfei.onsite.modules.merchant.service.impl;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.modules.merchant.dto.MerchantBusinessHoursCheckResp;
import com.itxinfei.onsite.modules.merchant.entity.Merchant;
import com.itxinfei.onsite.modules.merchant.error.MerchantErrorCode;
import com.itxinfei.onsite.modules.merchant.mapper.MerchantMapper;
import com.itxinfei.onsite.modules.merchant.service.MerchantBusinessHoursService;
import org.springframework.stereotype.Service;

/**
 * 营业时间校验服务实现（08 §5.29 G7）。
 *
 * <p>business_hours 格式「HH:mm-HH:mm」（07 merchant.business_hours 列注），
 * end ≤ start 视为跨零点区间（如 22:00-06:00）。夜间标记 M1 恒关闭：
 * night_config 未落地（07 v1.25 注，44 §4.1 ALTER 提案待 07 修订；冲突⑥ 裁决夜间默认放行）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class MerchantBusinessHoursServiceImpl implements MerchantBusinessHoursService {

    /** 商户状态：1 正常（07 merchant.status：0 待审核/1 正常/2 冻结）。 */
    private static final int MERCHANT_STATUS_NORMAL = 1;

    /** 商户状态：2 冻结。 */
    private static final int MERCHANT_STATUS_FROZEN = 2;

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private final MerchantMapper merchantMapper;

    public MerchantBusinessHoursServiceImpl(MerchantMapper merchantMapper) {
        this.merchantMapper = merchantMapper;
    }

    @Override
    public MerchantBusinessHoursCheckResp check(Long merchantId, LocalTime time) {
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw new BusinessException(MerchantErrorCode.NOT_REGISTERED);
        }
        LocalTime t = time == null ? LocalTime.now() : time;

        if (merchant.getStatus() != null && merchant.getStatus() == MERCHANT_STATUS_FROZEN) {
            return new MerchantBusinessHoursCheckResp(false, "商户已冻结", false, null, null, null);
        }
        if (merchant.getStatus() == null || merchant.getStatus() != MERCHANT_STATUS_NORMAL) {
            return new MerchantBusinessHoursCheckResp(false, "商户审核中，未开通营业", false, null, null, null);
        }

        String businessHours = merchant.getBusinessHours();
        if (businessHours == null || businessHours.isBlank()) {
            // 未配置营业时间：默认全天营业（放行）
            return new MerchantBusinessHoursCheckResp(true, null, false, null, null, null);
        }

        if (!withinBusinessHours(businessHours, t)) {
            return new MerchantBusinessHoursCheckResp(false,
                    "不在营业时间内（" + businessHours + "）", false, null, null, null);
        }
        return new MerchantBusinessHoursCheckResp(true, null, false, null, null, null);
    }

    /**
     * 「HH:mm-HH:mm」区间判定；end ≤ start 视为跨零点（如 22:00-06:00）。
     */
    private boolean withinBusinessHours(String businessHours, LocalTime t) {
        int dash = businessHours.indexOf('-');
        if (dash <= 0 || dash == businessHours.length() - 1) {
            // 格式异常：放行并留痕（禁止硬拦截影响下单，M2 格式治理）
            return true;
        }
        LocalTime start = LocalTime.parse(businessHours.substring(0, dash).trim(), TIME_FORMATTER);
        LocalTime end = LocalTime.parse(businessHours.substring(dash + 1).trim(), TIME_FORMATTER);
        if (end.isAfter(start)) {
            return !t.isBefore(start) && t.isBefore(end);
        }
        return !t.isBefore(start) || t.isBefore(end);
    }
}
