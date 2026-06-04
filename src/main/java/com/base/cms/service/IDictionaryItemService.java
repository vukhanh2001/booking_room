package com.base.cms.service;

import com.base.cms.common.dto.response.PageResponse;
import com.base.cms.dto.dictionaryItem.DictionaryItemRequest;
import com.base.cms.dto.dictionaryItem.DictionaryItemResponse;
import com.base.cms.dto.dictionaryItem.DictionaryItemSearchDTO;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IDictionaryItemService {
    @Transactional(readOnly = true)
    PageResponse<DictionaryItemResponse> search(DictionaryItemSearchDTO searchDTO);

    @Transactional(readOnly = true)
    Optional<DictionaryItemResponse> findById(UUID id);
    @Transactional

    DictionaryItemResponse create(DictionaryItemRequest request);

    @Transactional
    DictionaryItemResponse update(UUID id, DictionaryItemRequest request);

    @Transactional
    void delete(UUID id);

    @Transactional
    void deleteBatch(List<UUID> ids);
}
