package com.base.cms.repository.irepository;

import com.base.cms.model.SysUserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.UUID;
import java.util.List;

@Repository
public interface SysUserRoleRepository extends JpaRepository<SysUserRole, UUID> {
    java.util.Optional<SysUserRole> findByUserIdAndRoleId(java.util.UUID userId, java.util.UUID roleId);

    void deleteByUserId(UUID userId);

    @Query("select u.userId from SysUserRole u where u.roleId = :roleId")
    List<UUID> findUserIdsByRoleId(@Param("roleId") UUID roleId);

    @Query("select u.userId from SysUserRole u where u.roleId in :roleIds")
    List<UUID> findUserIdsByRoleIds(@Param("roleIds") List<UUID> roleIds);

    @Query("select u.userId from SysUserRole u join SysRoleMenu rm on u.roleId = rm.roleId where rm.menuId = :menuId")
    List<UUID> findUserIdsByMenuId(@Param("menuId") UUID menuId);
} 
