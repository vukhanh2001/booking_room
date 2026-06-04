package com.base.cms.controller;

import com.base.cms.common.security.JwtAuthenticationEntryPoint;
import com.base.cms.common.security.TokenAuthenticationService;
import com.base.cms.dto.user.UserCreateRequest;
import com.base.cms.dto.user.UserInfoResponse;
import com.base.cms.dto.user.UserUpdateRequest;
import com.base.cms.service.ITokenBlacklistService;
import com.base.cms.service.IUserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SysUserController.class)
@AutoConfigureMockMvc(addFilters = false)
@SuppressWarnings("null")
class SysUserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private IUserService userService;
    @MockBean private TokenAuthenticationService tokenAuthenticationService;
    @MockBean private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    @MockBean private ITokenBlacklistService tokenBlacklistService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createUser_ShouldReturn200() throws Exception {
        UserCreateRequest request = new UserCreateRequest();
        request.setUsername("testuser");
        request.setPassword("password123");
        request.setName("Test User");
        request.setEmail("test@example.com");
        request.setPhone("0123456789");
        UserInfoResponse response = new UserInfoResponse();
        response.setUsername("testuser");

        when(userService.createUser(any(UserCreateRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("testuser"));
    }

    @Test
    void getUserDetail_ShouldReturn200() throws Exception {
        UUID id = UUID.randomUUID();
        UserInfoResponse response = new UserInfoResponse();
        response.setId(id);

        when(userService.getUserDetail(id)).thenReturn(response);

        mockMvc.perform(get("/api/users/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(id.toString()));
    }

    @Test
    void updateUser_ShouldReturn200() throws Exception {
        UUID id = UUID.randomUUID();
        UserUpdateRequest request = new UserUpdateRequest();
        request.setId(id);
        request.setName("Updated User");
        request.setEmail("updated@example.com");
        request.setPhone("0987654321");
        UserInfoResponse response = new UserInfoResponse();
        response.setId(id);

        when(userService.updateUser(any(UserUpdateRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/users/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(id.toString()));
    }
}
