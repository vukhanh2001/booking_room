package com.base.cms.service;

import com.base.cms.dto.dictionary.DictionaryRequest;
import com.base.cms.dto.dictionary.DictionaryResponse;
import com.base.cms.dto.dictionary.DictionarySearchDTO;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import com.base.cms.common.dto.response.PageResponse;

public interface IDictionaryService {

    @Transactional(readOnly = true)
    PageResponse<DictionaryResponse> search(DictionarySearchDTO searchDTO);

    @Transactional(readOnly = true)
    Optional<DictionaryResponse> findById(UUID id);

    @Transactional
    DictionaryResponse create(DictionaryRequest request);

    @Transactional
    DictionaryResponse update(UUID id, DictionaryRequest request);

    @Transactional
    void delete(UUID id);

    @Transactional
    void deleteBatch(List<UUID> ids);
}
