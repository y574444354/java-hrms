package com.hrms.service;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.hrms.common.PageResult;
import com.hrms.common.BizException;
import com.hrms.dto.StaffCreateDTO;
import com.hrms.dto.StaffEditDTO;
import com.hrms.entity.Account;
import com.hrms.entity.Staff;
import com.hrms.entity.StaffVO;
import com.hrms.mapper.AccountMapper;
import com.hrms.mapper.StaffMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.DigestUtils;

/**
 * 员工业务，与 go 版 handler/staff.go 的 buildStaffInfoSaveDB / convert2VO 对应。
 */
@Service
public class StaffService {

    private static final Logger log = LoggerFactory.getLogger(StaffService.class);

    private static final String RESERVED = "'root','admin'";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final StaffMapper staffMapper;
    private final AccountMapper accountMapper;
    private final StaffExcelParser staffExcelParser;
    /** 导入时逐行开事务：类内调用走不到 @Transactional 代理，得自己包一层。 */
    private final TransactionTemplate transactionTemplate;

    public StaffService(StaffMapper staffMapper, AccountMapper accountMapper, StaffExcelParser staffExcelParser,
            TransactionTemplate transactionTemplate) {
        this.staffMapper = staffMapper;
        this.accountMapper = accountMapper;
        this.staffExcelParser = staffExcelParser;
        this.transactionTemplate = transactionTemplate;
    }

    /**
     * Excel 导入：逐行建员工（同时建账号），失败的行计入失败数。
     *
     * <p>返回文案与 go 版一致：完成员工信息导入，成功 N 条，失败 M 条。
     */
    public String importFromExcel(java.io.InputStream in) {
        List<StaffExcelParser.ImportRow> rows = staffExcelParser.parse(in);
        int ok = 0;
        int fail = 0;
        for (int index = 0; index < rows.size(); index++) {
            StaffExcelParser.ImportRow row = rows.get(index);
            int rowNumber = index + 2;
            try {
                // 一行一个事务：员工和账号要么都建好，要么都不留
                transactionTemplate.executeWithoutResult(status -> createInternal(row));
                ok++;
            } catch (RuntimeException e) {
                // 失败的行只计数，日志留下原因，不影响后面的行
                log.warn("[staff.import] 第 {} 行导入失败: {}", rowNumber, e.getMessage());
                fail++;
            }
        }
        return "完成员工信息导入，成功" + ok + "条，失败" + fail + "条";
    }

    /** 新增员工：同时建登录账号（密码 = 身份证后六位，角色 normal）。 */
    @Transactional
    public Staff create(StaffCreateDTO dto) {
        return createInternal(dto);
    }

    /** 建员工 + 建账号的实际逻辑，导入时由外层事务包住。 */
    private Staff createInternal(StaffExcelParser.ImportRow row) {
        StaffCreateDTO dto = row.dto();
        // 表格里写的是名称，入库前换成 ID；查不到给 null，插入时按非空校验失败
        dto.setRankId(staffMapper.selectRankIdByName(row.rankName()));
        dto.setDepId(staffMapper.selectDepIdByName(row.depName()));
        if (dto.getRankId() == null || dto.getDepId() == null) {
            throw new BizException("职位或部门名称不存在: " + row.rankName() + " / " + row.depName());
        }
        return createInternal(dto);
    }

    private Staff createInternal(StaffCreateDTO dto) {
        long exist = staffMapper.selectCount(new QueryWrapper<Staff>()
                .eq("identity_num", dto.getIdentityNum())
                .isNull("deleted_at"));
        if (exist != 0) {
            throw new BizException("已经存在该员工");
        }
        Staff staff = new Staff();
        staff.setStaffId(randomStaffId());
        applyCreate(staff, dto);
        staff.setLeaderName(staffMapper.selectNameById(dto.getLeaderStaffId()));
        staffMapper.insert(staff);

        Account account = new Account();
        account.setAuthorityId("auth_" + System.currentTimeMillis());
        account.setStaffId(staff.getStaffId());
        account.setUserPassword(DigestUtils.md5DigestAsHex(
                lastSix(dto.getIdentityNum()).getBytes(StandardCharsets.UTF_8)));
        account.setUserType("normal");
        accountMapper.insert(account);
        return staff;
    }

    /** 编辑员工：按 staff_id 更新，不校验重复身份证。 */
    public void edit(StaffEditDTO dto) {
        Staff staff = new Staff();
        staff.setStaffId(dto.getStaffId());
        staff.setStaffName(dto.getStaffName());
        staff.setLeaderStaffId(dto.getLeaderStaffId());
        staff.setLeaderName(staffMapper.selectNameById(dto.getLeaderStaffId()));
        staff.setPhone(dto.getPhone());
        staff.setBirthday(parseDate(dto.getBirthdayStr()));
        staff.setIdentityNum(dto.getIdentityNum());
        staff.setSex(dto.getSex() != null ? dto.getSex() : sexOf(dto.getSexStr()));
        staff.setNation(dto.getNation());
        staff.setSchool(dto.getSchool());
        staff.setMajor(dto.getMajor());
        staff.setEduLevel(dto.getEduLevel());
        staff.setBaseSalary(dto.getBaseSalary());
        staff.setCardNum(dto.getCardNum());
        staff.setRankId(dto.getRankId());
        staff.setDepId(dto.getDepId());
        staff.setEmail(dto.getEmail());
        staff.setEntryDate(parseDate(dto.getEntryDateStr()));
        staffMapper.update(staff, new QueryWrapper<Staff>().eq("staff_id", dto.getStaffId()));
    }

