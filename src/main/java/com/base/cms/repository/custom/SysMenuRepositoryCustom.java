package com.base.cms.repository.custom;

import com.base.cms.dto.sysMenu.MenuResponse;
import org.springframework.data.repository.NoRepositoryBean;
import java.util.List;
import java.util.UUID;
import java.util.Map;

@NoRepositoryBean
public interface SysMenuRepositoryCustom {
    List<MenuResponse> getMenuInfoByUserId(UUID userId);
    Map<UUID, List<MenuResponse>> getMenuInfoByUserIds(List<UUID> userIds);
} 
