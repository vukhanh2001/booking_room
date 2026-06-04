package com.base.cms.controller;

import com.base.cms.common.exception.BusinessException;
import com.base.cms.common.exception.MessageCode;
import com.base.cms.common.response.ApiResponse;
import com.base.cms.dto.sysPermission.SysPermissionRequest;
import com.base.cms.dto.sysPermission.SysPermissionResponse;
import com.base.cms.dto.sysPermission.SysPermissionSearchDTO;
import com.base.cms.common.dto.response.PageResponse;
import com.base.cms.service.ISysPermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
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

import java.util.List;
import java.util.UUID;

@Tag(name = "Permission", description = "Quản lý quyền hạn (Permission)")
@RestController
@RequestMapping("/permissions")
public class SysPermissionController {

    private final ISysPermissionService sysPermissionService;

    @Autowired
    public SysPermissionController(ISysPermissionService sysPermissionService) {
        this.sysPermissionService = sysPermissionService;
    }

    @Operation(summary = "Tạo một quyền mới")
    @PostMapping
    @PreAuthorize("hasAnyAuthority('permission:create', 'permission:manage')")
    public ResponseEntity<ApiResponse<SysPermissionResponse>> createPermission(@Valid @RequestBody SysPermissionRequest request) {
        SysPermissionResponse newPermission = sysPermissionService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(newPermission));
    }

    @Operation(summary = "Cập nhật một quyền đã có")
    @PutMapping
    @PreAuthorize("hasAnyAuthority('permission:update', 'permission:manage')")
    public ResponseEntity<ApiResponse<SysPermissionResponse>> updatePermission(@Valid @RequestBody SysPermissionRequest request) {
        SysPermissionResponse updatedPermission = sysPermissionService.update(request);
        return ResponseEntity.ok(ApiResponse.success( updatedPermission));
    }

    @Operation(summary = "Xóa một quyền")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('permission:delete', 'permission:manage')")
    public ResponseEntity<ApiResponse<Void>> deletePermission(@PathVariable UUID id) {
        sysPermissionService.delete(id);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @Operation(summary = "Xóa nhiều quyền")
    @DeleteMapping("/batch")
    @PreAuthorize("hasAnyAuthority('permission:delete', 'permission:manage')")
    public ResponseEntity<ApiResponse<Void>> deletePermissionsBatch(@RequestBody List<UUID> ids) {
        sysPermissionService.deleteBatch(ids);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @Operation(summary = "Tìm kiếm và phân trang các quyền")
    @PostMapping("/search")
    @PreAuthorize("hasAnyAuthority('permission:view', 'permission:manage')")
    public ResponseEntity<ApiResponse<PageResponse<SysPermissionResponse>>> searchPermissions(@RequestBody SysPermissionSearchDTO searchDTO) {
        PageResponse<SysPermissionResponse> results = sysPermissionService.search(searchDTO);
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @Operation(summary = "Lấy thông tin chi tiết của một quyền")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('permission:view', 'permission:manage')")
    public ResponseEntity<ApiResponse<SysPermissionResponse>> getPermissionById(@PathVariable UUID id) {
        SysPermissionResponse permission = sysPermissionService.findById(id)
                .orElseThrow(() -> new BusinessException(MessageCode.SYS_PERMISSION_NOT_FOUND));
        return ResponseEntity.ok(ApiResponse.success(permission));
    }
}
