package com.base.cms.controller;

import com.base.cms.common.security.JwtAuthenticationEntryPoint;
import com.base.cms.common.security.TokenAuthenticationService;
import com.base.cms.service.ISysMenuService;
import com.base.cms.service.ITokenBlacklistService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SysMenuController.class)
@AutoConfigureMockMvc(addFilters = false)
@SuppressWarnings("null")
class SysMenuControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ISysMenuService sysMenuService;

    @MockBean
    private TokenAuthenticationService tokenAuthenticationService;

    @MockBean
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @MockBean
    private ITokenBlacklistService tokenBlacklistService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getMenuInfoByUserId_ShouldReturn200() throws Exception {
        UUID userId = UUID.randomUUID();
        when(sysMenuService.getMenuInfoByUserId(userId)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/menus/user/{userId}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void getRootMenus_ShouldReturn200() throws Exception {
        when(sysMenuService.getRootMenus()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/menus/root"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void hasMenuAccess_ShouldReturn200() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID menuId = UUID.randomUUID();
        when(sysMenuService.hasMenuAccess(userId, menuId)).thenReturn(true);

        mockMvc.perform(get("/api/menus/access/{userId}/{menuId}", userId, menuId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data").value(true));
    }
}
