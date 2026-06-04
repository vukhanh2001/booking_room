package com.base.cms.repository.irepository;

import com.base.cms.dto.dictionaryItem.DictionaryItemSearchDTO;
import com.base.cms.model.DictionaryItem;
import com.base.cms.repository.base.BaseRepository;
import com.base.cms.repository.base.BaseRepositoryCustom;
import jakarta.validation.constraints.NotBlank;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DictionaryItemRepository extends BaseRepository<DictionaryItem, UUID>, BaseRepositoryCustom<DictionaryItem, DictionaryItemSearchDTO> {
    Optional<DictionaryItem> findByValueAndDictType(String value, String dictType);

    boolean existsDictionaryItemByValueAndDictType(@NotBlank(message = "Giá trị không được để trống") String value, @NotBlank(message = "Loại từ điển không được để trống") String dictType);

    boolean existsDictionaryItemByValueAndDictTypeAndIdNot(@NotBlank(message = "Giá trị không được để trống") String value, @NotBlank(message = "Loại từ điển không được để trống") String dictType, UUID id);
}
