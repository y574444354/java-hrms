package com.hrms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hrms.entity.Account;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 账号数据访问。
 *
 * <p>登录只要员工姓名，单独取一列，不为它建一个残缺的 Staff 实体。
 */
public interface AccountMapper extends BaseMapper<Account> {

    /** 按工号取员工姓名；查不到返回 null。 */
    @Select("select staff_name from staff where staff_id = #{staffId} limit 1")
    String selectStaffName(@Param("staffId") String staffId);
}
