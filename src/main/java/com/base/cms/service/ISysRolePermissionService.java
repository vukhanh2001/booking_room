package com.base.cms.service;

import com.base.cms.dto.sysPermission.SysPermissionResponse;
import com.base.cms.dto.sysRole.AssignPermissionsRequest;

import java.util.List;
import java.util.UUID;

public interface ISysRolePermissionService {

    void assignPermissionsToRole(AssignPermissionsRequest request);

    List<SysPermissionResponse> getPermissionsByRoleId(UUID roleId);
}
