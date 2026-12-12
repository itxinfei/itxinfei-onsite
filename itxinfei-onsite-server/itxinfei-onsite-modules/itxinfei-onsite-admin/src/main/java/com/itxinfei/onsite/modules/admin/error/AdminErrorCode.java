/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端错误码（24 §5 40xxx 段，仅收录本模块已用码；禁止自造码）。
 */
package com.itxinfei.onsite.modules.admin.error;

import com.itxinfei.onsite.common.error.ErrorCode;
import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 运营端错误码（24 §5 40xxx 段，仅收录本模块已用码；禁止自造码）。
 *
 * <p>LOGIN_FAILED 系 O-67 登记兜底：24 暂无「运营账号或密码错误」专用码，施工期复用
 * 20001（401）＋message 覆盖，待裁 40xxx 段 max+1 补码后替换（45 §8.2 O-67，同 O-60/O-63 范式）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
public enum AdminErrorCode implements ErrorCode {

    /** 运营账号或密码错误（O-67 兜底：暂映射 20001·401，待 40xxx 补码）。 */
    LOGIN_FAILED(20001, "账号或密码错误", HttpStatus.UNAUTHORIZED),

    /** 该角色已有此权限，重复赋权（40005）。 */
    ROLE_PERMISSION_DUPLICATE(40005, "该角色已有此权限（重复赋权）", HttpStatus.BAD_REQUEST),

    /** 操作审计日志超时未写入（40010，O-39① 异步写＋本地补偿口径，仅告警留痕不回传前端）。 */
    AUDIT_LOG_TIMEOUT(40010, "操作审计日志超时未写入", HttpStatus.INTERNAL_SERVER_ERROR);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

    AdminErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}