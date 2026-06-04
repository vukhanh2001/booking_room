package com.base.cms.service.impl;

import com.base.cms.common.constant.SystemFlag;
import com.base.cms.common.exception.BusinessException;
import com.base.cms.common.exception.MessageCode;
import com.base.cms.common.service.UserAffectedService;
import com.base.cms.common.service.UserCacheEvictEvent;
import com.base.cms.dto.sysMenu.AssignMenusRequest;
import com.base.cms.dto.sysMenu.MenuResponse;
import com.base.cms.mapper.SysMenuMapper;
import com.base.cms.model.SysMenu;
import com.base.cms.model.SysRole;
import com.base.cms.model.SysRoleMenu;
import com.base.cms.repository.irepository.SysMenuRepository;
import com.base.cms.repository.irepository.SysRoleMenuRepository;
import com.base.cms.repository.irepository.SysRoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests cho {@link SysRoleMenuServiceImpl}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SysRoleMenuServiceImpl — Unit Tests")
class SysRoleMenuServiceImplTest {

    @Mock private SysRoleRepository sysRoleRepository;
    @Mock private SysRoleMenuRepository sysRoleMenuRepository;
    @Mock private SysMenuRepository sysMenuRepository;
    @Mock private SysMenuMapper sysMenuMapper;
    @Mock private UserAffectedService userAffectedService;
    @Mock private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private SysRoleMenuServiceImpl service;

    private UUID roleId;
    private SysRole normalRole;
    private SysRole systemRole;

    @BeforeEach
    void setUp() {
        roleId = UUID.randomUUID();

        normalRole = new SysRole();
        normalRole.setId(roleId);
        normalRole.setSystemFlag(SystemFlag.NORMAL);

        systemRole = new SysRole();
        systemRole.setId(UUID.randomUUID());
        systemRole.setSystemFlag(SystemFlag.SYSTEM);
    }

    // ─── assignMenusToRole ───────────────────────────────────────────────────

    @Nested
    @DisplayName("assignMenusToRole()")
    class AssignMenusTests {

        @Test
        @DisplayName("Gán menu thành công — xóa cũ, lưu mới, publish event")
        void assign_success() {
            UUID menu1 = UUID.randomUUID();
            UUID menu2 = UUID.randomUUID();

            AssignMenusRequest request = new AssignMenusRequest();
            request.setRoleId(roleId);
            request.setMenuIds(List.of(menu1, menu2));

            List<UUID> affectedUsers = List.of(UUID.randomUUID());

            when(sysRoleRepository.findById(roleId)).thenReturn(Optional.of(normalRole));
            when(userAffectedService.getUserIdsByRole(roleId)).thenReturn(affectedUsers);

            service.assignMenusToRole(request);

            // Kiểm tra xóa menu cũ
            verify(sysRoleMenuRepository).deleteByRoleId(roleId);
            // Kiểm tra lưu menu mới
            ArgumentCaptor<List<SysRoleMenu>> savedCaptor = ArgumentCaptor.forClass(List.class);
            verify(sysRoleMenuRepository).saveAll(savedCaptor.capture());
            assertThat(savedCaptor.getValue()).hasSize(2);
            // Kiểm tra event được publish
            ArgumentCaptor<UserCacheEvictEvent> eventCaptor = ArgumentCaptor.forClass(UserCacheEvictEvent.class);
            verify(eventPublisher).publishEvent(eventCaptor.capture());
            assertThat(eventCaptor.getValue().getUserIds()).containsExactlyElementsOf(affectedUsers);
        }

        @Test
        @DisplayName("Cho phép gán menu rỗng — chỉ xóa toàn bộ menu cũ")
        void assign_withEmptyMenus_onlyDeletesOld() {
            AssignMenusRequest request = new AssignMenusRequest();
            request.setRoleId(roleId);
            request.setMenuIds(List.of());

            when(sysRoleRepository.findById(roleId)).thenReturn(Optional.of(normalRole));
            when(userAffectedService.getUserIdsByRole(roleId)).thenReturn(List.of());

            service.assignMenusToRole(request);

            verify(sysRoleMenuRepository).deleteByRoleId(roleId);
            verify(sysRoleMenuRepository, never()).saveAll(any());
        }

