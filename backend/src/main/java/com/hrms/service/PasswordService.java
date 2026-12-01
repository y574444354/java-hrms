package com.hrms.service;

import java.nio.charset.StandardCharsets;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.hrms.common.PageQuery;
import com.hrms.common.PageResult;
import com.hrms.dto.PasswordEditDTO;
import com.hrms.dto.PasswordRow;
import com.hrms.entity.Account;
import com.hrms.mapper.AccountMapper;
import com.hrms.mapper.PasswordMapper;

import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

/** 密码管理，与 go 版 handler/password.go 对应。 */
@Service
public class PasswordService {

    private final PasswordMapper passwordMapper;
    private final AccountMapper accountMapper;

    public PasswordService(PasswordMapper passwordMapper, AccountMapper accountMapper) {
        this.passwordMapper = passwordMapper;
        this.accountMapper = accountMapper;
    }

    public PageResult<PasswordRow> query(String staffId, Integer page, Integer limit) {
        String filter = PageQuery.keyword(staffId);
        List<PasswordRow> rows = passwordMapper.page(filter, PageQuery.offset(page, limit), PageQuery.limit(page, limit));
        return PageResult.emptyAs2000(rows, passwordMapper.total(filter));
    }

    /** 重置密码：入库前做 MD5，与登录校验保持一致。 */
    public void reset(PasswordEditDTO dto) {
        String md5 = DigestUtils.md5DigestAsHex(dto.getPassword().getBytes(StandardCharsets.UTF_8));
        accountMapper.update(null, new UpdateWrapper<Account>()
                .set("user_password", md5)
                .eq("staff_id", dto.getStaffId()));
    }
}
