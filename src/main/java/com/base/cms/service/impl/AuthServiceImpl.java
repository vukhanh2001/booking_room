package com.base.cms.service.impl;

import com.base.cms.common.constant.LockFlag;
import com.base.cms.common.exception.BusinessException;
import com.base.cms.common.exception.MessageCode;
import com.base.cms.common.security.JwtTokenProvider;
import com.base.cms.common.security.SecurityUtils;
import com.base.cms.common.security.TokenClaims;
import com.base.cms.dto.auth.LoginRequest;
import com.base.cms.dto.auth.LoginResponse;
import com.base.cms.dto.sysMenu.MenuResponse;
import com.base.cms.dto.user.UserInfoResponse;
import com.base.cms.model.SysUser;
import com.base.cms.repository.irepository.SysUserRepository;
import com.base.cms.service.*;
import com.base.cms.common.util.UuidUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
public class AuthServiceImpl implements IAuthService {
    private final JwtTokenProvider jwtTokenProvider;
    private final SysUserRepository userRepository;
    private final IUserService userService;
    private final UserAuthCacheService userAuthCacheService;
    private final SessionManagerService sessionManagerService;
    private final AuthResponseBuilder authResponseBuilder;
    private final ITokenBlacklistService tokenBlacklistService;
    private final ISysPermissionService permissionService;
    private final ISysMenuService menuService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthServiceImpl(JwtTokenProvider jwtTokenProvider, 
                           IUserService userService,
                           SysUserRepository userRepository,
                           UserAuthCacheService userAuthCacheService,
                           SessionManagerService sessionManagerService,
                           AuthResponseBuilder authResponseBuilder,
                           ITokenBlacklistService tokenBlacklistService,
                           ISysPermissionService permissionService,
                           ISysMenuService menuService) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.userService = userService;
        this.userRepository = userRepository;
        this.userAuthCacheService = userAuthCacheService;
        this.sessionManagerService = sessionManagerService;
        this.authResponseBuilder = authResponseBuilder;
        this.tokenBlacklistService = tokenBlacklistService;
        this.permissionService = permissionService;
        this.menuService = menuService;
    }

    @Override
    @Transactional
    public LoginResponse login(LoginRequest request) {
        SysUser user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException(MessageCode.LOGIN_FAIL));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);
            if (user.getFailedLoginAttempts() >= 5) {
                user.setLockFlag(LockFlag.LOCK.getValue());
            }
            userRepository.save(user);
            throw new BusinessException(MessageCode.LOGIN_FAIL);
        }

        if (LockFlag.LOCK.getValue().equals(user.getLockFlag())) {
            throw new BusinessException(MessageCode.ACCOUNT_LOCKED);
        }

        user.setFailedLoginAttempts(0);
        userRepository.save(user);

        return processLoginSession(user);
    }

    private LoginResponse processLoginSession(SysUser user) {
        UUID sessionId = UUID.randomUUID();
        Authentication authentication = new UsernamePasswordAuthenticationToken(user.getId().toString(), null, null);
        String token = jwtTokenProvider.generateAccessToken(authentication.getName(), sessionId);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId().toString(), sessionId);

        sessionManagerService.saveSession(sessionId, user.getId(), user.getTypeAccount(), refreshToken);

        return authResponseBuilder.buildResponse(user, token, refreshToken);
    }

    @Override
    @Transactional
    public LoginResponse refreshToken(String refreshToken) {
        if (!sessionManagerService.validateRefreshToken(refreshToken)) {
            throw new BusinessException(MessageCode.LOGIN_FAIL);
        }

        TokenClaims claims = jwtTokenProvider.parseToken(refreshToken)
                .orElseThrow(() -> new BusinessException(MessageCode.LOGIN_FAIL));

        UUID userId = UuidUtils.fromString(claims.userId());
        UUID sessionId = claims.sessionId();

        SysUser user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(MessageCode.USER_NOT_FOUND));

        if (LockFlag.LOCK.getValue().equals(user.getLockFlag())) {
            throw new BusinessException(MessageCode.ACCOUNT_LOCKED);
        }

        userAuthCacheService.clearCache(userId);

        Authentication authentication = new UsernamePasswordAuthenticationToken(claims.userId(), null, null);
        String newAccessToken = jwtTokenProvider.generateAccessToken(authentication.getName(), sessionId);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(claims.userId(), sessionId);

        sessionManagerService.updateSessionToken(sessionId, userId, user.getTypeAccount(), newRefreshToken, refreshToken);

        return authResponseBuilder.buildTokenOnlyResponse(newAccessToken, newRefreshToken);
    }

    @Override
    public void logout(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                jwtTokenProvider.parseToken(token).ifPresent(claims -> {
                    sessionManagerService.deleteSession(claims.sessionId());
                    userAuthCacheService.clearCache(UuidUtils.fromString(claims.userId()));
                    long remainingMs = ChronoUnit.MILLIS.between(Instant.now(), claims.expiration());
                    tokenBlacklistService.blacklistToken(token, remainingMs);
                });
            } catch (Exception e) {
                // Ignore
            }
        }
    }

    @Override
    public UserInfoResponse getCurrentUser() {
        return SecurityUtils.getCurrentUserLogin()
                .map(UUID::fromString)
                .map(userService::getUserDetail)
                .orElseThrow(() -> new BusinessException(MessageCode.LOGIN_FAIL));
    }

    @Override
    @Cacheable(value = "user_permissions", key = "T(com.base.cms.common.security.SecurityUtils).getCurrentUserLogin().orElse('')", unless = "#result == null")
    public List<String> getUserPermissions() {
        return SecurityUtils.getCurrentUserLogin()
                .map(UUID::fromString)
                .map(permissionService::getPermissionInfoByUserId)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<MenuResponse> getUserMenus() {
        // KHÔNG cache ở đây — delegate xuống menuService.getMenuInfoByUserId() đã được cache
        // bằng key userId. Cache lớp ngoài (key=username) khó invalidate vì UserCacheEventListener
        // chỉ biết userId. Việc cache 2 tầng từng gây stale data khi menu/role thay đổi.
        return SecurityUtils.getCurrentUserLogin()
                .map(UUID::fromString)
                .map(menuService::getMenuInfoByUserId)
                .orElse(Collections.emptyList());
    }
}
