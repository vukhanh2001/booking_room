package com.base.cms.service;

import com.base.cms.dto.auth.LoginRequest;
import com.base.cms.dto.auth.LoginResponse;
import com.base.cms.dto.user.UserInfoResponse;

public interface IAuthService {
    LoginResponse login(LoginRequest request);

    LoginResponse refreshToken(String refreshToken);

    void logout(String authHeader);

    UserInfoResponse getCurrentUser();

    java.util.List<String> getUserPermissions();

    java.util.List<com.base.cms.dto.sysMenu.MenuResponse> getUserMenus();

}
