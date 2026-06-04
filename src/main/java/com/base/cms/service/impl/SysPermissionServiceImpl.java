package com.base.cms.service.impl;

import com.base.cms.common.constant.SystemFlag;
import com.base.cms.common.exception.BusinessException;
import com.base.cms.common.exception.MessageCode;

import com.base.cms.common.dto.response.PageResponse;
import com.base.cms.dto.sysPermission.SysPermissionRequest;
import com.base.cms.dto.sysPermission.SysPermissionResponse;
import com.base.cms.dto.sysPermission.SysPermissionSearchDTO;
import com.base.cms.mapper.SysPermissionMapper;
import com.base.cms.model.SysPermission;
import com.base.cms.model.auditing.AuditingEntity;
import com.base.cms.repository.irepository.SysPermissionRepository;
import com.base.cms.service.ISysPermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import com.base.cms.common.service.UserCacheEvictEvent;
import com.base.cms.common.service.UserAffectedService;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SysPermissionServiceImpl implements ISysPermissionService {

    private final SysPermissionRepository sysPermissionRepository;
    private final SysPermissionMapper sysPermissionMapper;

    private final ApplicationEventPublisher eventPublisher;
    private final UserAffectedService userAffectedService;

    @Autowired
    public SysPermissionServiceImpl(SysPermissionRepository sysPermissionRepository, SysPermissionMapper sysPermissionMapper, ApplicationEventPublisher eventPublisher, UserAffectedService userAffectedService) {
        this.sysPermissionRepository = sysPermissionRepository;
        this.sysPermissionMapper = sysPermissionMapper;
        this.eventPublisher = eventPublisher;
        this.userAffectedService = userAffectedService;
    }

    @Override
    @Transactional
    public SysPermissionResponse create(SysPermissionRequest request) {
        sysPermissionRepository.findByPermission(request.getPermission()).ifPresent(p -> {
            throw new BusinessException(MessageCode.SYS_PERMISSION_ALREADY_EXISTS);
        });

        SysPermission entity = sysPermissionMapper.map(request, Collections.emptyMap());
        entity.setSystemFlag(SystemFlag.NORMAL.getValue());

        SysPermission saved = sysPermissionRepository.save(entity);
        return sysPermissionMapper.toResponse(saved, Collections.emptyMap());
    }

    @Override
    @Transactional
    public SysPermissionResponse update(SysPermissionRequest request) {
        SysPermission existing = sysPermissionRepository.findById(request.getId())
                .orElseThrow(() -> new BusinessException(MessageCode.SYS_PERMISSION_NOT_FOUND));

        if (SystemFlag.SYSTEM.getValue().equals(existing.getSystemFlag())) {
            throw new BusinessException(MessageCode.SYS_PERMISSION_CANNOT_MODIFY_SYSTEM_PERMISSION);
        }

        sysPermissionRepository.findByPermission(request.getPermission()).ifPresent(permissionWithSameCode -> {
            if (!permissionWithSameCode.getId().equals(existing.getId())) {
                throw new BusinessException(MessageCode.SYS_PERMISSION_ALREADY_EXISTS);
            }
        });

        sysPermissionMapper.update(request, existing, Collections.emptyMap());

        SysPermission updated = sysPermissionRepository.save(existing);
        
        List<UUID> affectedUserIds = userAffectedService.getUserIdsByPermission(updated.getId());
        eventPublisher.publishEvent(new UserCacheEvictEvent(this, affectedUserIds));
        
        return sysPermissionMapper.toResponse(updated, Collections.emptyMap());
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        SysPermission permissionToDelete = sysPermissionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(MessageCode.SYS_PERMISSION_NOT_FOUND));

        if (SystemFlag.SYSTEM.getValue().equals(permissionToDelete.getSystemFlag())) {
            throw new BusinessException(MessageCode.SYS_PERMISSION_CANNOT_DELETE_SYSTEM_PERMISSION);
        }

        sysPermissionRepository.softDeleteById(id);
        // Xóa cache cho các user bị ảnh hưởng
        List<UUID> affectedUserIds = userAffectedService.getUserIdsByPermission(id);
        eventPublisher.publishEvent(new UserCacheEvictEvent(this, affectedUserIds));
    }

    @Transactional
    @Override
    public void deleteBatch(List<UUID> ids) {
        List<SysPermission> permissionsToDelete = sysPermissionRepository.findAllById(ids);
        if (permissionsToDelete.size() != ids.size()) {
            throw new BusinessException(MessageCode.SYS_PERMISSION_NOT_FOUND);
        }
        permissionsToDelete.forEach(this::checkNotSystemPermission);
        sysPermissionRepository.softDeleteByIds(permissionsToDelete.stream().map(AuditingEntity::getId).collect(Collectors.toList()));
    }



    @Override
    @Transactional(readOnly = true)
    public Optional<SysPermissionResponse> findById(UUID id) {
        return sysPermissionRepository.findById(id)
                .map(entity -> sysPermissionMapper.toResponse(entity, Collections.emptyMap()));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<SysPermissionResponse> search(SysPermissionSearchDTO searchDTO) {
        Page<SysPermission> entityPage = sysPermissionRepository.findAllWithFilters(searchDTO);
        Page<SysPermissionResponse> responsePage = sysPermissionMapper.mapPage(entityPage, Collections.emptyMap());
        return new PageResponse<>(responsePage);
    }

    /**
     * Checks if a permission is a system-level permission.
     *
     * @param permission The permission to check.
     */
    private void checkNotSystemPermission(SysPermission permission) {
        if (SystemFlag.SYSTEM.getValue().equals(permission.getSystemFlag())) {
            throw new BusinessException(MessageCode.SYS_PERMISSION_CANNOT_DELETE_SYSTEM_PERMISSION);
        }
    }


    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "permissions", key = "#userId")
    public List<String> getPermissionInfoByUserId(UUID userId) {
        return sysPermissionRepository.getPermissionInfoByUserId(userId);
    }
    
    // warmUpPermissionCache is no longer needed
}
