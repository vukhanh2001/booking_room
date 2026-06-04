package com.base.cms.service.impl;

import com.base.cms.common.constant.SystemFlag;
import com.base.cms.common.exception.BusinessException;
import com.base.cms.common.exception.MessageCode;
import com.base.cms.common.service.UserAffectedService;
import com.base.cms.common.service.UserCacheEvictEvent;
import com.base.cms.dto.sysRole.SysRoleRequest;
import com.base.cms.dto.sysRole.SysRoleResponse;
import com.base.cms.mapper.SysRoleMapper;
import com.base.cms.model.SysRole;
import com.base.cms.model.SysUserRole;
import com.base.cms.repository.irepository.SysRoleRepository;
import com.base.cms.repository.irepository.SysUserRepository;
import com.base.cms.repository.irepository.SysUserRoleRepository;
import com.base.cms.dto.sysRole.AssignRolesRequest;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SysRoleServiceImpl — Unit Tests")
class SysRoleServiceImplTest {

    @Mock private SysRoleRepository sysRoleRepository;
    @Mock private SysUserRepository sysUserRepository;
    @Mock private SysUserRoleRepository sysUserRoleRepository;
    @Mock private SysRoleMapper sysRoleMapper;
    @Mock private UserAffectedService userAffectedService;
    @Mock private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private SysRoleServiceImpl sysRoleService;

    private UUID roleId;
    private SysRole normalRole;
    private SysRole systemRole;
    private SysRoleResponse roleResponse;

    @BeforeEach
    void setUp() {
        roleId = UUID.randomUUID();

        normalRole = new SysRole();
        normalRole.setId(roleId);
        normalRole.setCode("ROLE_USER");
        normalRole.setName("Người dùng thường");
        normalRole.setSystemFlag(SystemFlag.NORMAL);

        systemRole = new SysRole();
        systemRole.setId(UUID.randomUUID());
        systemRole.setCode("ROLE_ADMIN");
        systemRole.setSystemFlag(SystemFlag.SYSTEM);

        roleResponse = new SysRoleResponse();
        roleResponse.setId(roleId);
        roleResponse.setCode("ROLE_USER");
    }

    // ─── create ──────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("create()")
    class CreateTests {

        @Test
        @DisplayName("Tạo role thành công khi code chưa tồn tại")
        void create_success() {
            SysRoleRequest request = new SysRoleRequest();
            request.setCode("ROLE_USER");
            request.setName("Người dùng");

            when(sysRoleRepository.findByCodeIgnoreCase("ROLE_USER")).thenReturn(Optional.empty());
            when(sysRoleMapper.map(eq(request), any())).thenReturn(normalRole);
            when(sysRoleRepository.save(normalRole)).thenReturn(normalRole);
            when(sysRoleMapper.toResponse(eq(normalRole), any())).thenReturn(roleResponse);

            SysRoleResponse result = sysRoleService.create(request);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(roleId);
            verify(sysRoleRepository).save(any(SysRole.class));
        }

        @Test
        @DisplayName("Ném BusinessException khi code đã tồn tại")
        void create_throwsWhenCodeExists() {
            SysRoleRequest request = new SysRoleRequest();
            request.setCode("ROLE_USER");

            when(sysRoleRepository.findByCodeIgnoreCase("ROLE_USER"))
                    .thenReturn(Optional.of(normalRole));

            assertThatThrownBy(() -> sysRoleService.create(request))
                    .isInstanceOf(BusinessException.class)
                    .extracting("messageCode")
                    .isEqualTo(MessageCode.SYS_ROLE_CODE_ALREADY_EXISTS);
        }
    }

    // ─── update ──────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("update()")
    class UpdateTests {

        @Test
        @DisplayName("Cập nhật role thành công và publish cache evict event")
        void update_success_publishesEvent() {
            SysRoleRequest request = new SysRoleRequest();
            request.setId(roleId);
            request.setName("Người dùng v2");

            List<UUID> affectedUsers = List.of(UUID.randomUUID(), UUID.randomUUID());

            when(sysRoleRepository.findById(roleId)).thenReturn(Optional.of(normalRole));
            when(sysRoleRepository.save(normalRole)).thenReturn(normalRole);
            when(sysRoleMapper.toResponse(eq(normalRole), any())).thenReturn(roleResponse);
            when(userAffectedService.getUserIdsByRole(roleId)).thenReturn(affectedUsers);

            SysRoleResponse result = sysRoleService.update(request);

            assertThat(result).isNotNull();
            verify(sysRoleMapper).update(request, normalRole);
            // Kiểm tra event được publish với danh sách userId đúng
            ArgumentCaptor<UserCacheEvictEvent> eventCaptor = ArgumentCaptor.forClass(UserCacheEvictEvent.class);
            verify(eventPublisher).publishEvent(eventCaptor.capture());
            assertThat(eventCaptor.getValue().getUserIds()).containsExactlyElementsOf(affectedUsers);
        }

        @Test
        @DisplayName("Ném BusinessException khi roleId không tồn tại")
        void update_throwsWhenNotFound() {
            SysRoleRequest request = new SysRoleRequest();
            request.setId(roleId);

            when(sysRoleRepository.findById(roleId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> sysRoleService.update(request))
                    .isInstanceOf(BusinessException.class)
                    .extracting("messageCode")
                    .isEqualTo(MessageCode.SYS_ROLE_NOT_FOUND);
        }
    }

    // ─── delete ──────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("delete()")
    class DeleteTests {

