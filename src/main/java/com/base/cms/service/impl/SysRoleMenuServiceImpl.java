package com.base.cms.service.impl;

import com.base.cms.common.constant.SystemFlag;
import com.base.cms.common.exception.BusinessException;
import com.base.cms.common.exception.MessageCode;
import com.base.cms.common.service.UserAffectedService;
import com.base.cms.common.service.UserCacheEvictEvent;
import com.base.cms.dto.sysMenu.AssignMenusRequest;
import com.base.cms.dto.sysMenu.MenuResponse;
import com.base.cms.mapper.SysMenuMapper;
import com.base.cms.model.SysRole;
import com.base.cms.model.SysRoleMenu;
import com.base.cms.repository.irepository.SysMenuRepository;
import com.base.cms.repository.irepository.SysRoleMenuRepository;
import com.base.cms.repository.irepository.SysRoleRepository;
import com.base.cms.service.ISysRoleMenuService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SysRoleMenuServiceImpl implements ISysRoleMenuService {

    private final SysRoleRepository sysRoleRepository;
    private final SysRoleMenuRepository sysRoleMenuRepository;
    private final SysMenuRepository sysMenuRepository;
    private final SysMenuMapper sysMenuMapper;
    private final UserAffectedService userAffectedService;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public void assignMenusToRole(AssignMenusRequest request) {
        UUID roleId = Objects.requireNonNull(request.getRoleId(), "roleId must not be null");

        // Kiểm tra role tồn tại và không phải system role
        SysRole role = sysRoleRepository.findById(roleId)
                .orElseThrow(() -> new BusinessException(MessageCode.SYS_ROLE_NOT_FOUND));

        if (SystemFlag.SYSTEM.equals(role.getSystemFlag())) {
            throw new BusinessException(MessageCode.SYS_ROLE_CANNOT_MODIFY_SYSTEM_ROLE_PERMISSIONS);
        }

        // Xóa toàn bộ menu cũ rồi gán lại (overwrite)
        sysRoleMenuRepository.deleteByRoleId(roleId);

        if (request.getMenuIds() != null && !request.getMenuIds().isEmpty()) {
            // Dùng Set để loại bỏ menuId trùng lặp từ request
            List<SysRoleMenu> newMenus = new HashSet<>(request.getMenuIds()).stream()
                    .map(menuId -> new SysRoleMenu(null, roleId, menuId))
                    .collect(Collectors.toList());
            sysRoleMenuRepository.saveAll(newMenus);
        }

        // Xóa cache của các user bị ảnh hưởng
        List<UUID> affectedUserIds = userAffectedService.getUserIdsByRole(roleId);
        eventPublisher.publishEvent(new UserCacheEvictEvent(this, affectedUserIds));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuResponse> getMenusByRoleId(UUID roleId) {
        UUID safeId = Objects.requireNonNull(roleId, "roleId must not be null");
        if (!sysRoleRepository.existsById(safeId)) {
            throw new BusinessException(MessageCode.SYS_ROLE_NOT_FOUND);
        }

        List<UUID> menuIds = sysRoleMenuRepository.findByRoleId(safeId)
                .stream()
                .map(SysRoleMenu::getMenuId)
                .collect(Collectors.toList());

        List<com.base.cms.model.SysMenu> menus = sysMenuRepository.findAllById(menuIds);
        return sysMenuMapper.toResponseList(menus);
    }
}
