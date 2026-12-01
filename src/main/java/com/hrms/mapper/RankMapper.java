package com.hrms.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hrms.entity.Rank;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** 职级数据访问。limit 为 null 表示不分页。 */
public interface RankMapper extends BaseMapper<Rank> {

    @Select("<script>select id, rank_id, rank_name from `rank` "
            + "where deleted_at is null "
            + "<if test='rankId != null'> and rank_id = #{rankId} </if>"
            + "order by id"
            + "<if test='limit != null'> limit #{limit} offset #{offset} </if></script>")
    List<Rank> page(@Param("rankId") String rankId,
                    @Param("offset") Integer offset,
                    @Param("limit") Integer limit);

    @Select("<script>select count(*) from `rank` where deleted_at is null "
            + "<if test='rankId != null'> and rank_id = #{rankId} </if></script>")
    long total(@Param("rankId") String rankId);

    @Select("select count(*) from `rank` where rank_name = #{name} and deleted_at is null")
    long countByName(@Param("name") String name);
}
