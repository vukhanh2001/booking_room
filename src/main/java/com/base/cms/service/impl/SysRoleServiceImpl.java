package com.base.cms.service.impl;

import com.base.cms.common.constant.SystemFlag;
import com.base.cms.common.dto.response.PageResponse;
import com.base.cms.common.exception.BusinessException;
import com.base.cms.common.exception.MessageCode;
import com.base.cms.common.service.UserAffectedService;
import com.base.cms.common.service.UserCacheEvictEvent;
import com.base.cms.dto.sysRole.AssignRolesRequest;
import com.base.cms.dto.sysRole.SysRoleRequest;
import com.base.cms.dto.sysRole.SysRoleResponse;
import com.base.cms.dto.sysRole.SysRoleSearchDTO;
import com.base.cms.mapper.SysRoleMapper;
import com.base.cms.model.SysRole;
import com.base.cms.model.SysUserRole;
import com.base.cms.repository.irepository.SysRoleRepository;
import com.base.cms.repository.irepository.SysUserRepository;
import com.base.cms.repository.irepository.SysUserRoleRepository;
import com.base.cms.service.ISysRoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.cache.annotation.CacheEvict;

import static java.util.Objects.requireNonNull;

@Slf4j
@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl implements ISysRoleService {

    private final SysRoleRepository sysRoleRepository;
    private final SysUserRepository sysUserRepository;
    private final SysUserRoleRepository sysUserRoleRepository;
    private final SysRoleMapper sysRoleMapper;
    private final UserAffectedService userAffectedService;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public SysRoleResponse create(SysRoleRequest request) {
        // Kiểm tra code chưa tồn tại (case-insensitive)
        sysRoleRepository.findByCodeIgnoreCase(request.getCode()).ifPresent(role -> {
            throw new BusinessException(MessageCode.SYS_ROLE_CODE_ALREADY_EXISTS);
        });

        SysRole entity = sysRoleMapper.map(request, Collections.emptyMap());
        entity.setSystemFlag(SystemFlag.NORMAL);

        SysRole saved = sysRoleRepository.save(entity);
        return sysRoleMapper.toResponse(saved, Collections.emptyMap());
    }

    @Override
    @Transactional
    public SysRoleResponse update(SysRoleRequest request) {
        SysRole entity = sysRoleRepository.findById(request.getId())
                .orElseThrow(() -> new BusinessException(MessageCode.SYS_ROLE_NOT_FOUND));

        sysRoleMapper.update(request, entity);
        SysRole updated = sysRoleRepository.save(entity);

        // Xóa cache của các user bị ảnh hưởng
        List<UUID> affectedUserIds = userAffectedService.getUserIdsByRole(updated.getId());
        eventPublisher.publishEvent(new UserCacheEvictEvent(this, affectedUserIds));

        return sysRoleMapper.toResponse(updated, Collections.emptyMap());
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        SysRole roleToDelete = sysRoleRepository.findById(requireNonNull(id))
                .orElseThrow(() -> new BusinessException(MessageCode.SYS_ROLE_NOT_FOUND));

        // Không cho phép xóa system role
        if (SystemFlag.SYSTEM.equals(roleToDelete.getSystemFlag())) {
            throw new BusinessException(MessageCode.SYS_ROLE_CANNOT_DELETE_SYSTEM_ROLE);
        }

        sysRoleRepository.softDeleteById(requireNonNull(id));

        // Xóa cache của các user bị ảnh hưởng
        List<UUID> affectedUserIds = userAffectedService.getUserIdsByRole(requireNonNull(id));
        eventPublisher.publishEvent(new UserCacheEvictEvent(this, affectedUserIds));
    }

    @Override
    @Transactional(readOnly = true)
    public SysRoleResponse findById(UUID id) {
        return sysRoleRepository.findById(id)
                .map(entity -> sysRoleMapper.toResponse(entity, Collections.emptyMap()))
                .orElseThrow(() -> new BusinessException(MessageCode.SYS_ROLE_NOT_FOUND));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SysRoleResponse> findAll() {
        List<SysRole> entityList = sysRoleRepository.findAllWithFiltersAndSort(new SysRoleSearchDTO());
        return sysRoleMapper.toResponseList(entityList, Collections.emptyMap());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<SysRoleResponse> search(SysRoleSearchDTO searchDTO) {
        Page<SysRole> entityPage = sysRoleRepository.findAllWithFilters(searchDTO);
        Page<SysRoleResponse> responsePage = sysRoleMapper.mapPage(entityPage, Collections.emptyMap());
        return new PageResponse<>(responsePage);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "roles", key = "#userId")
    public List<SysRoleResponse> getRoleInfoByUserId(UUID userId) {
        return sysRoleRepository.getRoleInfoByUserId(userId);
    }

    @Transactional
    @Override
    @CacheEvict(value = "userInfo", key = "#request.userId")
    public void assignRolesToUser(AssignRolesRequest request) {
        UUID userId = request.getUserId();
        List<UUID> roleIds = request.getRoleIds() == null ? Collections.emptyList()
                : request.getRoleIds().stream().distinct().collect(Collectors.toList());

        if (!sysUserRepository.existsById(userId)) {
            throw new BusinessException(MessageCode.USER_NOT_FOUND);
        }

        sysUserRoleRepository.deleteByUserId(userId);

        if (!roleIds.isEmpty()) {
            List<SysUserRole> newUserRoles = roleIds.stream()
                    .map(roleId -> new SysUserRole(null, userId, roleId))
                    .collect(Collectors.toList());
            sysUserRoleRepository.saveAll(requireNonNull(newUserRoles));
        }
        
        eventPublisher.publishEvent(new UserCacheEvictEvent(this, List.of(userId)));
    }
}
