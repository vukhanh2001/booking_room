package com.base.cms.dto.auth;

import com.base.cms.dto.user.UserInfoResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response của API login.
 * <p>
 * <b>Lưu ý</b>: kể từ phiên bản tree-refactor, response KHÔNG còn chứa field {@code menus}.
 * FE phải gọi riêng {@code GET /auth/menus} sau khi nhận token để lấy cấu trúc sidebar.
 * Việc tách giúp giảm payload login + cho phép FE chủ động re-fetch khi quyền thay đổi.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse {
    private String token;
    private String refreshToken;
    private UserInfoResponse userInfo;
    private List<String> permissions;
}
