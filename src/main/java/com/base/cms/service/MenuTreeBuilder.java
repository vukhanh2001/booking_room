package com.base.cms.service;

import com.base.cms.dto.sysMenu.MenuResponse;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Helper xây cây {@link MenuResponse} từ danh sách phẳng.
 * <p>
 * Khác với {@code BaseRepositoryImpl.buildTree} (trả về {@code TreeData<T>}, một wrapper), helper
 * này gắn trực tiếp vào field {@code children} của {@link MenuResponse} — phù hợp khi DTO tự
 * mang cấu trúc cây thay vì cần wrapper.
 * <p>
 * Triển khai 2 lượt O(n) với {@link HashMap} để liên kết cha-con, sắp xếp con theo {@code sortOrder}.
 */
public final class MenuTreeBuilder {

    private MenuTreeBuilder() {
        // utility class
    }

    /**
     * Build cây từ danh sách phẳng các {@link MenuResponse} (mỗi node có {@code parentId}).
     *
     * @param flat         Danh sách phẳng các node — children của mỗi node được giả định là rỗng.
     * @param rootParentId ID parent của cấp gốc cần trả về. Truyền {@code null} để trả nhóm root
     *                     (những node có {@code parentId == null} hoặc không tìm thấy cha trong list).
     * @return Danh sách các root node, mỗi root tự chứa subtree đầy đủ.
     */
    public static List<MenuResponse> build(List<MenuResponse> flat, UUID rootParentId) {
        if (flat == null || flat.isEmpty()) {
            return new ArrayList<>();
        }

        // Reset children để tránh dữ liệu cũ rò rỉ từ caller
        for (MenuResponse node : flat) {
            node.setChildren(new ArrayList<>());
        }

        Map<UUID, MenuResponse> byId = new HashMap<>(flat.size());
        for (MenuResponse node : flat) {
            if (node.getId() != null) {
                byId.put(node.getId(), node);
            }
        }

        List<MenuResponse> roots = new ArrayList<>();
        for (MenuResponse node : flat) {
            UUID pid = node.getParentId();
            boolean isRoot = (rootParentId == null && pid == null) || Objects.equals(pid, rootParentId);
            if (isRoot) {
                roots.add(node);
            } else if (pid != null) {
                MenuResponse parent = byId.get(pid);
                if (parent != null) {
                    parent.getChildren().add(node);
                } else if (rootParentId == null) {
                    // Cha không có trong tập dữ liệu (ví dụ: user không có quyền thấy cha)
                    // → coi như orphan root để tránh mất menu trong sidebar
                    roots.add(node);
                }
            }
        }

        sortRecursively(roots);
        return roots;
    }

    /**
     * Sắp xếp đệ quy theo {@link MenuResponse#getSortOrder()}. Null sortOrder coi như cuối.
     */
    private static void sortRecursively(List<MenuResponse> nodes) {
        if (nodes == null || nodes.isEmpty()) {
            return;
        }
        nodes.sort(Comparator.comparing(
                MenuResponse::getSortOrder,
                Comparator.nullsLast(Integer::compareTo)
        ));
        for (MenuResponse n : nodes) {
            sortRecursively(n.getChildren());
        }
    }
}
