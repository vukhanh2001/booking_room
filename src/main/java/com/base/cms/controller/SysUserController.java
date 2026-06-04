package com.base.cms.controller;

import com.base.cms.common.response.ApiResponse;
import com.base.cms.dto.auth.ChangePasswordRequest;
import com.base.cms.dto.auth.ResetPasswordRequest;
import com.base.cms.common.dto.response.PageResponse;
import com.base.cms.dto.user.SysUserSearchDTO;
import com.base.cms.dto.user.UserCreateRequest;
import com.base.cms.dto.user.UserIdRequest;
import com.base.cms.dto.user.UserInfoResponse;
import com.base.cms.dto.user.UserUpdateRequest;
import com.base.cms.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.UUID;
import java.util.Map;
import java.util.HashMap;
import java.io.IOException;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import com.base.cms.dto.auth.SelfChangePasswordRequest;
import com.base.cms.common.security.SecurityUtils;
import com.base.cms.common.exception.BusinessException;
import com.base.cms.common.exception.MessageCode;
import com.base.cms.service.UserImportService;
import com.base.cms.service.ImportProgressService;
import com.base.cms.common.util.ExcelUtil;
import org.apache.poi.ss.usermodel.Workbook;

@Tag(name = "User", description = "Quản lý người dùng: tạo, cập nhật, xoá, tìm kiếm user")
@RestController
@RequestMapping("/users")
public class SysUserController {
    private final IUserService userService;
    private final UserImportService userImportService;
    private final ImportProgressService importProgressService;

    @Autowired
    public SysUserController(IUserService userService, UserImportService userImportService, ImportProgressService importProgressService) {
        this.userService = userService;
        this.userImportService = userImportService;
        this.importProgressService = importProgressService;
    }

