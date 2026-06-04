package com.base.cms.dto.dictionary;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class DictionaryRequest {

    @NotBlank(message = "{DICTIONARY_NAME_REQUIRED}")
    @Size(max = 100, message = "{DICTIONARY_NAME_MAX_SIZE}")
    private String name;

    @Size(max = 100, message = "{DICTIONARY_NAME_EN_MAX_SIZE}")
    private String nameEn;

    @Size(max = 255, message = "{DICTIONARY_DESCRIPTION_MAX_SIZE}")
    private String description;

    @NotBlank(message = "{DICTIONARY_TYPE_REQUIRED}")
    @Size(max = 50, message = "{DICTIONARY_TYPE_MAX_SIZE}")
    private String dictType;

    @Size(max = 50, message = "{DICTIONARY_CATEGORY_MAX_SIZE}")
    private String category;
}
