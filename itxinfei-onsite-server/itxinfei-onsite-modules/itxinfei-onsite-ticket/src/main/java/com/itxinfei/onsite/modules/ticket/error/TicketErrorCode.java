/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：工单模块错误码枚举（24 §5.1 41xxx 段，仅收录本模块已用码；禁止自造码）。
 */
package com.itxinfei.onsite.modules.ticket.error;

import org.springframework.http.HttpStatus;

import com.itxinfei.onsite.common.error.ErrorCode;

import lombok.Getter;

/**
 * 工单模块错误码枚举（24 §5.1 41xxx 段，仅收录本模块已用码；禁止自造码）。
 *
 * <p>工单不存在 / 状态非法等场景 24 无专用码，走 {@code ParamException}（10002）兜底，
 * 待 24 补码后切换（同 OrderErrorCode 注释模式）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
public enum TicketErrorCode implements ErrorCode {

    /** 审核员不可操作非本人分配工单（41003，24 §5.1）。 */
    NOT_ASSIGNED_AGENT(41003, "审核员不可操作非本人分配工单", HttpStatus.FORBIDDEN);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

    TicketErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    @Override
    public HttpStatus httpStatus() {
        return httpStatus;
    }
}