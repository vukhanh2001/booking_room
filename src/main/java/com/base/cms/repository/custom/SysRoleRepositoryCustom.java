package com.base.cms.repository.custom;

import com.base.cms.dto.sysPermission.SysPermissionResponse;
import com.base.cms.dto.sysRole.SysRoleResponse;
import com.base.cms.dto.userRole.UserRoleProjection;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@NoRepositoryBean
public interface SysRoleRepositoryCustom {
    List<SysRoleResponse> getRoleInfoByUserId(UUID userId);
    Map<UUID, List<SysRoleResponse>> getRoleInfoByUserIds(List<UUID> userIds);

    List<SysPermissionResponse> findPermissionsByRoleId(UUID roleId);

    List<UserRoleProjection> findUserRolesByUserIds(List<UUID> userIds);

    List<UUID> findIdsByCodeIn(List<String> roleCodes);
} 
