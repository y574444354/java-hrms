package com.hrms.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hrms.entity.ExampleScore;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** 考试成绩数据访问。 */
public interface ExampleScoreMapper extends BaseMapper<ExampleScore> {

    String COLS = "id, example_id, staff_id, staff_name, name, date, content, commit, score";

    @Select("<script>select " + COLS + " from example_score where deleted_at is null "
            + "<if test='name != null'> and name = #{name} </if>"
            + "<if test='staffId != null'> and staff_id = #{staffId} </if>"
            + "order by date desc, id desc"
            + "<if test='limit != null'> limit #{limit} offset #{offset} </if></script>")
    List<ExampleScore> page(@Param("name") String name,
                            @Param("staffId") String staffId,
                            @Param("offset") Integer offset,
                            @Param("limit") Integer limit);

    @Select("<script>select count(*) from example_score where deleted_at is null "
            + "<if test='name != null'> and name = #{name} </if>"
            + "<if test='staffId != null'> and staff_id = #{staffId} </if></script>")
    long total(@Param("name") String name, @Param("staffId") String staffId);
}
