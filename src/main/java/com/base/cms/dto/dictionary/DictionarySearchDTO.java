package com.base.cms.dto.dictionary;

import com.base.cms.common.dto.request.SearchBaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class DictionarySearchDTO extends SearchBaseDTO {
    private String name;
}