        @Test
        @DisplayName("Tự động loại bỏ menuId trùng lặp khi gán")
        void assign_deduplicatesMenuIds() {
            UUID menuId = UUID.randomUUID();

            AssignMenusRequest request = new AssignMenusRequest();
            request.setRoleId(roleId);
            request.setMenuIds(List.of(menuId, menuId, menuId));

            when(sysRoleRepository.findById(roleId)).thenReturn(Optional.of(normalRole));
            when(userAffectedService.getUserIdsByRole(roleId)).thenReturn(List.of());

            service.assignMenusToRole(request);

            ArgumentCaptor<List<SysRoleMenu>> savedCaptor = ArgumentCaptor.forClass(List.class);
            verify(sysRoleMenuRepository).saveAll(savedCaptor.capture());
            assertThat(savedCaptor.getValue()).hasSize(1);
        }

        @Test
        @DisplayName("Ném BusinessException khi role không tồn tại")
        void assign_throwsWhenRoleNotFound() {
            AssignMenusRequest request = new AssignMenusRequest();
            request.setRoleId(roleId);

            when(sysRoleRepository.findById(roleId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.assignMenusToRole(request))
                    .isInstanceOf(BusinessException.class)
                    .extracting("messageCode")
                    .isEqualTo(MessageCode.SYS_ROLE_NOT_FOUND);

            verify(sysRoleMenuRepository, never()).deleteByRoleId(any());
        }

        @Test
        @DisplayName("Ném BusinessException khi cố gán menu cho system role")
        void assign_throwsForSystemRole() {
            AssignMenusRequest request = new AssignMenusRequest();
            request.setRoleId(systemRole.getId());

            when(sysRoleRepository.findById(systemRole.getId())).thenReturn(Optional.of(systemRole));

            assertThatThrownBy(() -> service.assignMenusToRole(request))
                    .isInstanceOf(BusinessException.class)
                    .extracting("messageCode")
                    .isEqualTo(MessageCode.SYS_ROLE_CANNOT_MODIFY_SYSTEM_ROLE_PERMISSIONS);

            verify(sysRoleMenuRepository, never()).deleteByRoleId(any());
        }
    }

    // ─── getMenusByRoleId ────────────────────────────────────────────────────

    @Nested
    @DisplayName("getMenusByRoleId()")
    class GetMenusTests {

        @Test
        @DisplayName("Trả về danh sách menu khi role tồn tại")
        void getMenus_success() {
            UUID menuId = UUID.randomUUID();
            SysRoleMenu roleMenu = new SysRoleMenu(null, roleId, menuId);
            SysMenu menu = new SysMenu();
            menu.setId(menuId);
            MenuResponse menuResponse = new MenuResponse();
            menuResponse.setId(menuId);

            when(sysRoleRepository.existsById(roleId)).thenReturn(true);
            when(sysRoleMenuRepository.findByRoleId(roleId)).thenReturn(List.of(roleMenu));
            when(sysMenuRepository.findAllById(List.of(menuId))).thenReturn(List.of(menu));
            when(sysMenuMapper.toResponseList(any())).thenReturn(List.of(menuResponse));

            List<MenuResponse> result = service.getMenusByRoleId(roleId);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getId()).isEqualTo(menuId);
        }

        @Test
        @DisplayName("Trả về danh sách rỗng khi role chưa có menu nào")
        void getMenus_emptyWhenNoMenusAssigned() {
            when(sysRoleRepository.existsById(roleId)).thenReturn(true);
            when(sysRoleMenuRepository.findByRoleId(roleId)).thenReturn(Collections.emptyList());
            when(sysMenuRepository.findAllById(Collections.emptyList())).thenReturn(Collections.emptyList());
            when(sysMenuMapper.toResponseList(any())).thenReturn(Collections.emptyList());

            List<MenuResponse> result = service.getMenusByRoleId(roleId);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Ném BusinessException khi role không tồn tại")
        void getMenus_throwsWhenRoleNotFound() {
            when(sysRoleRepository.existsById(roleId)).thenReturn(false);

            assertThatThrownBy(() -> service.getMenusByRoleId(roleId))
                    .isInstanceOf(BusinessException.class)
                    .extracting("messageCode")
                    .isEqualTo(MessageCode.SYS_ROLE_NOT_FOUND);

            verify(sysRoleMenuRepository, never()).findByRoleId(any());
        }
    }
}
