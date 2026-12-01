package com.hrms.service;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.hrms.common.PageResult;
import com.hrms.common.BizException;
import com.hrms.common.DuplicateException;
import com.hrms.common.QueryFailException;
import com.hrms.dto.AttendanceCreateDTO;
import com.hrms.dto.AttendanceEditDTO;
import com.hrms.entity.AttendanceRecord;
import com.hrms.entity.Salary;
import com.hrms.entity.SalaryRecord;
import com.hrms.mapper.AttendanceRecordMapper;
import com.hrms.mapper.SalaryMapper;
import com.hrms.mapper.SalaryRecordMapper;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 考勤业务，与 go 版 service/attend_record.go 对应。 */
@Service
public class AttendanceService {

    /** go 版固定按 22.25 个工作日折算月薪。 */
    private static final double MONTH_WORKDAYS = 22.25;

    private final AttendanceRecordMapper attendanceMapper;
    private final SalaryMapper salaryMapper;
    private final SalaryRecordMapper salaryRecordMapper;

    public AttendanceService(AttendanceRecordMapper attendanceMapper,
                             SalaryMapper salaryMapper,
                             SalaryRecordMapper salaryRecordMapper) {
        this.attendanceMapper = attendanceMapper;
        this.salaryMapper = salaryMapper;
        this.salaryRecordMapper = salaryRecordMapper;
    }

    public void create(AttendanceCreateDTO dto) {
        AttendanceRecord record = new AttendanceRecord();
        record.setAttendanceId("attendance_" + ThreadLocalRandom.current().nextInt(1, Integer.MAX_VALUE));
        record.setStaffId(dto.getStaffId());
        record.setStaffName(dto.getStaffName());
        record.setDate(dto.getDate());
        record.setWorkDays(dto.getWorkDays());
        record.setLeaveDays(dto.getLeaveDays());
        record.setOvertimeDays(dto.getOvertimeDays());
        record.setApprove(ApproveState.PENDING.code());
        attendanceMapper.insert(record);
    }

    public void edit(AttendanceEditDTO dto) {
        attendanceMapper.update(null, new UpdateWrapper<AttendanceRecord>()
                .set("staff_id", dto.getStaffId())
                .set("staff_name", dto.getStaffName())
                .set("date", dto.getDate())
                .set("work_days", dto.getWorkDays())
                .set("leave_days", dto.getLeaveDays())
                .set("overtime_days", dto.getOvertimeDays())
                .eq("id", dto.getId()));
    }

    public void delete(String attendanceId) {
        attendanceMapper.update(null, new UpdateWrapper<AttendanceRecord>()
                .set("deleted_at", LocalDate.now())
                .eq("attendance_id", attendanceId));
    }

    /** /attendance_record/query：按工号查（all 表示全部）。 */
    public PageResult<AttendanceRecord> query(String staffId, Integer page, Integer limit) {
        String filter = ("all".equals(staffId) || staffId == null || staffId.isBlank()) ? null : staffId;
        return page(filter, null, null, false, page, limit);
    }

    /** /attendance_record/query_history：按工号查历史（all 表示全部）。 */
    public PageResult<AttendanceRecord> history(String staffId, Integer page, Integer limit) {
        String filter = ("all".equals(staffId) || staffId == null || staffId.isBlank()) ? null : staffId;
        return page(filter, null, null, false, page, limit);
    }

    /** /attendance_record/query_history_by_name：按姓名精确查。 */
    public PageResult<AttendanceRecord> historyByName(String staffName, Integer page, Integer limit) {
        return page(null, staffName, null, false, page, limit);
    }

    /** 该员工该月是否已发薪。 */
    public boolean isPaid(String staffId, String date) {
        return salaryRecordMapper.countPaid(staffId, date) != 0;
    }

    /** 某负责人下属待审批的考勤。 */
    public PageResult<AttendanceRecord> pendingForLeader(String leaderStaffId) {
        List<AttendanceRecord> rows = attendanceMapper.page(null, null, leaderStaffId, true, null, null);
        return PageResult.emptyAs2000(rows, rows.size());
    }

