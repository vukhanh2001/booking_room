package com.base.cms.repository.impl;

import com.base.cms.dto.dictionary.DictionarySearchDTO;
import com.base.cms.model.Dictionary;
import com.base.cms.model.Dictionary_;
import com.base.cms.repository.base.BaseRepositoryImpl;
import com.base.cms.repository.custom.DictionaryRepositoryCustom;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;

@Repository
public class DictionaryRepositoryImpl extends BaseRepositoryImpl<Dictionary, DictionarySearchDTO>
        implements DictionaryRepositoryCustom {

    public DictionaryRepositoryImpl() {
        super(Dictionary.class);
    }

    @Override
    public List<Dictionary> findByDictType(String dictType) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Dictionary> cq = cb.createQuery(Dictionary.class);
        Root<Dictionary> root = cq.from(Dictionary.class);
        cq.where(cb.equal(root.get(Dictionary_.dictType), dictType));
        return entityManager.createQuery(cq).getResultList();
    }

    /**
     * Overrides the base method to build custom filter predicates for Dictionary.
     * This method is called automatically by `findAllWithFilters`.
     *
     * @param root      The root entity (Dictionary).
     * @param query     The CriteriaQuery object for creating subqueries.
     * @param cb        The CriteriaBuilder.
     * @param searchDTO The DTO containing search parameters.
     * @return A list of predicates for the WHERE clause.
     */
    @Override
    protected List<Predicate> buildPredicates(Root<Dictionary> root, CriteriaQuery<?> query, CriteriaBuilder cb,
            DictionarySearchDTO searchDTO) {
        List<Predicate> predicates = new ArrayList<>();
        // Always filter out soft-deleted records for search queries
        predicates.add(cb.equal(root.get(Dictionary_.isDelete), false));

        if (searchDTO == null) {
            return predicates;
        }
        return predicates;
    }
}
