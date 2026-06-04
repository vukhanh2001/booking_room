package com.base.cms.service;

import com.base.cms.dto.sysMenu.AssignMenusRequest;
import com.base.cms.dto.sysMenu.MenuResponse;

import java.util.List;
import java.util.UUID;

public interface ISysRoleMenuService {

    void assignMenusToRole(AssignMenusRequest request);

    List<MenuResponse> getMenusByRoleId(UUID roleId);
}
