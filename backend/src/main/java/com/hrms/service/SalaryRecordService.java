package com.hrms.service;

import java.util.List;

import com.hrms.common.PageResult;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.hrms.entity.SalaryRecord;
import com.hrms.mapper.SalaryRecordMapper;

import org.springframework.stereotype.Service;

/** 薪资发放记录业务，与 go 版 service/salary_record.go 对应。 */
@Service
public class SalaryRecordService {

    private final SalaryRecordMapper salaryRecordMapper;
    private final MessageService messageService;

    public SalaryRecordService(SalaryRecordMapper salaryRecordMapper, MessageService messageService) {
        this.salaryRecordMapper = salaryRecordMapper;
        this.messageService = messageService;
    }

    /** /salary_record/query/{staff_id}：全部发放记录。 */
    public PageResult<SalaryRecord> query(String staffId, Integer page, Integer limit) {
        return page(staffId, false, page, limit);
    }

    /** /salary_record/query_history/{staff_id}：只查已发放（is_pay=2）。 */
    public PageResult<SalaryRecord> history(String staffId, Integer page, Integer limit) {
        return page(staffId, true, page, limit);
    }

    /** 某条记录是否已发放。 */
    /** 这条工资记录属于谁；记录不存在返回 null。给行级鉴权用。 */
    public String staffIdOf(Long id) {
        SalaryRecord record = salaryRecordMapper.selectById(id);
        return record == null ? null : record.getStaffId();
    }

    public boolean isPaid(Long id) {
        return salaryRecordMapper.countPaidById(id) != 0;
    }

    /** 发放：is_pay=2，并给该员工发一条站内消息（替代 go 版短信）。 */
    public void pay(Long id) {
        salaryRecordMapper.update(null, new UpdateWrapper<SalaryRecord>()
                .set("is_pay", 2)
                .eq("id", id));
        SalaryRecord record = salaryRecordMapper.selectById(id);
        if (record != null) {
            messageService.send(record.getStaffId(), "薪资已发放",
                    record.getSalaryDate() + " 的薪资已发放，实发 " + record.getTotal() + " 元", "salary");
        }
    }

    private PageResult<SalaryRecord> page(String staffId, boolean paidOnly, Integer page, Integer limit) {
        String filter = ("all".equals(staffId) || staffId == null || staffId.isBlank()) ? null : staffId;
        Integer offset = null;
        Integer size = null;
        if (page != null && limit != null) {
            offset = (page - 1) * limit;
            size = limit;
        }
        List<SalaryRecord> rows = salaryRecordMapper.page(filter, paidOnly, offset, size);
        return PageResult.emptyAs2000(rows, salaryRecordMapper.total(filter, paidOnly));
    }
}
