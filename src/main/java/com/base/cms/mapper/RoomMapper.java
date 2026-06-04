package com.base.cms.mapper;

import com.base.cms.dto.room.BuildingResponse;
import com.base.cms.dto.room.RoomCreateRequest;
import com.base.cms.dto.room.RoomResponse;
import com.base.cms.dto.room.RoomUpdateRequest;
import com.base.cms.model.Building;
import com.base.cms.model.Room;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface RoomMapper {

    RoomResponse toResponse(Room room);

    List<RoomResponse> toResponseList(List<Room> rooms);

    Room toEntity(RoomCreateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void update(RoomUpdateRequest source, @MappingTarget Room target);

    BuildingResponse toBuildingResponse(Building building);

    List<BuildingResponse> toBuildingResponseList(List<Building> buildings);
}
