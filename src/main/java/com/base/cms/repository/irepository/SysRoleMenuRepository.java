package com.base.cms.repository.irepository;

import com.base.cms.model.SysRoleMenu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SysRoleMenuRepository extends JpaRepository<SysRoleMenu, UUID> {
    Optional<SysRoleMenu> findByRoleIdAndMenuId(UUID roleId, UUID menuId);

    @Modifying
    @Query("DELETE FROM SysRoleMenu rm WHERE rm.roleId = :roleId")
    void deleteByRoleId(@Param("roleId") UUID roleId);

    List<SysRoleMenu> findByRoleId(UUID roleId);
}
