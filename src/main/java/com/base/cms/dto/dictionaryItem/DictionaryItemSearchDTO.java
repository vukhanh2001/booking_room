package com.base.cms.dto.dictionaryItem;

import com.base.cms.common.dto.request.SearchBaseDTO;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class DictionaryItemSearchDTO extends SearchBaseDTO {
    private String name;


    @NotBlank(message = "Loại từ điển không được để trống")
    private String dictType;
}
