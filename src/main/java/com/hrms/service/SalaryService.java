package com.hrms.service;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.hrms.common.DuplicateException;
import com.hrms.dto.SalaryCreateDTO;
import com.hrms.dto.SalaryEditDTO;
import com.hrms.entity.Salary;
import com.hrms.mapper.SalaryMapper;

import org.springframework.stereotype.Service;

/** 薪资套账业务，与 go 版 service/salary.go 对应。 */
@Service
public class SalaryService {

    private final SalaryMapper salaryMapper;

    public SalaryService(SalaryMapper salaryMapper) {
        this.salaryMapper = salaryMapper;
    }

    public record Page(int code, long total, List<Salary> rows) {
    }

    public void create(SalaryCreateDTO dto) {
        long exist = salaryMapper.selectCount(new QueryWrapper<Salary>()
                .eq("staff_id", dto.getStaffId())
                .isNull("deleted_at"));
        if (exist != 0) {
            throw new DuplicateException("该员工薪资数据已经存在");
        }
        Salary s = new Salary();
        s.setSalaryId("salary_" + ThreadLocalRandom.current().nextInt(1, Integer.MAX_VALUE));
        s.setStaffId(dto.getStaffId());
        s.setStaffName(dto.getStaffName());
        s.setBase(dto.getBase());
        s.setSubsidy(dto.getSubsidy());
        s.setBonus(dto.getBonus());
        s.setCommission(dto.getCommission());
        s.setOther(dto.getOther());
        s.setFund(dto.getFund());
        salaryMapper.insert(s);
    }

    /** 编辑：go 版只更新 4 个字段，这里全字段更新（见 port-differences）。 */
    public void edit(SalaryEditDTO dto) {
        salaryMapper.update(null, new UpdateWrapper<Salary>()
                .set("staff_id", dto.getStaffId())
                .set("staff_name", dto.getStaffName())
                .set("base", dto.getBase())
                .set("subsidy", dto.getSubsidy())
                .set("bonus", dto.getBonus())
                .set("commission", dto.getCommission())
                .set("other", dto.getOther())
                .set("fund", dto.getFund())
                .eq("id", dto.getId()));
    }

    public void delete(String salaryId) {
        salaryMapper.update(null, new UpdateWrapper<Salary>()
                .set("deleted_at", LocalDate.now())
                .eq("salary_id", salaryId));
    }

    public Page query(String staffId, Integer page, Integer limit) {
        String filter = ("all".equals(staffId) || staffId == null || staffId.isBlank()) ? null : staffId;
        Integer offset = null;
        Integer size = null;
        if (page != null && limit != null) {
            offset = (page - 1) * limit;
            size = limit;
        }
        List<Salary> rows = salaryMapper.page(filter, offset, size);
        return new Page(2000, salaryMapper.total(filter), rows);
    }
}
