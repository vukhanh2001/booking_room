package com.base.cms.service;

import com.base.cms.dto.auth.ChangePasswordRequest;
import com.base.cms.dto.auth.ResetPasswordRequest;
import com.base.cms.common.dto.response.PageResponse;
import com.base.cms.dto.user.SysUserSearchDTO;
import com.base.cms.dto.user.UserCreateRequest;
import com.base.cms.dto.user.UserIdRequest;
import com.base.cms.dto.user.UserInfoResponse;
import com.base.cms.dto.user.UserUpdateRequest;

import java.util.UUID;

import jakarta.servlet.http.HttpServletResponse;

public interface IUserService {
    UserInfoResponse createUser(UserCreateRequest request);
    UserInfoResponse updateUser(UserUpdateRequest request);
    void deleteUser(UserIdRequest request);
    UserInfoResponse getUserDetail(UUID id);
    PageResponse<UserInfoResponse> searchUsers(SysUserSearchDTO searchDTO);
    void changePassword(ChangePasswordRequest request);
    void resetPassword(ResetPasswordRequest request);
    int lockUsers(UserIdRequest request);
    int unlockUsers(UserIdRequest request);
    void exportUsers(HttpServletResponse response);
}
