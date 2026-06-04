package com.base.cms.controller;

import com.base.cms.common.dto.response.PageResponse;
import com.base.cms.common.security.JwtAuthenticationEntryPoint;
import com.base.cms.common.security.TokenAuthenticationService;
import com.base.cms.dto.dictionaryItem.DictionaryItemRequest;
import com.base.cms.dto.dictionaryItem.DictionaryItemResponse;
import com.base.cms.dto.dictionaryItem.DictionaryItemSearchDTO;
import com.base.cms.service.IDictionaryItemService;
import com.base.cms.service.ITokenBlacklistService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DictionaryItemController.class)
@AutoConfigureMockMvc(addFilters = false)
@SuppressWarnings("null")
class DictionaryItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IDictionaryItemService dictionaryItemService;

    @MockBean
    private TokenAuthenticationService tokenAuthenticationService;

    @MockBean
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @MockBean
    private ITokenBlacklistService tokenBlacklistService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void searchDictionaryItems_ShouldReturn200() throws Exception {
        DictionaryItemSearchDTO searchDTO = new DictionaryItemSearchDTO();
        searchDTO.setDictType("TEST_TYPE");
        PageResponse<DictionaryItemResponse> response = new PageResponse<>(new PageImpl<>(Collections.emptyList()));

        when(dictionaryItemService.search(any(DictionaryItemSearchDTO.class))).thenReturn(response);

        mockMvc.perform(post("/api/dictionary-items/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
    }

    @Test
    void getDictionaryItemById_WhenExists_ShouldReturn200() throws Exception {
        UUID id = UUID.randomUUID();
        DictionaryItemResponse response = new DictionaryItemResponse();
        response.setId(id);

        when(dictionaryItemService.findById(id)).thenReturn(Optional.of(response));

        mockMvc.perform(get("/api/dictionary-items/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.id").value(id.toString()));
    }

    @Test
    void createDictionaryItem_ShouldReturn200() throws Exception {
        DictionaryItemRequest request = new DictionaryItemRequest();
        request.setValue("test_value");
        request.setLabel("Test Label");
        request.setDictType("TEST_TYPE");
        DictionaryItemResponse response = new DictionaryItemResponse();
        response.setValue("test_value");

        when(dictionaryItemService.create(any(DictionaryItemRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/dictionary-items")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
    }

    @Test
    void deleteDictionaryItem_ShouldReturn200() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/dictionary-items/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
    }
}
