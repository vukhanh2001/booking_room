package com.base.cms.controller;

import com.base.cms.common.response.ApiResponse;
import com.base.cms.dto.auth.LoginRequest;
import com.base.cms.dto.auth.LoginResponse;
import com.base.cms.common.security.JwtAuthenticationEntryPoint;
import com.base.cms.common.security.TokenAuthenticationService;
import com.base.cms.service.IAuthService;
import com.base.cms.service.ITokenBlacklistService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
@SuppressWarnings("null")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IAuthService authService;

    @MockBean
    private TokenAuthenticationService tokenAuthenticationService;

    @MockBean
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @MockBean
    private ITokenBlacklistService tokenBlacklistService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void login_ShouldReturn200AndToken() throws Exception {
        LoginRequest request = new LoginRequest("admin", "admin123");
        LoginResponse response = new LoginResponse("test-token", "test-refresh", null, null);

        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.token").value("test-token"));

        verify(authService).login(any(LoginRequest.class));
    }

    @Test
    void getPermissions_ShouldReturnList() throws Exception {
        when(authService.getUserPermissions()).thenReturn(Collections.singletonList("USER_READ"));

        mockMvc.perform(get("/auth/permissions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data[0]").value("USER_READ"));

        verify(authService).getUserPermissions();
    }

    @Test
    void getMenus_ShouldReturnList() throws Exception {
        when(authService.getUserMenus()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/auth/menus"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data").isArray());

        verify(authService).getUserMenus();
    }

    @Test
    void logout_ShouldReturn200() throws Exception {
        mockMvc.perform(post("/auth/logout")
                .header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));

        verify(authService).logout("Bearer token");
    }
}
