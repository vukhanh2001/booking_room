package com.base.cms.booking;

import com.base.cms.common.dto.response.PageResponse;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

public interface BookingService {

    @Transactional(readOnly = true)
    PageResponse<BookingResponse> search(BookingSearchDTO searchDTO);

    @Transactional(readOnly = true)
    Optional<BookingResponse> findById(UUID id);

    @Transactional
    BookingResponse create(BookingCreateRequest request);

    @Transactional
    BookingResponse update(UUID id, BookingUpdateRequest request);

    @Transactional
    void delete(UUID id);
}