        @Test
        @DisplayName("Xóa mềm thành công và publish cache evict event")
        void delete_success_publishesEvent() {
            List<UUID> affectedUsers = List.of(UUID.randomUUID());

            when(sysRoleRepository.findById(roleId)).thenReturn(Optional.of(normalRole));
            when(userAffectedService.getUserIdsByRole(roleId)).thenReturn(affectedUsers);

            sysRoleService.delete(roleId);

            verify(sysRoleRepository).softDeleteById(roleId);
            ArgumentCaptor<UserCacheEvictEvent> eventCaptor = ArgumentCaptor.forClass(UserCacheEvictEvent.class);
            verify(eventPublisher).publishEvent(eventCaptor.capture());
            assertThat(eventCaptor.getValue().getUserIds()).containsExactlyElementsOf(affectedUsers);
        }

        @Test
        @DisplayName("Ném BusinessException khi cố xóa system role")
        void delete_throwsForSystemRole() {
            when(sysRoleRepository.findById(systemRole.getId())).thenReturn(Optional.of(systemRole));

            assertThatThrownBy(() -> sysRoleService.delete(systemRole.getId()))
                    .isInstanceOf(BusinessException.class)
                    .extracting("messageCode")
                    .isEqualTo(MessageCode.SYS_ROLE_CANNOT_DELETE_SYSTEM_ROLE);

            verify(sysRoleRepository, never()).softDeleteById(any());
        }

        @Test
        @DisplayName("Ném BusinessException khi roleId không tồn tại")
        void delete_throwsWhenNotFound() {
            when(sysRoleRepository.findById(roleId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> sysRoleService.delete(roleId))
                    .isInstanceOf(BusinessException.class)
                    .extracting("messageCode")
                    .isEqualTo(MessageCode.SYS_ROLE_NOT_FOUND);
        }
    }

    // ─── findById ────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("findById()")
    class FindByIdTests {

        @Test
        @DisplayName("Trả về SysRoleResponse khi tìm thấy")
        void findById_success() {
            when(sysRoleRepository.findById(roleId)).thenReturn(Optional.of(normalRole));
            when(sysRoleMapper.toResponse(eq(normalRole), any())).thenReturn(roleResponse);

            SysRoleResponse result = sysRoleService.findById(roleId);

            assertThat(result.getId()).isEqualTo(roleId);
        }

        @Test
        @DisplayName("Ném BusinessException khi không tìm thấy")
        void findById_throwsWhenNotFound() {
            when(sysRoleRepository.findById(roleId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> sysRoleService.findById(roleId))
                    .isInstanceOf(BusinessException.class)
                    .extracting("messageCode")
                    .isEqualTo(MessageCode.SYS_ROLE_NOT_FOUND);
        }
    }

    // ─── findAll ─────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("findAll()")
    class FindAllTests {

        @Test
        @DisplayName("Trả về danh sách rỗng khi không có role nào")
        void findAll_returnsEmptyList() {
            when(sysRoleRepository.findAllWithFiltersAndSort(any())).thenReturn(Collections.emptyList());
            when(sysRoleMapper.toResponseList(any(), any())).thenReturn(Collections.emptyList());

            List<SysRoleResponse> result = sysRoleService.findAll();

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Trả về danh sách đầy đủ khi có dữ liệu")
        void findAll_returnsList() {
            when(sysRoleRepository.findAllWithFiltersAndSort(any())).thenReturn(List.of(normalRole));
            when(sysRoleMapper.toResponseList(any(), any())).thenReturn(List.of(roleResponse));

            List<SysRoleResponse> result = sysRoleService.findAll();

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getId()).isEqualTo(roleId);
        }
    }

    // ─── assignRolesToUser ───────────────────────────────────────────────────

    @Nested
    @DisplayName("assignRolesToUser()")
    class AssignRolesToUserTests {

        @Test
        @DisplayName("Gán role thành công và publish sự kiện evict cache")
        void assignRolesToUser_success() {
            AssignRolesRequest request = new AssignRolesRequest();
            request.setUserId(UUID.randomUUID());
            request.setRoleIds(List.of(UUID.randomUUID(), UUID.randomUUID()));

            when(sysUserRepository.existsById(request.getUserId())).thenReturn(true);

            sysRoleService.assignRolesToUser(request);

            verify(sysUserRoleRepository).deleteByUserId(request.getUserId());
            verify(sysUserRoleRepository).saveAll(any());
            
            ArgumentCaptor<UserCacheEvictEvent> eventCaptor = ArgumentCaptor.forClass(UserCacheEvictEvent.class);
            verify(eventPublisher).publishEvent(eventCaptor.capture());
            assertThat(eventCaptor.getValue().getUserIds()).containsExactly(request.getUserId());
        }

        @Test
        @DisplayName("Ném BusinessException khi userId không tồn tại")
        void assignRolesToUser_userNotFound() {
            AssignRolesRequest request = new AssignRolesRequest();
            request.setUserId(UUID.randomUUID());
            request.setRoleIds(List.of(UUID.randomUUID()));

            when(sysUserRepository.existsById(request.getUserId())).thenReturn(false);

            assertThatThrownBy(() -> sysRoleService.assignRolesToUser(request))
                    .isInstanceOf(BusinessException.class)
                    .extracting("messageCode")
                    .isEqualTo(MessageCode.USER_NOT_FOUND);
                    
            verify(sysUserRoleRepository, never()).deleteByUserId(any());
            verify(sysUserRoleRepository, never()).saveAll(any());
        }
    }
}
