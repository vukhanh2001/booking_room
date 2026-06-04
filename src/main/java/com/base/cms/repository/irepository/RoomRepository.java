package com.base.cms.repository.irepository;

import com.base.cms.dto.room.RoomSearchDTO;
import com.base.cms.model.Room;
import com.base.cms.repository.base.BaseRepository;
import com.base.cms.repository.base.BaseRepositoryCustom;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoomRepository extends BaseRepository<Room, UUID>, BaseRepositoryCustom<Room, RoomSearchDTO> {
    Optional<Room> findByCode(String code);
    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, UUID id);
}
