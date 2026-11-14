package com.xinfei.xfdj.modules.therapist.util;

import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.xinfei.xfdj.common.error.BusinessException;
import com.xinfei.xfdj.common.error.ParamException;
import com.xinfei.xfdj.modules.therapist.api.TherapistApi;
import com.xinfei.xfdj.modules.therapist.api.dto.TherapistDTO;
import com.xinfei.xfdj.modules.therapist.error.TherapistErrorCode;
import com.xinfei.xfdj.starter.satoken.StpMerchantUtil;
import com.xinfei.xfdj.starter.satoken.StpTherapistUtil;

/**
 * 技师端身份上下文（08 §3 M1 双主体）。
 *
 * <p><b>身份来源</b>：Sa-Token 会话，不再信任请求头裸值（历史缺陷 O-78：
 * 原实现以 {@code X-Therapist-Id} 标识身份，任意人可伪造越权操作他人订单/资料）。
 * <ul>
 *   <li>技师本人：{@link StpTherapistUtil}(type=therapist) 登录态，loginId = therapist.id；</li>
 *   <li>商户代操作：{@link StpMerchantUtil} 登录态 + {@code X-Therapist-Id} 指定<b>目标</b>技师，
 *       经归属校验（该技师须属于当前商户，否则 30006）。</li>
 * </ul>
 *
 * <p>{@code X-Therapist-Id} 语义已由「身份来源」降级为「商户代操作的目标参数」，
 * 仅在商户会话下读取，技师本人会话忽略之，避免越权。
 *
 * <p>事务性留痕（order_status_log.operator_type 区分 THERAPIST / MERCHANT_DELEGATE）
 * 由 Service 层按 {@link #isMerchantDelegate()} 处理。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Component
public class TherapistContext {

    /** 商户代操作时指定目标技师的参数（M1 过渡口径，仅商户会话生效）。 */
    private static final String HEADER_THERAPIST_ID = "X-Therapist-Id";

    private final TherapistApi therapistApi;

    public TherapistContext(TherapistApi therapistApi) {
        this.therapistApi = therapistApi;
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
     * 解析商户代操作的目标技师并校验归属（越权防护：跨商户抛 30006）。
     */
    private Long resolveDelegateTarget() {
        Long merchantId = StpMerchantUtil.getMerchantId();
        if (merchantId == null) {
            throw new BusinessException(TherapistErrorCode.MERCHANT_PERMISSION_DENIED);
        }
        Long target = readHeaderTherapistId();
        if (target == null) {
            throw new ParamException("商户代操作需通过 X-Therapist-Id 指定目标技师");
        }
        TherapistDTO therapist = therapistApi.getById(target);
        if (therapist == null || therapist.getMerchantId() == null
                || !therapist.getMerchantId().equals(merchantId)) {
            throw new BusinessException(TherapistErrorCode.MERCHANT_PERMISSION_DENIED);
        }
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
