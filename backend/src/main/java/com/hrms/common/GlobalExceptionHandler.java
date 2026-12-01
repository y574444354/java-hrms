package com.hrms.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常出口：把异常翻译成既定的业务码。
 *
 * <p>controller 里因此不需要写 try/catch，也不许自己拼 status。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 请求体无法解析 / 校验注解不通过 → 5001。 */
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentNotValidException.class})
    public ResponseEntity<ApiResult<Void>> onBadRequest(Exception e) {
        log.warn("[bind] {}", e.getMessage());
        return ResponseEntity.ok(ApiResult.fail(ResultCode.BIND_FAIL, e.getMessage()));
    }

    /** 名称重复 → 2001，消息放 msg（与 go 版的部门/职级接口一致）。 */
    @ExceptionHandler(DuplicateException.class)
    public ResponseEntity<ApiResult<String>> onDuplicate(DuplicateException e) {
        log.warn("[duplicate] {}", e.getMessage());
        return ResponseEntity.ok(ApiResult.failMsg(ResultCode.LOGIN_FAIL, e.getMessage()));
    }

    /** 账号或密码不对 → 2001（与 go 版一致，HTTP 仍是 200）。 */
    @ExceptionHandler(LoginFailException.class)
    public ResponseEntity<ApiResult<Void>> onLoginFail(LoginFailException e) {
        log.warn("[login] {}", e.getMessage());
        return ResponseEntity.ok(ApiResult.fail(ResultCode.LOGIN_FAIL, e.getMessage()));
    }

    /** 分公司库不存在 → 5000。 */
    @ExceptionHandler(QueryFailException.class)
    public ResponseEntity<ApiResult<Void>> onQueryFail(QueryFailException e) {
        log.warn("[query] {}", e.getMessage());
        return ResponseEntity.ok(ApiResult.fail(ResultCode.QUERY_FAIL, e.getMessage()));
    }

    /** 有登录态但没权限 → HTTP 403（和 401 一样走 HTTP 状态码，不占业务码）。 */
    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<java.util.Map<String, Object>> onForbidden(ForbiddenException e) {
        log.warn("[forbidden] staff={} {}", com.hrms.config.TenantContext.staffId(), e.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(java.util.Map.of("status", 403, "message", e.getMessage()));
    }

    /** 业务异常 → 5002。 */
    @ExceptionHandler(BizException.class)
    public ResponseEntity<ApiResult<Void>> onBiz(BizException e) {
        log.warn("[biz] {}", e.getMessage());
        return ResponseEntity.ok(ApiResult.fail(ResultCode.BIZ_FAIL, e.getMessage()));
    }

    /** 其余异常一律 5002，堆栈进日志、不进响应。 */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResult<Void>> onOther(Exception e) {
        log.error("[unexpected]", e);
        return ResponseEntity.ok(ApiResult.fail(ResultCode.BIZ_FAIL, e.getMessage()));
    }

    /** 鉴权失败 → HTTP 401（与 go 版一致，唯一使用 HTTP 状态码的业务分支）。 */
    public static ResponseEntity<ApiResult<Void>> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResult.fail(401, "Unauthorized"));
    }
}
