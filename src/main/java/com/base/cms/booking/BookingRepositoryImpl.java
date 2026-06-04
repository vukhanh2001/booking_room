package com.base.cms.booking;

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
public class BookingRepositoryImpl extends BaseRepositoryImpl<Booking, BookingSearchDTO> {

    public BookingRepositoryImpl() {
        super(Booking.class);
    }

    @Override
    protected List<Predicate> buildPredicates(Root<Booking> root, CriteriaQuery<?> query,
            CriteriaBuilder cb, BookingSearchDTO searchDTO) {
        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(root.get("isDelete"), false));

        if (searchDTO == null) {
            return predicates;
        }

        if (searchDTO.getRoomId() != null) {
            predicates.add(cb.equal(root.get("roomId"), searchDTO.getRoomId()));
        }
        if (searchDTO.getUserId() != null) {
            predicates.add(cb.equal(root.get("userId"), searchDTO.getUserId()));
        }
        if (StringUtils.hasText(searchDTO.getStatus())) {
            predicates.add(cb.equal(root.get("status"), searchDTO.getStatus()));
        }
        if (searchDTO.getStartFrom() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("startTime"), searchDTO.getStartFrom()));
        }
        if (searchDTO.getEndTo() != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("endTime"), searchDTO.getEndTo()));
        }
        if (StringUtils.hasText(searchDTO.getSearchTerm())) {
            String term = "%" + searchDTO.getSearchTerm().toLowerCase() + "%";
            predicates.add(cb.or(
                    cb.like(cb.lower(root.get("title")), term),
                    cb.like(cb.lower(root.get("description")), term)
            ));
        }

        return predicates;
    }
}
