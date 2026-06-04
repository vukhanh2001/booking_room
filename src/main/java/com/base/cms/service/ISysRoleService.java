package com.base.cms.service;

import com.base.cms.common.dto.response.PageResponse;
import com.base.cms.dto.sysRole.AssignRolesRequest;
import com.base.cms.dto.sysRole.SysRoleRequest;
import com.base.cms.dto.sysRole.SysRoleResponse;
import com.base.cms.dto.sysRole.SysRoleSearchDTO;

import java.util.List;
import java.util.UUID;

// Các nghiệp vụ gán quyền/menu đã được tách sang ISysRolePermissionService và ISysRoleMenuService
public interface ISysRoleService {

    SysRoleResponse create(SysRoleRequest request);

    SysRoleResponse update(SysRoleRequest request);

    void delete(UUID id);

    SysRoleResponse findById(UUID id);

    List<SysRoleResponse> findAll();

    PageResponse<SysRoleResponse> search(SysRoleSearchDTO searchDTO);

    List<SysRoleResponse> getRoleInfoByUserId(UUID userId);

    void assignRolesToUser(AssignRolesRequest request);
}
