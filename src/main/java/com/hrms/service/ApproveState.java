package com.hrms.service;

/**
 * 考勤审批状态：0 待审批、1 已通过、2 已拒绝。
 *
 * <p>这是显式状态机：只允许从 PENDING 出发的转换，非法转换直接拒绝。
 */
public enum ApproveState {

    PENDING(0),
    APPROVED(1),
    REJECTED(2);

    private final long code;

    ApproveState(long code) {
        this.code = code;
    }

    public long code() {
        return code;
    }

    public static ApproveState from(Long code) {
        if (code == null || code == 0) {
            return PENDING;
        }
        if (code == 1) {
            return APPROVED;
        }
        if (code == 2) {
            return REJECTED;
        }
        throw new IllegalArgumentException("未知审批状态: " + code);
    }

    /** 只有待审批的记录可以再被审批或拒绝。 */
    public boolean canDecide() {
        return this == PENDING;
    }
}
