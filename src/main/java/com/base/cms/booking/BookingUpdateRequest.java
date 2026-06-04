package com.base.cms.booking;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.Instant;

@Data
public class BookingUpdateRequest {

    @Size(max = 255, message = "{BOOKING_TITLE_MAX_SIZE}")
    private String title;

    @Size(max = 1000, message = "{BOOKING_DESCRIPTION_MAX_SIZE}")
    private String description;

    private Instant startTime;
    private Instant endTime;
    private String status;
}
