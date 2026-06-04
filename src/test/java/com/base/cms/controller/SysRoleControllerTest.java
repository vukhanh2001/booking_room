package com.base.cms.controller;

import com.base.cms.common.security.JwtAuthenticationEntryPoint;
import com.base.cms.common.security.TokenAuthenticationService;
import com.base.cms.dto.sysRole.SysRoleRequest;
import com.base.cms.dto.sysRole.SysRoleResponse;
import com.base.cms.service.ISysRoleMenuService;
import com.base.cms.service.ISysRolePermissionService;
import com.base.cms.service.ISysRoleService;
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
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SysRoleController.class)
@AutoConfigureMockMvc(addFilters = false)
@SuppressWarnings("null")
class SysRoleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private ISysRoleService sysRoleService;
    @MockBean private ISysRolePermissionService sysRolePermissionService;
    @MockBean private ISysRoleMenuService sysRoleMenuService;
    @MockBean private TokenAuthenticationService tokenAuthenticationService;
    @MockBean private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    @MockBean private ITokenBlacklistService tokenBlacklistService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createRole_ShouldReturn201() throws Exception {
        SysRoleRequest request = new SysRoleRequest();
        request.setName("Test Role");
        request.setCode("TEST_ROLE");
        SysRoleResponse response = new SysRoleResponse();
        response.setName("Test Role");
        response.setCode("TEST_ROLE");

        when(sysRoleService.create(any(SysRoleRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/roles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.name").value("Test Role"));
    }

    @Test
    void getAllRoles_ShouldReturn200() throws Exception {
        when(sysRoleService.findAll()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void getRoleById_ShouldReturn200() throws Exception {
        UUID id = UUID.randomUUID();
        SysRoleResponse response = new SysRoleResponse();
        response.setId(id);

        when(sysRoleService.findById(id)).thenReturn(response);

        mockMvc.perform(get("/api/roles/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(id.toString()));
    }
}
