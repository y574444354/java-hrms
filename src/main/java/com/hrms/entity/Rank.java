package com.hrms.entity;

import java.time.LocalDate;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

/** 职级表 rank，与 go 版 model.Rank 对应。 */
@TableName("`rank`")
public class Rank {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String rankId;

    private String rankName;

    /** 软删除时间，与 go 版 gorm.DeletedAt 对应。 */
    private LocalDate deletedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRankId() { return rankId; }
    public void setRankId(String rankId) { this.rankId = rankId; }
    public String getRankName() { return rankName; }
    public void setRankName(String rankName) { this.rankName = rankName; }
    public LocalDate getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDate deletedAt) { this.deletedAt = deletedAt; }
}
