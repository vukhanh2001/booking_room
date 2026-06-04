package com.base.cms.repository.impl;

import com.base.cms.dto.room.RoomSearchDTO;
import com.base.cms.model.Room;
import com.base.cms.repository.base.BaseRepositoryImpl;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Repository
public class RoomRepositoryImpl extends BaseRepositoryImpl<Room, RoomSearchDTO> {

    public RoomRepositoryImpl() {
        super(Room.class);
    }

    @Override
    protected List<Predicate> buildPredicates(Root<Room> root, CriteriaQuery<?> query,
            CriteriaBuilder cb, RoomSearchDTO searchDTO) {
        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(root.get("isDelete"), false));

        if (searchDTO == null) return predicates;

        if (StringUtils.hasText(searchDTO.getBuildingCode())) {
            predicates.add(cb.equal(root.get("buildingCode"), searchDTO.getBuildingCode()));
        }
        if (StringUtils.hasText(searchDTO.getRoomType())) {
            predicates.add(cb.equal(root.get("roomType"), searchDTO.getRoomType()));
        }
        if (StringUtils.hasText(searchDTO.getStatus())) {
            predicates.add(cb.equal(root.get("status"), searchDTO.getStatus()));
        }
        if (StringUtils.hasText(searchDTO.getSearchTerm())) {
            String term = "%" + searchDTO.getSearchTerm().toLowerCase() + "%";
            predicates.add(cb.or(
                cb.like(cb.lower(root.get("name")), term),
                cb.like(cb.lower(root.get("code")), term)
            ));
        }

        return predicates;
    }
}