    /**
     * 审批通过：PENDING → APPROVED，并按当月考勤重算薪资写入 salary_record。
     *
     * <p>整个动作在一个事务里，任何一步失败都回滚。
     */
    @Transactional
    public void approve(String attendanceId) {
        AttendanceRecord record = attendanceMapper.selectOne(new QueryWrapper<AttendanceRecord>()
                .eq("attendance_id", attendanceId)
                .isNull("deleted_at")
                .last("limit 1"));
        if (record == null) {
            throw new QueryFailException("考勤记录不存在: " + attendanceId);
        }
        if (!ApproveState.from(record.getApprove()).canDecide()) {
            throw new BizException("该考勤已审批，不能重复审批");
        }
        Salary salary = salaryMapper.selectOne(new QueryWrapper<Salary>()
                .eq("staff_id", record.getStaffId())
                .isNull("deleted_at")
                .last("limit 1"));
        if (salary == null) {
            throw new QueryFailException("该员工没有薪资套账，无法计算: " + record.getStaffId());
        }
        SalaryRecord computed = computeSalary(record, salary);
        int affected = salaryRecordMapper.update(computed, new UpdateWrapper<SalaryRecord>()
                .eq("staff_id", computed.getStaffId())
                .eq("salary_date", computed.getSalaryDate()));
        if (affected == 0) {
            salaryRecordMapper.insert(computed);
        }
        attendanceMapper.update(null, new UpdateWrapper<AttendanceRecord>()
                .set("approve", ApproveState.APPROVED.code())
                .eq("attendance_id", attendanceId));
    }

    /** 审批拒绝：PENDING → REJECTED。 */
    public void reject(String attendanceId) {
        AttendanceRecord record = attendanceMapper.selectOne(new QueryWrapper<AttendanceRecord>()
                .eq("attendance_id", attendanceId)
                .isNull("deleted_at")
                .last("limit 1"));
        if (record == null) {
            throw new QueryFailException("考勤记录不存在: " + attendanceId);
        }
        if (!ApproveState.from(record.getApprove()).canDecide()) {
            throw new BizException("该考勤已审批，不能重复审批");
        }
        attendanceMapper.update(null, new UpdateWrapper<AttendanceRecord>()
                .set("approve", ApproveState.REJECTED.code())
                .eq("attendance_id", attendanceId));
    }

    /** 逐行对齐 go 版 Compute 的算法，金额取整规则也保持一致。 */
    private SalaryRecord computeSalary(AttendanceRecord attend, Salary salary) {
        long base = salary.getBase();
        long subsidy = salary.getSubsidy();
        long bonus = salary.getBonus();
        long commission = salary.getCommission();
        long other = salary.getOther();
        long fund = salary.getFund();

        base = (long) (((double) base / MONTH_WORKDAYS) * attend.getWorkDays());
        if (attend.getLeaveDays() > 5) {
            bonus = 0;
        }
        double bonusRatio = (5 - attend.getLeaveDays()) / 5.0;
        bonus = (long) (bonus * bonusRatio);
        long overtimeSalary = (long) (((double) base / MONTH_WORKDAYS) * 2.0 * attend.getOvertimeDays());

        SalaryRecord record = new SalaryRecord();
        double amount = overtimeSalary + base + subsidy + bonus + commission + other;
        if (fund == 1) {
            record.setPensionInsurance(amount * 0.08);
            record.setMedicalInsurance(amount * 0.02);
            record.setUnemploymentInsurance(amount * 0.002);
            record.setHousingFund(amount * 0.12);
            amount = amount - record.getPensionInsurance() - record.getMedicalInsurance()
                    - record.getUnemploymentInsurance() - record.getHousingFund();
        }
        double tax = taxOf(amount);
        double total = amount - tax;

        record.setSalaryRecordId("salary_record_" + ThreadLocalRandom.current().nextInt(1, Integer.MAX_VALUE));
        record.setStaffId(attend.getStaffId());
        record.setStaffName(salary.getStaffName());
        record.setBase(base);
        record.setSubsidy(subsidy);
        record.setBonus(bonus);
        record.setCommission(commission);
        record.setOvertime(overtimeSalary);
        record.setOther(other);
        record.setTax(tax);
        record.setTotal(total);
        record.setIsPay(1L);
        record.setSalaryDate(attend.getDate());
        return record;
    }

    /** 五千起征点、七级超额累进，与 go 版一致。 */
    private double taxOf(double amount) {
        if (amount <= 5000) {
            return 0;
        }
        double taxable = amount - 5000;
        if (taxable <= 3000) {
            return taxable * 0.03;
        }
        if (taxable <= 12000) {
            return taxable * 0.10 - 210;
        }
        if (taxable <= 25000) {
            return taxable * 0.20 - 1410;
        }
        if (taxable <= 35000) {
            return taxable * 0.25 - 2660;
        }
        if (taxable <= 55000) {
            return taxable * 0.30 - 4410;
        }
        if (taxable <= 80000) {
            return taxable * 0.35 - 7160;
        }
        return taxable * 0.45 - 15160;
    }

    private PageResult<AttendanceRecord> page(String staffId, String staffName, String leaderId, boolean pendingOnly,
                      Integer page, Integer limit) {
        Integer offset = null;
        Integer size = null;
        if (page != null && limit != null) {
            offset = (page - 1) * limit;
            size = limit;
        }
        List<AttendanceRecord> rows = attendanceMapper.page(staffId, staffName, leaderId, pendingOnly, offset, size);
        return PageResult.emptyAs2000(rows, attendanceMapper.total(staffId, staffName, leaderId, pendingOnly));
    }
}
