package com.base.cms.repository.impl;

import com.base.cms.dto.sysMenu.MenuResponse;
import com.base.cms.dto.sysMenu.SysMenuSearchDTO;
import com.base.cms.mapper.SysMenuMapper;
import com.base.cms.model.SysMenu;
import com.base.cms.model.SysMenu_;
import com.base.cms.model.SysRoleMenu;
import com.base.cms.model.SysRoleMenu_;
import com.base.cms.model.SysUserRole;
import com.base.cms.model.SysUserRole_;
import com.base.cms.repository.base.BaseRepositoryImpl;
import com.base.cms.repository.custom.SysMenuRepositoryCustom;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class SysMenuRepositoryImpl extends BaseRepositoryImpl<SysMenu, SysMenuSearchDTO> implements SysMenuRepositoryCustom {

    @Autowired
    private SysMenuMapper sysMenuMapper;

    public SysMenuRepositoryImpl() {
        super(SysMenu.class);
    }

    /**
     * Lấy danh sách menu của user theo userId (chuẩn 3NF, join qua SysUserRole và SysRoleMenu).
     * <p>
     * Trả về <b>flat list</b> {@link MenuResponse} — service sẽ tự build tree từ
     * {@code parentId} của từng node. Repository chuyên trách gom dữ liệu; logic phân cấp ở service.
     */
    @Override
    public List<MenuResponse> getMenuInfoByUserId(UUID userId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<SysMenu> cq = cb.createQuery(SysMenu.class);
        Root<SysMenu> menuRoot = cq.from(SysMenu.class);
        Root<SysRoleMenu> roleMenuRoot = cq.from(SysRoleMenu.class);
        Root<SysUserRole> userRoleRoot = cq.from(SysUserRole.class);

        cq.select(menuRoot).distinct(true);
        cq.where(
                cb.and(
                        cb.equal(roleMenuRoot.get(SysRoleMenu_.menuId), menuRoot.get(SysMenu_.id)),
                        cb.equal(userRoleRoot.get(SysUserRole_.roleId), roleMenuRoot.get(SysRoleMenu_.roleId)),
                        cb.equal(userRoleRoot.get(SysUserRole_.userId), userId)
                )
        );

        return entityManager.createQuery(cq).getResultList()
                .stream()
                .map(sysMenuMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Map<UUID, List<MenuResponse>> getMenuInfoByUserIds(List<UUID> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return new HashMap<>();
        }
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Object[]> cq = cb.createQuery(Object[].class);
        Root<SysMenu> menuRoot = cq.from(SysMenu.class);
        Root<SysRoleMenu> roleMenuRoot = cq.from(SysRoleMenu.class);
        Root<SysUserRole> userRoleRoot = cq.from(SysUserRole.class);

        cq.multiselect(userRoleRoot.get(SysUserRole_.userId), menuRoot).distinct(true);
        cq.where(
                cb.and(
                        cb.equal(roleMenuRoot.get(SysRoleMenu_.menuId), menuRoot.get(SysMenu_.id)),
                        cb.equal(userRoleRoot.get(SysUserRole_.roleId), roleMenuRoot.get(SysRoleMenu_.roleId)),
                        userRoleRoot.get(SysUserRole_.userId).in(userIds)
                )
        );

        Map<UUID, List<MenuResponse>> result = new HashMap<>();
        for (Object[] row : entityManager.createQuery(cq).getResultList()) {
            UUID userId = (UUID) row[0];
            SysMenu menu = (SysMenu) row[1];
            result.computeIfAbsent(userId, k -> new ArrayList<>()).add(sysMenuMapper.toResponse(menu));
        }
        return result;
    }
}
