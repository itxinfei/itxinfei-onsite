/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：业务异常（最常用）：业务规则不满足时主动抛出，由全局处理器按错误码返回。
 */
package com.itxinfei.onsite.common.error;

/**
 * 业务异常（最常用）：业务规则不满足时主动抛出，由全局处理器按错误码返回。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public class BusinessException extends BaseException {

    public BusinessException(ErrorCode errorCode) {
        super(errorCode);
    }

    public BusinessException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    public BusinessException(ErrorCode errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }
}
