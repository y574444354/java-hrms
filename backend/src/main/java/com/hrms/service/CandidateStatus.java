package com.hrms.service;

/**
 * 候选人状态：0 面试中、1 已拒绝、2 已录取。
 *
 * <p>这是显式状态机：只有「面试中」可以被录取或拒绝，其它状态一律拒绝，
 * 避免像 go 版那样对已处理的人重复录取（会覆盖 evaluation 和时间信息）。
 */
public enum CandidateStatus {

    INTERVIEWING(0),
    REJECTED(1),
    HIRED(2);

    private final long code;

    CandidateStatus(long code) {
        this.code = code;
    }

    public long code() {
        return code;
    }

    public static CandidateStatus from(Long code) {
        if (code == null || code == 0) {
            return INTERVIEWING;
        }
        if (code == 1) {
            return REJECTED;
        }
        if (code == 2) {
            return HIRED;
        }
        throw new IllegalArgumentException("未知候选人状态: " + code);
    }

    /** 只有面试中的候选人可以做出录取/拒绝决定。 */
    public boolean canDecide() {
        return this == INTERVIEWING;
    }
}
