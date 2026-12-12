/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：服务类目/项目错误码（24 §4 30xxx 段，仅收录本模块已用码；禁止自造码）。
 */
package com.itxinfei.onsite.modules.catalog.error;

import com.itxinfei.onsite.common.error.ErrorCode;
import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 服务类目/项目错误码（24 §4 30xxx 段，仅收录本模块已用码；禁止自造码）。
 *
 * <p>跨商户操作他人服务项目等通用越权场景走 {@code ParamException}（10002）兜底，
 * 待 24 补专用码后切换（同 user 模块 ADDRESS_NOT_FOUND 处理模式）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
public enum CatalogErrorCode implements ErrorCode {

    /** 该服务项目不存在或已下架（30010）。 */
    NOT_FOUND_OR_OFF_SALE(30010, "该服务项目不存在或已下架", HttpStatus.BAD_REQUEST),

    /** 服务项目价格低于平台最低限价（30011）。 */
    PRICE_BELOW_FLOOR(30011, "服务项目价格低于平台最低限价", HttpStatus.BAD_REQUEST);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

    CatalogErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}