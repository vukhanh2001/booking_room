package com.base.cms.dto.dictionary;

import lombok.Getter;
import lombok.Setter;
import java.util.UUID;

@Getter
@Setter
public class DictionaryResponse {
    private UUID id;
    private String name;
    private String nameEn;
    private String description;
    private String dictType;
    private String systemFlag;
    private String category;
}
