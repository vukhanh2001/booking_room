package com.base.cms.repository.irepository;

import com.base.cms.model.Building;
import com.base.cms.repository.base.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface BuildingRepository extends BaseRepository<Building, UUID> {
    Optional<Building> findByCode(String code);
}
