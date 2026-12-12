/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户信息查看/编辑服务实现（08 §4.7）。
 */
package com.itxinfei.onsite.modules.merchant.service.impl;

import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.modules.merchant.dto.MerchantInfoResp;
import com.itxinfei.onsite.modules.merchant.dto.MerchantInfoUpdateReq;
import com.itxinfei.onsite.modules.merchant.entity.Merchant;
import com.itxinfei.onsite.modules.merchant.error.MerchantErrorCode;
import com.itxinfei.onsite.modules.merchant.mapper.MerchantMapper;
import com.itxinfei.onsite.modules.merchant.service.MerchantInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 商户信息查看/编辑服务实现（08 §4.7）。
 *
 * <p>编辑语义：null 字段不修改（updateById 跳过 null）。
 * 商户名称等强身份字段变更 M1 直接生效，M2 接运营审批流。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class MerchantInfoServiceImpl implements MerchantInfoService {

    private final MerchantMapper merchantMapper;

    @Override
    public MerchantInfoResp get(Long merchantId) {
        Merchant merchant = getOrThrow(merchantId);
        return toResp(merchant);
    }

    @Override
    public void update(Long merchantId, MerchantInfoUpdateReq req) {
        Merchant merchant = getOrThrow(merchantId);

        if (req.merchantName() != null) {
            merchant.setMerchantName(req.merchantName());
        }
        if (req.logo() != null) {
            merchant.setLogo(req.logo());
        }
        if (req.mobile() != null) {
            merchant.setMobile(req.mobile());
        }
        if (req.contactName() != null) {
            merchant.setContactName(req.contactName());
        }
        if (req.province() != null) {
            merchant.setProvince(req.province());
        }
        if (req.cityName() != null) {
            merchant.setCityName(req.cityName());
        }
        if (req.district() != null) {
            merchant.setDistrict(req.district());
        }
        if (req.address() != null) {
            merchant.setAddress(req.address());
        }
        if (req.longitude() != null) {
            merchant.setLongitude(req.longitude());
        }
        if (req.latitude() != null) {
            merchant.setLatitude(req.latitude());
        }
        if (req.intro() != null) {
            merchant.setIntro(req.intro());
        }
        if (req.businessHours() != null) {
            merchant.setBusinessHours(req.businessHours());
        }
        merchantMapper.updateById(merchant);
    }

    private Merchant getOrThrow(Long merchantId) {
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw new BusinessException(MerchantErrorCode.NOT_REGISTERED);
        }
        return merchant;
    }

    private MerchantInfoResp toResp(Merchant po) {
        return new MerchantInfoResp(
                String.valueOf(po.getId()),
                po.getMerchantName(),
                po.getMerchantType(),
                po.getLogo(),
                po.getMobile(),
                po.getContactName(),
                po.getProvince(),
                po.getCityId(),
                po.getCityName(),
                po.getDistrict(),
                po.getAddress(),
                po.getLongitude(),
                po.getLatitude(),
                po.getIntro(),
                po.getBusinessHours(),
                po.getAvgRating(),
                po.getStatus(),
                po.getAuditRemark(),
                po.getJoinedAt());
    }
}