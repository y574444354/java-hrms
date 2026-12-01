package com.hrms.service;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.hrms.dto.AddAuthorityDetailDTO;
import com.hrms.dto.GetAuthorityDetailDTO;
import com.hrms.dto.UpdateAuthorityDetailDTO;
import com.hrms.entity.Account;
import com.hrms.entity.AuthorityDetail;
import com.hrms.mapper.AccountMapper;
import com.hrms.mapper.AuthorityDetailMapper;

import org.springframework.stereotype.Service;

/** 权限业务，与 go 版 service/authority.go 对应。 */
@Service
public class AuthorityService {

    private final AuthorityDetailMapper detailMapper;
    private final AccountMapper accountMapper;

    public AuthorityService(AuthorityDetailMapper detailMapper, AccountMapper accountMapper) {
        this.detailMapper = detailMapper;
        this.accountMapper = accountMapper;
    }

    /** 列表结果：与 go 版一致，空列表也返回 2000。 */
    public record Page(int code, long total, List<AuthorityDetail> rows) {
    }

    public void add(AddAuthorityDetailDTO dto) {
        AuthorityDetail detail = new AuthorityDetail();
        detail.setUserType(dto.getUserType());
        detail.setModel(dto.getModel());
        detail.setName(dto.getName());
        detail.setAuthorityContent(dto.getAuthorityContent());
        detailMapper.insert(detail);
    }

    public void update(UpdateAuthorityDetailDTO dto) {
        detailMapper.update(null, new UpdateWrapper<AuthorityDetail>()
                .set("authority_content", dto.getAuthorityContent())
                .eq("id", dto.getId()));
    }

    /** 角色对某页面的动作串；没有配置时返回空串（go 版同样不报错）。 */
    public String contentOf(GetAuthorityDetailDTO dto) {
        String content = detailMapper.selectContent(dto.getUserType(), dto.getModel());
        return content == null ? "" : content;
    }

    public Page listByUserType(String userType, Integer page, Integer limit) {
        Integer offset = null;
        Integer size = null;
        if (page != null && limit != null) {
            offset = (page - 1) * limit;
            size = limit;
        }
        List<AuthorityDetail> rows = detailMapper.page(userType, offset, size);
        return new Page(2000, detailMapper.total(userType), rows);
    }

    /** 把员工设为系统管理员（user_type=sys）。 */
    public void setAdmin(String staffId) {
        changeUserType(staffId, "sys");
    }

    /** 把员工设为普通员工（user_type=normal）。 */
    public void setNormal(String staffId) {
        changeUserType(staffId, "normal");
    }

    private void changeUserType(String staffId, String userType) {
        accountMapper.update(null, new UpdateWrapper<Account>()
                .set("user_type", userType)
                .eq("staff_id", staffId));
    }
}
