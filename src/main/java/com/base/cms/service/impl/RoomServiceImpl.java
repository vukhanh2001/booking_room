package com.base.cms.service.impl;

import com.base.cms.common.dto.response.PageResponse;
import com.base.cms.common.exception.BusinessException;
import com.base.cms.common.exception.MessageCode;
import com.base.cms.dto.room.BuildingResponse;
import com.base.cms.dto.room.RoomCreateRequest;
import com.base.cms.dto.room.RoomResponse;
import com.base.cms.dto.room.RoomSearchDTO;
import com.base.cms.dto.room.RoomUpdateRequest;
import com.base.cms.mapper.RoomMapper;
import com.base.cms.model.Building;
import com.base.cms.model.Room;
import com.base.cms.repository.irepository.BuildingRepository;
import com.base.cms.repository.irepository.RoomRepository;
import com.base.cms.service.IRoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements IRoomService {

    private final RoomRepository roomRepository;
    private final BuildingRepository buildingRepository;
    private final RoomMapper roomMapper;

    @Transactional(readOnly = true)
    @Override
    public PageResponse<RoomResponse> search(RoomSearchDTO searchDTO) {
        Page<Room> page = roomRepository.findAllWithFilters(searchDTO);
        Page<RoomResponse> responsePage = page.map(room -> {
            RoomResponse response = roomMapper.toResponse(room);
            buildingRepository.findByCode(room.getBuildingCode())
                    .ifPresent(b -> response.setBuildingName(b.getName()));
            return response;
        });
        return new PageResponse<>(responsePage);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<RoomResponse> findById(UUID id) {
        return roomRepository.findById(id).map(room -> {
            RoomResponse response = roomMapper.toResponse(room);
            buildingRepository.findByCode(room.getBuildingCode())
                    .ifPresent(b -> response.setBuildingName(b.getName()));
            return response;
        });
    }

    @Transactional
    @Override
    public RoomResponse create(RoomCreateRequest request) {
        if (roomRepository.existsByCode(request.getCode())) {
            throw new BusinessException(MessageCode.ROOM_ALREADY_EXISTS);
        }
        Room room = roomMapper.toEntity(request);
        Room saved = roomRepository.save(room);
        RoomResponse response = roomMapper.toResponse(saved);
        buildingRepository.findByCode(saved.getBuildingCode())
                .ifPresent(b -> response.setBuildingName(b.getName()));
        return response;
    }

    @Transactional
    @Override
    public RoomResponse update(UUID id, RoomUpdateRequest request) {
        Room existing = roomRepository.findById(id)
                .orElseThrow(() -> new BusinessException(MessageCode.ROOM_NOT_FOUND));
        roomMapper.update(request, existing);
        Room saved = roomRepository.save(existing);
        RoomResponse response = roomMapper.toResponse(saved);
        buildingRepository.findByCode(saved.getBuildingCode())
                .ifPresent(b -> response.setBuildingName(b.getName()));
        return response;
    }

    @Transactional
    @Override
    public void delete(UUID id) {
        roomRepository.findById(id)
                .orElseThrow(() -> new BusinessException(MessageCode.ROOM_NOT_FOUND));
        roomRepository.softDeleteById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public List<BuildingResponse> getAllBuildings() {
        List<Building> buildings = buildingRepository.findAll();
        return roomMapper.toBuildingResponseList(buildings);
    }
}
