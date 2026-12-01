package com.hrms.service;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.hrms.common.DuplicateException;
import com.hrms.dto.DepartmentCreateDTO;
import com.hrms.dto.DepartmentEditDTO;
import com.hrms.entity.Department;
import com.hrms.mapper.DepartmentMapper;

import org.springframework.stereotype.Service;

/** 部门业务，与 go 版 handler/department.go 对应。 */
@Service
public class DepartmentService {

    private final DepartmentMapper departmentMapper;

    public DepartmentService(DepartmentMapper departmentMapper) {
        this.departmentMapper = departmentMapper;
    }

    /** 列表结果：空结果按 go 版约定给 2001。 */
    public record Page(int code, long total, List<Department> rows) {
    }

    public Department create(DepartmentCreateDTO dto) {
        if (departmentMapper.countByName(dto.getDepName()) > 0) {
            throw new DuplicateException("部门名称已存在");
        }
        Department department = new Department();
        department.setDepId(randomId("dep"));
        department.setDepDescribe(dto.getDepDescribe());
        department.setDepName(dto.getDepName());
        departmentMapper.insert(department);
        return department;
    }

    public void edit(DepartmentEditDTO dto) {
        departmentMapper.update(null, new UpdateWrapper<Department>()
                .set("dep_describe", dto.getDepDescribe())
                .set("dep_name", dto.getDepName())
                .eq("dep_id", dto.getDepId()));
    }

    public void delete(String depId) {
        departmentMapper.update(null, new UpdateWrapper<Department>()
                .set("deleted_at", LocalDate.now())
                .eq("dep_id", depId));
    }

    /** /depart/query 与 /depart/query/{dep_id}：all 走列表，其它按 ID 精确查。 */
    public Page query(String depId, Integer page, Integer limit) {
        if ("all".equals(depId)) {
            Integer offset = null;
            Integer size = null;
            if (page != null && limit != null) {
                offset = (page - 1) * limit;
                size = limit;
            }
            List<Department> rows = departmentMapper.page(null, offset, size);
            return new Page(rows.isEmpty() ? 2001 : 2000,
                    departmentMapper.total(null), rows);
        }
        List<Department> rows = departmentMapper.page(depId == null ? "" : depId, null, null);
        return new Page(rows.isEmpty() ? 2001 : 2000, rows.size(), rows);
    }

    private String randomId(String prefix) {
        return prefix + "_" + ThreadLocalRandom.current().nextInt(1, Integer.MAX_VALUE);
    }
}
