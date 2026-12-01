package com.hrms.service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hrms.common.BizException;
import com.hrms.common.PageQuery;
import com.hrms.common.PageResult;
import com.hrms.dto.ExampleItem;
import com.hrms.dto.ExampleScoreCreateDTO;
import com.hrms.entity.Example;
import com.hrms.entity.ExampleScore;
import com.hrms.mapper.ExampleMapper;
import com.hrms.mapper.ExampleScoreMapper;

import org.springframework.stereotype.Service;

/** 考试作答与判分，与 go 版 service/example.go 的 RenderExample / CreateExampleScore / getScore 对应。 */
@Service
public class ExamService {

    private final ExampleMapper exampleMapper;
    private final ExampleScoreMapper scoreMapper;
    private final ObjectMapper json;

    public ExamService(ExampleMapper exampleMapper, ExampleScoreMapper scoreMapper, ObjectMapper json) {
        this.exampleMapper = exampleMapper;
        this.scoreMapper = scoreMapper;
        this.json = json;
    }

    /** 作答页需要的数据：试卷 + 题目列表。 */
    public Map<String, Object> render(Long id) {
        Example example = exampleMapper.selectById(id);
        if (example == null || example.getDeletedAt() != null) {
            throw new BizException("考试不存在: " + id);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("example", example);
        result.put("items", parseItems(example.getContent()));
        return result;
    }

    /** 判分并落库，返回得分（0-100 的整数，与 go 版一致向下取整）。 */
    public long submit(ExampleScoreCreateDTO dto) {
        List<ExampleItem> items = parseItems(dto.getContent());
        long score = scoreOf(items, dto.getCommit());

        ExampleScore row = new ExampleScore();
        row.setExampleId(dto.getExampleId());
        row.setStaffId(dto.getStaffId());
        row.setStaffName(dto.getStaffName());
        row.setName(dto.getName());
        row.setDate(dto.getDate() == null || dto.getDate().isBlank()
                ? LocalDate.now().toString() : dto.getDate());
        row.setContent(dto.getContent());
        row.setCommit(dto.getCommit());
        row.setScore(score);
        scoreMapper.insert(row);
        return score;
    }

    public PageResult<ExampleScore> historyByName(String name, Integer page, Integer limit) {
        List<ExampleScore> rows = scoreMapper.page(name, null, PageQuery.offset(page, limit), PageQuery.limit(page, limit));
        return PageResult.emptyAs2000(rows, scoreMapper.total(name, null));
    }

    public PageResult<ExampleScore> historyByStaff(String staffId, Integer page, Integer limit) {
        List<ExampleScore> rows = scoreMapper.page(null, staffId, PageQuery.offset(page, limit), PageQuery.limit(page, limit));
        return PageResult.emptyAs2000(rows, scoreMapper.total(null, staffId));
    }

    private List<ExampleItem> parseItems(String content) {
        if (content == null || content.isBlank()) {
            return List.of();
        }
        try {
            return json.readValue(content, new TypeReference<List<ExampleItem>>() { });
        } catch (Exception e) {
            throw new BizException("试卷内容不是合法的题目 JSON");
        }
    }

    private long scoreOf(List<ExampleItem> items, String commit) {
        if (items.isEmpty()) {
            return 0;
        }
        Map<String, String> answers;
        try {
            answers = json.readValue(commit, new TypeReference<Map<String, String>>() { });
        } catch (Exception e) {
            throw new BizException("作答内容不是合法的 JSON");
        }
        int right = 0;
        for (ExampleItem item : items) {
            String given = answers.get(String.valueOf(item.getNum()));
            if (given != null && given.equals(item.getAns())) {
                right++;
            }
        }
        return (long) (((double) right / items.size()) * 100);
    }
}
