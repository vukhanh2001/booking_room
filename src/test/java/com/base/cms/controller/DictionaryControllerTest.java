package com.base.cms.controller;

import com.base.cms.common.dto.response.PageResponse;
import com.base.cms.common.security.JwtAuthenticationEntryPoint;
import com.base.cms.common.security.TokenAuthenticationService;
import com.base.cms.dto.dictionary.DictionaryRequest;
import com.base.cms.dto.dictionary.DictionaryResponse;
import com.base.cms.dto.dictionary.DictionarySearchDTO;
import com.base.cms.service.IDictionaryService;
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

@WebMvcTest(DictionaryController.class)
@AutoConfigureMockMvc(addFilters = false)
@SuppressWarnings("null")
class DictionaryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IDictionaryService dictionaryService;

    @MockBean
    private TokenAuthenticationService tokenAuthenticationService;

    @MockBean
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @MockBean
    private ITokenBlacklistService tokenBlacklistService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void searchDictionaries_ShouldReturn200() throws Exception {
        DictionarySearchDTO searchDTO = new DictionarySearchDTO();
        PageResponse<DictionaryResponse> response = new PageResponse<>(new PageImpl<>(Collections.emptyList()));

        when(dictionaryService.search(any(DictionarySearchDTO.class))).thenReturn(response);

        mockMvc.perform(post("/api/dictionaries/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
    }

    @Test
    void getDictionaryById_WhenExists_ShouldReturn200() throws Exception {
        UUID id = UUID.randomUUID();
        DictionaryResponse response = new DictionaryResponse();
        response.setId(id);

        when(dictionaryService.findById(id)).thenReturn(Optional.of(response));

        mockMvc.perform(get("/api/dictionaries/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.id").value(id.toString()));
    }

    @Test
    void createDictionary_ShouldReturn200() throws Exception {
        DictionaryRequest request = new DictionaryRequest();
        request.setName("Test Dictionary");
        request.setDictType("TEST_TYPE");
        DictionaryResponse response = new DictionaryResponse();
        response.setName("Test Dictionary");

        when(dictionaryService.create(any(DictionaryRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/dictionaries")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.name").value("Test Dictionary"));
    }

    @Test
    void deleteDictionary_ShouldReturn200() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/dictionaries/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
    }
}
