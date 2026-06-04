package com.base.cms.repository.custom;

import com.base.cms.common.constant.LockFlag;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.List;
import java.util.UUID;

@NoRepositoryBean
public interface SysUserRepositoryCustom {
    int updateLockStatusForIds(List<UUID> ids, LockFlag lockFlag);
}
