package com.base.cms.service;

import com.base.cms.dto.auth.LoginResponse;
import com.base.cms.dto.user.UserInfoResponse;
import com.base.cms.model.SysUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Builder cho {@link LoginResponse}.
 * <p>
 * Sau refactor: KHÔNG còn load menus tại đây — menu được fetch riêng qua {@code GET /auth/menus}.
 * Việc bỏ {@link ISysMenuService} khỏi dependency giúp giảm coupling giữa auth flow và menu cache.
 */
@Component
@RequiredArgsConstructor
public class AuthResponseBuilder {

    private final IUserService userService;
    private final ISysPermissionService permissionService;

    public LoginResponse buildResponse(SysUser user, String accessToken, String refreshToken) {
        UserInfoResponse userInfo = userService.getUserDetail(user.getId());
        List<String> permissions = permissionService.getPermissionInfoByUserId(user.getId());

        return new LoginResponse(accessToken, refreshToken, userInfo, permissions);
    }

    public LoginResponse buildTokenOnlyResponse(String accessToken, String refreshToken) {
        return new LoginResponse(accessToken, refreshToken, null, null);
    }
}
