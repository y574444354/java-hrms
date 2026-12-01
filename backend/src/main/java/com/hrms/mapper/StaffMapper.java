package com.hrms.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hrms.entity.Staff;
import com.hrms.entity.StaffVO;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 员工数据访问。
 *
 * <p>列表查询用一条 join 取齐部门名 / 职级名 / 角色名，避免 go 版 convert2VO 的逐行查询。
 */
public interface StaffMapper extends BaseMapper<Staff> {

    /**
     * 员工列表的 join。
     *
     * <p>部门 / 职级 / 角色都先按 id 聚合成一行再 join：go 版的随机 ID 是秒级种子，
     * 历史数据里存在重复的 dep_id / rank_id（C001 库有 28 组、17 组），直接 join 会把
     * 员工行乘开（195 行变成 214 行）。聚合后一行员工只会匹配一行，语义仍是「按 id 取名」。
     */
    String JOIN_SQL = " from staff s "
            + "left join (select dep_id, min(dep_name) as dep_name from department "
            + "where deleted_at is null group by dep_id) d on d.dep_id = s.dep_id "
            + "left join (select rank_id, min(rank_name) as rank_name from `rank` "
            + "where deleted_at is null group by rank_id) r on r.rank_id = s.rank_id "
            + "left join (select staff_id, min(user_type) as user_type from authority "
            + "where deleted_at is null group by staff_id) a on a.staff_id = s.staff_id "
            + "where s.deleted_at is null ";

    String WHERE_SQL = "<if test='staffId != null'> and s.staff_id = #{staffId} </if>"
            + "<if test='excludeReserved'> and s.staff_id not in ('root','admin') </if>"
            + "<if test='name != null'> and s.staff_name like concat('%', #{name}, '%') </if>"
            + "<if test='depName != null'> and d.dep_name like concat('%', #{depName}, '%') </if>";

    /** 员工列表（带部门/职级/角色名）。limit 为 null 表示不分页。 */
    @Select("<script>select s.id, s.staff_id, s.staff_name, s.leader_staff_id, s.leader_name, "
            + "s.birthday, s.identity_num, s.sex, s.nation, s.school, s.major, s.edu_level, "
            + "s.base_salary, s.card_num, s.rank_id, s.dep_id, s.email, s.phone, s.entry_date, "
            + "d.dep_name as dep_name, r.rank_name as rank_name, "
            + "case a.user_type when 'supersys' then '超级管理员' when 'sys' then '系统管理员' "
            + "when 'normal' then '普通员工' else '未知' end as user_type_name "
            + JOIN_SQL + WHERE_SQL
            + " order by s.id"
            + "<if test='limit != null'> limit #{limit} offset #{offset} </if></script>")
    List<StaffVO> selectVOs(@Param("staffId") String staffId,
                            @Param("excludeReserved") boolean excludeReserved,
                            @Param("name") String name,
                            @Param("depName") String depName,
                            @Param("offset") Integer offset,
                            @Param("limit") Integer limit);

    /** 与 selectVOs 同条件的总数。 */
    @Select("<script>select count(*)" + JOIN_SQL + WHERE_SQL + "</script>")
    long countVOs(@Param("staffId") String staffId,
                  @Param("excludeReserved") boolean excludeReserved,
                  @Param("name") String name,
                  @Param("depName") String depName);

    /** 导入时职位/部门填的是名称，这里换成 ID。 */
    @Select("select rank_id from `rank` where rank_name = #{name} and deleted_at is null limit 1")
    String selectRankIdByName(@Param("name") String name);

    @Select("select dep_id from department where dep_name = #{name} and deleted_at is null limit 1")
    String selectDepIdByName(@Param("name") String name);

    /** 站内消息要按人发，取所有在职员工工号（与 go 版一致，包含 admin）。 */
    @Select("select staff_id from staff where deleted_at is null")
    java.util.List<String> selectStaffIds();

    /** 紧急通知要逐个员工发短信，这里只取手机号。 */
    @Select("select phone from staff where deleted_at is null and phone is not null")
    java.util.List<Long> selectPhones();

    /** 按工号取姓名，用于领导姓名回填；查不到返回 null。 */
    @Select("select staff_name from staff where staff_id = #{staffId} and deleted_at is null limit 1")
    String selectNameById(@Param("staffId") String staffId);
}
