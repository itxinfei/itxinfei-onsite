/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：参数异常：业务校验中发现入参不合法时抛出，默认错误码 10002。
 */
package com.itxinfei.onsite.common.error;

/**
 * 参数异常：业务校验中发现入参不合法时抛出，默认错误码 10002。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public class ParamException extends BaseException {

    public ParamException(String message) {
        super(SystemErrorCode.PARAM_INVALID, message);
    }

    public ParamException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }
}
