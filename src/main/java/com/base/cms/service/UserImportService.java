package com.base.cms.service;

import com.base.cms.common.util.ExcelUtil;
import com.base.cms.model.SysUser;
import com.base.cms.repository.irepository.SysUserRepository;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class UserImportService {

    private final SysUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ImportProgressService progressService;

    @Autowired
    public UserImportService(SysUserRepository userRepository, PasswordEncoder passwordEncoder, ImportProgressService progressService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.progressService = progressService;
    }

    @Async
    public void processImport(MultipartFile file, String jobId) {
        try (InputStream is = file.getInputStream(); Workbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheetAt(0);
            int totalRows = sheet.getLastRowNum();
            
            if (totalRows <= 0) {
                progressService.failJob(jobId, "File không có dữ liệu (Chỉ có header).");
                return;
            }

            int successCount = 0;
            int failedCount = 0;
            
            String[] columns = {"Tên đăng nhập", "Mật khẩu", "Họ và tên", "Email", "Số điện thoại"};
            Workbook errorWorkbook = ExcelUtil.createErrorReportTemplate(columns);
            Sheet errorSheet = errorWorkbook.getSheetAt(0);
            int errorRowIndex = 1;

            List<SysUser> usersToSave = new ArrayList<>();

            // Bỏ qua dòng header (i=0), bắt đầu từ i=1
            for (int i = 1; i <= totalRows; i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                // Update progress
                int progress = (int) (((double) i / totalRows) * 95); // 95% is parsing, 5% is saving
                progressService.updateProgress(jobId, progress);

                String username = getCellValue(row.getCell(0));
                String password = getCellValue(row.getCell(1));
                String name = getCellValue(row.getCell(2));
                String email = getCellValue(row.getCell(3));
                String phone = getCellValue(row.getCell(4));

                if (username.isEmpty() || name.isEmpty() || email.isEmpty()) {
                    addRowToError(errorSheet, errorRowIndex++, row, "Thiếu trường bắt buộc (Username, Name, Email)");
                    failedCount++;
                    continue;
                }

                if (userRepository.existsByUsername(username)) {
                    addRowToError(errorSheet, errorRowIndex++, row, "Tên đăng nhập đã tồn tại");
                    failedCount++;
                    continue;
                }

                if (userRepository.existsByEmail(email)) {
                    addRowToError(errorSheet, errorRowIndex++, row, "Email đã tồn tại");
                    failedCount++;
                    continue;
                }

                SysUser user = new SysUser();
                user.setUsername(username);
                // Mật khẩu mặc định là 123456 nếu để trống
                user.setPassword(passwordEncoder.encode(password.isEmpty() ? "123456" : password));
                user.setName(name);
                user.setEmail(email);
                user.setPhone(phone);
                user.setLockFlag("NORMAL");
                user.setIsDelete(false);
                // Other default fields
                usersToSave.add(user);
                successCount++;
                
                // Batch save to avoid memory issues for very large files
                if (usersToSave.size() >= 100) {
                    userRepository.saveAll(usersToSave);
                    usersToSave.clear();
                }
            }

            // Save remaining
            if (!usersToSave.isEmpty()) {
                userRepository.saveAll(usersToSave);
            }

            byte[] reportData = null;
            if (failedCount > 0) {
                try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
                    errorWorkbook.write(bos);
                    reportData = bos.toByteArray();
                }
            }
            errorWorkbook.close();

            progressService.completeJob(jobId, successCount, failedCount, reportData);

        } catch (Exception e) {
            log.error("Error during import user data", e);
            progressService.failJob(jobId, "Lỗi đọc file: " + e.getMessage());
        }
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        cell.setCellType(CellType.STRING);
        return cell.getStringCellValue().trim();
    }

    private void addRowToError(Sheet errorSheet, int rowIndex, Row sourceRow, String reason) {
        Row row = errorSheet.createRow(rowIndex);
        for (int i = 0; i < 5; i++) {
            Cell sourceCell = sourceRow.getCell(i);
            Cell destCell = row.createCell(i);
            if (sourceCell != null) {
                sourceCell.setCellType(CellType.STRING);
                destCell.setCellValue(sourceCell.getStringCellValue());
            }
        }
        row.createCell(5).setCellValue(reason);
    }
}
