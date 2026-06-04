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

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests cho {@link SysRolePermissionServiceImpl}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SysRolePermissionServiceImpl — Unit Tests")
class SysRolePermissionServiceImplTest {

    @Mock private SysRoleRepository sysRoleRepository;
    @Mock private SysRolePermissionRepository rolePermissionRepository;
    @Mock private UserAffectedService userAffectedService;
    @Mock private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private SysRolePermissionServiceImpl service;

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

    // ─── assignPermissionsToRole ──────────────────────────────────────────────

    @Nested
    @DisplayName("assignPermissionsToRole()")
    class AssignPermissionsTests {

        @Test
        @DisplayName("Gán quyền thành công — xóa cũ, lưu mới, publish event")
        void assign_success() {
            UUID perm1 = UUID.randomUUID();
            UUID perm2 = UUID.randomUUID();

            AssignPermissionsRequest request = new AssignPermissionsRequest();
            request.setRoleId(roleId);
            request.setPermissionIds(List.of(perm1, perm2));

            List<UUID> affectedUsers = List.of(UUID.randomUUID());

            when(sysRoleRepository.findById(roleId)).thenReturn(Optional.of(normalRole));
            when(userAffectedService.getUserIdsByRole(roleId)).thenReturn(affectedUsers);

            service.assignPermissionsToRole(request);

            // Kiểm tra xóa quyền cũ
            verify(rolePermissionRepository).deleteByRoleId(roleId);
            // Kiểm tra lưu quyền mới
            ArgumentCaptor<List<SysRolePermission>> savedCaptor = ArgumentCaptor.forClass(List.class);
            verify(rolePermissionRepository).saveAll(savedCaptor.capture());
            assertThat(savedCaptor.getValue()).hasSize(2);
            // Kiểm tra event được publish
            ArgumentCaptor<UserCacheEvictEvent> eventCaptor = ArgumentCaptor.forClass(UserCacheEvictEvent.class);
            verify(eventPublisher).publishEvent(eventCaptor.capture());
            assertThat(eventCaptor.getValue().getUserIds()).containsExactlyElementsOf(affectedUsers);
        }

        @Test
        @DisplayName("Cho phép gán permission rỗng — chỉ xóa toàn bộ quyền cũ")
        void assign_withEmptyPermissions_onlyDeletesOld() {
            AssignPermissionsRequest request = new AssignPermissionsRequest();
            request.setRoleId(roleId);
            request.setPermissionIds(List.of()); // rỗng

            when(sysRoleRepository.findById(roleId)).thenReturn(Optional.of(normalRole));
            when(userAffectedService.getUserIdsByRole(roleId)).thenReturn(List.of());

            service.assignPermissionsToRole(request);

            verify(rolePermissionRepository).deleteByRoleId(roleId);
            verify(rolePermissionRepository, never()).saveAll(any());
        }

        @Test
        @DisplayName("Tự động loại bỏ permissionId trùng lặp khi gán")
        void assign_deduplicatesPermissions() {
            UUID permId = UUID.randomUUID();

            AssignPermissionsRequest request = new AssignPermissionsRequest();
            request.setRoleId(roleId);
            request.setPermissionIds(List.of(permId, permId, permId)); // 3 phần tử nhưng giống nhau

            when(sysRoleRepository.findById(roleId)).thenReturn(Optional.of(normalRole));
            when(userAffectedService.getUserIdsByRole(roleId)).thenReturn(List.of());

            service.assignPermissionsToRole(request);

            // Chỉ lưu 1 bản ghi sau khi dedup
            ArgumentCaptor<List<SysRolePermission>> savedCaptor = ArgumentCaptor.forClass(List.class);
            verify(rolePermissionRepository).saveAll(savedCaptor.capture());
            assertThat(savedCaptor.getValue()).hasSize(1);
        }

        @Test
        @DisplayName("Ném BusinessException khi role không tồn tại")
        void assign_throwsWhenRoleNotFound() {
            AssignPermissionsRequest request = new AssignPermissionsRequest();
            request.setRoleId(roleId);

            when(sysRoleRepository.findById(roleId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.assignPermissionsToRole(request))
                    .isInstanceOf(BusinessException.class)
                    .extracting("messageCode")
                    .isEqualTo(MessageCode.SYS_ROLE_NOT_FOUND);

            verify(rolePermissionRepository, never()).deleteByRoleId(any());
        }

        @Test
        @DisplayName("Ném BusinessException khi cố gán quyền cho system role")
        void assign_throwsForSystemRole() {
            AssignPermissionsRequest request = new AssignPermissionsRequest();
            request.setRoleId(systemRole.getId());

            when(sysRoleRepository.findById(systemRole.getId())).thenReturn(Optional.of(systemRole));

            assertThatThrownBy(() -> service.assignPermissionsToRole(request))
                    .isInstanceOf(BusinessException.class)
                    .extracting("messageCode")
                    .isEqualTo(MessageCode.SYS_ROLE_CANNOT_MODIFY_SYSTEM_ROLE_PERMISSIONS);

            verify(rolePermissionRepository, never()).deleteByRoleId(any());
        }
    }

    // ─── getPermissionsByRoleId ───────────────────────────────────────────────

    @Nested
    @DisplayName("getPermissionsByRoleId()")
    class GetPermissionsTests {

        @Test
        @DisplayName("Trả về danh sách quyền khi role tồn tại")
        void getPermissions_success() {
            SysPermissionResponse permResponse = new SysPermissionResponse();
            permResponse.setId(UUID.randomUUID());

            when(sysRoleRepository.existsById(roleId)).thenReturn(true);
            when(sysRoleRepository.findPermissionsByRoleId(roleId)).thenReturn(List.of(permResponse));

            List<SysPermissionResponse> result = service.getPermissionsByRoleId(roleId);

            assertThat(result).hasSize(1);
        }

        @Test
        @DisplayName("Ném BusinessException khi role không tồn tại")
        void getPermissions_throwsWhenRoleNotFound() {
            when(sysRoleRepository.existsById(roleId)).thenReturn(false);

            assertThatThrownBy(() -> service.getPermissionsByRoleId(roleId))
                    .isInstanceOf(BusinessException.class)
                    .extracting("messageCode")
                    .isEqualTo(MessageCode.SYS_ROLE_NOT_FOUND);

            verify(sysRoleRepository, never()).findPermissionsByRoleId(any());
        }
    }
}
