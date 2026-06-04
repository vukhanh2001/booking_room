package com.base.cms.dto.room;

import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class RoomResponse {
    private UUID id;
    private String code;
    private String name;
    private String buildingCode;
    private String buildingName;
    private Integer floor;
    private String roomType;
    private String status;
    private Integer capacity;
    private Integer area;
    private String note;
    private LocalDate lastCleaned;
    private String equipmentJson;
    private Instant createTime;
    private Instant updateTime;
}
