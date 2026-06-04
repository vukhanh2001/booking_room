package com.base.cms.booking;

import com.base.cms.common.dto.request.SearchBaseDTO;
import com.base.cms.repository.base.BaseRepository;
import com.base.cms.repository.base.BaseRepositoryCustom;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BookingRepository extends BaseRepository<Booking, UUID>, BaseRepositoryCustom<Booking, BookingSearchDTO> {

    Optional<Booking> findByIdAndIsDeleteFalse(UUID id);

    @Query("select case when count(b) > 0 then true else false end from Booking b " +
           "where b.roomId = :roomId and b.isDelete = false " +
           "and b.startTime < :endTime and b.endTime > :startTime")
    boolean existsConflictingBooking(
            @Param("roomId") UUID roomId,
            @Param("startTime") Instant startTime,
            @Param("endTime") Instant endTime);

    @Query("select case when count(b) > 0 then true else false end from Booking b " +
           "where b.id <> :bookingId and b.roomId = :roomId and b.isDelete = false " +
           "and b.startTime < :endTime and b.endTime > :startTime")
    boolean existsConflictingBookingExcludeId(
            @Param("bookingId") UUID bookingId,
            @Param("roomId") UUID roomId,
            @Param("startTime") Instant startTime,
            @Param("endTime") Instant endTime);
}
