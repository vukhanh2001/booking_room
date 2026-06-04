package com.base.cms.repository.irepository;

import com.base.cms.dto.sysPermission.SysPermissionSearchDTO;
import com.base.cms.model.SysPermission;
import com.base.cms.repository.base.BaseRepository;
import com.base.cms.repository.base.BaseRepositoryCustom;
import com.base.cms.repository.custom.SysPermissionRepositoryCustom;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface SysPermissionRepository extends BaseRepository<SysPermission, UUID>, BaseRepositoryCustom<SysPermission, SysPermissionSearchDTO>, SysPermissionRepositoryCustom {
    Optional<SysPermission> findByPermission(String permission);
} 
