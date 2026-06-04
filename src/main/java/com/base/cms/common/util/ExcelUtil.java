package com.base.cms.common.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelUtil {

    public static Workbook createTemplate() {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Users");

        // Styling for header
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.PALE_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);

        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        headerStyle.setFont(font);

        String[] columns = {"Tên đăng nhập *", "Mật khẩu", "Họ và tên *", "Email *", "Số điện thoại"};

        Row headerRow = sheet.createRow(0);
        headerRow.setHeightInPoints(30);

        for (int i = 0; i < columns.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(columns[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 6000); // Set fixed width
        }

        // Optional: Create a sample row
        Row sampleRow = sheet.createRow(1);
        sampleRow.createCell(0).setCellValue("nguyenvana");
        sampleRow.createCell(1).setCellValue("123456");
        sampleRow.createCell(2).setCellValue("Nguyễn Văn A");
        sampleRow.createCell(3).setCellValue("vana@example.com");
        sampleRow.createCell(4).setCellValue("0912345678");

        return workbook;
    }

    public static Workbook createErrorReportTemplate(String[] columns) {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Error Report");

        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.RED.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font font = workbook.createFont();
        font.setColor(IndexedColors.WHITE.getIndex());
        font.setBold(true);
        headerStyle.setFont(font);

        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < columns.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(columns[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 6000);
        }
        
        // Add error reason column
        Cell reasonCell = headerRow.createCell(columns.length);
        reasonCell.setCellValue("Lý do lỗi");
        reasonCell.setCellStyle(headerStyle);
        sheet.setColumnWidth(columns.length, 10000);

        return workbook;
    }
}
