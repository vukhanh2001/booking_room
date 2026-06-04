package com.base.cms.service.impl;

import com.base.cms.common.constant.SystemFlag;
import com.base.cms.common.dto.response.PageResponse;
import com.base.cms.common.exception.BusinessException;
import com.base.cms.common.exception.MessageCode;
import com.base.cms.dto.dictionary.DictionaryRequest;
import com.base.cms.dto.dictionary.DictionaryResponse;
import com.base.cms.dto.dictionary.DictionarySearchDTO;
import com.base.cms.mapper.DictionaryMapper;
import com.base.cms.model.Dictionary;
import com.base.cms.repository.irepository.DictionaryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DictionaryServiceImplTest {

    @Mock
    private DictionaryRepository dictionaryRepository;

    @Mock
    private DictionaryMapper dictionaryMapper;

    private DictionaryServiceImpl dictionaryService;

    @BeforeEach
    void setUp() {
        dictionaryService = new DictionaryServiceImpl(dictionaryRepository, dictionaryMapper);
    }

    @Test
    void search_ShouldReturnPageResponse() {
        DictionarySearchDTO searchDTO = new DictionarySearchDTO();
        Page<Dictionary> entityPage = new PageImpl<>(Collections.emptyList());
        Page<DictionaryResponse> responsePage = new PageImpl<>(Collections.emptyList());

        when(dictionaryRepository.findAllWithFilters(searchDTO)).thenReturn(entityPage);
        when(dictionaryMapper.mapPage(eq(entityPage), any())).thenReturn(responsePage);

        PageResponse<DictionaryResponse> result = dictionaryService.search(searchDTO);

        assertNotNull(result);
        verify(dictionaryRepository).findAllWithFilters(searchDTO);
    }

    @Test
    void findById_WhenExists_ShouldReturnResponse() {
        UUID id = UUID.randomUUID();
        Dictionary entity = new Dictionary();
        DictionaryResponse response = new DictionaryResponse();

        when(dictionaryRepository.findById(id)).thenReturn(Optional.of(entity));
        when(dictionaryMapper.toResponse(eq(entity), any())).thenReturn(response);

        Optional<DictionaryResponse> result = dictionaryService.findById(id);

        assertTrue(result.isPresent());
        assertEquals(response, result.get());
    }

    @Test
    void create_WhenNameNotExists_ShouldReturnResponse() {
        DictionaryRequest request = new DictionaryRequest();
        request.setName("New Dict");
        Dictionary entity = new Dictionary();
        Dictionary savedEntity = new Dictionary();
        DictionaryResponse response = new DictionaryResponse();

        when(dictionaryRepository.existsByName(request.getName())).thenReturn(false);
        when(dictionaryMapper.map(eq(request), any())).thenReturn(entity);
        when(dictionaryRepository.save(entity)).thenReturn(savedEntity);
        when(dictionaryMapper.toResponse(eq(savedEntity), any())).thenReturn(response);

        DictionaryResponse result = dictionaryService.create(request);

        assertNotNull(result);
        assertEquals(SystemFlag.NORMAL.getValue(), entity.getSystemFlag());
        verify(dictionaryRepository).save(entity);
    }

    @Test
    void create_WhenNameExists_ShouldThrowException() {
        DictionaryRequest request = new DictionaryRequest();
        request.setName("Existing Dict");

        when(dictionaryRepository.existsByName(request.getName())).thenReturn(true);

        BusinessException exception = assertThrows(BusinessException.class, () -> dictionaryService.create(request));
        assertEquals(MessageCode.DICTIONARY_ALREADY_EXISTS, exception.getMessageCode());
    }

    @Test
    void update_WhenValid_ShouldReturnResponse() {
        UUID id = UUID.randomUUID();
        DictionaryRequest request = new DictionaryRequest();
        request.setName("Updated Name");
        Dictionary existing = new Dictionary();
        existing.setSystemFlag(SystemFlag.NORMAL.getValue());
        DictionaryResponse response = new DictionaryResponse();

        when(dictionaryRepository.findById(id)).thenReturn(Optional.of(existing));
        when(dictionaryRepository.existsByNameAndIdNot(request.getName(), id)).thenReturn(false);
        when(dictionaryRepository.save(existing)).thenReturn(existing);
        when(dictionaryMapper.toResponse(eq(existing), any())).thenReturn(response);

        DictionaryResponse result = dictionaryService.update(id, request);

        assertNotNull(result);
        verify(dictionaryMapper).update(eq(request), eq(existing), any());
        verify(dictionaryRepository).save(existing);
    }

    @Test
    void update_WhenSystemItem_ShouldThrowException() {
        UUID id = UUID.randomUUID();
        DictionaryRequest request = new DictionaryRequest();
        Dictionary existing = new Dictionary();
        existing.setSystemFlag(SystemFlag.SYSTEM.getValue());

        when(dictionaryRepository.findById(id)).thenReturn(Optional.of(existing));

        BusinessException exception = assertThrows(BusinessException.class, () -> dictionaryService.update(id, request));
        assertEquals(MessageCode.DICTIONARY_CANNOT_MODIFY_SYSTEM_ITEM, exception.getMessageCode());
    }

    @Test
    void delete_WhenValid_ShouldCallSoftDelete() {
        UUID id = UUID.randomUUID();
        Dictionary entity = new Dictionary();
        entity.setSystemFlag(SystemFlag.NORMAL.getValue());

        when(dictionaryRepository.findById(id)).thenReturn(Optional.of(entity));

        dictionaryService.delete(id);

        verify(dictionaryRepository).softDeleteById(id);
    }

    @Test
    void delete_WhenSystemItem_ShouldThrowException() {
        UUID id = UUID.randomUUID();
        Dictionary entity = new Dictionary();
        entity.setSystemFlag(SystemFlag.SYSTEM.getValue());

        when(dictionaryRepository.findById(id)).thenReturn(Optional.of(entity));

        BusinessException exception = assertThrows(BusinessException.class, () -> dictionaryService.delete(id));
        assertEquals(MessageCode.DICTIONARY_CANNOT_DELETE_SYSTEM_ITEM, exception.getMessageCode());
    }
}
