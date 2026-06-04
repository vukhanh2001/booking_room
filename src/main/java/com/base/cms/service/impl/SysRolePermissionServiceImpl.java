package com.base.cms.service.impl;

import com.base.cms.common.constant.SystemFlag;
import com.base.cms.common.exception.BusinessException;
import com.base.cms.common.exception.MessageCode;
import com.base.cms.common.service.UserAffectedService;
import com.base.cms.common.service.UserCacheEvictEvent;
import com.base.cms.dto.sysPermission.SysPermissionResponse;
import com.base.cms.dto.sysRole.AssignPermissionsRequest;
import com.base.cms.model.SysRole;
import com.base.cms.model.SysRolePermission;
import com.base.cms.repository.irepository.SysRolePermissionRepository;
import com.base.cms.repository.irepository.SysRoleRepository;
import com.base.cms.service.ISysRolePermissionService;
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
public class SysRolePermissionServiceImpl implements ISysRolePermissionService {

    private final SysRoleRepository sysRoleRepository;
    private final SysRolePermissionRepository rolePermissionRepository;
    private final UserAffectedService userAffectedService;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public void assignPermissionsToRole(AssignPermissionsRequest request) {
        UUID roleId = Objects.requireNonNull(request.getRoleId(), "roleId must not be null");

        // Kiểm tra role tồn tại và không phải system role
        SysRole role = sysRoleRepository.findById(roleId)
                .orElseThrow(() -> new BusinessException(MessageCode.SYS_ROLE_NOT_FOUND));

        if (SystemFlag.SYSTEM.equals(role.getSystemFlag())) {
            throw new BusinessException(MessageCode.SYS_ROLE_CANNOT_MODIFY_SYSTEM_ROLE_PERMISSIONS);
        }

        // Xóa toàn bộ quyền cũ rồi gán lại (overwrite)
        rolePermissionRepository.deleteByRoleId(roleId);

        if (request.getPermissionIds() != null && !request.getPermissionIds().isEmpty()) {
            // Dùng Set để loại bỏ permissionId trùng lặp từ request
            List<SysRolePermission> newPermissions = new HashSet<>(request.getPermissionIds()).stream()
                    .map(permissionId -> new SysRolePermission(null, roleId, permissionId))
                    .collect(Collectors.toList());
            rolePermissionRepository.saveAll(newPermissions);
        }

        // Xóa cache của các user bị ảnh hưởng
        List<UUID> affectedUserIds = userAffectedService.getUserIdsByRole(roleId);
        eventPublisher.publishEvent(new UserCacheEvictEvent(this, affectedUserIds));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SysPermissionResponse> getPermissionsByRoleId(UUID roleId) {
        UUID safeId = Objects.requireNonNull(roleId, "roleId must not be null");
        if (!sysRoleRepository.existsById(safeId)) {
            throw new BusinessException(MessageCode.SYS_ROLE_NOT_FOUND);
        }
        return sysRoleRepository.findPermissionsByRoleId(safeId);
    }
}
