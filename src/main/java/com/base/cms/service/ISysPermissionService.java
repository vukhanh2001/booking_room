package com.base.cms.service;

import com.base.cms.common.dto.response.PageResponse;
import com.base.cms.dto.sysPermission.SysPermissionRequest;
import com.base.cms.dto.sysPermission.SysPermissionResponse;
import com.base.cms.dto.sysPermission.SysPermissionSearchDTO;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ISysPermissionService {
    SysPermissionResponse create(SysPermissionRequest request);

    SysPermissionResponse update(SysPermissionRequest request);

    void delete(UUID id);

    @Transactional
    void deleteBatch(List<UUID> ids);

    Optional<SysPermissionResponse> findById(UUID id);


    PageResponse<SysPermissionResponse> search(SysPermissionSearchDTO searchDTO);

    List<String> getPermissionInfoByUserId(UUID userId);
}
