package com.base.cms.dto.dictionaryItem;

import lombok.Data;

import java.util.UUID;

/**
 * DTO để trả về thông tin chi tiết của DictionaryItem.
 */
@Data
public class DictionaryItemResponse {
    private UUID id;
    private String value;
    private String label;
    private String dictType;
    private String labelEn;
    private String description;
}
