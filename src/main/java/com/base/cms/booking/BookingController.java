package com.base.cms.booking;

import com.base.cms.common.exception.BusinessException;
import com.base.cms.common.exception.MessageCode;
import com.base.cms.common.response.ApiResponse;
import com.base.cms.common.dto.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/facility/bookings")
@Tag(name = "Booking API", description = "API quản lý đặt phòng học")
@SecurityRequirement(name = "bearerAuth")
public class BookingController {

    private final BookingService bookingService;

    @Autowired
    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @Operation(summary = "Tìm kiếm đặt phòng với phân trang")
    @PostMapping("/search")
    @PreAuthorize("hasAnyAuthority('room:view', 'room:manage')")
    public ResponseEntity<ApiResponse<PageResponse<BookingResponse>>> search(@RequestBody BookingSearchDTO searchDTO) {
        return ResponseEntity.ok(ApiResponse.success(bookingService.search(searchDTO)));
    }

    @Operation(summary = "Lấy chi tiết đặt phòng theo ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('room:view', 'room:manage')")
    public ResponseEntity<ApiResponse<BookingResponse>> getById(@PathVariable UUID id) {
        BookingResponse booking = bookingService.findById(id)
                .orElseThrow(() -> new BusinessException(MessageCode.BOOKING_NOT_FOUND));
        return ResponseEntity.ok(ApiResponse.success(booking));
    }

    @Operation(summary = "Tạo đặt phòng mới")
    @PostMapping
    @PreAuthorize("hasAnyAuthority('room:create', 'room:manage')")
    public ResponseEntity<ApiResponse<BookingResponse>> create(@Valid @RequestBody BookingCreateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(bookingService.create(request)));
    }

    @Operation(summary = "Cập nhật đặt phòng")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('room:update', 'room:manage')")
    public ResponseEntity<ApiResponse<BookingResponse>> update(@PathVariable UUID id,
            @Valid @RequestBody BookingUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(bookingService.update(id, request)));
    }

    @Operation(summary = "Xóa đặt phòng")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('room:delete', 'room:manage')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        bookingService.delete(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
