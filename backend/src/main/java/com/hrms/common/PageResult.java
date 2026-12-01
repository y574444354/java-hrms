package com.hrms.common;

import java.util.List;

/**
 * 分页结果。
 *
 * <p>go 版对「空列表」的处理不统一：staff / department / rank 返回 2001，
 * 其它模块返回 2000。把这条差异收在两个工厂方法里，Service 不再各写一遍。
 */
public record PageResult<T>(int code, long total, List<T> rows) {

    /** 空列表返回 2001（员工 / 部门 / 职级）。 */
    public static <T> PageResult<T> emptyAs2001(List<T> rows, long total) {
        return new PageResult<>(rows.isEmpty() ? 2001 : 2000, total, rows);
    }

    /** 空列表仍返回 2000（通知 / 招聘 / 候选人 / 薪资 / 考勤 / 考试 / 权限）。 */
    public static <T> PageResult<T> emptyAs2000(List<T> rows, long total) {
        return new PageResult<>(2000, total, rows);
    }
}
