/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端虚拟号拨打服务实现（08 §2.5，隐私号 AXB，M1 Mock 通道）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.order.dto.PrivacyCallResp;
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.entity.PrivacyNumberBind;
import com.itxinfei.onsite.modules.order.error.OrderErrorCode;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;
import com.itxinfei.onsite.modules.order.mapper.PrivacyNumberBindMapper;
import com.itxinfei.onsite.modules.order.service.PrivacyCallService;
import com.itxinfei.onsite.modules.order.support.PrivacyNoCipher;
import com.itxinfei.onsite.modules.therapist.api.TherapistApi;
import com.itxinfei.onsite.modules.therapist.api.dto.TherapistDTO;
import com.itxinfei.onsite.modules.user.api.UserApi;
import com.itxinfei.onsite.modules.user.api.dto.UserDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * C 端虚拟号拨打服务实现（08 §2.5，隐私号 AXB，M1 Mock 通道）。
 *
 * <p>流程：归属校验 → 技师存在校验 → 取双方真实号（UserApi/TherapistApi 契约）→
 * AES 加密落库 {@code privacy_number_bind}（uk_order_bind 幂等刷新）→ 返回中转号。
 * 绑定异常统一抛 24 码 90013（AXB 模式降级）。
 *
 * <p>M1 Mock（15 §8 真实通道 M2）：axb_no 由订单 ID 确定性生成（幂等），
 * sub_sid 前缀 MOCK-；失效 24h（M2 真实通道按运营商规则 + 订单完成+N小时自动解绑）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@Service
public class PrivacyCallServiceImpl implements PrivacyCallService {

    /** 绑定类型：1 用户-技师（07 #44）。 */
    private static final int BIND_TYPE_USER_THERAPIST = 1;

    /** 绑定状态：1 生效（07 #44）。 */
    private static final int BIND_STATUS_ACTIVE = 1;

    /** 服务商：1 阿里云隐私保护（07 #44 默认）。 */
    private static final int PROVIDER_ALIYUN = 1;

    /** M1 Mock 失效时长（小时）；M2 真实通道按运营商规则 + 35 参数。 */
    private static final int MOCK_EXPIRE_HOURS = 24;

    private final OrderMapper orderMapper;
    private final PrivacyNumberBindMapper privacyNumberBindMapper;
    private final UserApi userApi;
    private final TherapistApi therapistApi;
    private final PrivacyNoCipher privacyNoCipher;

    public PrivacyCallServiceImpl(OrderMapper orderMapper,
                                  PrivacyNumberBindMapper privacyNumberBindMapper,
                                  UserApi userApi, TherapistApi therapistApi,
                                  PrivacyNoCipher privacyNoCipher) {
        this.orderMapper = orderMapper;
        this.privacyNumberBindMapper = privacyNumberBindMapper;
        this.userApi = userApi;
        this.therapistApi = therapistApi;
        this.privacyNoCipher = privacyNoCipher;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PrivacyCallResp privacyCall(Long userId, String orderNo) {
        Order order = requireUserOrder(userId, orderNo);
        if (order.getTherapistId() == null) {
            throw new ParamException("订单尚未分配技师，暂不可虚拟号拨打");
        }
        try {
            UserDTO user = userApi.getById(order.getUserId());
            TherapistDTO therapist = therapistApi.getById(order.getTherapistId());
            if (user == null || user.getMobile() == null
                    || therapist == null || therapist.getMobile() == null) {
                throw new BusinessException(OrderErrorCode.PRIVACY_BIND_FAILED);
            }

            // M1 Mock：axb_no 由订单 ID 确定性生成（幂等，同单同号）
            String axbNo = "95100" + String.format("%05d", order.getId() % 100_000);
            LocalDateTime expireAt = LocalDateTime.now().plusHours(MOCK_EXPIRE_HOURS);

            PrivacyNumberBind bind = privacyNumberBindMapper.selectOne(
                    new LambdaQueryWrapper<PrivacyNumberBind>()
                            .eq(PrivacyNumberBind::getOrderId, order.getId())
                            .eq(PrivacyNumberBind::getBindType, BIND_TYPE_USER_THERAPIST)
                            .last("LIMIT 1"));
            if (bind == null) {
                bind = new PrivacyNumberBind();
                bind.setOrderId(order.getId());
                bind.setBindType(BIND_TYPE_USER_THERAPIST);
                bind.setUserRealNo(privacyNoCipher.encrypt(user.getMobile()));
                bind.setTargetRealNo(privacyNoCipher.encrypt(therapist.getMobile()));
                bind.setProvider(PROVIDER_ALIYUN);
                bind.setAxbNo(axbNo);
                bind.setSubSid("MOCK-" + order.getId());
                bind.setStatus(BIND_STATUS_ACTIVE);
                bind.setExpireAt(expireAt);
                privacyNumberBindMapper.insert(bind);
            } else {
                // uk_order_bind 幂等刷新：重复拨打更新中转号/双方真实号/失效时间
                bind.setAxbNo(axbNo);
                bind.setUserRealNo(privacyNoCipher.encrypt(user.getMobile()));
                bind.setTargetRealNo(privacyNoCipher.encrypt(therapist.getMobile()));
                bind.setStatus(BIND_STATUS_ACTIVE);
                bind.setExpireAt(expireAt);
                privacyNumberBindMapper.updateById(bind);
            }

            log.info("[PrivacyCallMock] 订单 {} 虚拟号绑定：用户(尾号****{}) ↔ 技师 {}（M1 Mock，M2 接阿里云 AXB）",
                    orderNo, last4(user.getMobile()), therapist.getName());
            return new PrivacyCallResp(axbNo, expireAt);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("[privacy-call] 订单 {} 虚拟号绑定异常", orderNo, e);
            throw new BusinessException(OrderErrorCode.PRIVACY_BIND_FAILED);
        }
    }

    /** 查单并校验用户归属（越权防护：不存在与无权同报，防探测）。 */
    private Order requireUserOrder(Long userId, String orderNo) {
        Order order = orderMapper.findByNo(orderNo);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(OrderErrorCode.ORDER_NOT_FOUND);
        }
        return order;
    }

    /** 手机号尾号 4 位（日志脱敏，13 安全负面清单）。 */
    private String last4(String mobile) {
        return mobile.length() < 4 ? "****" : mobile.substring(mobile.length() - 4);
    }
}
