package com.hrms.service;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.hrms.common.DuplicateException;
import com.hrms.dto.RankCreateDTO;
import com.hrms.dto.RankEditDTO;
import com.hrms.entity.Rank;
import com.hrms.mapper.RankMapper;

import org.springframework.stereotype.Service;

/** 职级业务，与 go 版 handler/rank.go 对应。 */
@Service
public class RankService {

    private final RankMapper rankMapper;

    public RankService(RankMapper rankMapper) {
        this.rankMapper = rankMapper;
    }

    /** 列表结果：空结果按 go 版约定给 2001。 */
    public record Page(int code, long total, List<Rank> rows) {
    }

    public Rank create(RankCreateDTO dto) {
        if (rankMapper.countByName(dto.getRankName()) > 0) {
            throw new DuplicateException("职级名称已存在");
        }
        Rank rank = new Rank();
        rank.setRankId(randomId("rank"));
        rank.setRankName(dto.getRankName());
        rankMapper.insert(rank);
        return rank;
    }

    public void edit(RankEditDTO dto) {
        rankMapper.update(null, new UpdateWrapper<Rank>()
                .set("rank_name", dto.getRankName())
                .eq("rank_id", dto.getRankId()));
    }

    /**
     * 删除职级，与 go 版一致：参数含中文或不是标准 ID 时按名称删，否则按 ID 删。
     *
     * <p>这是为了兼容前端可能把名称当 ID 传过来的旧行为。
     */
    public void delete(String param) {
        UpdateWrapper<Rank> wrapper = new UpdateWrapper<Rank>().set("deleted_at", LocalDate.now());
        if (containsChinese(param) || !isStandardRankId(param)) {
            wrapper.eq("rank_name", param);
        } else {
            wrapper.eq("rank_id", param);
        }
        rankMapper.update(null, wrapper);
    }

    /** /rank/query 与 /rank/query/{rank_id}：all 走列表，其它按 ID 精确查。 */
    public Page query(String rankId, Integer page, Integer limit) {
        if ("all".equals(rankId)) {
            Integer offset = null;
            Integer size = null;
            if (page != null && limit != null) {
                offset = (page - 1) * limit;
                size = limit;
            }
            List<Rank> rows = rankMapper.page(null, offset, size);
            return new Page(rows.isEmpty() ? 2001 : 2000, rankMapper.total(null), rows);
        }
        List<Rank> rows = rankMapper.page(rankId == null ? "" : rankId, null, null);
        return new Page(rows.isEmpty() ? 2001 : 2000, rows.size(), rows);
    }

    private boolean containsChinese(String str) {
        return str != null && str.chars().anyMatch(c -> c >= 0x4e00 && c <= 0x9fff);
    }

    /** 标准 ID 只有两种：R + 数字，或 rank_ + 数字。 */
    private boolean isStandardRankId(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        if (str.charAt(0) == 'R') {
            return str.substring(1).chars().allMatch(c -> c >= '0' && c <= '9');
        }
        if (str.startsWith("rank_")) {
            return str.substring(5).chars().allMatch(c -> c >= '0' && c <= '9');
        }
        return false;
    }

    private String randomId(String prefix) {
        return prefix + "_" + ThreadLocalRandom.current().nextInt(1, Integer.MAX_VALUE);
    }
}
