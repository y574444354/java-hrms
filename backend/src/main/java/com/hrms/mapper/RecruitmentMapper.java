package com.hrms.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hrms.entity.Recruitment;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** 招聘数据访问。limit 为 null 表示不分页。 */
public interface RecruitmentMapper extends BaseMapper<Recruitment> {

    String COLS = "id, recruitment_id, job_name, job_type, base_location, base_salary, edu_level, experience, describe, email";

    @Select("<script>select " + COLS + " from recruitment where deleted_at is null "
            + "<if test='jobName != null'> and job_name like concat('%', #{jobName}, '%') </if>"
            + "order by id"
            + "<if test='limit != null'> limit #{limit} offset #{offset} </if></script>")
    List<Recruitment> page(@Param("jobName") String jobName,
                           @Param("offset") Integer offset,
                           @Param("limit") Integer limit);

    @Select("<script>select count(*) from recruitment where deleted_at is null "
            + "<if test='jobName != null'> and job_name like concat('%', #{jobName}, '%') </if></script>")
    long total(@Param("jobName") String jobName);
}
