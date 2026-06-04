package com.base.cms.service.impl;

import com.base.cms.common.constant.SystemFlag;
import com.base.cms.common.dto.response.PageResponse;
import com.base.cms.common.exception.BusinessException;
import com.base.cms.common.exception.MessageCode;
import com.base.cms.dto.dictionaryItem.DictionaryItemRequest;
import com.base.cms.dto.dictionaryItem.DictionaryItemResponse;
import com.base.cms.dto.dictionaryItem.DictionaryItemSearchDTO;
import com.base.cms.mapper.DictionaryItemMapper;
import com.base.cms.model.DictionaryItem;
import com.base.cms.repository.irepository.DictionaryItemRepository;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DictionaryItemServiceImplTest {

    @Mock
    private DictionaryItemRepository dictionaryItemRepository;

    @Mock
    private DictionaryItemMapper dictionaryItemMapper;

    private DictionaryItemServiceImpl dictionaryItemService;

    @BeforeEach
    void setUp() {
        dictionaryItemService = new DictionaryItemServiceImpl(dictionaryItemRepository, dictionaryItemMapper);
    }

    @Test
    void search_ShouldReturnPageResponse() {
        DictionaryItemSearchDTO searchDTO = new DictionaryItemSearchDTO();
        Page<DictionaryItem> entityPage = new PageImpl<>(Collections.emptyList());
        Page<DictionaryItemResponse> responsePage = new PageImpl<>(Collections.emptyList());

        when(dictionaryItemRepository.findAllWithFilters(searchDTO)).thenReturn(entityPage);
        when(dictionaryItemMapper.mapPage(entityPage)).thenReturn(responsePage);

        PageResponse<DictionaryItemResponse> result = dictionaryItemService.search(searchDTO);

        assertNotNull(result);
        verify(dictionaryItemRepository).findAllWithFilters(searchDTO);
    }

    @Test
    void findById_WhenExists_ShouldReturnResponse() {
        UUID id = UUID.randomUUID();
        DictionaryItem entity = new DictionaryItem();
        DictionaryItemResponse response = new DictionaryItemResponse();

        when(dictionaryItemRepository.findById(id)).thenReturn(Optional.of(entity));
        when(dictionaryItemMapper.toResponse(entity)).thenReturn(response);

        Optional<DictionaryItemResponse> result = dictionaryItemService.findById(id);

        assertTrue(result.isPresent());
        assertEquals(response, result.get());
    }

    @Test
    void create_WhenNotExists_ShouldReturnResponse() {
        DictionaryItemRequest request = new DictionaryItemRequest();
        request.setValue("VAL");
        request.setDictType("TYPE");
        DictionaryItem entity = new DictionaryItem();
        DictionaryItem savedEntity = new DictionaryItem();
        DictionaryItemResponse response = new DictionaryItemResponse();

        when(dictionaryItemRepository.existsDictionaryItemByValueAndDictType(request.getValue(), request.getDictType())).thenReturn(false);
        when(dictionaryItemMapper.map(request)).thenReturn(entity);
        when(dictionaryItemRepository.save(entity)).thenReturn(savedEntity);
        when(dictionaryItemMapper.toResponse(savedEntity)).thenReturn(response);

        DictionaryItemResponse result = dictionaryItemService.create(request);

        assertNotNull(result);
        assertEquals(SystemFlag.NORMAL.getValue(), entity.getSystemFlag());
        verify(dictionaryItemRepository).save(entity);
    }

    @Test
    void create_WhenExists_ShouldThrowException() {
        DictionaryItemRequest request = new DictionaryItemRequest();
        request.setValue("VAL");
        request.setDictType("TYPE");

        when(dictionaryItemRepository.existsDictionaryItemByValueAndDictType(request.getValue(), request.getDictType())).thenReturn(true);

        BusinessException exception = assertThrows(BusinessException.class, () -> dictionaryItemService.create(request));
        assertEquals(MessageCode.DICTIONARY_ITEM_ALREADY_EXISTS, exception.getMessageCode());
    }

    @Test
    void update_WhenValid_ShouldReturnResponse() {
        UUID id = UUID.randomUUID();
        DictionaryItemRequest request = new DictionaryItemRequest();
        request.setValue("NEW_VAL");
        request.setDictType("TYPE");
        DictionaryItem existing = new DictionaryItem();
        existing.setSystemFlag(SystemFlag.NORMAL.getValue());
        DictionaryItemResponse response = new DictionaryItemResponse();

        when(dictionaryItemRepository.findById(id)).thenReturn(Optional.of(existing));
        when(dictionaryItemRepository.existsDictionaryItemByValueAndDictTypeAndIdNot(request.getValue(), request.getDictType(), id)).thenReturn(false);
        when(dictionaryItemRepository.save(existing)).thenReturn(existing);
        when(dictionaryItemMapper.toResponse(existing)).thenReturn(response);

        DictionaryItemResponse result = dictionaryItemService.update(id, request);

        assertNotNull(result);
        verify(dictionaryItemMapper).updateFromRequest(request, existing);
        verify(dictionaryItemRepository).save(existing);
    }

    @Test
    void update_WhenSystemItem_ShouldThrowException() {
        UUID id = UUID.randomUUID();
        DictionaryItemRequest request = new DictionaryItemRequest();
        DictionaryItem existing = new DictionaryItem();
        existing.setSystemFlag(SystemFlag.SYSTEM.getValue());

        when(dictionaryItemRepository.findById(id)).thenReturn(Optional.of(existing));

        BusinessException exception = assertThrows(BusinessException.class, () -> dictionaryItemService.update(id, request));
        assertEquals(MessageCode.DICTIONARY_ITEM_CANNOT_MODIFY_SYSTEM_ITEM, exception.getMessageCode());
    }

    @Test
    void delete_WhenValid_ShouldCallSoftDelete() {
        UUID id = UUID.randomUUID();
        DictionaryItem entity = new DictionaryItem();
        entity.setSystemFlag(SystemFlag.NORMAL.getValue());

        when(dictionaryItemRepository.findById(id)).thenReturn(Optional.of(entity));

        dictionaryItemService.delete(id);

        verify(dictionaryItemRepository).softDeleteById(id);
    }
}
