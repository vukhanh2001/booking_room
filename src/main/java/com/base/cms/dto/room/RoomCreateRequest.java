package com.base.cms.dto.room;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class RoomCreateRequest {

    @NotBlank(message = "{ROOM_CODE_REQUIRED}")
    @Size(max = 30, message = "{ROOM_CODE_MAX_SIZE}")
    private String code;

    @NotBlank(message = "{ROOM_NAME_REQUIRED}")
    @Size(max = 255, message = "{ROOM_NAME_MAX_SIZE}")
    private String name;

    @NotBlank(message = "{ROOM_BUILDING_REQUIRED}")
    private String buildingCode;

    @NotNull(message = "{ROOM_FLOOR_REQUIRED}")
    private Integer floor;

    @NotBlank(message = "{ROOM_TYPE_REQUIRED}")
    private String roomType;

    @NotBlank(message = "{ROOM_STATUS_REQUIRED}")
    private String status;

    @NotNull(message = "{ROOM_CAPACITY_REQUIRED}")
    @Min(value = 1, message = "{ROOM_CAPACITY_MIN}")
    private Integer capacity;

    private Integer area;

    @Size(max = 1000, message = "{ROOM_NOTE_MAX_SIZE}")
    private String note;

    private LocalDate lastCleaned;

    private String equipmentJson;
}
