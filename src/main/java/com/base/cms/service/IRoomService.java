package com.base.cms.service;

import com.base.cms.common.dto.response.PageResponse;
import com.base.cms.dto.room.BuildingResponse;
import com.base.cms.dto.room.RoomCreateRequest;
import com.base.cms.dto.room.RoomResponse;
import com.base.cms.dto.room.RoomSearchDTO;
import com.base.cms.dto.room.RoomUpdateRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IRoomService {

    @Transactional(readOnly = true)
    PageResponse<RoomResponse> search(RoomSearchDTO searchDTO);

    @Transactional(readOnly = true)
    Optional<RoomResponse> findById(UUID id);

    @Transactional
    RoomResponse create(RoomCreateRequest request);

    @Transactional
    RoomResponse update(UUID id, RoomUpdateRequest request);

    @Transactional
    void delete(UUID id);

    @Transactional(readOnly = true)
    List<BuildingResponse> getAllBuildings();
}
