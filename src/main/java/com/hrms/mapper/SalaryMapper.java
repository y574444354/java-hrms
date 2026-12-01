package com.hrms.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hrms.entity.Salary;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** 薪资套账数据访问。 */
public interface SalaryMapper extends BaseMapper<Salary> {

    String COLS = "id, salary_id, staff_id, staff_name, base, subsidy, bonus, commission, other, fund";

    @Select("<script>select " + COLS + " from salary where deleted_at is null "
            + "<if test='staffId != null'> and staff_id = #{staffId} </if>"
            + "order by id"
            + "<if test='limit != null'> limit #{limit} offset #{offset} </if></script>")
    List<Salary> page(@Param("staffId") String staffId,
                      @Param("offset") Integer offset,
                      @Param("limit") Integer limit);

    @Select("<script>select count(*) from salary where deleted_at is null "
            + "<if test='staffId != null'> and staff_id = #{staffId} </if></script>")
    long total(@Param("staffId") String staffId);
}
