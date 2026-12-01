package com.hrms.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hrms.entity.Department;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** 部门数据访问。limit 为 null 表示不分页。 */
public interface DepartmentMapper extends BaseMapper<Department> {

    @Select("<script>select id, dep_id, dep_describe, dep_name from department "
            + "where deleted_at is null "
            + "<if test='depId != null'> and dep_id = #{depId} </if>"
            + "order by id"
            + "<if test='limit != null'> limit #{limit} offset #{offset} </if></script>")
    List<Department> page(@Param("depId") String depId,
                          @Param("offset") Integer offset,
                          @Param("limit") Integer limit);

    @Select("<script>select count(*) from department where deleted_at is null "
            + "<if test='depId != null'> and dep_id = #{depId} </if></script>")
    long total(@Param("depId") String depId);

    @Select("select count(*) from department where dep_name = #{name} and deleted_at is null")
    long countByName(@Param("name") String name);
}
