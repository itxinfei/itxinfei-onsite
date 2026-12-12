/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：数据库访问异常：持久层失败的业务语义包装（13 §3.1 DataAccessException）。
 */
package com.itxinfei.onsite.common.error;

/**
 * 数据库访问异常：持久层失败的业务语义包装（13 §3.1 DataAccessException）。
 * 类名加 Onsite 前缀以区别 Spring 自带的 {@code org.springframework.dao.DataAccessException}。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public class OnsiteDataAccessException extends BaseException {

    public OnsiteDataAccessException(String message, Throwable cause) {
        super(SystemErrorCode.DB_ERROR, message, cause);
    }

    public OnsiteDataAccessException(ErrorCode errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }
}
