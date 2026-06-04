package com.base.cms.booking;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class BookingCreateRequest {

    @NotNull(message = "{BOOKING_ROOM_REQUIRED}")
    private UUID roomId;

    @NotNull(message = "{BOOKING_START_TIME_REQUIRED}")
    private Instant startTime;

    @NotNull(message = "{BOOKING_END_TIME_REQUIRED}")
    private Instant endTime;

    @NotNull(message = "{BOOKING_TITLE_REQUIRED}")
    @Size(max = 255, message = "{BOOKING_TITLE_MAX_SIZE}")
    private String title;

    @Size(max = 1000, message = "{BOOKING_DESCRIPTION_MAX_SIZE}")
    private String description;
}
