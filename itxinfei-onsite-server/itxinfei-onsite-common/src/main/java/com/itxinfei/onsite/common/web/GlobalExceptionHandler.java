/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：全局异常处理器（唯一兜底，13 §3.3 / 24 §8.3）：HTTP 状态与业务码并存，前端按 code != 0 判断。
 */
package com.itxinfei.onsite.common.web;

import java.util.LinkedHashMap;
import java.util.Map;

import cn.dev33.satoken.exception.NotLoginException;
import com.itxinfei.onsite.common.error.AuthErrorCode;
import com.itxinfei.onsite.common.error.BaseException;
import com.itxinfei.onsite.common.error.SystemErrorCode;
import com.itxinfei.onsite.common.log.MdcConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器（唯一兜底，13 §3.3 / 24 §8.3）：HTTP 状态与业务码并存，前端按 code != 0 判断。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常层次（Business/Param/ExternalService/DataAccess 统一入口）。
     */
    @ExceptionHandler(BaseException.class)
    public ResponseEntity<R<Void>> handleBase(BaseException ex, HttpServletRequest request) {
        log.warn("[BIZ] code={} msg={} uri={}", ex.getErrorCode().getCode(), ex.getMessage(),
                request.getRequestURI());
        return ResponseEntity.status(ex.getErrorCode().httpStatus())
                .body(R.fail(ex.getErrorCode().getCode(), ex.getMessage()));
    }

    /**
     * Sa-Token 未登录/令牌失效（24 §3：20001，HTTP 401）。
     *
     * <p>未单独映射时该异常会落到 {@link Throwable} 兜底返回 10019/500，前端无法据此清登录态。
     */
    @ExceptionHandler(NotLoginException.class)
    public ResponseEntity<R<Void>> handleNotLogin(NotLoginException ex, HttpServletRequest request) {
        log.warn("[AUTH] 未登录或 token 失效 uri={}", request.getRequestURI());
        return ResponseEntity.status(AuthErrorCode.NOT_LOGIN.httpStatus())
                .body(R.fail(AuthErrorCode.NOT_LOGIN.getCode(), AuthErrorCode.NOT_LOGIN.getMessage()));
    }

    /**
     * 请求体 @Valid 校验失败。
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<R<Map<String, String>>> handleBodyValid(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(buildParamInvalid(errors));
    }

    /**
     * 表单绑定校验失败。
     */
    @ExceptionHandler(BindException.class)
    public ResponseEntity<R<Map<String, String>>> handleBind(BindException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(buildParamInvalid(errors));
    }

    /**
     * 方法级校验失败（@RequestParam / @PathVariable 上的约束）。
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<R<Map<String, String>>> handleConstraint(ConstraintViolationException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
            errors.put(violation.getPropertyPath().toString(), violation.getMessage());
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(buildParamInvalid(errors));
    }

    /**
     * 缺少必填请求参数。
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<R<Void>> handleMissingParam(MissingServletRequestParameterException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(R.fail(SystemErrorCode.PARAM_INVALID.getCode(),
                        "参数校验失败：" + ex.getParameterName() + " 不能为空"));
    }

    /**
     * JSON 反序列化失败（24 §2：10013）。
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<R<Void>> handleNotReadable(HttpMessageNotReadableException ex) {
        log.warn("[JSON] 反序列化失败: {}", ex.getMessage());
        return ResponseEntity.status(SystemErrorCode.JSON_DESERIALIZE_FAIL.httpStatus())
                .body(R.fail(SystemErrorCode.JSON_DESERIALIZE_FAIL.getCode(),
                        SystemErrorCode.JSON_DESERIALIZE_FAIL.getMessage()));
    }

    /**
     * 唯一索引冲突（13 §3.3 口径：数据已存在，归参数错误）。
     */
    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<R<Void>> handleDuplicate(DuplicateKeyException ex) {
        log.warn("[DB] 唯一键冲突: {}", ex.getMostSpecificCause().getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(R.fail(SystemErrorCode.PARAM_INVALID.getCode(), "数据已存在"));
    }

    /**
     * 未知异常兜底（24 §2：10019，前端不可见堆栈）。
     */
    @ExceptionHandler(Throwable.class)
    public ResponseEntity<R<Void>> handleUnknown(Throwable ex, HttpServletRequest request) {
        String traceId = MDC.get(MdcConstants.TRACE_ID);
        log.error("[UNKNOWN] traceId={} uri={}", traceId, request.getRequestURI(), ex);
        String message = SystemErrorCode.UNKNOWN_ERROR.getMessage()
                .replace("{traceId}", String.valueOf(traceId));
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(R.fail(SystemErrorCode.UNKNOWN_ERROR.getCode(), message));
    }

    private R<Map<String, String>> buildParamInvalid(Map<String, String> errors) {
        return R.fail(SystemErrorCode.PARAM_INVALID.getCode(), "参数校验失败", errors);
    }
}
