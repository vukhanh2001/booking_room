package com.base.cms.service;

import com.base.cms.common.dto.request.SwapOrderRequest;
import com.base.cms.dto.sysMenu.MenuCreateRequest;
import com.base.cms.dto.sysMenu.MenuResponse;
import com.base.cms.dto.sysMenu.MenuUpdateRequest;
import com.base.cms.dto.sysMenu.SysMenuSearchDTO;
import com.base.cms.model.SysMenu;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

public interface ISysMenuService {

    /**
     * Lấy menu của user dưới dạng <b>tree flat</b> (list root, mỗi root đệ quy children).
     * Phục vụ render sidebar.
     */
    List<MenuResponse> getMenuInfoByUserId(UUID userId);

    /**
     * Trả subtree (tree flat) từ một parent. {@code parentId == null} → toàn bộ cây từ root.
     */
    List<MenuResponse> getMenuByParentId(UUID parentId);

    /**
     * Trả toàn bộ cây menu của hệ thống — root + đệ quy children.
     */
    List<MenuResponse> getRootMenus();

    boolean hasMenuAccess(UUID userId, UUID menuId);

    // --- Legacy: giữ signature để không phá unit test, ít dùng. ---
    SysMenu save(SysMenu menu);
    void delete(UUID menuId);

    SysMenu updateSortOrder(SwapOrderRequest request);

    /**
     * Lấy danh sách menu theo loại — flat list nguyên entity (cho tooling/internal).
     */
    List<SysMenu> getMenusByType(String menuType);

    SysMenu toggleMenuVisibility(UUID menuId);

    /**
     * Tree menu phân trang theo root nodes. Mỗi item trong page là 1 root, kèm subtree.
     * Phục vụ admin tree-table.
     */
    @Transactional(readOnly = true)
    Page<MenuResponse> getMenuTree(SysMenuSearchDTO searchDTO);

    /**
     * Tree menu toàn bộ, không phân trang. Phục vụ tree-select chọn parent khi tạo/sửa menu.
     */
    @Transactional(readOnly = true)
    List<MenuResponse> getMenuTreeFlat(SysMenuSearchDTO searchDTO);

    // --- CRUD nghiệp vụ mới ---

    /**
     * Tạo menu mới. Validate parent tồn tại + tên không trùng.
     */
    MenuResponse createMenu(MenuCreateRequest req);

    /**
     * Cập nhật partial. Nếu request có parentId khác hiện tại → kiểm cycle.
     */
    MenuResponse updateMenu(UUID id, MenuUpdateRequest req);

    /**
     * Xóa mềm. <b>Reject</b> nếu menu còn con (không cascade).
     */
    void deleteMenu(UUID id);

    /**
     * Lấy chi tiết 1 menu — children = empty list (single node, không build subtree).
     */
    MenuResponse getMenuById(UUID id);
}
