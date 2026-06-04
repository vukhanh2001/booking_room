package com.base.cms.controller;

import com.base.cms.common.exception.BusinessException;
import com.base.cms.common.exception.MessageCode;
import com.base.cms.common.response.ApiResponse;
import com.base.cms.common.dto.response.PageResponse;
import com.base.cms.dto.room.BuildingResponse;
import com.base.cms.dto.room.RoomCreateRequest;
import com.base.cms.dto.room.RoomResponse;
import com.base.cms.dto.room.RoomSearchDTO;
import com.base.cms.dto.room.RoomUpdateRequest;
import com.base.cms.service.IRoomService;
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

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/facility/rooms")
@Tag(name = "Room API", description = "API quản lý phòng học và cơ sở vật chất")
@SecurityRequirement(name = "bearerAuth")
public class RoomController {

    private final IRoomService roomService;

    @Autowired
    public RoomController(IRoomService roomService) {
        this.roomService = roomService;
    }

    @Operation(summary = "Tìm kiếm phòng học có phân trang và lọc")
    @PostMapping("/search")
    @PreAuthorize("hasAnyAuthority('room:view', 'room:manage')")
    public ResponseEntity<ApiResponse<PageResponse<RoomResponse>>> search(@RequestBody RoomSearchDTO searchDTO) {
        return ResponseEntity.ok(ApiResponse.success(roomService.search(searchDTO)));
    }

    @Operation(summary = "Lấy chi tiết một phòng học theo ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('room:view', 'room:manage')")
    public ResponseEntity<ApiResponse<RoomResponse>> getById(@PathVariable UUID id) {
        RoomResponse room = roomService.findById(id)
                .orElseThrow(() -> new BusinessException(MessageCode.ROOM_NOT_FOUND));
        return ResponseEntity.ok(ApiResponse.success(room));
    }

    @Operation(summary = "Tạo phòng học mới")
    @PostMapping
    @PreAuthorize("hasAnyAuthority('room:create', 'room:manage')")
    public ResponseEntity<ApiResponse<RoomResponse>> create(@Valid @RequestBody RoomCreateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(roomService.create(request)));
    }

    @Operation(summary = "Cập nhật thông tin phòng học")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('room:update', 'room:manage')")
    public ResponseEntity<ApiResponse<RoomResponse>> update(@PathVariable UUID id,
            @Valid @RequestBody RoomUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(roomService.update(id, request)));
    }

    @Operation(summary = "Xóa phòng học (xóa mềm)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('room:delete', 'room:manage')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        roomService.delete(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @Operation(summary = "Lấy danh sách tòa nhà (dùng cho dropdown)")
    @GetMapping("/buildings")
    @PreAuthorize("hasAnyAuthority('room:view', 'room:manage')")
    public ResponseEntity<ApiResponse<List<BuildingResponse>>> getBuildings() {
        return ResponseEntity.ok(ApiResponse.success(roomService.getAllBuildings()));
    }
}
