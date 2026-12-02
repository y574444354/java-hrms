package com.hrms.service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.hrms.common.LoginFailException;
import com.hrms.common.QueryFailException;
import com.hrms.config.HrmsProperties;
import com.hrms.config.TenantContext;
import com.hrms.dto.LoginDTO;
import com.hrms.entity.Account;
import com.hrms.mapper.AccountMapper;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

/**
 * 登录业务，与 go 版 handler.Login 逐条对应。
 *
 * <p>登录时还没有 cookie，所以由这里按请求里的 branch_id 设置租户上下文；
 * 其余场景一律由 {@link com.hrms.config.TenantFilter} 写入。
 */
@Service
public class AccountService {

    private final AccountMapper accountMapper;
    private final HrmsProperties properties;

    public AccountService(AccountMapper accountMapper, HrmsProperties properties) {
        this.accountMapper = accountMapper;
        this.properties = properties;
    }

    /** 校验账号密码，成功后写入 user_cookie。 */
    public void login(LoginDTO dto, HttpServletResponse response) {
        if (properties.getTenants().stream().noneMatch(t -> t.getId().equals(dto.getBranchId()))) {
            throw new QueryFailException("无法获取到该分公司db名称: hrms_" + dto.getBranchId());
        }
        TenantContext.set(dto.getBranchId());

        String md5 = DigestUtils.md5DigestAsHex(dto.getUserPassword().getBytes(StandardCharsets.UTF_8));
        // 软删的账号不能登录（gorm 的软删会自动过滤，这里要自己写）
        Account account = accountMapper.selectOne(new QueryWrapper<Account>()
                .eq("staff_id", dto.getStaffId())
                .eq("user_password", md5)
                .isNull("deleted_at")
                .last("limit 1"));
        if (account == null) {
            throw new LoginFailException("check fail");
        }

        String staffName = accountMapper.selectStaffName(account.getStaffId());
        if (staffName == null) {
            throw new LoginFailException("staff not found");
        }

        // user_cookie = 角色_工号_分公司ID_员工姓名(base64)，与 go 版一致
        String value = account.getUserType() + "_" + account.getStaffId() + "_" + dto.getBranchId()
                + "_" + Base64.getEncoder().encodeToString(staffName.getBytes(StandardCharsets.UTF_8));
        Cookie cookie = new Cookie("user_cookie", value);
        cookie.setPath("/");
        cookie.setMaxAge(-1);
        response.addCookie(cookie);
    }
}
