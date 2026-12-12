/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端虚拟号拨打服务（08 §2.5 user/order/{orderNo}/privacy-call，隐私号 AXB）。
 */
package com.itxinfei.onsite.modules.order.service;

import com.itxinfei.onsite.modules.order.dto.PrivacyCallResp;

/**
 * C 端虚拟号拨打服务（08 §2.5：隐私号 AXB，写 {@code privacy_number_bind}，
 * 返回临时中转号；异常走 24 码 90013）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface PrivacyCallService {

    /**
     * 虚拟号拨打（用户-技师 AXB 绑定，bind_type=1）。
     *
     * <p>幂等：uk_order_bind(order_id, bind_type) 一单一绑定，重复拨打刷新 axb_no/expire_at；
     * 真实号码 AES-256-GCM 加密落库（07 #44），明文永不出参。
     * M1 Mock：无真实运营商通道（15 §8 真实通道 M2），axb_no 为模拟中转号。
     *
     * @param userId  当前用户 ID
     * @param orderNo 订单编号
     * @return 临时中转号 + 失效时间
     */
    PrivacyCallResp privacyCall(Long userId, String orderNo);
}
