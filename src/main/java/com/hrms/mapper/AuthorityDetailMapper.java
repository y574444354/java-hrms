package com.hrms.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hrms.entity.AuthorityDetail;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** 权限明细数据访问。limit 为 null 表示不分页。 */
public interface AuthorityDetailMapper extends BaseMapper<AuthorityDetail> {

    @Select("<script>select id, user_type, model, name, authority_content from authority_detail "
            + "where user_type = #{userType} order by id"
            + "<if test='limit != null'> limit #{limit} offset #{offset} </if></script>")
    List<AuthorityDetail> page(@Param("userType") String userType,
                               @Param("offset") Integer offset,
                               @Param("limit") Integer limit);

    @Select("select count(*) from authority_detail where user_type = #{userType}")
    long total(@Param("userType") String userType);

    /** 角色对该页面拥有的动作串；查不到返回 null。 */
    @Select("select authority_content from authority_detail "
            + "where user_type = #{userType} and model = #{model} order by id limit 1")
    String selectContent(@Param("userType") String userType, @Param("model") String model);
}
