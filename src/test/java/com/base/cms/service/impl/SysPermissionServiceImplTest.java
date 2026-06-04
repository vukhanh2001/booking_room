package com.base.cms.service.impl;

import com.base.cms.common.constant.SystemFlag;
import com.base.cms.common.dto.response.PageResponse;
import com.base.cms.common.exception.BusinessException;
import com.base.cms.common.exception.MessageCode;
import com.base.cms.common.service.UserAffectedService;
import com.base.cms.common.service.UserCacheEvictEvent;
import com.base.cms.dto.sysPermission.SysPermissionRequest;
import com.base.cms.dto.sysPermission.SysPermissionResponse;
import com.base.cms.dto.sysPermission.SysPermissionSearchDTO;
import com.base.cms.mapper.SysPermissionMapper;
import com.base.cms.model.SysPermission;
import com.base.cms.repository.irepository.SysPermissionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SysPermissionServiceImplTest {

    @Mock private SysPermissionRepository sysPermissionRepository;
    @Mock private SysPermissionMapper sysPermissionMapper;
    @Mock private ApplicationEventPublisher eventPublisher;
    @Mock private UserAffectedService userAffectedService;

    private SysPermissionServiceImpl sysPermissionService;

    @BeforeEach
    void setUp() {
        sysPermissionService = new SysPermissionServiceImpl(sysPermissionRepository, sysPermissionMapper, eventPublisher, userAffectedService);
    }

    @Test
    void create_WhenPermissionNotExists_ShouldReturnResponse() {
        SysPermissionRequest request = new SysPermissionRequest();
        request.setPermission("TEST_PERMISSION");
        SysPermission entity = new SysPermission();
        SysPermission savedEntity = new SysPermission();
        SysPermissionResponse response = new SysPermissionResponse();

        when(sysPermissionRepository.findByPermission(request.getPermission())).thenReturn(Optional.empty());
        when(sysPermissionMapper.map(eq(request), any())).thenReturn(entity);
        when(sysPermissionRepository.save(entity)).thenReturn(savedEntity);
        when(sysPermissionMapper.toResponse(eq(savedEntity), any())).thenReturn(response);

        SysPermissionResponse result = sysPermissionService.create(request);

        assertNotNull(result);
        assertEquals(SystemFlag.NORMAL.getValue(), entity.getSystemFlag());
        verify(sysPermissionRepository).save(entity);
    }

    @Test
    void create_WhenPermissionExists_ShouldThrowException() {
        SysPermissionRequest request = new SysPermissionRequest();
        request.setPermission("EXISTING");

        when(sysPermissionRepository.findByPermission(request.getPermission())).thenReturn(Optional.of(new SysPermission()));

        BusinessException exception = assertThrows(BusinessException.class, () -> sysPermissionService.create(request));
        assertEquals(MessageCode.SYS_PERMISSION_ALREADY_EXISTS, exception.getMessageCode());
    }

    @Test
    void update_WhenValid_ShouldReturnResponse() {
        UUID id = UUID.randomUUID();
        SysPermissionRequest request = new SysPermissionRequest();
        request.setId(id);
        request.setPermission("NEW_PERM");
        SysPermission existing = new SysPermission();
        existing.setId(id);
        existing.setSystemFlag(SystemFlag.NORMAL.getValue());

        when(sysPermissionRepository.findById(id)).thenReturn(Optional.of(existing));
        when(sysPermissionRepository.findByPermission(request.getPermission())).thenReturn(Optional.empty());
        when(sysPermissionRepository.save(existing)).thenReturn(existing);
        when(sysPermissionMapper.toResponse(eq(existing), any())).thenReturn(new SysPermissionResponse());

        SysPermissionResponse result = sysPermissionService.update(request);

        assertNotNull(result);
        verify(sysPermissionMapper).update(eq(request), eq(existing), any());
        verify(eventPublisher).publishEvent(any(UserCacheEvictEvent.class));
    }

    @Test
    void update_WhenSystemPermission_ShouldThrowException() {
        UUID id = UUID.randomUUID();
        SysPermissionRequest request = new SysPermissionRequest();
        request.setId(id);
        SysPermission existing = new SysPermission();
        existing.setSystemFlag(SystemFlag.SYSTEM.getValue());

        when(sysPermissionRepository.findById(id)).thenReturn(Optional.of(existing));

        BusinessException exception = assertThrows(BusinessException.class, () -> sysPermissionService.update(request));
        assertEquals(MessageCode.SYS_PERMISSION_CANNOT_MODIFY_SYSTEM_PERMISSION, exception.getMessageCode());
    }

    @Test
    void delete_WhenValid_ShouldCallSoftDelete() {
        UUID id = UUID.randomUUID();
        SysPermission entity = new SysPermission();
        entity.setSystemFlag(SystemFlag.NORMAL.getValue());

        when(sysPermissionRepository.findById(id)).thenReturn(Optional.of(entity));

        sysPermissionService.delete(id);

        verify(sysPermissionRepository).softDeleteById(id);
        verify(eventPublisher).publishEvent(any(UserCacheEvictEvent.class));
    }

    @Test
    void search_ShouldReturnPageResponse() {
        SysPermissionSearchDTO searchDTO = new SysPermissionSearchDTO();
        Page<SysPermission> entityPage = new PageImpl<>(Collections.emptyList());
        Page<SysPermissionResponse> responsePage = new PageImpl<>(Collections.emptyList());

        when(sysPermissionRepository.findAllWithFilters(searchDTO)).thenReturn(entityPage);
        when(sysPermissionMapper.mapPage(eq(entityPage), any())).thenReturn(responsePage);

        PageResponse<SysPermissionResponse> result = sysPermissionService.search(searchDTO);

        assertNotNull(result);
        verify(sysPermissionRepository).findAllWithFilters(searchDTO);
    }
}
