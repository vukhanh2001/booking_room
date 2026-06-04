package com.base.cms.service.impl;

import com.base.cms.common.constant.Visible;
import com.base.cms.common.exception.BusinessException;
import com.base.cms.common.exception.MessageCode;
import com.base.cms.common.service.UserAffectedService;
import com.base.cms.common.service.UserCacheEvictEvent;
import com.base.cms.dto.sysMenu.MenuCreateRequest;
import com.base.cms.dto.sysMenu.MenuResponse;
import com.base.cms.dto.sysMenu.MenuUpdateRequest;
import com.base.cms.mapper.SysMenuMapper;
import com.base.cms.model.SysMenu;
import com.base.cms.repository.irepository.SysMenuRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SysMenuServiceImplTest {

    @Mock private SysMenuRepository sysMenuRepository;
    @Mock private SysMenuMapper sysMenuMapper;
    @Mock private ApplicationEventPublisher eventPublisher;
    @Mock private UserAffectedService userAffectedService;

    private SysMenuServiceImpl sysMenuService;

    @BeforeEach
    void setUp() {
        sysMenuService = new SysMenuServiceImpl(sysMenuRepository, sysMenuMapper, eventPublisher, userAffectedService);
    }

    @Test
    void getMenuInfoByUserId_ShouldBuildTreeFromFlatList() {
        UUID userId = UUID.randomUUID();
        when(sysMenuRepository.getMenuInfoByUserId(userId)).thenReturn(Collections.emptyList());

        List<MenuResponse> result = sysMenuService.getMenuInfoByUserId(userId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(sysMenuRepository).getMenuInfoByUserId(userId);
    }

    @Test
    void save_ShouldSaveAndPublishEvent() {
        SysMenu menu = new SysMenu();
        menu.setId(UUID.randomUUID());
        List<UUID> affectedIds = Collections.singletonList(UUID.randomUUID());

        when(sysMenuRepository.save(menu)).thenReturn(menu);
        when(userAffectedService.getUserIdsByMenu(menu.getId())).thenReturn(affectedIds);

        SysMenu result = sysMenuService.save(menu);

        assertNotNull(result);
        verify(eventPublisher).publishEvent(any(UserCacheEvictEvent.class));
        verify(sysMenuRepository).save(menu);
    }

    @Test
    void delete_ShouldPublishEventAndDelete() {
        UUID menuId = UUID.randomUUID();
        List<UUID> affectedIds = Collections.singletonList(UUID.randomUUID());

        when(userAffectedService.getUserIdsByMenu(menuId)).thenReturn(affectedIds);

        sysMenuService.delete(menuId);

        verify(eventPublisher).publishEvent(any(UserCacheEvictEvent.class));
        verify(sysMenuRepository).deleteById(menuId);
    }

    @Test
    void toggleMenuVisibility_ShouldToggleAndSave() {
        UUID menuId = UUID.randomUUID();
        SysMenu menu = new SysMenu();
        menu.setId(menuId);
        menu.setVisible(Visible.DISPLAY.getValue());

        when(sysMenuRepository.findById(menuId)).thenReturn(Optional.of(menu));
        when(sysMenuRepository.save(menu)).thenReturn(menu);

        SysMenu result = sysMenuService.toggleMenuVisibility(menuId);

        assertEquals(Visible.HIDDEN.getValue(), result.getVisible());
        verify(sysMenuRepository).save(menu);
    }

    @Test
    void toggleMenuVisibility_WhenNotFound_ShouldThrowException() {
        UUID menuId = UUID.randomUUID();
        when(sysMenuRepository.findById(menuId)).thenReturn(Optional.empty());

        BusinessException exception = assertThrows(BusinessException.class,
                () -> sysMenuService.toggleMenuVisibility(menuId));
        assertEquals(MessageCode.MENU_NOT_FOUND, exception.getMessageCode());
    }

    // ============================================================
    // CRUD nghiệp vụ mới
    // ============================================================

    @Test
    void createMenu_WhenParentNotFound_ShouldThrow() {
        MenuCreateRequest req = new MenuCreateRequest();
        req.setName("X");
        req.setMenuType("MENU");
        req.setParentId(UUID.randomUUID());

        when(sysMenuRepository.findById(req.getParentId())).thenReturn(Optional.empty());

        BusinessException ex = assertThrows(BusinessException.class, () -> sysMenuService.createMenu(req));
        assertEquals(MessageCode.MENU_PARENT_NOT_FOUND, ex.getMessageCode());
    }

    @Test
    void createMenu_WhenNameDuplicated_ShouldThrow() {
        MenuCreateRequest req = new MenuCreateRequest();
        req.setName("Existing");
        req.setMenuType("MENU");

        SysMenu existing = new SysMenu();
        existing.setIsDelete(false);
        when(sysMenuRepository.findByName("Existing")).thenReturn(Optional.of(existing));

        BusinessException ex = assertThrows(BusinessException.class, () -> sysMenuService.createMenu(req));
        assertEquals(MessageCode.MENU_NAME_DUPLICATED, ex.getMessageCode());
    }

    @Test
    void updateMenu_WhenParentIsSelf_ShouldThrowCycle() {
        UUID id = UUID.randomUUID();
        MenuUpdateRequest req = new MenuUpdateRequest();
        req.setParentId(id);

        SysMenu entity = new SysMenu();
        entity.setId(id);
        when(sysMenuRepository.findById(id)).thenReturn(Optional.of(entity));

        BusinessException ex = assertThrows(BusinessException.class, () -> sysMenuService.updateMenu(id, req));
        assertEquals(MessageCode.MENU_CYCLE_DETECTED, ex.getMessageCode());
    }

    @Test
    void updateMenu_WhenParentInDescendants_ShouldThrowCycle() {
        UUID id = UUID.randomUUID();
        UUID descendantId = UUID.randomUUID();
        MenuUpdateRequest req = new MenuUpdateRequest();
        req.setParentId(descendantId);

        SysMenu entity = new SysMenu();
        entity.setId(id);
        when(sysMenuRepository.findById(id)).thenReturn(Optional.of(entity));
        when(sysMenuRepository.findById(descendantId)).thenReturn(Optional.of(new SysMenu()));
        when(sysMenuRepository.wouldCreateCycle(id, descendantId)).thenReturn(true);

        BusinessException ex = assertThrows(BusinessException.class, () -> sysMenuService.updateMenu(id, req));
        assertEquals(MessageCode.MENU_CYCLE_DETECTED, ex.getMessageCode());
    }

    @Test
    void deleteMenu_WhenHasChildren_ShouldReject() {
        UUID id = UUID.randomUUID();
        SysMenu entity = new SysMenu();
        entity.setId(id);
        when(sysMenuRepository.findById(id)).thenReturn(Optional.of(entity));
        when(sysMenuRepository.countByParentIdAndIsDeleteFalse(id)).thenReturn(2L);

        BusinessException ex = assertThrows(BusinessException.class, () -> sysMenuService.deleteMenu(id));
        assertEquals(MessageCode.MENU_HAS_CHILDREN, ex.getMessageCode());
        verify(sysMenuRepository, never()).softDeleteById(id);
    }

    @Test
    void deleteMenu_WhenNoChildren_ShouldSoftDelete() {
        UUID id = UUID.randomUUID();
        SysMenu entity = new SysMenu();
        entity.setId(id);
        when(sysMenuRepository.findById(id)).thenReturn(Optional.of(entity));
        when(sysMenuRepository.countByParentIdAndIsDeleteFalse(id)).thenReturn(0L);
        when(userAffectedService.getUserIdsByMenu(id)).thenReturn(Collections.emptyList());

        sysMenuService.deleteMenu(id);

        verify(sysMenuRepository).softDeleteById(id);
    }
}
