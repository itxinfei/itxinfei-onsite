/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师端身份上下文（08 §3 M1 双主体；下沉 starter，无模块归属）。
 */
package com.itxinfei.onsite.starter.satoken;

import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.itxinfei.onsite.common.error.ParamException;

/**
 * 技师端身份上下文（08 §3 M1 双主体；下沉 starter，无模块归属）。
 *
 * <p><b>身份来源</b>：Sa-Token 会话，不再信任请求头裸值（历史缺陷 O-78：
 * 原实现以 {@code X-Therapist-Id} 标识身份，任意人可伪造越权操作他人订单/资料）。
 * <ul>
 *   <li>技师本人：{@link StpTherapistUtil}(type=therapist) 登录态，loginId = therapist.id；</li>
 *   <li>商户代操作：{@link StpMerchantUtil} 登录态 + {@code X-Therapist-Id} 指定<b>目标</b>技师，
 *       经 {@link TherapistOwnershipVerifier} 做归属校验（越权由实现抛 30006）。</li>
 * </ul>
 *
 * <p>{@code X-Therapist-Id} 语义为「商户代操作的目标参数」，仅在商户会话下读取，
 * 技师本人会话忽略之，避免越权。
 *
 * <p>下沉 starter 的理由：order / therapist 两个业务模块都要用，若留在任一模块会触发
 * Modulith 「跨模块访问非 api 包类型」违规（O-77）；starter 无模块归属，可被各模块复用。
 * 事务留痕（order_status_log.operator_type 区分 THERAPIST / MERCHANT_DELEGATE）
 * 由 Service 层按 {@link #isMerchantDelegate()} 处理。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Component
public class TherapistContext {

    /** 商户代操作时指定目标技师的参数（M1 过渡口径，仅商户会话生效）。 */
    private static final String HEADER_THERAPIST_ID = "X-Therapist-Id";

    private final TherapistOwnershipVerifier ownershipVerifier;

    public TherapistContext(TherapistOwnershipVerifier ownershipVerifier) {
        this.ownershipVerifier = ownershipVerifier;
    }

    /**
     * 取当前技师 ID，可空（未登录或入驻首步上传资质时尚无记录）。
     */
    public Long getTherapistIdOrNull() {
        if (StpTherapistUtil.stpLogic.isLogin()) {
            return StpTherapistUtil.getLoginIdAsLong();
        }
        if (StpMerchantUtil.stpLogic.isLogin()) {
            return resolveDelegateTarget();
        }
        return null;
    }

    /**
     * 要求当前技师 ID 必须存在，否则抛参数异常（10002）。
     */
    public Long requireTherapistId() {
        Long id = getTherapistIdOrNull();
        if (id == null) {
            throw new ParamException("未登录或缺少技师身份标识");
        }
        return id;
    }

    /**
     * 是否商户代操作（08 §3：用于 order_status_log.operator_type 留痕）。
     */
    public boolean isMerchantDelegate() {
        return !StpTherapistUtil.stpLogic.isLogin() && StpMerchantUtil.stpLogic.isLogin();
    }

    /**
     * 解析商户代操作的目标技师并校验归属（越权防护 30006 由校验器抛出）。
     */
    private Long resolveDelegateTarget() {
        Long merchantId = StpMerchantUtil.getMerchantId();
        Long target = readHeaderTherapistId();
        if (target == null) {
            throw new ParamException("商户代操作需通过 X-Therapist-Id 指定目标技师");
        }
        ownershipVerifier.requireOwnedByMerchant(merchantId, target);
        return target;
    }

    private Long readHeaderTherapistId() {
        var attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return null;
        }
        String raw = attrs.getRequest().getHeader(HEADER_THERAPIST_ID);
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(raw);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
