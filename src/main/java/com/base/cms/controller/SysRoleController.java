package com.base.cms.controller;

import com.base.cms.common.response.ApiResponse;
import com.base.cms.common.dto.response.PageResponse;
import com.base.cms.dto.sysMenu.AssignMenusRequest;
import com.base.cms.dto.sysMenu.MenuResponse;
import com.base.cms.dto.sysPermission.SysPermissionResponse;
import com.base.cms.dto.sysRole.AssignPermissionsRequest;
import com.base.cms.dto.sysRole.SysRoleRequest;
import com.base.cms.dto.sysRole.SysRoleResponse;
import com.base.cms.dto.sysRole.SysRoleSearchDTO;
import com.base.cms.service.ISysRoleMenuService;
import com.base.cms.service.ISysRolePermissionService;
import com.base.cms.service.ISysRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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

@Tag(name = "Role", description = "Quản lý vai trò: tạo, cập nhật, xoá, phân quyền")
@RestController
@RequestMapping("/roles")
@RequiredArgsConstructor
public class SysRoleController {

    private final ISysRoleService sysRoleService;
    private final ISysRolePermissionService sysRolePermissionService;
    private final ISysRoleMenuService sysRoleMenuService;

    @Operation(summary = "Tạo một vai trò mới")
    @PostMapping
    @PreAuthorize("hasAnyAuthority('role:create', 'role:manage')")
    public ResponseEntity<ApiResponse<SysRoleResponse>> createRole(@Valid @RequestBody SysRoleRequest request) {
        SysRoleResponse newRole = sysRoleService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Vai trò đã được tạo thành công.", newRole));
    }

    @Operation(summary = "Cập nhật một vai trò đã có")
    @PutMapping
    @PreAuthorize("hasAnyAuthority('role:update', 'role:manage')")
    public ResponseEntity<ApiResponse<SysRoleResponse>> updateRole(@Valid @RequestBody SysRoleRequest request) {
        SysRoleResponse updatedRole = sysRoleService.update(request);
        return ResponseEntity.ok(ApiResponse.success("Vai trò đã được cập nhật thành công.", updatedRole));
    }

    @Operation(summary = "Xóa một vai trò")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('role:delete', 'role:manage')")
    public ResponseEntity<ApiResponse<Void>> deleteRole(@PathVariable UUID id) {
        sysRoleService.delete(id);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @Operation(summary = "Tìm kiếm và phân trang các vai trò")
    @PostMapping("/search")
    @PreAuthorize("hasAnyAuthority('role:view', 'role:manage')")
    public ResponseEntity<ApiResponse<PageResponse<SysRoleResponse>>> searchRoles(@RequestBody SysRoleSearchDTO searchDTO) {
        PageResponse<SysRoleResponse> results = sysRoleService.search(searchDTO);
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @Operation(summary = "Lấy thông tin chi tiết của một vai trò")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('role:view', 'role:manage')")
    public ResponseEntity<ApiResponse<SysRoleResponse>> getRoleById(@PathVariable UUID id) {
        SysRoleResponse role = sysRoleService.findById(id);
        return ResponseEntity.ok(ApiResponse.success(role));
    }

    @Operation(summary = "Lấy danh sách tất cả các vai trò")
    @GetMapping
    @PreAuthorize("hasAnyAuthority('role:view', 'role:manage')")
    public ResponseEntity<ApiResponse<List<SysRoleResponse>>> getAllRoles() {
        List<SysRoleResponse> roles = sysRoleService.findAll();
        return ResponseEntity.ok(ApiResponse.success(roles));
    }

    // ─── Permission endpoints ────────────────────────────────────────────────

    @Operation(summary = "Gán quyền cho một vai trò")
    @PostMapping("/assign-permissions")
    @PreAuthorize("hasAuthority('role:manage')")
    public ResponseEntity<ApiResponse<Void>> assignPermissionsToRole(@Valid @RequestBody AssignPermissionsRequest request) {
        sysRolePermissionService.assignPermissionsToRole(request);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @Operation(summary = "Lấy danh sách các quyền của một vai trò")
    @GetMapping("/{roleId}/permissions")
    @PreAuthorize("hasAnyAuthority('role:view', 'role:manage')")
    public ResponseEntity<ApiResponse<List<SysPermissionResponse>>> getPermissionsForRole(@PathVariable UUID roleId) {
        List<SysPermissionResponse> permissions = sysRolePermissionService.getPermissionsByRoleId(roleId);
        return ResponseEntity.ok(ApiResponse.success(permissions));
    }

    // ─── Menu endpoints ──────────────────────────────────────────────────────

    @Operation(summary = "Gán menu cho một vai trò")
    @PostMapping("/assign-menus")
    @PreAuthorize("hasAuthority('role:manage')")
    public ResponseEntity<ApiResponse<Void>> assignMenusToRole(@Valid @RequestBody AssignMenusRequest request) {
        sysRoleMenuService.assignMenusToRole(request);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @Operation(summary = "Lấy danh sách các menu của một vai trò")
    @GetMapping("/{roleId}/menus")
    @PreAuthorize("hasAnyAuthority('role:view', 'role:manage')")
    public ResponseEntity<ApiResponse<List<MenuResponse>>> getMenusByRoleIdForRole(@PathVariable UUID roleId) {
        List<MenuResponse> menus = sysRoleMenuService.getMenusByRoleId(roleId);
        return ResponseEntity.ok(ApiResponse.success(menus));
    }
}
