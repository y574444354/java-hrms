package com.hrms.auth;

import java.util.EnumMap;
import java.util.List;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import static com.hrms.auth.Action.CREATE;
import static com.hrms.auth.Action.DELETE;
import static com.hrms.auth.Action.IMPORT;
import static com.hrms.auth.Action.PAY;
import static com.hrms.auth.Action.QUERY;
import static com.hrms.auth.Action.UPDATE;

/**
 * 角色 → 资源 → 动作 的静态矩阵。
 *
 * <p>比 go 版更严：go 只用 authority_detail 渲染菜单，接口本身不校验；这里按菜单能点到的功能放行，
 * 其余一律拒绝。normal 的「修改 / 删除」只对自己的记录生效，那一层在 {@link AccessGuard} 里。
 *
 * <p>改矩阵要同时改前端 src/composables/usePermission.ts，两边是一份约定的两个副本。
 */
public final class PermissionMatrix {

    private static final String SUPER = "supersys";
    private static final String SYS = "sys";
    private static final String NORMAL = "normal";

    private static final Map<String, Map<Model, Set<Action>>> RULES = new java.util.HashMap<>();

    static {
        // 超级管理员：全部
        Map<Model, Set<Action>> all = new EnumMap<>(Model.class);
        for (Model model : Model.values()) {
            all.put(model, EnumSet.allOf(Action.class));
        }
        RULES.put(SUPER, all);

        // 系统管理员：业务模块全功能；组织架构和账号体系只读；没有角色权限和密码列表
        grant(SYS, Model.STAFF, CREATE, UPDATE, DELETE, QUERY, IMPORT);
        grant(SYS, Model.NOTIFICATION, CREATE, UPDATE, DELETE, QUERY);
        grant(SYS, Model.ATTENDANCE, CREATE, UPDATE, DELETE, QUERY);
        grant(SYS, Model.ATTENDANCE_APPROVE, UPDATE, QUERY);
        grant(SYS, Model.SALARY, CREATE, UPDATE, DELETE, QUERY);
        grant(SYS, Model.SALARY_RECORD, QUERY, PAY);
        grant(SYS, Model.RECRUITMENT, CREATE, UPDATE, DELETE, QUERY);
        grant(SYS, Model.CANDIDATE, CREATE, UPDATE, DELETE, QUERY);
        grant(SYS, Model.EXAMPLE, CREATE, UPDATE, DELETE, QUERY);
        grant(SYS, Model.EXAMPLE_SCORE, CREATE, QUERY);
        grant(SYS, Model.EXAMPLE_SCORE_ALL, QUERY);
        grant(SYS, Model.DEPARTMENT, QUERY);
        grant(SYS, Model.RANK, QUERY);
        grant(SYS, Model.MESSAGE, QUERY, UPDATE);
        grant(SYS, Model.PASSWORD, UPDATE);

        // 普通员工：只能看，加上报自己的考勤、参加考试、改自己的资料和密码
        grant(NORMAL, Model.STAFF, QUERY, UPDATE);
        grant(NORMAL, Model.NOTIFICATION, QUERY);
        grant(NORMAL, Model.ATTENDANCE, CREATE, UPDATE, DELETE, QUERY);
        grant(NORMAL, Model.ATTENDANCE_APPROVE, QUERY);
        grant(NORMAL, Model.SALARY, QUERY);
        grant(NORMAL, Model.SALARY_RECORD, QUERY);
        grant(NORMAL, Model.RECRUITMENT, QUERY);
        grant(NORMAL, Model.CANDIDATE, QUERY);
        grant(NORMAL, Model.EXAMPLE, QUERY);
        grant(NORMAL, Model.EXAMPLE_SCORE, CREATE, QUERY);
        grant(NORMAL, Model.DEPARTMENT, QUERY);
        grant(NORMAL, Model.RANK, QUERY);
        grant(NORMAL, Model.MESSAGE, QUERY, UPDATE);
        grant(NORMAL, Model.PASSWORD, UPDATE);
    }

    private PermissionMatrix() {
    }

    private static void grant(String role, Model model, Action... actions) {
        RULES.computeIfAbsent(role, key -> new EnumMap<>(Model.class)).put(model, EnumSet.copyOf(List.of(actions)));
    }

    /** 认不出的角色一律没有权限。 */
    public static boolean allows(String role, Model model, Action action) {
        Map<Model, Set<Action>> byModel = RULES.get(role);
        if (byModel == null) {
            return false;
        }
        Set<Action> actions = byModel.get(model);
        return actions != null && actions.contains(action);
    }
}
