package com.base.cms.service.impl;

import com.base.cms.common.exception.BusinessException;
import com.base.cms.common.exception.MessageCode;
import com.base.cms.common.service.UserCacheEvictEvent;
import com.base.cms.dto.auth.ChangePasswordRequest;
import com.base.cms.dto.user.UserCreateRequest;
import com.base.cms.dto.user.UserInfoResponse;
import com.base.cms.dto.user.UserUpdateRequest;
import com.base.cms.mapper.UserMapper;
import com.base.cms.model.SysUser;
import com.base.cms.repository.irepository.SysRoleRepository;
import com.base.cms.repository.irepository.SysUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock private SysUserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private UserMapper userMapper;
    @Mock private SysRoleRepository sysRoleRepository;
    @Mock private ApplicationEventPublisher eventPublisher;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userRepository, passwordEncoder, userMapper, sysRoleRepository, eventPublisher);
    }

    @Test
    void createUser_WhenUsernameNotExists_ShouldReturnResponse() {
        UserCreateRequest request = new UserCreateRequest();
        request.setUsername("newuser");
        request.setPassword("pass");
        SysUser user = new SysUser();
        UserInfoResponse response = new UserInfoResponse();

        when(userRepository.existsByUsername(request.getUsername())).thenReturn(false);
        when(userMapper.toEntity(request)).thenReturn(user);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encoded");
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(response);

        UserInfoResponse result = userService.createUser(request);

        assertNotNull(result);
        verify(userRepository).save(user);
    }

    @Test
    void createUser_WhenUsernameExists_ShouldThrowException() {
        UserCreateRequest request = new UserCreateRequest();
        request.setUsername("existing");

        when(userRepository.existsByUsername(request.getUsername())).thenReturn(true);

        BusinessException exception = assertThrows(BusinessException.class, () -> userService.createUser(request));
        assertEquals(MessageCode.USERNAME_ALREADY_EXISTS, exception.getMessageCode());
    }

    @Test
    void updateUser_WhenExists_ShouldReturnResponse() {
        UserUpdateRequest request = new UserUpdateRequest();
        request.setId(UUID.randomUUID());
        SysUser user = new SysUser();
        user.setId(request.getId());

        when(userRepository.findById(request.getId())).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(new UserInfoResponse());

        UserInfoResponse result = userService.updateUser(request);

        assertNotNull(result);
        verify(eventPublisher).publishEvent(any(UserCacheEvictEvent.class));
    }

    @Test
    void getUserDetail_WhenNotFound_ShouldThrowException() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        BusinessException exception = assertThrows(BusinessException.class, () -> userService.getUserDetail(id));
        assertEquals(MessageCode.USER_NOT_FOUND, exception.getMessageCode());
    }

    @Test
    void changePassword_WhenOldPasswordWrong_ShouldThrowException() {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setUserId(UUID.randomUUID());
        request.setOldPassword("wrong");
        SysUser user = new SysUser();
        user.setPassword("correct_encoded");

        when(userRepository.findById(request.getUserId())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "correct_encoded")).thenReturn(false);

        BusinessException exception = assertThrows(BusinessException.class, () -> userService.changePassword(request));
        assertEquals(MessageCode.PASSWORD_CHANGE_FAILED, exception.getMessageCode());
    }
}
