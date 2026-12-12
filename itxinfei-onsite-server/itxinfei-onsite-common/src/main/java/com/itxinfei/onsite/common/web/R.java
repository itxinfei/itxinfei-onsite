/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：统一响应体（08 §1.3）：code=0 成功，非 0 错误；traceId 自动取自 MDC。
 */
package com.itxinfei.onsite.common.web;

import com.itxinfei.onsite.common.log.MdcConstants;
import lombok.Getter;
import org.slf4j.MDC;

/**
 * 统一响应体（08 §1.3）：code=0 成功，非 0 错误；traceId 自动取自 MDC。
 *
 * @param <T> 业务数据类型
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
public class R<T> {

    /** 成功码（08 §1.3：0=成功）。 */
    public static final int SUCCESS_CODE = 0;

    /** 成功文案。 */
    public static final String SUCCESS_MESSAGE = "success";

    private final int code;

    private final String message;

    private final T data;

    private final String traceId;

    private R(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.traceId = MDC.get(MdcConstants.TRACE_ID);
    }

    /**
     * 成功返回（带数据）。
     */
    public static <T> R<T> ok(T data) {
        return new R<>(SUCCESS_CODE, SUCCESS_MESSAGE, data);
    }

    /**
     * 成功返回（无数据）。
     */
    public static <T> R<T> ok() {
        return new R<>(SUCCESS_CODE, SUCCESS_MESSAGE, null);
    }

    /**
     * 失败返回（错误码与文案由错误码字典 24 承载）。
     */
    public static <T> R<T> fail(int code, String message) {
        return new R<>(code, message, null);
    }

    /**
     * 失败返回（携带数据，如参数校验的字段级明细）。
     */
    public static <T> R<T> fail(int code, String message, T data) {
        return new R<>(code, message, data);
    }
}
