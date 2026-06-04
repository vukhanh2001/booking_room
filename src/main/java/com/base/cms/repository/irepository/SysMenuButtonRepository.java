package com.base.cms.repository.irepository;

import com.base.cms.model.SysMenuButton;
import com.base.cms.repository.base.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SysMenuButtonRepository extends BaseRepository<SysMenuButton, UUID> {

    List<SysMenuButton> findByMenuIdIn(List<UUID> menuIds);

    List<SysMenuButton> findByMenuIdOrderBySortOrderAsc(UUID menuId);

    boolean existsByMenuIdAndButtonKey(UUID menuId, String buttonKey);
}
