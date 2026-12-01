package com.hrms.service;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.hrms.dto.ExampleCreateDTO;
import com.hrms.dto.ExampleEditDTO;
import com.hrms.entity.Example;
import com.hrms.mapper.ExampleMapper;

import org.springframework.stereotype.Service;

/** 考试业务（增删改查部分），与 go 版 service/example.go 对应。出题解析与评分未移植。 */
@Service
public class ExampleService {

    private final ExampleMapper exampleMapper;

    public ExampleService(ExampleMapper exampleMapper) {
        this.exampleMapper = exampleMapper;
    }

    public record Page(int code, long total, List<Example> rows) {
    }

    public void create(ExampleCreateDTO dto) {
        Example e = new Example();
        e.setExampleId("example_" + ThreadLocalRandom.current().nextInt(1, Integer.MAX_VALUE));
        e.setName(dto.getName());
        e.setDate(dto.getDate());
        e.setDescribe(dto.getDescribe());
        e.setLimit(dto.getLimit());
        e.setContent(dto.getContent());
        exampleMapper.insert(e);
    }

    public void edit(ExampleEditDTO dto) {
        exampleMapper.update(null, new UpdateWrapper<Example>()
                .set("name", dto.getName())
                .set("date", dto.getDate())
                .set("describe", dto.getDescribe())
                .set("`limit`", dto.getLimit())
                .eq("id", dto.getId()));
    }

    public void delete(String exampleId) {
        exampleMapper.update(null, new UpdateWrapper<Example>()
                .set("deleted_at", LocalDate.now())
                .eq("example_id", exampleId));
    }

    public Page query(String name, Integer page, Integer limit) {
        String filter = ("all".equals(name) || name == null || name.isBlank()) ? null : name;
        Integer offset = null;
        Integer size = null;
        if (page != null && limit != null) {
            offset = (page - 1) * limit;
            size = limit;
        }
        List<Example> rows = exampleMapper.page(filter, offset, size);
        return new Page(2000, exampleMapper.total(filter), rows);
    }
}
