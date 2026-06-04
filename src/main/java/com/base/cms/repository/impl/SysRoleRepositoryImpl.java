package com.base.cms.repository.impl;

import com.base.cms.dto.sysPermission.SysPermissionResponse;
import com.base.cms.dto.sysRole.SysRoleResponse;
import com.base.cms.dto.sysRole.SysRoleSearchDTO;
import com.base.cms.dto.userRole.UserRoleProjection;
import com.base.cms.mapper.SysRoleMapper;
import com.base.cms.model.SysPermission;
import com.base.cms.model.SysPermission_;
import com.base.cms.model.SysRole;
import com.base.cms.model.SysRolePermission;
import com.base.cms.model.SysRolePermission_;
import com.base.cms.model.SysRole_;
import com.base.cms.model.SysUserRole;
import com.base.cms.model.SysUserRole_;
import com.base.cms.repository.base.BaseRepositoryImpl;
import com.base.cms.repository.custom.SysRoleRepositoryCustom;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public class SysRoleRepositoryImpl extends BaseRepositoryImpl<SysRole, SysRoleSearchDTO> implements SysRoleRepositoryCustom {

    @Autowired
    private SysRoleMapper sysRoleMapper;

    public SysRoleRepositoryImpl() {
        super(SysRole.class);
    }

    /**
     * Ghi đè phương thức buildPredicates để thêm logic lọc cụ thể cho SysRole.
     * Chữ ký phương thức này phải khớp với lớp cha BaseRepositoryImpl.
     *
     * @param root      Đối tượng Root của Criteria API cho SysRole.
     * @param query     Đối tượng CriteriaQuery của truy vấn hiện tại. Cần thiết để khớp với lớp cha.
     * @param cb        Đối tượng CriteriaBuilder của Criteria API.
     * @param searchDTO DTO chứa các tham số tìm kiếm cho SysRole.
     * @return Danh sách các Predicate sẽ được áp dụng cho mệnh đề WHERE.
     */
    @Override
    protected List<Predicate> buildPredicates(Root<SysRole> root, CriteriaQuery<?> query, CriteriaBuilder cb, SysRoleSearchDTO searchDTO) {
        List<Predicate> predicates = new ArrayList<>();
        // Điều kiện mặc định: luôn chỉ lấy các vai trò chưa bị xóa mềm
        predicates.add(cb.equal(root.get(SysRole_.IS_DELETE), false));

        if (searchDTO == null) {
            return predicates;
        }

        // Lọc theo tên vai trò (không phân biệt hoa thường, tìm kiếm gần đúng)
        if (StringUtils.hasText(searchDTO.getName())) {
            predicates.add(cb.like(cb.lower(root.get(SysRole_.name)), "%" + searchDTO.getName().toLowerCase().trim() + "%"));
        }

        // Lọc theo mã vai trò (không phân biệt hoa thường, tìm kiếm gần đúng)
        if (StringUtils.hasText(searchDTO.getCode())) {
            predicates.add(cb.like(cb.lower(root.get(SysRole_.code)), "%" + searchDTO.getCode().toLowerCase().trim() + "%"));
        }
        return predicates;
    }

    /**
     * Lấy danh sách role của user theo userId (chuẩn 3NF, join qua bảng SysUserRole)
     * Tối ưu bằng cách sử dụng Constructor Projection của JPA.
     */
    @Override
    public List<SysRoleResponse> getRoleInfoByUserId(UUID userId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<SysRoleResponse> cq = cb.createQuery(SysRoleResponse.class);
        Root<SysRole> roleRoot = cq.from(SysRole.class);
        Root<SysUserRole> userRoleRoot = cq.from(SysUserRole.class);

        // Sử dụng cb.construct để ánh xạ trực tiếp kết quả truy vấn vào DTO
        cq.select(cb.construct(
                SysRoleResponse.class,
                roleRoot.get(SysRole_.id),
                roleRoot.get(SysRole_.code),
                roleRoot.get(SysRole_.name)
        )).distinct(true);

        cq.where(
            cb.and(
                cb.equal(userRoleRoot.get(SysUserRole_.userId), userId),
                cb.equal(userRoleRoot.get(SysUserRole_.roleId), roleRoot.get(SysRole_.id))
            )
        );

        return entityManager.createQuery(cq).getResultList();
    }

    /**
     * Lấy danh sách quyền (permission) của một vai trò (role) theo roleId.
     * Tối ưu bằng cách sử dụng Constructor Projection của JPA để ánh xạ kết quả vào PermissionResponse DTO.
     *
     * @param roleId ID của vai trò cần tìm kiếm quyền.
     * @return Danh sách các PermissionResponse tương ứng với vai trò.
     */
    @Override
    public List<SysPermissionResponse> findPermissionsByRoleId(UUID roleId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<SysPermissionResponse> cq = cb.createQuery(SysPermissionResponse.class);
        Root<SysPermission> permissionRoot = cq.from(SysPermission.class);
        Root<SysRolePermission> rolePermissionRoot = cq.from(SysRolePermission.class);

        // Sử dụng cb.construct để ánh xạ trực tiếp kết quả truy vấn vào DTO
        // Giả định PermissionResponse có constructor nhận (id, code, name)
        cq.select(cb.construct(
                SysPermissionResponse.class,
                permissionRoot.get(SysPermission_.id),
                permissionRoot.get(SysPermission_.permission),
                permissionRoot.get(SysPermission_.description)
        )).distinct(true);

        cq.where(cb.and(
                // Lọc theo roleId từ bảng trung gian SysRolePermission
                cb.equal(rolePermissionRoot.get(SysRolePermission_.roleId), roleId),
                // Join bảng SysRolePermission với SysPermission
                cb.equal(rolePermissionRoot.get(SysRolePermission_.permissionId), permissionRoot.get(SysPermission_.id)),
                // Chỉ lấy các permission chưa bị xóa mềm (good practice)
                cb.equal(permissionRoot.get(SysPermission_.isDelete), false)
        ));

        return entityManager.createQuery(cq).getResultList();
    }

    /**
     * Lấy danh sách các cặp (userId, roleId, roleName) cho một danh sách các userId.
     * Tương đương với JPQL: "SELECT new com.base.cms.dto.projection.UserRoleProjection(ur.userId, r.id, r.name) FROM SysRole r JOIN SysUserRole ur ON r.id = ur.roleId WHERE ur.userId IN :userIds"
     *
     * @param userIds Danh sách các ID của người dùng.
     * @return Danh sách các UserRoleProjection.
     */
    @Override
    public List<UserRoleProjection> findUserRolesByUserIds(List<UUID> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return Collections.emptyList();
        }

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<UserRoleProjection> cq = cb.createQuery(UserRoleProjection.class);
        Root<SysRole> roleRoot = cq.from(SysRole.class);
        Root<SysUserRole> userRoleRoot = cq.from(SysUserRole.class);

        cq.select(cb.construct(
                UserRoleProjection.class,
                userRoleRoot.get(SysUserRole_.userId),
                roleRoot.get(SysRole_.id),
                roleRoot.get(SysRole_.name),
                roleRoot.get(SysRole_.code)
        ));

        // Tạo mệnh đề JOIN và WHERE
        Predicate joinPredicate = cb.equal(userRoleRoot.get(SysUserRole_.roleId), roleRoot.get(SysRole_.id));
        Predicate userInPredicate = userRoleRoot.get(SysUserRole_.userId).in(userIds);

        cq.where(cb.and(joinPredicate, userInPredicate));

        return entityManager.createQuery(cq).getResultList();
    }

    @Override
    public Map<UUID, List<SysRoleResponse>> getRoleInfoByUserIds(List<UUID> userIds) {
        if (userIds == null || userIds.isEmpty()) return new HashMap<>();
        var cb = entityManager.getCriteriaBuilder();
        var cq = cb.createQuery(Object[].class);
        var roleRoot = cq.from(SysRole.class);
        var userRoleRoot = cq.from(SysUserRole.class);
        cq.multiselect(userRoleRoot.get(SysUserRole_.userId), roleRoot).distinct(true);
        cq.where(
            cb.and(
                userRoleRoot.get(SysUserRole_.userId).in(userIds),
                cb.equal(userRoleRoot.get(SysUserRole_.roleId), roleRoot.get(SysRole_.id))
            )
        );
        Map<UUID, List<SysRoleResponse>> result = new HashMap<>();
        for (Object[] row : entityManager.createQuery(cq).getResultList()) {
            UUID userId = (UUID) row[0];
            SysRole role = (SysRole) row[1];
            result.computeIfAbsent(userId, k -> new ArrayList<>()).add(
                sysRoleMapper.toResponse(role, Collections.emptyMap())
            );
        }
        return result;
    }

    @Override
    public List<UUID> findIdsByCodeIn(List<String> roleCodes) {
        if (CollectionUtils.isEmpty(roleCodes)) {
            return Collections.emptyList();
        }

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<UUID> cq = cb.createQuery(UUID.class);
        Root<SysRole> root = cq.from(SysRole.class);

        cq.select(root.get(SysRole_.id));
        cq.where(root.get(SysRole_.code).in(roleCodes));

        return entityManager.createQuery(cq).getResultList();
    }
}
