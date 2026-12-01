package com.hrms.service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import com.hrms.common.BizException;
import com.hrms.dto.StaffCreateDTO;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Component;

/**
 * 员工 Excel 导入解析，列名与 go 版 ExcelExport 的中文表头一致。
 *
 * <p>职位/部门填的是名称，解析后由 Service 换成 ID。
 */
@Component
public class StaffExcelParser {

    /** 一行导入数据：DTO + 职位/部门名称（待换成 ID）。 */
    public record ImportRow(StaffCreateDTO dto, String rankName, String depName) {
    }

    private final DataFormatter formatter = new DataFormatter();

    public List<ImportRow> parse(InputStream in) {
        try (Workbook workbook = WorkbookFactory.create(in)) {
            Sheet sheet = workbook.getSheetAt(0);
            Row header = sheet.getRow(0);
            if (header == null) {
                throw new BizException("表格为空：首行应为表头");
            }
            List<ImportRow> rows = new ArrayList<>();
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) {
                    continue;
                }
                StaffCreateDTO dto = new StaffCreateDTO();
                String rankName = "";
                String depName = "";
                for (int c = 0; c < header.getLastCellNum(); c++) {
                    String title = cell(header, c);
                    String value = cell(row, c);
                    switch (title) {
                        case "员工姓名" -> dto.setStaffName(value);
                        case "上级工号" -> dto.setLeaderStaffId(value);
                        case "员工性别" -> dto.setSexStr(value);
                        case "身份证号" -> dto.setIdentityNum(value);
                        case "出生日期" -> dto.setBirthdayStr(value);
                        case "民族" -> dto.setNation(value);
                        case "毕业院校" -> dto.setSchool(value);
                        case "毕业专业" -> dto.setMajor(value);
                        case "最高学历" -> dto.setEduLevel(value);
                        case "基本薪资" -> dto.setBaseSalary(parseLong(value));
                        case "银行卡号" -> dto.setCardNum(value);
                        case "职位" -> rankName = value;
                        case "部门" -> depName = value;
                        case "电子邮箱" -> dto.setEmail(value);
                        case "手机号" -> dto.setPhone(parseLong(value));
                        case "入职日期" -> dto.setEntryDateStr(value);
                        default -> { }
                    }
                }
                if (dto.getStaffName() == null || dto.getStaffName().isBlank()) {
                    continue;
                }
                rows.add(new ImportRow(dto, rankName, depName));
            }
            if (rows.isEmpty()) {
                throw new BizException("表格里没有员工数据：首行应为表头，其后每行一人");
            }
            return rows;
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            throw new BizException("解析 xlsx 失败: " + e.getMessage());
        }
    }

    private long parseLong(String value) {
        try {
            return (long) Double.parseDouble(value);
        } catch (Exception e) {
            return 0;
        }
    }

    private String cell(Row row, int index) {
        if (row == null || index < 0) {
            return "";
        }
        return formatter.formatCellValue(row.getCell(index)).trim();
    }
}
