package com.xinfei.xfdj.modules.therapist.util;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.xinfei.xfdj.common.error.ParamException;

/**
 * 技师端身份上下文（M1 过渡方案）。
 *
 * <p>M1 双主体鉴权待 auth 域完善，技师端暂以请求头 X-Therapist-Id 标识身份；
 * M2 接入 Sa-Token（StpLogic("therapist")）后本类整体替换为会话取值，
 * Controller / Service 签名不变。
 *
 * @author xfdj
 * @since 1.0.0
 */
public final class TherapistContext {

    private static final String HEADER_THERAPIST_ID = "X-Therapist-Id";

    private TherapistContext() {
    }

    /**
     * 取当前技师 ID，可空（入驻首步上传资质时尚无记录）。
     */
    public static Long getTherapistIdOrNull() {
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

    /**
     * 要求当前技师 ID 必须存在，否则抛参数异常（10002）。
     */
    public static Long requireTherapistId() {
        Long id = getTherapistIdOrNull();
        if (id == null) {
            throw new ParamException("缺少技师身份标识，请先完成入驻申请");
        }
        return id;
    }
}