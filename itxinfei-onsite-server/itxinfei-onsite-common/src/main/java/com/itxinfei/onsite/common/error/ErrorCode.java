/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：错误码约定接口（24 §8.1）；各域错误码枚举实现本接口，新增码须先补 24 号字典。
 */
package com.itxinfei.onsite.common.error;

import org.springframework.http.HttpStatus;

/**
 * 错误码约定接口（24 §8.1）；各域错误码枚举实现本接口，新增码须先补 24 号字典。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface ErrorCode {

    /**
     * 业务错误码（0 = 成功），五段码 AABBB 见 24/10 §4。
     */
    int getCode();

    /**
     * 中文 message 模板（支持 {arg} 占位），前端仅作展示、禁止做国际化 key。
     */
    String getMessage();

    /**
     * 映射的 HTTP 状态码，默认 400。
     */
    default HttpStatus httpStatus() {
        return HttpStatus.BAD_REQUEST;
    }
}
