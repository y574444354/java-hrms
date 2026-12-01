package com.hrms.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hrms.entity.Example;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** 考试数据访问。limit 列名是 SQL 保留字，必须加反引号。 */
public interface ExampleMapper extends BaseMapper<Example> {

    String COLS = "id, example_id, name, describe, date, `limit`, content";

    @Select("<script>select " + COLS + " from example where deleted_at is null "
            + "<if test='name != null'> and name like concat('%', #{name}, '%') </if>"
            + "order by id"
            + "<if test='limit != null'> limit #{limit} offset #{offset} </if></script>")
    List<Example> page(@Param("name") String name,
                       @Param("offset") Integer offset,
                       @Param("limit") Integer limit);

    @Select("<script>select count(*) from example where deleted_at is null "
            + "<if test='name != null'> and name like concat('%', #{name}, '%') </if></script>")
    long total(@Param("name") String name);
}
