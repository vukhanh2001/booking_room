package com.base.cms.service.impl;

import com.base.cms.common.constant.SystemFlag;
import com.base.cms.common.exception.BusinessException;
import com.base.cms.common.exception.MessageCode;
import com.base.cms.common.dto.response.PageResponse;
import com.base.cms.dto.dictionaryItem.DictionaryItemRequest;
import com.base.cms.dto.dictionaryItem.DictionaryItemResponse;
import com.base.cms.dto.dictionaryItem.DictionaryItemSearchDTO;
import com.base.cms.mapper.DictionaryItemMapper;
import com.base.cms.model.DictionaryItem;
import com.base.cms.repository.irepository.DictionaryItemRepository;
import com.base.cms.service.IDictionaryItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DictionaryItemServiceImpl implements IDictionaryItemService {

    private final DictionaryItemRepository dictionaryItemRepository;
    private final DictionaryItemMapper dictionaryItemMapper;

    @Transactional(readOnly = true)
    @Override
    public PageResponse<DictionaryItemResponse> search(DictionaryItemSearchDTO searchDTO) {
        Page<DictionaryItem> entityPage = dictionaryItemRepository.findAllWithFilters(searchDTO);
        Page<DictionaryItemResponse> responsePage = dictionaryItemMapper.mapPage(entityPage);
        return new PageResponse<>(responsePage);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<DictionaryItemResponse> findById(UUID id) {
        return dictionaryItemRepository.findById(id)
                .map(dictionaryItemMapper::toResponse);
    }

    @Transactional
    @Override
    public DictionaryItemResponse create(DictionaryItemRequest request) {
        // Kiểm tra xem value và dictType đã tồn tại chưa
        boolean exitDicItem = dictionaryItemRepository.existsDictionaryItemByValueAndDictType(request.getValue(), request.getDictType());

        if (exitDicItem) {
            throw new BusinessException(MessageCode.DICTIONARY_ITEM_ALREADY_EXISTS);
        }

        // Sử dụng phương thức toEntity đã được định nghĩa trong mapper
        DictionaryItem entity = dictionaryItemMapper.map(request);
        entity.setSystemFlag(SystemFlag.NORMAL.getValue());

        DictionaryItem saved = dictionaryItemRepository.save(entity);
        return dictionaryItemMapper.toResponse(saved);
    }

    @Transactional
    @Override
    public DictionaryItemResponse update(UUID id, DictionaryItemRequest request) {
        DictionaryItem existing = dictionaryItemRepository.findById(id)
                .orElseThrow(() -> new BusinessException(MessageCode.DICTIONARY_ITEM_NOT_FOUND));

        // Không cho phép sửa các mục của hệ thống
        checkNotSystemItem(existing, MessageCode.DICTIONARY_ITEM_CANNOT_MODIFY_SYSTEM_ITEM);

        // Kiểm tra trùng lặp với các mục khác (ngoại trừ chính nó)
        boolean exitDicItem = dictionaryItemRepository.existsDictionaryItemByValueAndDictTypeAndIdNot(request.getValue(), request.getDictType(), id);

        if (exitDicItem) {
            throw new BusinessException(MessageCode.DICTIONARY_ITEM_ALREADY_EXISTS);
        }

        // Sử dụng phương thức updateFromRequest để cập nhật entity
        dictionaryItemMapper.updateFromRequest(request, existing);
        DictionaryItem saved = dictionaryItemRepository.save(existing);
        return dictionaryItemMapper.toResponse(saved);
    }

    @Transactional
    @Override
    public void delete(UUID id) {
        DictionaryItem toDelete = dictionaryItemRepository.findById(id)
                .orElseThrow(() -> new BusinessException(MessageCode.DICTIONARY_ITEM_NOT_FOUND));

        // Không cho phép xóa các mục của hệ thống
        checkNotSystemItem(toDelete, MessageCode.DICTIONARY_ITEM_CANNOT_DELETE_SYSTEM_ITEM);

        dictionaryItemRepository.softDeleteById(id);
    }

    @Transactional
    @Override
    public void deleteBatch(List<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return; // Không có gì để xóa
        }
        List<DictionaryItem> toDeleteList = dictionaryItemRepository.findAllById(ids);

        // Nếu số lượng tìm thấy không khớp với số lượng ID đầu vào, nghĩa là có ID không hợp lệ
        if (toDeleteList.size() != ids.size()) {
            throw new BusinessException(MessageCode.DICTIONARY_ITEM_NOT_FOUND);
        }

        // Kiểm tra không cho phép xóa mục hệ thống
        toDeleteList.forEach(item -> checkNotSystemItem(item, MessageCode.DICTIONARY_ITEM_CANNOT_DELETE_SYSTEM_ITEM));

        dictionaryItemRepository.softDeleteByIds(ids);
    }

    /**
     * Phương thức hỗ trợ kiểm tra một mục có phải là của hệ thống hay không.
     * Ném ra BusinessException nếu đó là mục hệ thống.
     *
     * @param item        Đối tượng DictionaryItem cần kiểm tra.
     * @param messageCode Mã lỗi để sử dụng trong exception.
     */
    private void checkNotSystemItem(DictionaryItem item, MessageCode messageCode) {
        if (SystemFlag.SYSTEM.getValue().equals(item.getSystemFlag())) {
            throw new BusinessException(messageCode);
        }
    }
}
