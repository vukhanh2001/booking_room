package com.base.cms.repository.irepository;

import com.base.cms.dto.user.SysUserSearchDTO;
import com.base.cms.model.SysUser;
import com.base.cms.repository.base.BaseRepository;
import com.base.cms.repository.base.BaseRepositoryCustom;
import com.base.cms.repository.custom.SysUserRepositoryCustom;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SysUserRepository extends BaseRepository<SysUser, UUID>, BaseRepositoryCustom<SysUser, SysUserSearchDTO>, SysUserRepositoryCustom {
    Optional<SysUser> findByUsername(String s);

    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}
