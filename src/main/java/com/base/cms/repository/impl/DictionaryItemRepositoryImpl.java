package com.base.cms.repository.impl;

import com.base.cms.dto.dictionaryItem.DictionaryItemSearchDTO;
import com.base.cms.model.DictionaryItem;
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
public class DictionaryItemRepositoryImpl extends BaseRepositoryImpl<DictionaryItem, DictionaryItemSearchDTO> {
    public DictionaryItemRepositoryImpl() {
        super(DictionaryItem.class);
    }

    @Override
    protected List<Predicate> buildPredicates(Root<DictionaryItem> root, CriteriaQuery<?> query, CriteriaBuilder cb, DictionaryItemSearchDTO searchDTO) {
        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(root.get("isDelete"), false));

        if (searchDTO == null) {
            return predicates;
        }

        if (StringUtils.hasText(searchDTO.getDictType())) {
            predicates.add(cb.equal(root.get("dictType"), searchDTO.getDictType().trim()));
        }

        if (StringUtils.hasText(searchDTO.getName())) {
            String pattern = "%" + searchDTO.getName().toLowerCase().trim() + "%";
            predicates.add(cb.like(cb.lower(root.get("label")), pattern));
        }

        if (StringUtils.hasText(searchDTO.getSearchTerm())) {
            String pattern = "%" + searchDTO.getSearchTerm().toLowerCase().trim() + "%";
            predicates.add(cb.or(
                    cb.like(cb.lower(root.get("label")), pattern),
                    cb.like(cb.lower(root.get("labelEn")), pattern),
                    cb.like(cb.lower(root.get("value")), pattern)
            ));
        }

        return predicates;
    }
}
