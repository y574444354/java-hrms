package com.hrms.config;

import java.util.List;

import javax.sql.DataSource;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 按工号到账号表里查角色。
 *
 * <p>角色不信任 cookie：cookie 里的角色段是前端拼菜单用的，谁都能改；
 * 真正的角色以当前分公司库的 authority 表为准。查不到就是没有这个账号。
 */
@Component
public class IdentityResolver {

    public record Identity(String role, String staffId) {
    }

    private final JdbcTemplate jdbc;

    public IdentityResolver(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    public Identity resolve(String staffId) {
        if (staffId == null || staffId.isBlank()) {
            return null;
        }
        List<String> roles = jdbc.queryForList(
                "select user_type from authority where staff_id = ? and deleted_at is null order by id limit 1",
                String.class, staffId);
        if (roles.isEmpty() || roles.get(0) == null || roles.get(0).isBlank()) {
            return null;
        }
        return new Identity(roles.get(0), staffId);
    }
}
