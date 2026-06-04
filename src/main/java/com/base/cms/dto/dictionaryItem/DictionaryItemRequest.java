package com.base.cms.dto.dictionaryItem;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.UUID;

/**
 * DTO cho việc tạo và cập nhật DictionaryItem.
 */
@Data
public class DictionaryItemRequest {

    @NotBlank(message = "{DICTIONARY_ITEM_VALUE_REQUIRED}")
    private String value;

    @NotBlank(message = "{DICTIONARY_ITEM_LABEL_REQUIRED}")
    private String label;

    @NotBlank(message = "{DICTIONARY_ITEM_TYPE_REQUIRED}")
    private String dictType;

    private String description;

    private Integer sortOrder;

    private UUID parentId;
}
