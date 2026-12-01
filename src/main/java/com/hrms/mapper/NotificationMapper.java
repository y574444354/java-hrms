package com.hrms.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hrms.entity.Notification;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** 通知数据访问。limit 为 null 表示不分页；始终按 date 倒序。 */
public interface NotificationMapper extends BaseMapper<Notification> {

    @Select("<script>select id, notice_id, notice_title, notice_content, type, date "
            + "from notification where deleted_at is null "
            + "<if test='title != null'> and notice_title like concat('%', #{title}, '%') </if>"
            + "order by date desc, id desc"
            + "<if test='limit != null'> limit #{limit} offset #{offset} </if></script>")
    List<Notification> page(@Param("title") String title,
                            @Param("offset") Integer offset,
                            @Param("limit") Integer limit);

    @Select("<script>select count(*) from notification where deleted_at is null "
            + "<if test='title != null'> and notice_title like concat('%', #{title}, '%') </if></script>")
    long total(@Param("title") String title);
}
