package com.base.cms.dto.room;

import com.base.cms.common.dto.request.SearchBaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class RoomSearchDTO extends SearchBaseDTO {
    private String buildingCode;
    private String roomType;
    private String status;
}
