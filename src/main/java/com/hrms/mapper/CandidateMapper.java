package com.hrms.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hrms.entity.Candidate;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** 候选人数据访问。 */
public interface CandidateMapper extends BaseMapper<Candidate> {

    String COLS = "id, candidate_id, staff_id, name, job_name, edu_level, major, experience, describe, email, evaluation, status";

    @Select("<script>select " + COLS + " from candidate where deleted_at is null "
            + "<if test='name != null'> and name like concat('%', #{name}, '%') </if>"
            + "<if test='staffId != null'> and staff_id = #{staffId} </if>"
            + "order by id"
            + "<if test='limit != null'> limit #{limit} offset #{offset} </if></script>")
    List<Candidate> page(@Param("name") String name,
                         @Param("staffId") String staffId,
                         @Param("offset") Integer offset,
                         @Param("limit") Integer limit);

    @Select("<script>select count(*) from candidate where deleted_at is null "
            + "<if test='name != null'> and name like concat('%', #{name}, '%') </if>"
            + "<if test='staffId != null'> and staff_id = #{staffId} </if></script>")
    long total(@Param("name") String name, @Param("staffId") String staffId);
}
