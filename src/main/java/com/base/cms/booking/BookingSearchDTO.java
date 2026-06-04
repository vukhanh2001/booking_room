package com.base.cms.booking;

import com.base.cms.common.dto.request.SearchBaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.Instant;
import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Data
public class BookingSearchDTO extends SearchBaseDTO {
    private UUID roomId;
    private UUID userId;
    private String status;
    private Instant startFrom;
    private Instant endTo;
}
