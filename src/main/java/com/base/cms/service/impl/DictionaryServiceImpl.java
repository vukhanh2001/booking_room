package com.base.cms.service.impl;

import com.base.cms.common.constant.SystemFlag;
import com.base.cms.common.exception.BusinessException;
import com.base.cms.common.exception.MessageCode;
import com.base.cms.dto.dictionary.DictionaryRequest;
import com.base.cms.dto.dictionary.DictionaryResponse;
import com.base.cms.dto.dictionary.DictionarySearchDTO;
import com.base.cms.mapper.DictionaryMapper;
import com.base.cms.model.Dictionary;
import com.base.cms.model.auditing.AuditingEntity;
import com.base.cms.repository.irepository.DictionaryRepository;
import com.base.cms.service.IDictionaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import com.base.cms.common.dto.response.PageResponse;

@Service
@RequiredArgsConstructor
public class DictionaryServiceImpl implements IDictionaryService {

    private final DictionaryRepository dictionaryRepository;
    private final DictionaryMapper dictionaryMapper;

    @Transactional(readOnly = true)
    @Override
    public PageResponse<DictionaryResponse> search(DictionarySearchDTO searchDTO) {
        Page<Dictionary> entityPage = dictionaryRepository.findAllWithFilters(searchDTO);
        Page<DictionaryResponse> responsePage = dictionaryMapper.mapPage(entityPage, Collections.emptyMap());
        return new PageResponse<>(responsePage);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<DictionaryResponse> findById(UUID id) {
        return dictionaryRepository.findById(id)
                .map(entity -> dictionaryMapper.toResponse(entity, Collections.emptyMap()));
    }

    @Transactional
    @Override
    public DictionaryResponse create(DictionaryRequest request) {
        // Kiểm tra tên đã tồn tại chưa
        if (dictionaryRepository.existsByName(request.getName())) {
            throw new BusinessException(MessageCode.DICTIONARY_ALREADY_EXISTS);
        }

        Dictionary entity = dictionaryMapper.map(request, Collections.emptyMap());
        entity.setSystemFlag(SystemFlag.NORMAL.getValue());

        Dictionary saved = dictionaryRepository.save(entity);
        return dictionaryMapper.toResponse(saved, Collections.emptyMap());
    }

    @Transactional
    @Override
    public DictionaryResponse update(UUID id, DictionaryRequest request) {
        Dictionary existing = dictionaryRepository.findById(id)
                .orElseThrow(() -> new BusinessException(MessageCode.DICTIONARY_NOT_FOUND));

        // Kiểm tra không cho phép sửa các mục của hệ thống
        checkNotSystemItem(existing, MessageCode.DICTIONARY_CANNOT_MODIFY_SYSTEM_ITEM);

        // Kiểm tra tên mới có bị trùng với một mục khác không
        if (dictionaryRepository.existsByNameAndIdNot(request.getName(), id)) {
            throw new BusinessException(MessageCode.DICTIONARY_ALREADY_EXISTS);
        }

        dictionaryMapper.update(request, existing, Collections.emptyMap());

        Dictionary saved = dictionaryRepository.save(existing);
        return dictionaryMapper.toResponse(saved, Collections.emptyMap());
    }

    @Transactional
    @Override
    public void delete(UUID id) {
        Dictionary toDelete = dictionaryRepository.findById(id)
                .orElseThrow(() -> new BusinessException(MessageCode.DICTIONARY_NOT_FOUND));

        // Kiểm tra không cho phép xóa các mục của hệ thống
        checkNotSystemItem(toDelete, MessageCode.DICTIONARY_CANNOT_DELETE_SYSTEM_ITEM);

        // Giả định BaseRepository có phương thức xóa mềm
        dictionaryRepository.softDeleteById(id);
    }

    @Transactional
    @Override
    public void deleteBatch(List<UUID> ids) {
        List<Dictionary> toDeleteList = dictionaryRepository.findAllById(ids);
        if (toDeleteList.size() != ids.size()) {
            // Lỗi này giúp xác định nếu một vài ID trong danh sách không tồn tại
            throw new BusinessException(MessageCode.DICTIONARY_NOT_FOUND);
        }

        // Kiểm tra tất cả các mục trong danh sách, không cho phép xóa mục hệ thống
        toDeleteList.forEach(item -> checkNotSystemItem(item, MessageCode.DICTIONARY_CANNOT_DELETE_SYSTEM_ITEM));

        List<UUID> deletableIds = toDeleteList.stream()
                .map(AuditingEntity::getId)
                .collect(Collectors.toList());

        // Giả định BaseRepository có phương thức xóa mềm hàng loạt
        dictionaryRepository.softDeleteByIds(deletableIds);
    }

    /**
     * Phương thức hỗ trợ kiểm tra một mục có phải là của hệ thống hay không.
     * Ném ra BusinessException nếu đó là mục hệ thống.
     *
     * @param dictionary  Đối tượng Dictionary cần kiểm tra.
     * @param messageCode Mã lỗi để sử dụng trong exception.
     */
    private void checkNotSystemItem(Dictionary dictionary, MessageCode messageCode) {
        if (SystemFlag.SYSTEM.getValue().equals(dictionary.getSystemFlag())) {
            throw new BusinessException(messageCode);
        }
    }
}
