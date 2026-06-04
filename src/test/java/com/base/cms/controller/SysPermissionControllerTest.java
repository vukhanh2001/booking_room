package com.base.cms.controller;

import com.base.cms.common.security.JwtAuthenticationEntryPoint;
import com.base.cms.common.security.TokenAuthenticationService;
import com.base.cms.dto.sysPermission.SysPermissionRequest;
import com.base.cms.dto.sysPermission.SysPermissionResponse;
import com.base.cms.service.ISysPermissionService;
import com.base.cms.service.ITokenBlacklistService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SysPermissionController.class)
@AutoConfigureMockMvc(addFilters = false)
@SuppressWarnings("null")
class SysPermissionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ISysPermissionService sysPermissionService;

    @MockBean
    private TokenAuthenticationService tokenAuthenticationService;

    @MockBean
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @MockBean
    private ITokenBlacklistService tokenBlacklistService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createPermission_ShouldReturn201() throws Exception {
        SysPermissionRequest request = new SysPermissionRequest();
        request.setPermission("TEST_PERM");
        SysPermissionResponse response = new SysPermissionResponse();

        when(sysPermissionService.create(any(SysPermissionRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/permissions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
    }

    @Test
    void getPermissionById_WhenExists_ShouldReturn200() throws Exception {
        UUID id = UUID.randomUUID();
        SysPermissionResponse response = new SysPermissionResponse();
        response.setId(id);

        when(sysPermissionService.findById(id)).thenReturn(Optional.of(response));

        mockMvc.perform(get("/api/permissions/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.id").value(id.toString()));
    }

    @Test
    void deletePermission_ShouldReturn200() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/permissions/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
    }
}
