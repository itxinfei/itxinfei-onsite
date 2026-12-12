/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师归属校验器（跨模块契约，下沉 starter）。
 */
package com.itxinfei.onsite.starter.satoken;

/**
 * 技师归属校验器（跨模块契约，下沉 starter）。
 *
 * <p>供 {@link TherapistContext} 在「商户代操作」场景校验目标技师归属当前商户
 * （08 §3 M1 双主体）。接口定义在无模块归属的 starter 层，避免 order / therapist
 * 业务模块互相暴露内部类型（O-77：Modulith 边界）；实现归 itxinfei-onsite-therapist 模块
 * （{@code TherapistOwnershipVerifierImpl}），错误码口径留在技师域内。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface TherapistOwnershipVerifier {

    /**
     * 校验目标技师归属当前商户。
     *
     * @param merchantId  当前商户 ID（为空视为越权）
     * @param therapistId 目标技师 ID
     * @throws com.itxinfei.onsite.common.error.BusinessException 商户为空或技师不属于该商户（30006）
     */
    void requireOwnedByMerchant(Long merchantId, Long therapistId);
}
