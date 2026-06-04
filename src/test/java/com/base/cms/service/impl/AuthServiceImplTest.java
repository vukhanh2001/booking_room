package com.base.cms.service.impl;

import com.base.cms.common.constant.LockFlag;
import com.base.cms.common.exception.BusinessException;
import com.base.cms.common.security.JwtTokenProvider;
import com.base.cms.common.security.TokenClaims;
import com.base.cms.dto.auth.LoginRequest;
import com.base.cms.dto.auth.LoginResponse;
import com.base.cms.model.SysUser;
import com.base.cms.repository.irepository.SysUserRepository;
import com.base.cms.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock private JwtTokenProvider jwtTokenProvider;
    @Mock private SysUserRepository userRepository;
    @Mock private IUserService userService;
    @Mock private UserAuthCacheService userAuthCacheService;
    @Mock private SessionManagerService sessionManagerService;
    @Mock private AuthResponseBuilder authResponseBuilder;
    @Mock private ITokenBlacklistService tokenBlacklistService;
    @Mock private ISysPermissionService permissionService;
    @Mock private ISysMenuService menuService;

    private AuthServiceImpl authService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(
            jwtTokenProvider, userService, userRepository, 
            userAuthCacheService, sessionManagerService, authResponseBuilder,
            tokenBlacklistService, permissionService, menuService
        );
    }

    @Test
    void login_Success_ShouldReturnResponse() {
        LoginRequest request = new LoginRequest("admin", "password123");
        SysUser user = new SysUser();
        UUID userId = UUID.randomUUID();
        user.setId(userId);
        user.setUsername("admin");
        user.setPassword(passwordEncoder.encode("password123"));
        user.setFailedLoginAttempts(0);
        user.setLockFlag(LockFlag.NORMAL.getValue());

        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));
        when(jwtTokenProvider.generateAccessToken(anyString(), any())).thenReturn("access-token");
        when(jwtTokenProvider.generateRefreshToken(anyString(), any())).thenReturn("refresh-token");
        when(authResponseBuilder.buildResponse(any(), anyString(), anyString()))
            .thenReturn(new LoginResponse("access-token", "refresh-token", null, null));

        LoginResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("access-token", response.getToken());
        verify(userRepository).save(user);
    }

    @Test
    void login_FailedPassword_ShouldIncrementAttempts() {
        LoginRequest request = new LoginRequest("admin", "wrong-password");
        SysUser user = new SysUser();
        user.setUsername("admin");
        user.setPassword(passwordEncoder.encode("password123"));
        user.setFailedLoginAttempts(0);
        user.setLockFlag(LockFlag.NORMAL.getValue());

        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));

        assertThrows(BusinessException.class, () -> authService.login(request));
        assertEquals(1, user.getFailedLoginAttempts());
        verify(userRepository).save(user);
    }

    @Test
    void logout_ShouldBlacklistTokenAndClearSession() {
        String authHeader = "Bearer valid-token";
        UUID userId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();
        TokenClaims claims = new TokenClaims(userId.toString(), sessionId, Instant.now().plusSeconds(3600));

        when(jwtTokenProvider.parseToken("valid-token")).thenReturn(Optional.of(claims));

        authService.logout(authHeader);

        verify(sessionManagerService).deleteSession(sessionId);
        verify(tokenBlacklistService).blacklistToken(eq("valid-token"), anyLong());
        verify(userAuthCacheService).clearCache(userId);
    }

    @Test
    void refreshToken_Success_ShouldReturnTokenOnlyResponse() {
        String refreshToken = "valid-refresh-token";
        UUID userId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();
        SysUser user = new SysUser();
        user.setId(userId);
        user.setLockFlag(LockFlag.NORMAL.getValue());

        TokenClaims claims = new TokenClaims(userId.toString(), sessionId, Instant.now().plusSeconds(3600));

        when(sessionManagerService.validateRefreshToken(refreshToken)).thenReturn(true);
        when(jwtTokenProvider.parseToken(refreshToken)).thenReturn(Optional.of(claims));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        
        // Mock token generation for refresh flow
        when(jwtTokenProvider.generateAccessToken(anyString(), any())).thenReturn("new-access");
        when(jwtTokenProvider.generateRefreshToken(anyString(), any())).thenReturn("new-refresh");
        
        when(authResponseBuilder.buildTokenOnlyResponse(anyString(), anyString()))
            .thenReturn(new LoginResponse("new-access", "new-refresh", null, null));

        LoginResponse response = authService.refreshToken(refreshToken);

        assertNotNull(response);
        assertEquals("new-access", response.getToken());
        verify(authResponseBuilder).buildTokenOnlyResponse("new-access", "new-refresh");
    }
}
