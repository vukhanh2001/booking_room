package com.base.cms.booking;

import com.base.cms.common.dto.response.PageResponse;
import com.base.cms.common.exception.BusinessException;
import com.base.cms.common.exception.MessageCode;
import com.base.cms.common.security.SecurityUtils;
import com.base.cms.model.Room;
import com.base.cms.repository.irepository.RoomRepository;
import com.base.cms.repository.irepository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final SysUserRepository userRepository;
    private final BookingMapper bookingMapper;

    @Override
    public PageResponse<BookingResponse> search(BookingSearchDTO searchDTO) {
        Page<Booking> page = bookingRepository.findAllWithFilters(searchDTO);
        return new PageResponse<>(page.map(this::mapBookingResponse));
    }

    @Override
    public Optional<BookingResponse> findById(UUID id) {
        return bookingRepository.findByIdAndIsDeleteFalse(id)
                .map(this::mapBookingResponse);
    }

    @Override
    public BookingResponse create(BookingCreateRequest request) {
        validateBookingRequest(request.getStartTime(), request.getEndTime());

        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new BusinessException(MessageCode.ROOM_NOT_FOUND));

        if (bookingRepository.existsConflictingBooking(request.getRoomId(), request.getStartTime(), request.getEndTime())) {
            throw new BusinessException(MessageCode.BOOKING_ROOM_CONFLICT);
        }

        UUID userId = getCurrentUserId();
        Booking booking = bookingMapper.toEntity(request);
        booking.setUserId(userId);

        Booking saved = bookingRepository.save(booking);
        return mapBookingResponse(saved, room);
    }

    @Override
    public BookingResponse update(UUID id, BookingUpdateRequest request) {
        Booking existing = bookingRepository.findByIdAndIsDeleteFalse(id)
                .orElseThrow(() -> new BusinessException(MessageCode.BOOKING_NOT_FOUND));

        Instant startTime = request.getStartTime() != null ? request.getStartTime() : existing.getStartTime();
        Instant endTime = request.getEndTime() != null ? request.getEndTime() : existing.getEndTime();
        validateBookingRequest(startTime, endTime);

        if (bookingRepository.existsConflictingBookingExcludeId(id, existing.getRoomId(), startTime, endTime)) {
            throw new BusinessException(MessageCode.BOOKING_ROOM_CONFLICT);
        }

        bookingMapper.update(request, existing);
        existing.setStartTime(startTime);
        existing.setEndTime(endTime);

        Booking saved = bookingRepository.save(existing);
        return mapBookingResponse(saved);
    }

    @Override
    public void delete(UUID id) {
        Booking existing = bookingRepository.findByIdAndIsDeleteFalse(id)
                .orElseThrow(() -> new BusinessException(MessageCode.BOOKING_NOT_FOUND));
        bookingRepository.softDeleteById(existing.getId());
    }

    private void validateBookingRequest(Instant startTime, Instant endTime) {
        if (startTime == null || endTime == null) {
            throw new BusinessException(MessageCode.BOOKING_TIME_REQUIRED);
        }
        if (!endTime.isAfter(startTime)) {
            throw new BusinessException(MessageCode.BOOKING_END_AFTER_START);
        }
    }

    private UUID getCurrentUserId() {
        return SecurityUtils.getCurrentUserLogin()
                .map(UUID::fromString)
                .orElseThrow(() -> new BusinessException(MessageCode.USER_NOT_FOUND));
    }

    private BookingResponse mapBookingResponse(Booking booking) {
        BookingResponse response = bookingMapper.toResponse(booking);
        roomRepository.findById(booking.getRoomId()).ifPresent(room -> response.setRoomName(room.getName()));
        userRepository.findById(booking.getUserId()).ifPresent(user -> response.setBookedByUsername(user.getUsername()));
        return response;
    }

    private BookingResponse mapBookingResponse(Booking booking, Room room) {
        BookingResponse response = bookingMapper.toResponse(booking);
        response.setRoomName(room.getName());
        userRepository.findById(booking.getUserId()).ifPresent(user -> response.setBookedByUsername(user.getUsername()));
        return response;
    }
}
