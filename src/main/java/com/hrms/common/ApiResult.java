package com.hrms.common;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * 统一响应体，与 go 版的 {"status":..,"total":..,"msg":..,"result":..} 一一对应。
 *
 * <p>空字段不序列化，保持与 go 版相同的精简输出。
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResult<T> {

    private final int status;
    private final Long total;
    private final T msg;
    private final String result;

    private ApiResult(int status, Long total, T msg, String result) {
        this.status = status;
        this.total = total;
        this.msg = msg;
        this.result = result;
    }

    /** 成功且无数据体。 */
    public static ApiResult<Void> ok() {
        return new ApiResult<>(ResultCode.SUCCESS, null, null, null);
    }

    /** 成功，携带数据体（查询详情 / 单条）。 */
    public static <T> ApiResult<T> ok(T msg) {
        return new ApiResult<>(ResultCode.SUCCESS, null, msg, null);
    }

    /** 成功，携带分页数据（列表）。 */
    public static <T> ApiResult<T> page(long total, T msg) {
        return new ApiResult<>(ResultCode.SUCCESS, total, msg, null);
    }

    /** 自定义业务码（如查无数据时的 2001），携带总数与数据体。 */
    public static <T> ApiResult<T> of(int status, Long total, T msg) {
        return new ApiResult<>(status, total, msg, null);
    }

    /** 失败，但消息放在 msg 字段（部门/职级名称重复的 go 版格式）。 */
    public static <T> ApiResult<T> failMsg(int status, T msg) {
        return new ApiResult<>(status, null, msg, null);
    }

    /** 失败，携带业务码与原因。 */
    public static ApiResult<Void> fail(int status, String result) {
        return new ApiResult<>(status, null, null, result);
    }

    public int getStatus() {
        return status;
    }

    public Long getTotal() {
        return total;
    }

    public T getMsg() {
        return msg;
    }

    public String getResult() {
        return result;
    }
}
