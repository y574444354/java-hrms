package com.hrms.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hrms.entity.SalaryRecord;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** 薪资发放记录数据访问。 */
public interface SalaryRecordMapper extends BaseMapper<SalaryRecord> {

    String COLS = "id, salary_record_id, staff_id, staff_name, base, subsidy, bonus, commission, other, "
            + "pension_insurance, unemployment_insurance, medical_insurance, housing_fund, tax, overtime, "
            + "total, is_pay, salary_date";

    @Select("<script>select " + COLS + " from salary_record where deleted_at is null "
            + "<if test='staffId != null'> and staff_id = #{staffId} </if>"
            + "<if test='paidOnly'> and is_pay = 2 </if>"
            + "order by salary_date desc, id desc"
            + "<if test='limit != null'> limit #{limit} offset #{offset} </if></script>")
    List<SalaryRecord> page(@Param("staffId") String staffId,
                            @Param("paidOnly") boolean paidOnly,
                            @Param("offset") Integer offset,
                            @Param("limit") Integer limit);

    @Select("<script>select count(*) from salary_record where deleted_at is null "
            + "<if test='staffId != null'> and staff_id = #{staffId} </if>"
            + "<if test='paidOnly'> and is_pay = 2 </if></script>")
    long total(@Param("staffId") String staffId, @Param("paidOnly") boolean paidOnly);

    @Select("select count(*) from salary_record where staff_id = #{staffId} and salary_date = #{date} and is_pay = 2")
    long countPaid(@Param("staffId") String staffId, @Param("date") String date);

    @Select("select count(*) from salary_record where id = #{id} and is_pay = 2")
    long countPaidById(@Param("id") Long id);
}
