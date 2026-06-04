package com.base.cms.dto.room;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class RoomUpdateRequest {

    @Size(max = 255, message = "{ROOM_NAME_MAX_SIZE}")
    private String name;

    private String buildingCode;

    private Integer floor;

    private String roomType;

    private String status;

    @Min(value = 1, message = "{ROOM_CAPACITY_MIN}")
    private Integer capacity;

    private Integer area;

    @Size(max = 1000, message = "{ROOM_NOTE_MAX_SIZE}")
    private String note;

    private LocalDate lastCleaned;

    private String equipmentJson;
}
