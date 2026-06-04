package com.base.cms.repository.base;

import com.base.cms.common.constant.Direction;
import com.base.cms.common.dto.response.DropdownData;
import com.base.cms.common.dto.response.TreeData;
import com.base.cms.common.dto.response.TreeDropdownData;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

public interface BaseRepositoryCustom<T, S> {
    // --- Overloaded Methods for Searching with Optional Projection ---
    Page<T> findAllWithFilters(S searchDTO);
    <P> Page<P> findAllWithFilters(S searchDTO, Class<P> projectionClass);

    List<T> findAllWithFiltersAndSort(S searchDTO);
    <P> List<P> findAllWithFiltersAndSort(S searchDTO, Class<P> projectionClass);

    List<TreeData<T>> findAsTree(S searchDTO, Object rootParentId);
    <P> List<TreeData<P>> findAsTree(S searchDTO, Object rootParentId, Function<T, P> mapper);

    Page<T> findChildrenOf(Object parentId, S searchDTO);

    // --- Utility Methods ---
    List<DropdownData> findForDropdown(String valueField, String labelField, S searchDTO);
    List<TreeDropdownData> findForTreeDropdown(String valueField, String labelField, S searchDTO, Object rootParentId);

    Optional<T> findOneWithFilters(S searchDTO);

    long count(S searchDTO);

    boolean existsWithFilters(S searchDTO);

    Page<TreeData<T>> findAsTreePageable(S searchDTO, Object rootParentId);

    <P> Page<TreeData<P>> findAsTreePageable(S searchDTO, Object rootParentId, Function<T, P> mapper);

    // --- Soft Delete & Restore ---
    int softDeleteById(UUID id);
    int softDeleteByIds(List<UUID> ids);
    int restoreById(UUID id);
    int restoreByIds(List<UUID> ids);

    // --- Batch Update & Delete ---
    int updateFieldByFilter(S searchDTO, String fieldName, Object value);
    int hardDeleteByFilter(S searchDTO);
    <P> Optional<P> findById(Object id, Class<P> projectionClass);

    // --- Position Management ---
    /**
     * Di chuyển hoặc đổi chỗ một item trong cùng scope
     * - Nếu có id2: đổi chỗ 2 items
     * - Nếu có direction: di chuyển 1 bước lên/xuống
     * - Nếu có cả direction và steps: di chuyển nhiều bước
     *
     * @param sourceId ID của item cần di chuyển
     * @param targetId ID của item thứ hai để đổi chỗ (nullable)
     * @param direction Hướng di chuyển UP/DOWN (nullable)
     * @param steps Số bước di chuyển (mặc định 1)
     * @param sortField Tên trường sort order
     * @param scopeField Tên trường scope
     */
    void moveOnePosition(UUID sourceId, UUID targetId, Direction direction, Integer steps, String sortField, String scopeField);

    // Trong BaseRepositoryImpl<T, S>
    <N extends Number> Optional<N> aggregate(S searchDTO, String field, BaseRepositoryImpl.AggregationType type, Class<N> resultType);

    // --- Tree helpers (cho mọi entity có field id + parentId) ---
    /**
     * Trả về danh sách ID của tất cả con/cháu của một node (KHÔNG bao gồm chính nó).
     * Triển khai BFS bằng JPA để portable mọi RDBMS, có chống cycle dữ liệu xấu.
     *
     * @param rootId ID node gốc cần lấy subtree.
     * @return List<UUID> các descendant; rỗng nếu rootId null hoặc không có con.
     */
    List<UUID> findDescendantIds(UUID rootId);

    /**
     * Trả về danh sách ID tổ tiên từ gần đến xa (parent → grandparent → ... → root).
     * KHÔNG bao gồm chính node truyền vào.
     *
     * @param nodeId ID node cần truy ngược.
     * @return List<UUID> ancestor theo thứ tự gần → xa; rỗng nếu node là root hoặc không tồn tại.
     */
    List<UUID> findAncestorIds(UUID nodeId);

    /**
     * Kiểm tra xem việc gán parentId mới cho một node có tạo ra vòng lặp (cycle) hay không.
     * Cycle xảy ra khi newParentId chính là node, hoặc nằm trong subtree của node.
     *
     * @param nodeId        ID node sẽ được cập nhật parent.
     * @param newParentId   ID parent mới (có thể null = chuyển thành root, an toàn).
     * @return true nếu việc gán sẽ tạo cycle.
     */
    boolean wouldCreateCycle(UUID nodeId, UUID newParentId);
}
