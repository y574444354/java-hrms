package com.hrms.mapper;

import java.util.List;

import com.hrms.dto.PasswordRow;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** 账号 + 员工姓名的联表查询。不做增删，密码走 AccountMapper。 */
public interface PasswordMapper {

    String COLS = "a.id, a.staff_id, s.staff_name, a.user_password as password";

    @Select("<script>select " + COLS + " from authority a "
            + "left join staff s on s.staff_id = a.staff_id and s.deleted_at is null "
            + "where a.staff_id not in ('root','admin') and a.deleted_at is null "
            + "<if test='staffId != null'> and a.staff_id = #{staffId} </if>"
            + "order by a.id"
            + "<if test='limit != null'> limit #{limit} offset #{offset} </if></script>")
    List<PasswordRow> page(@Param("staffId") String staffId,
                           @Param("offset") Integer offset,
                           @Param("limit") Integer limit);

    @Select("<script>select count(*) from authority a "
            + "where a.staff_id not in ('root','admin') and a.deleted_at is null "
            + "<if test='staffId != null'> and a.staff_id = #{staffId} </if></script>")
    long total(@Param("staffId") String staffId);
}
