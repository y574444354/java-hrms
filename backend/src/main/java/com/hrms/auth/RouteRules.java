package com.hrms.auth;

import java.util.List;

import org.springframework.http.HttpMethod;
import org.springframework.util.AntPathMatcher;

/**
 * 接口 → （资源，动作） 的登记表。先登记先匹配。
 *
 * <p>没登记的接口一律拒绝（见 {@link AuthorizationInterceptor}），新增接口必须来这里登记，
 * 不然默认没人能调。
 */
public final class RouteRules {

    private static final AntPathMatcher MATCHER = new AntPathMatcher();

    private static final HttpMethod GET = HttpMethod.GET;
    private static final HttpMethod POST = HttpMethod.POST;
    private static final HttpMethod DELETE = HttpMethod.DELETE;

    public static final List<RouteRule> ALL = List.of(
            // 员工
            rule(POST, "/staff/excel_export", Model.STAFF, Action.IMPORT),
            rule(POST, "/staff/create", Model.STAFF, Action.CREATE),
            rule(POST, "/staff/edit", Model.STAFF, Action.UPDATE),
            rule(DELETE, "/staff/del/*", Model.STAFF, Action.DELETE),
            rule(GET, "/staff/**", Model.STAFF, Action.QUERY),

            // 部门 / 职级
            rule(POST, "/depart/create", Model.DEPARTMENT, Action.CREATE),
            rule(POST, "/depart/edit", Model.DEPARTMENT, Action.UPDATE),
            rule(DELETE, "/depart/del/*", Model.DEPARTMENT, Action.DELETE),
            rule(GET, "/depart/**", Model.DEPARTMENT, Action.QUERY),
            rule(POST, "/rank/create", Model.RANK, Action.CREATE),
            rule(POST, "/rank/edit", Model.RANK, Action.UPDATE),
            rule(DELETE, "/rank/del/*", Model.RANK, Action.DELETE),
            rule(GET, "/rank/**", Model.RANK, Action.QUERY),

            // 通知
            rule(POST, "/notification/create", Model.NOTIFICATION, Action.CREATE),
            rule(POST, "/notification/edit", Model.NOTIFICATION, Action.UPDATE),
            rule(DELETE, "/notification/delete/*", Model.NOTIFICATION, Action.DELETE),
            rule(GET, "/notification/**", Model.NOTIFICATION, Action.QUERY),

            // 考勤：审批单独算一类资源
            rule(POST, "/attendance_record/create", Model.ATTENDANCE, Action.CREATE),
            rule(POST, "/attendance_record/edit", Model.ATTENDANCE, Action.UPDATE),
            rule(DELETE, "/attendance_record/delete/*", Model.ATTENDANCE, Action.DELETE),
            rule(GET, "/attendance_record/approve/query/*", Model.ATTENDANCE_APPROVE, Action.QUERY),
            rule(GET, "/attendance_record/approve_accept/*", Model.ATTENDANCE_APPROVE, Action.UPDATE),
            rule(GET, "/attendance_record/approve_reject/*", Model.ATTENDANCE_APPROVE, Action.UPDATE),
            rule(GET, "/attendance_record/**", Model.ATTENDANCE, Action.QUERY),

            // 薪酬
            rule(POST, "/salary/create", Model.SALARY, Action.CREATE),
            rule(POST, "/salary/edit", Model.SALARY, Action.UPDATE),
            rule(DELETE, "/salary/delete/*", Model.SALARY, Action.DELETE),
            rule(GET, "/salary/**", Model.SALARY, Action.QUERY),
            rule(GET, "/salary_record/pay_salary_record_by_id/*", Model.SALARY_RECORD, Action.PAY),
            rule(GET, "/salary_record/**", Model.SALARY_RECORD, Action.QUERY),

            // 招聘 / 候选人
            rule(POST, "/recruitment/create", Model.RECRUITMENT, Action.CREATE),
            rule(POST, "/recruitment/edit", Model.RECRUITMENT, Action.UPDATE),
            rule(DELETE, "/recruitment/delete/*", Model.RECRUITMENT, Action.DELETE),
            rule(GET, "/recruitment/**", Model.RECRUITMENT, Action.QUERY),
            rule(POST, "/candidate/create", Model.CANDIDATE, Action.CREATE),
            rule(POST, "/candidate/edit", Model.CANDIDATE, Action.UPDATE),
            rule(DELETE, "/candidate/delete/*", Model.CANDIDATE, Action.DELETE),
            rule(GET, "/candidate/accept/*", Model.CANDIDATE, Action.UPDATE),
            rule(GET, "/candidate/reject/*", Model.CANDIDATE, Action.UPDATE),
            rule(GET, "/candidate/**", Model.CANDIDATE, Action.QUERY),

            // 考试：上传题库是管理动作；按姓名查成绩是看所有人的成绩
            rule(POST, "/example/parse_example_content", Model.EXAMPLE, Action.CREATE),
            rule(POST, "/example/create", Model.EXAMPLE, Action.CREATE),
            rule(POST, "/example/edit", Model.EXAMPLE, Action.UPDATE),
            rule(DELETE, "/example/delete/*", Model.EXAMPLE, Action.DELETE),
            rule(GET, "/example/**", Model.EXAMPLE, Action.QUERY),
            rule(POST, "/example_score/create", Model.EXAMPLE_SCORE, Action.CREATE),
            rule(GET, "/example_score/query_by_name/*", Model.EXAMPLE_SCORE_ALL, Action.QUERY),
            rule(GET, "/example_score/query_by_staff_id/*", Model.EXAMPLE_SCORE, Action.QUERY),

            // 密码：列表只有 supersys；修改任何角色都能调，但只能改自己的（AccessGuard 再卡）
            rule(POST, "/password/edit", Model.PASSWORD, Action.UPDATE),
            rule(GET, "/password/**", Model.PASSWORD, Action.QUERY),

            // 角色权限
            rule(POST, "/authority/set_admin/*", Model.AUTHORITY, Action.UPDATE),
            rule(POST, "/authority/set_normal/*", Model.AUTHORITY, Action.UPDATE),
            rule(POST, "/authority/create", Model.AUTHORITY, Action.UPDATE),
            rule(POST, "/authority/edit", Model.AUTHORITY, Action.UPDATE),
            rule(POST, "/authority/query_by_user_type_and_model", Model.AUTHORITY, Action.QUERY),
            rule(GET, "/authority/**", Model.AUTHORITY, Action.QUERY),

            // 站内消息：只能看 / 标记自己的
            rule(POST, "/message/read/*", Model.MESSAGE, Action.UPDATE),
            rule(POST, "/message/read_all/*", Model.MESSAGE, Action.UPDATE),
            rule(GET, "/message/**", Model.MESSAGE, Action.QUERY));

    private RouteRules() {
    }

    private static RouteRule rule(HttpMethod method, String pattern, Model model, Action action) {
        return new RouteRule(method, pattern, model, action);
    }

    /** 找第一条匹配的规则；没有就是未登记。 */
    public static RouteRule find(HttpMethod method, String path) {
        for (RouteRule rule : ALL) {
            if (rule.method().equals(method) && MATCHER.match(rule.pattern(), path)) {
                return rule;
            }
        }
        return null;
    }
}
