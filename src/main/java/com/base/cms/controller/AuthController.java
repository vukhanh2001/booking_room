package com.base.cms.controller;

import com.base.cms.common.response.ApiResponse;
import com.base.cms.dto.auth.LoginRequest;
import com.base.cms.dto.auth.LoginResponse;
import com.base.cms.dto.sysMenu.MenuResponse;
import com.base.cms.dto.user.UserInfoResponse;
import com.base.cms.service.IAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Authentication", description = "Các API để xác thực người dùng")
@RestController
@RequestMapping("/auth")
public class AuthController {
    private final IAuthService authService;

    @Autowired
    public AuthController(IAuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Đăng nhập", description = "Xác thực người dùng và trả về token.")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse loginResponse = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success(loginResponse));
    }

    @Operation(summary = "Đăng xuất", description = "Vô hiệu hóa token hiện tại.")
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestHeader("Authorization") String authHeader) {
        authService.logout(authHeader);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @Operation(summary = "Làm mới Access Token", description = "Lấy access token mới bằng refresh token hợp lệ.")
    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<LoginResponse>> refreshToken(@RequestParam("refreshToken") String refreshToken) {
        LoginResponse loginResponse = authService.refreshToken(refreshToken);
        return ResponseEntity.ok(ApiResponse.success(loginResponse));
    }

    @Operation(summary = "Lấy thông tin người dùng hiện tại", description = "Lấy thông tin chi tiết của người dùng đã xác thực.")
    @GetMapping("/info")
    public ResponseEntity<ApiResponse<UserInfoResponse>> getCurrentUser() {
        UserInfoResponse userInfo = authService.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.success(userInfo));
    }

    @Operation(summary = "Lấy danh sách quyền hạn", description = "Lấy danh sách các permission code của người dùng hiện tại.")
    @GetMapping("/permissions")
    public ResponseEntity<ApiResponse<List<String>>> getUserPermissions() {
        return ResponseEntity.ok(ApiResponse.success(authService.getUserPermissions()));
    }

    @Operation(summary = "Lấy danh sách menu", description = "Lấy cấu trúc menu của người dùng hiện tại.")
    @GetMapping("/menus")
    public ResponseEntity<ApiResponse<List<MenuResponse>>> getUserMenus() {
        return ResponseEntity.ok(ApiResponse.success(authService.getUserMenus()));
    }
}
