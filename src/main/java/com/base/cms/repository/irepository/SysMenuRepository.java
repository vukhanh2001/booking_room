package com.base.cms.repository.irepository;

import com.base.cms.dto.sysMenu.SysMenuSearchDTO;
import com.base.cms.model.SysMenu;
import com.base.cms.repository.base.BaseRepositoryCustom;
import com.base.cms.repository.custom.SysMenuRepositoryCustom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SysMenuRepository extends JpaRepository<SysMenu, UUID>, SysMenuRepositoryCustom, BaseRepositoryCustom<SysMenu, SysMenuSearchDTO> {
    Optional<SysMenu> findByName(String name);

    /**
     * Tìm menu theo loại menu và sắp xếp theo sort order.
     */
    List<SysMenu> findByMenuTypeOrderBySortOrderAsc(String menuType);

    /**
     * Tìm menu theo trạng thái visible.
     */
    List<SysMenu> findByVisibleOrderBySortOrderAsc(String visible);

    /**
     * Tìm kiếm menu theo tên hoặc path.
     */
    List<SysMenu> findByNameContainingIgnoreCaseOrPathContainingIgnoreCase(String name, String path);

    /**
     * Đếm số menu con trực tiếp của một parentId. Dùng để chặn xóa menu có con.
     * {@code isDelete=false} điều kiện để không tính các bản ghi đã xóa mềm.
     */
    long countByParentIdAndIsDeleteFalse(UUID parentId);
}
