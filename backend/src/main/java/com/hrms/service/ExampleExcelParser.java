package com.hrms.service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import com.hrms.common.BizException;
import com.hrms.dto.ExampleItem;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Component;

/**
 * 把 xlsx 题库转成题目 JSON，与 go 版 ParseExampleContent 的列约定一致：
 * 第一列题干，中间列是选项，最后一列是答案；首行是表头，跳过。
 */
@Component
public class ExampleExcelParser {

    private final DataFormatter formatter = new DataFormatter();

    public List<ExampleItem> parse(InputStream in) {
        try (Workbook workbook = WorkbookFactory.create(in)) {
            Sheet sheet = workbook.getSheetAt(0);
            List<ExampleItem> items = new ArrayList<>();
            int num = 0;
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) {
                    continue;
                }
                int last = row.getLastCellNum() - 1;
                if (last < 1) {
                    continue;
                }
                ExampleItem item = new ExampleItem();
                item.setNum(++num);
                item.setTitle(cell(row, 0));
                List<String> options = new ArrayList<>();
                for (int c = 1; c < last; c++) {
                    options.add(cell(row, c));
                }
                item.setItems(options);
                item.setAns(cell(row, last));
                items.add(item);
            }
            if (items.isEmpty()) {
                throw new BizException("表格里没有题目：首行应为表头，其后每行一题");
            }
            return items;
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            throw new BizException("解析 xlsx 失败: " + e.getMessage());
        }
    }

    private String cell(Row row, int index) {
        if (index < 0) {
            return "";
        }
        return formatter.formatCellValue(row.getCell(index)).trim();
    }
}
