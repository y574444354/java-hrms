package com.hrms.e2e;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

/** 员工 Excel 导入。 */
class StaffImportE2ETest extends BaseE2E {

    @Test
    @DisplayName("上传 xlsx 导入员工，成功 1 条，并按姓名能查到")
    void importFromExcel() throws Exception {
        String name = "导入员工" + System.nanoTime();
        byte[] xlsx = buildWorkbook(name);

        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        form.add("excel_staffs", new ByteArrayResource(xlsx) {
            @Override
            public String getFilename() {
                return "staff.xlsx";
            }
        });
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        headers.add(HttpHeaders.COOKIE, "user_cookie=" + adminCookie());

        ResponseEntity<String> response = rest.postForEntity("/staff/excel_export", new HttpEntity<>(form, headers), String.class);
        JsonNode node = parse(response);
        assertStatus(OK, node);
        Assertions.assertTrue(node.path("msg").asText().contains("成功1条"), "返回：" + node.path("msg").asText());

        JsonNode list = get("/staff/query_by_name/" + name.substring(0, 4));
        assertStatus(OK, list);
        boolean found = false;
        for (JsonNode row : list.path("msg")) {
            if (name.equals(row.path("staff_name").asText())) {
                found = true;
            }
        }
        Assertions.assertTrue(found, "导入的员工应能查到");
    }

    private byte[] buildWorkbook(String name) throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("staff");
            String[] headers = { "员工姓名", "身份证号", "员工性别", "出生日期", "民族", "毕业院校", "毕业专业",
                    "最高学历", "基本薪资", "银行卡号", "职位", "部门", "电子邮箱", "手机号", "入职日期" };
            Row head = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                head.createCell(i).setCellValue(headers[i]);
            }
            Row row = sheet.createRow(1);
            String[] values = { name, "1101011990" + String.valueOf(System.nanoTime()).substring(8), "男", "1996-03-04",
                    "汉", "示例大学", "软件工程", "本科", "12000", "6222000000000001", "P5", "技术部",
                    "imp" + System.nanoTime() + "@example.com", "13900000001", "2024-07-01" };
            for (int i = 0; i < values.length; i++) {
                row.createCell(i).setCellValue(values[i]);
            }
            workbook.write(out);
            return out.toByteArray();
        }
    }
}
