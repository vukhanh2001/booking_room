package com.base.cms.repository.irepository;

import com.base.cms.dto.sysRole.SysRoleSearchDTO;
import com.base.cms.model.SysRole;
import com.base.cms.repository.base.BaseRepository;
import com.base.cms.repository.base.BaseRepositoryCustom;
import com.base.cms.repository.custom.SysRoleRepositoryCustom;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SysRoleRepository extends BaseRepository<SysRole, UUID>, BaseRepositoryCustom<SysRole, SysRoleSearchDTO>, SysRoleRepositoryCustom {
    Optional<SysRole> findByCode(String code);

    Optional<SysRole> findByCodeIgnoreCase(String code);

    boolean existsByCode(String code);

} 