    @PreAuthorize("hasAnyAuthority('user:create', 'user:manage')")
    @Operation(summary = "Tạo người dùng mới", description = "Tạo mới một user với thông tin được cung cấp.")
    @PostMapping
    public ResponseEntity<ApiResponse<UserInfoResponse>> createUser(@Valid @RequestBody UserCreateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(userService.createUser(request)));
    }

    @PreAuthorize("hasAnyAuthority('user:edit', 'user:manage')")
    @Operation(summary = "Cập nhật thông tin người dùng", description = "Cập nhật thông tin user dựa trên ID trong đường dẫn.")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserInfoResponse>> updateUser(@PathVariable UUID id,
            @Valid @RequestBody UserUpdateRequest request) {
        request.setId(id);
        return ResponseEntity.ok(ApiResponse.success(userService.updateUser(request)));
    }

    @PreAuthorize("hasAnyAuthority('user:delete', 'user:manage')")
    @Operation(summary = "Xoá nhiều người dùng", description = "Xoá một hoặc nhiều user dựa trên danh sách ID trong request body.")
    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> deleteUsers(@RequestBody UserIdRequest request) {
        userService.deleteUser(request);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PreAuthorize("hasAnyAuthority('user:delete', 'user:manage')")
    @Operation(summary = "Xoá một người dùng", description = "Xoá một user dựa trên ID trong đường dẫn.")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable UUID id) {
        UserIdRequest request = new UserIdRequest();
        request.setIds(Collections.singletonList(id));
        userService.deleteUser(request);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PreAuthorize("hasAnyAuthority('user:view', 'user:manage')")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserInfoResponse>> getUserDetail(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(userService.getUserDetail(id)));
    }

    @PreAuthorize("hasAnyAuthority('user:view', 'user:manage')")
    @Operation(summary = "Tìm kiếm người dùng", description = "Tìm kiếm user theo các tiêu chí.")
    @PostMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<UserInfoResponse>>> searchUser(
            @RequestBody SysUserSearchDTO searchDTO) {
        return ResponseEntity.ok(ApiResponse.success(userService.searchUsers(searchDTO)));
    }

    @PreAuthorize("hasAnyAuthority('user:edit', 'user:manage')")
    @Operation(summary = "Đổi mật khẩu", description = "Người dùng tự đổi mật khẩu của mình.")
    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(@RequestBody ChangePasswordRequest request) {
        userService.changePassword(request);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PreAuthorize("hasAnyAuthority('user:edit', 'user:manage')")
    @Operation(summary = "Reset mật khẩu", description = "Admin reset mật khẩu cho người dùng.")
    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@RequestBody ResetPasswordRequest request) {
        userService.resetPassword(request);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @Operation(summary = "Cập nhật hồ sơ cá nhân", description = "User tự cập nhật thông tin của mình.")
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserInfoResponse>> updateOwnProfile(
            @Valid @RequestBody UserUpdateRequest request) {
        UUID userId = SecurityUtils.getCurrentUserLogin()
                .map(UUID::fromString)
                .orElseThrow(() -> new BusinessException(MessageCode.LOGIN_FAIL));
        request.setId(userId);
        return ResponseEntity.ok(ApiResponse.success(userService.updateUser(request)));
    }

    @Operation(summary = "Tự đổi mật khẩu", description = "User tự đổi mật khẩu của mình, không cần quyền user:edit.")
    @PostMapping("/me/change-password")
    public ResponseEntity<ApiResponse<Void>> changeOwnPassword(
            @Valid @RequestBody SelfChangePasswordRequest request) {
        UUID userId = SecurityUtils.getCurrentUserLogin()
                .map(UUID::fromString)
                .orElseThrow(() -> new BusinessException(MessageCode.LOGIN_FAIL));
        ChangePasswordRequest cpRequest = new ChangePasswordRequest();
        cpRequest.setUserId(userId);
        cpRequest.setOldPassword(request.getOldPassword());
        cpRequest.setNewPassword(request.getNewPassword());
        userService.changePassword(cpRequest);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PreAuthorize("hasAnyAuthority('user:edit', 'user:manage')")
    @Operation(summary = "Khoá người dùng", description = "Khoá một hoặc nhiều người dùng.")
    @PostMapping("/lock")
    public ResponseEntity<ApiResponse<Integer>> lockUsers(@RequestBody UserIdRequest request) {
        return ResponseEntity.ok(ApiResponse.success(userService.lockUsers(request)));
    }

    @PreAuthorize("hasAnyAuthority('user:edit', 'user:manage')")
    @Operation(summary = "Mở khoá người dùng", description = "Mở khoá một hoặc nhiều người dùng.")
    @PostMapping("/unlock")
    public ResponseEntity<ApiResponse<Integer>> unlockUsers(@RequestBody UserIdRequest request) {
        return ResponseEntity.ok(ApiResponse.success(userService.unlockUsers(request)));
    }

    @PreAuthorize("hasAnyAuthority('user:view', 'user:manage')")
    @Operation(summary = "Xuất file Excel mẫu", description = "Tải xuống file Excel mẫu để nhập dữ liệu.")
    @GetMapping("/template")
    public void downloadTemplate(HttpServletResponse response) {
        try {
            Workbook workbook = ExcelUtil.createTemplate();
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=\"user_template.xlsx\"");
            workbook.write(response.getOutputStream());
            workbook.close();
        } catch (IOException e) {
            throw new RuntimeException("Lỗi tải template", e);
        }
    }

    @PreAuthorize("hasAnyAuthority('user:view', 'user:manage')")
    @Operation(summary = "Xuất danh sách người dùng", description = "Xuất danh sách người dùng ra file Excel.")
    @GetMapping("/export")
    public void exportUsers(HttpServletResponse response) {
        userService.exportUsers(response);
    }

    @PreAuthorize("hasAnyAuthority('user:edit', 'user:manage')")
    @Operation(summary = "Nhập người dùng từ Excel", description = "Nhập danh sách người dùng từ file Excel (Bất đồng bộ).")
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<Map<String, String>>> importUsers(@RequestParam("file") MultipartFile file) {
        String jobId = importProgressService.createJob();
        userImportService.processImport(file, jobId);
        Map<String, String> result = new HashMap<>();
        result.put("jobId", jobId);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @PreAuthorize("hasAnyAuthority('user:edit', 'user:manage')")
    @Operation(summary = "Xem tiến độ nhập liệu", description = "Xem tiến độ nhập dữ liệu người dùng.")
    @GetMapping("/import/progress/{jobId}")
    public ResponseEntity<ApiResponse<ImportProgressService.ImportJob>> getImportProgress(@PathVariable String jobId) {
        ImportProgressService.ImportJob job = importProgressService.getJob(jobId);
        if (job == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(ApiResponse.success(job));
    }

    @PreAuthorize("hasAnyAuthority('user:edit', 'user:manage')")
    @Operation(summary = "Tải báo cáo lỗi nhập liệu", description = "Tải file Excel chứa danh sách các người dùng không thể nhập (do trùng lặp, v.v.).")
    @GetMapping("/import/report/{jobId}")
    public ResponseEntity<byte[]> downloadImportReport(@PathVariable String jobId) {
        ImportProgressService.ImportJob job = importProgressService.getJob(jobId);
        if (job == null || job.getReportData() == null) {
            return ResponseEntity.notFound().build();
        }
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", "import_error_report.xlsx");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(job.getReportData());
    }
}
