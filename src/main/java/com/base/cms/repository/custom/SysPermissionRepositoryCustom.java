package com.base.cms.repository.custom;

import com.base.cms.dto.sysPermission.SysPermissionResponse;

import java.util.List;
import java.util.UUID;
import java.util.Map;

public interface SysPermissionRepositoryCustom {
    List<SysPermissionResponse> getPermissionInfoByRoleId(UUID roleId);
    List<String> getPermissionInfoByUserId(UUID userId);
    List<String> getRoleCodesByUserId(UUID userId);
    Map<UUID, List<SysPermissionResponse>> getPermissionInfoByUserIds(List<UUID> userIds);
}
