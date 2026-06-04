package com.base.cms.controller;

import com.base.cms.common.dto.request.SwapOrderRequest;
import com.base.cms.common.exception.BusinessException;
import com.base.cms.common.exception.MessageCode;
import com.base.cms.common.response.ApiResponse;
import com.base.cms.dto.sysMenu.MenuCreateRequest;
import com.base.cms.dto.sysMenu.MenuResponse;
import com.base.cms.dto.sysMenu.MenuUpdateRequest;
import com.base.cms.dto.sysMenu.SysMenuSearchDTO;
import com.base.cms.model.SysMenu;
import com.base.cms.service.ISysMenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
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

/**
 * REST API quản lý menu hệ thống.
 * <p>
 * <b>Quan trọng về shape response</b>: mọi endpoint trả menu đều trả {@link MenuResponse}
 * dạng <i>tree</i> — node tự chứa {@code children}. Drop wrapper {@code TreeData} so với
 * phiên bản trước. FE cần đệ quy render qua {@code children}.
 */
@Tag(name = "Menu", description = "Quản lý Menu hệ thống")
@RestController
@RequestMapping("/menus")
public class SysMenuController {

    private final ISysMenuService sysMenuService;

    @Autowired
    public SysMenuController(ISysMenuService sysMenuService) {
        this.sysMenuService = sysMenuService;
    }

    // =====================================================================
    // GET — tree views
    // =====================================================================

    @Operation(summary = "Lấy menu của user dạng tree (phục vụ sidebar)")
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyAuthority('menu:view', 'menu:manage')")
    public ResponseEntity<ApiResponse<List<MenuResponse>>> getMenuInfoByUserId(@PathVariable UUID userId) {
        return ResponseEntity.ok(ApiResponse.success(sysMenuService.getMenuInfoByUserId(userId)));
    }

    @Operation(summary = "Lấy subtree từ parentId (tree flat)")
    @GetMapping("/parent/{parentId}")
    @PreAuthorize("hasAnyAuthority('menu:view', 'menu:manage')")
    public ResponseEntity<ApiResponse<List<MenuResponse>>> getMenuByParentId(@PathVariable UUID parentId) {
        return ResponseEntity.ok(ApiResponse.success(sysMenuService.getMenuByParentId(parentId)));
    }

    @Operation(summary = "Lấy toàn bộ cây menu của hệ thống (tree flat)")
    @GetMapping("/root")
    @PreAuthorize("hasAnyAuthority('menu:view', 'menu:manage')")
    public ResponseEntity<ApiResponse<List<MenuResponse>>> getRootMenus() {
        return ResponseEntity.ok(ApiResponse.success(sysMenuService.getRootMenus()));
    }

    @Operation(summary = "Cây menu phân trang theo root nodes (cho admin tree-table)")
    @PostMapping("/tree")
    @PreAuthorize("hasAnyAuthority('menu:view', 'menu:manage')")
    public ResponseEntity<ApiResponse<Page<MenuResponse>>> getMenuTree(@Valid @RequestBody SysMenuSearchDTO searchDTO) {
        return ResponseEntity.ok(ApiResponse.success(sysMenuService.getMenuTree(searchDTO)));
    }

    @Operation(summary = "Cây menu đầy đủ không phân trang (cho tree-select chọn parent)")
    @PostMapping("/tree/flat")
    @PreAuthorize("hasAnyAuthority('menu:view', 'menu:manage')")
    public ResponseEntity<ApiResponse<List<MenuResponse>>> getMenuTreeFlat(@Valid @RequestBody SysMenuSearchDTO searchDTO) {
        return ResponseEntity.ok(ApiResponse.success(sysMenuService.getMenuTreeFlat(searchDTO)));
    }

    @Operation(summary = "Chi tiết menu theo ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('menu:view', 'menu:manage')")
    public ResponseEntity<ApiResponse<MenuResponse>> getMenuById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(sysMenuService.getMenuById(id)));
    }

    // =====================================================================
    // CRUD
    // =====================================================================

    @Operation(summary = "Tạo menu mới")
    @PostMapping
    @PreAuthorize("hasAnyAuthority('menu:create', 'menu:manage')")
    public ResponseEntity<ApiResponse<MenuResponse>> createMenu(@Valid @RequestBody MenuCreateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(sysMenuService.createMenu(request)));
    }

    @Operation(summary = "Cập nhật menu (partial — null fields = giữ nguyên)")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('menu:update', 'menu:manage')")
    public ResponseEntity<ApiResponse<MenuResponse>> updateMenu(@PathVariable UUID id,
                                                                 @Valid @RequestBody MenuUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(sysMenuService.updateMenu(id, request)));
    }

    @Operation(summary = "Xóa mềm menu (reject nếu còn menu con)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('menu:delete', 'menu:manage')")
    public ResponseEntity<ApiResponse<Void>> deleteMenu(@PathVariable UUID id) {
        sysMenuService.deleteMenu(id);
        return ResponseEntity.ok(ApiResponse.success());
    }

    // =====================================================================
    // Misc — giữ tương thích với FE cũ
    // =====================================================================

    @Operation(summary = "Kiểm tra quyền truy cập menu của user")
    @GetMapping("/access/{userId}/{menuId}")
    @PreAuthorize("hasAnyAuthority('menu:view', 'menu:manage')")
    public ResponseEntity<ApiResponse<Boolean>> hasMenuAccess(@PathVariable UUID userId, @PathVariable UUID menuId) {
        return ResponseEntity.ok(ApiResponse.success(sysMenuService.hasMenuAccess(userId, menuId)));
    }

    @Operation(summary = "Cập nhật thứ tự sắp xếp menu (swap/move up/down trong cùng parent)")
    @PutMapping("/sort-order")
    @PreAuthorize("hasAnyAuthority('menu:update', 'menu:manage')")
    public ResponseEntity<ApiResponse<SysMenu>> updateSortOrder(@RequestBody @Valid SwapOrderRequest request) {
        try {
            return ResponseEntity.ok(ApiResponse.success(sysMenuService.updateSortOrder(request)));
        } catch (RuntimeException e) {
            throw new BusinessException(MessageCode.ENTITY_NOT_FOUND);
        }
    }

    @Operation(summary = "Lấy danh sách menu theo loại (flat entity)")
    @GetMapping("/type/{menuType}")
    @PreAuthorize("hasAnyAuthority('menu:view', 'menu:manage')")
    public ResponseEntity<ApiResponse<List<SysMenu>>> getMenusByType(@PathVariable String menuType) {
        return ResponseEntity.ok(ApiResponse.success(sysMenuService.getMenusByType(menuType)));
    }

    @Operation(summary = "Chuyển đổi trạng thái hiển thị menu")
    @PutMapping("/{menuId}/toggle-visibility")
    @PreAuthorize("hasAnyAuthority('menu:update', 'menu:manage')")
    public ResponseEntity<ApiResponse<SysMenu>> toggleMenuVisibility(@PathVariable UUID menuId) {
        try {
            return ResponseEntity.ok(ApiResponse.success(sysMenuService.toggleMenuVisibility(menuId)));
        } catch (RuntimeException e) {
            throw new BusinessException(MessageCode.ENTITY_NOT_FOUND);
        }
    }
}
