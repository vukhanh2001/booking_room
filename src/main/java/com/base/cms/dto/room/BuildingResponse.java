package com.base.cms.dto.room;

import lombok.Data;

import java.util.UUID;

@Data
public class BuildingResponse {
    private UUID id;
    private String code;
    private String name;
    private Integer floors;
    private String description;
}
