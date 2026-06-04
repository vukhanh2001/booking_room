package com.base.cms.booking;

import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class BookingResponse {
    private UUID id;
    private UUID roomId;
    private String roomName;
    private UUID userId;
    private String bookedByUsername;
    private String title;
    private String description;
    private Instant startTime;
    private Instant endTime;
    private String status;
    private Instant createTime;
    private Instant updateTime;
}
