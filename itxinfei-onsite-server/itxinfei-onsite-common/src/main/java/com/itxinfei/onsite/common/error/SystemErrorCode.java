/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：10xxx 系统级错误码（24 §2，全端通用，共 19 个）。
 */
package com.itxinfei.onsite.common.error;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 10xxx 系统级错误码（24 §2，全端通用，共 19 个）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
public enum SystemErrorCode implements ErrorCode {

    /** 通用兜底，业务层不应抛此码，应使用具体码（24 §2.1）。 */
    SYSTEM_BUSY(10001, "系统繁忙，请稍后重试", HttpStatus.INTERNAL_SERVER_ERROR),

    /** 参数校验失败，明细放 data.errors。 */
    PARAM_INVALID(10002, "参数校验失败：{field} {reason}"),

    /** 回调签名无效或过期。 */
    SIGN_INVALID(10003, "签名无效或已过期"),

    /** 接口限流。 */
    RATE_LIMIT(10004, "接口限流，请稍后再试", HttpStatus.TOO_MANY_REQUESTS),

    /** 数据库操作异常。 */
    DB_ERROR(10005, "数据库操作异常", HttpStatus.INTERNAL_SERVER_ERROR),

    /** Redis 缓存操作异常。 */
    REDIS_ERROR(10006, "Redis 缓存操作失败", HttpStatus.INTERNAL_SERVER_ERROR),

    /** 远程服务调用超时。 */
    RPC_TIMEOUT(10007, "远程服务调用超时：{service}", HttpStatus.GATEWAY_TIMEOUT),

    /** 服务降级。 */
    SERVICE_DEGRADE(10008, "服务降级，当前功能暂不可用", HttpStatus.SERVICE_UNAVAILABLE),

    /** 非法请求，来源不可信。 */
    ILLEGAL_REQUEST(10009, "非法请求，来源不可信", HttpStatus.FORBIDDEN),

    /** IP 黑名单拦截。 */
    IP_BLOCKED(10010, "非法 IP 被黑名单拦截", HttpStatus.FORBIDDEN),

    /** 请求体过大。 */
    PAYLOAD_TOO_LARGE(10011, "请求体过大（上限 {limit} KB）", HttpStatus.PAYLOAD_TOO_LARGE),

    /** 上传文件格式不支持。 */
    UNSUPPORTED_FILE_TYPE(10012, "上传文件格式不支持：{ext}"),

    /** JSON 反序列化失败。 */
    JSON_DESERIALIZE_FAIL(10013, "JSON 反序列化失败"),

    /** 配置项缺失。 */
    CONFIG_MISSING(10014, "配置文件项缺失：{key}", HttpStatus.INTERNAL_SERVER_ERROR),

    /** 数据字典项缺失。 */
    DICT_MISSING(10015, "数据字典项缺失：{type}={value}", HttpStatus.INTERNAL_SERVER_ERROR),

    /** 雪花 ID 生成异常（时钟回拨）。 */
    SNOWFLAKE_ERROR(10016, "雪花算法 ID 生成异常", HttpStatus.INTERNAL_SERVER_ERROR),

    /** 对象存储上传失败。 */
    OSS_UPLOAD_FAIL(10017, "文件上传至 OSS 失败", HttpStatus.INTERNAL_SERVER_ERROR),

    /** 链路追踪上下文丢失。 */
    TRACE_CONTEXT_MISSING(10018, "链路追踪上下文丢失", HttpStatus.INTERNAL_SERVER_ERROR),

    /** 未知异常兜底。 */
    UNKNOWN_ERROR(10019, "服务内部未知异常（traceId: {traceId}）", HttpStatus.INTERNAL_SERVER_ERROR);

    private final int code;

    private final String message;

    private final HttpStatus httpStatus;

    SystemErrorCode(int code, String message) {
        this(code, message, HttpStatus.BAD_REQUEST);
    }

    SystemErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    private static final Map<Integer, SystemErrorCode> REGISTRY = Arrays.stream(values())
            .collect(Collectors.toMap(SystemErrorCode::getCode, Function.identity()));

    /**
     * 按 code 反查枚举。
     */
    public static SystemErrorCode of(int code) {
        return REGISTRY.get(code);
    }
}
