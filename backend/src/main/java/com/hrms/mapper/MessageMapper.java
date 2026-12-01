package com.hrms.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hrms.entity.Message;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** 站内消息数据访问。 */
public interface MessageMapper extends BaseMapper<Message> {

    String COLS = "id, staff_id, title, content, type, is_read, created_at";

    @Select("<script>select " + COLS + " from message where staff_id = #{staffId} "
            + "<if test='unreadOnly'> and is_read = 0 </if>"
            + "order by id desc"
            + "<if test='limit != null'> limit #{limit} offset #{offset} </if></script>")
    List<Message> page(@Param("staffId") String staffId,
                       @Param("unreadOnly") boolean unreadOnly,
                       @Param("offset") Integer offset,
                       @Param("limit") Integer limit);

    @Select("<script>select count(*) from message where staff_id = #{staffId} "
            + "<if test='unreadOnly'> and is_read = 0 </if></script>")
    long total(@Param("staffId") String staffId, @Param("unreadOnly") boolean unreadOnly);
}
