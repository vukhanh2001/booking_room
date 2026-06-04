package com.base.cms.repository.impl;

import com.base.cms.dto.sysPermission.SysPermissionResponse;
import com.base.cms.dto.sysPermission.SysPermissionSearchDTO;
import com.base.cms.model.SysPermission;
import com.base.cms.model.SysPermission_;
import com.base.cms.model.SysRolePermission;
import com.base.cms.model.SysRolePermission_;
import com.base.cms.model.SysRole_;
import com.base.cms.model.SysUserRole;
import com.base.cms.model.SysUserRole_;
import com.base.cms.repository.base.BaseRepositoryImpl;
import com.base.cms.repository.custom.SysPermissionRepositoryCustom;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public class SysPermissionRepositoryImpl extends BaseRepositoryImpl<SysPermission, SysPermissionSearchDTO> implements SysPermissionRepositoryCustom {

    public SysPermissionRepositoryImpl() {
        super(SysPermission.class);
    }

    @Override
    public List<SysPermissionResponse> getPermissionInfoByRoleId(UUID roleId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<SysPermissionResponse> cq = cb.createQuery(SysPermissionResponse.class);

        Root<SysPermission> permissionRoot = cq.from(SysPermission.class);
        Root<SysRolePermission> rolePermissionRoot = cq.from(SysRolePermission.class);

        cq.select(cb.construct(
                SysPermissionResponse.class,
                permissionRoot.get(SysPermission_.id),
                permissionRoot.get(SysPermission_.permission),
                permissionRoot.get(SysPermission_.description)
        )).distinct(true);

        cq.where(
                cb.and(
                        cb.equal(rolePermissionRoot.get(SysRolePermission_.roleId), roleId),
                        cb.equal(rolePermissionRoot.get(SysRolePermission_.permissionId), permissionRoot.get(SysPermission_.id))
                )
        );

        return entityManager.createQuery(cq).getResultList();
    }

    @Override
    public List<String> getPermissionInfoByUserId(UUID userId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<String> cq = cb.createQuery(String.class);

        // Vì không có các mối quan hệ được quản lý (managed relationships), chúng ta join các bảng
        // bằng cách tạo nhiều root và liên kết chúng trong mệnh đề WHERE.
        Root<SysUserRole> userRoleRoot = cq.from(SysUserRole.class);
        Root<SysRolePermission> rolePermissionRoot = cq.from(SysRolePermission.class);
        Root<SysPermission> permissionRoot = cq.from(SysPermission.class);

        cq.select(permissionRoot.get(SysPermission_.permission)).distinct(true);

        // Mệnh đề WHERE liên kết ba bảng và lọc theo userId
        cq.where(cb.and(
                cb.equal(userRoleRoot.get(SysUserRole_.userId), userId),
                cb.equal(userRoleRoot.get(SysUserRole_.roleId), rolePermissionRoot.get(SysRolePermission_.roleId)),
                cb.equal(rolePermissionRoot.get(SysRolePermission_.permissionId), permissionRoot.get(SysPermission_.id))
        ));
        return entityManager.createQuery(cq).getResultList();
    }

    @Override
    public List<String> getRoleCodesByUserId(UUID userId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<String> cq = cb.createQuery(String.class);

        // Join SysUserRole và SysRole để lấy role codes
        Root<SysUserRole> userRoleRoot = cq.from(SysUserRole.class);
        Root<com.base.cms.model.SysRole> roleRoot = cq.from(com.base.cms.model.SysRole.class);

        cq.select(roleRoot.get(SysRole_.code)).distinct(true);

        // Liên kết user_role với role và lọc theo userId
        cq.where(cb.and(
                cb.equal(userRoleRoot.get(SysUserRole_.userId), userId),
                cb.equal(userRoleRoot.get(SysUserRole_.roleId), roleRoot.get("id"))
        ));

        return entityManager.createQuery(cq).getResultList();
    }

    @Override
    public Map<UUID, List<SysPermissionResponse>> getPermissionInfoByUserIds(List<UUID> userIds) {
        if (userIds == null || userIds.isEmpty()) return new HashMap<>();
        var cb = entityManager.getCriteriaBuilder();
        var cq = cb.createTupleQuery();
        var permissionRoot = cq.from(SysPermission.class);
        var rolePermissionRoot = cq.from(SysRolePermission.class);
        var userRoleRoot = cq.from(SysUserRole.class);
        cq.multiselect(
                userRoleRoot.get(SysUserRole_.userId),         // Index 0
                permissionRoot.get(SysPermission_.id),          // Index 1
                permissionRoot.get(SysPermission_.permission),  // Index 2
                permissionRoot.get(SysPermission_.description)  // Index 3
        ).distinct(true);
        cq.where(
                cb.and(
                        userRoleRoot.get(SysUserRole_.userId).in(userIds),
                        cb.equal(userRoleRoot.get(SysUserRole_.roleId), rolePermissionRoot.get(SysRolePermission_.roleId)),
                        cb.equal(rolePermissionRoot.get(SysRolePermission_.permissionId), permissionRoot.get(SysPermission_.id))
                )
        );
        List<Tuple> tuples = entityManager.createQuery(cq).getResultList();
        Map<UUID, List<SysPermissionResponse>> result = new HashMap<>();
        for (Tuple t : tuples) {
            UUID userId = t.get(0, UUID.class);
            // FIX: Use correct indexes to map tuple to DTO
            SysPermissionResponse dto = new SysPermissionResponse(
                    t.get(1, UUID.class),       // permissionId is at index 1
                    t.get(2, String.class),     // permission string is at index 2
                    t.get(3, String.class)      // description is at index 3
            );
            result.computeIfAbsent(userId, k -> new ArrayList<>()).add(dto);
        }
        return result;
    }

    /**
     * Overrides the base method to build custom filter predicates for SysPermission.
     * This method is called automatically by `findAllWithFilters`.
     *
     * @param root The root entity (SysPermission).
     * @param query The CriteriaQuery object for creating subqueries.
     * @param cb The CriteriaBuilder.
     * @param searchDTO The DTO containing search parameters.
     * @return A list of predicates for the WHERE clause.
     */
    @Override
    protected List<Predicate> buildPredicates(Root<SysPermission> root, CriteriaQuery<?> query, CriteriaBuilder cb, SysPermissionSearchDTO searchDTO) {
        List<Predicate> predicates = new ArrayList<>();
        // Always filter out soft-deleted records for search queries
        predicates.add(cb.equal(root.get(SysPermission_.isDelete), false));

        if (searchDTO == null) {
            return predicates;
        }

        // 1. Filter by permission name/code (if provided)
        if (StringUtils.hasText(searchDTO.getPermission())) {
            predicates.add(cb.like(cb.lower(root.get(SysPermission_.permission)), "%" + searchDTO.getPermission().toLowerCase() + "%"));
        }

        // 2. Filter by roleId using a subquery (if provided)
        // This checks for the existence of a record in the SysRolePermission join table.
        if (searchDTO.getRoleId() != null) {
            Subquery<Long> subquery = query.subquery(Long.class);
            Root<SysRolePermission> subRoot = subquery.from(SysRolePermission.class);
            subquery.select(cb.literal(1L)); // Select 1 for existence check

            Predicate roleIdMatch = cb.equal(subRoot.get(SysRolePermission_.roleId), searchDTO.getRoleId());
            Predicate permissionIdMatch = cb.equal(subRoot.get(SysRolePermission_.permissionId), root.get(SysPermission_.id));

            subquery.where(cb.and(roleIdMatch, permissionIdMatch));

            predicates.add(cb.exists(subquery));
        }

        return predicates;
    }
}