    /** /staff/query 与 /staff/query/{staff_id}：all 走列表，其它按工号精确查。 */
    public PageResult<StaffVO> query(String staffId, Integer page, Integer limit) {
        if ("all".equals(staffId)) {
            return page(null, true, null, null, page, limit);
        }
        // 与 go 版一致：没传 staff_id 时按空串查，结果为空 → 2001
        List<StaffVO> rows = staffMapper.selectVOs(staffId == null ? "" : staffId, false, null, null, null, null);
        return PageResult.emptyAs2001(rows, rows.size());
    }

    /** /staff/query_by_name/{staff_name}：all 走列表，其它姓名模糊查。 */
    public PageResult<StaffVO> queryByName(String staffName, Integer page, Integer limit) {
        if ("all".equals(staffName)) {
            return page(null, true, null, null, page, limit);
        }
        return page(null, true, staffName, null, page, limit);
    }

    /** /staff/query_by_dep/{dep_name}：按部门名模糊查。 */
    public PageResult<StaffVO> queryByDep(String depName, Integer page, Integer limit) {
        return page(null, false, null, depName, page, limit);
    }

    /** /staff/query_by_staff_id/{staff_id}：精确查，不排除 root/admin。 */
    public PageResult<StaffVO> queryByStaffId(String staffId) {
        List<StaffVO> rows = staffMapper.selectVOs(staffId, false, null, null, null, null);
        return PageResult.emptyAs2001(rows, rows.size());
    }

    /** 删除员工及其登录账号。 */
    /**
     * 删除员工：软删本人和本人的账号（与 go 版 gorm 软删一致，不物理删）。
     *
     * <p>之前是按 staff_id 物理删账号：e2e 新建的员工随机到了和李丽一样的工号 H14466，
     * 删 e2e 员工时把李丽的账号一起删了——工号 5 位数字只有 9 万个空间，撞号不是小概率。
     */
    public void delete(String staffId) {
        staffMapper.update(null, new UpdateWrapper<Staff>()
                .set("deleted_at", LocalDate.now())
                .eq("staff_id", staffId)
                .isNull("deleted_at"));
        accountMapper.update(null, new UpdateWrapper<Account>()
                .set("deleted_at", LocalDate.now())
                .eq("staff_id", staffId)
                .isNull("deleted_at"));
    }

    private PageResult<StaffVO> page(String staffId, boolean excludeReserved, String name, String depName,
                          Integer page, Integer limit) {
        Integer offset = null;
        Integer size = null;
        if (page != null && limit != null) {
            offset = (page - 1) * limit;
            size = limit;
        }
        List<StaffVO> rows = staffMapper.selectVOs(staffId, excludeReserved, name, depName, offset, size);
        long total = staffMapper.countVOs(staffId, excludeReserved, name, depName);
        return PageResult.emptyAs2001(rows, total);
    }

    private void applyCreate(Staff staff, StaffCreateDTO dto) {
        staff.setStaffName(dto.getStaffName());
        staff.setLeaderStaffId(dto.getLeaderStaffId());
        staff.setPhone(dto.getPhone());
        staff.setBirthday(parseDate(dto.getBirthdayStr()));
        staff.setIdentityNum(dto.getIdentityNum());
        staff.setSex(sexOf(dto.getSexStr()));
        staff.setNation(dto.getNation());
        staff.setSchool(dto.getSchool());
        staff.setMajor(dto.getMajor());
        staff.setEduLevel(dto.getEduLevel());
        staff.setBaseSalary(dto.getBaseSalary());
        staff.setCardNum(dto.getCardNum());
        staff.setRankId(dto.getRankId());
        staff.setDepId(dto.getDepId());
        staff.setEmail(dto.getEmail());
        staff.setEntryDate(parseDate(dto.getEntryDateStr()));
    }

    /** 与 go 版 service.Str2Time 一致：只认 yyyy-MM-dd，解析失败给 null。 */
    private LocalDate parseDate(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(text.length() > 10 ? text.substring(0, 10) : text);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** 与 go 版 service.SexStr2Int64 一致。 */
    private long sexOf(String sexStr) {
        if ("1".equals(sexStr) || "男".equals(sexStr)) {
            return 1L;
        }
        if ("2".equals(sexStr) || "女".equals(sexStr)) {
            return 2L;
        }
        return 0L;
    }

    /** 与 go 版 service.RandomStaffId 一致：H + 5 位数字，但撞到已有工号要重抽（9 万个空间，撞过一次）。 */
    private String randomStaffId() {
        for (int attempt = 0; attempt < 50; attempt++) {
            String candidate = "H" + (10000 + RANDOM.nextInt(90000));
            if (staffMapper.selectCount(new QueryWrapper<Staff>().eq("staff_id", candidate)) == 0) {
                return candidate;
            }
        }
        throw new BizException("工号空间耗尽");
    }

    private String lastSix(String identityNum) {
        if (identityNum == null || identityNum.length() < 6) {
            return identityNum == null ? "" : identityNum;
        }
        return identityNum.substring(identityNum.length() - 6);
    }
}
