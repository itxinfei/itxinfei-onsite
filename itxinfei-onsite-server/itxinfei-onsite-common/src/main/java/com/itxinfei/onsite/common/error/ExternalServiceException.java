/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：第三方服务异常：外部通道（支付/IM/地图/核身等）调用失败，错误码取 90xxx 段（24 §6）。
 */
package com.itxinfei.onsite.common.error;

/**
 * 第三方服务异常：外部通道（支付/IM/地图/核身等）调用失败，错误码取 90xxx 段（24 §6）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public class ExternalServiceException extends BaseException {

    public ExternalServiceException(ErrorCode errorCode) {
        super(errorCode);
    }

    public ExternalServiceException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    public ExternalServiceException(ErrorCode errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }
}
