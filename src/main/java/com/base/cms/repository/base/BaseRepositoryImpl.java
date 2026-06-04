package com.base.cms.repository.base;

import com.base.cms.common.constant.DelFlag;
import com.base.cms.common.constant.Direction;
import com.base.cms.common.dto.response.DropdownData;
import com.base.cms.common.dto.request.SearchBaseDTO;
import com.base.cms.common.dto.response.TreeData;
import com.base.cms.common.dto.response.TreeDropdownData;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaDelete;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.CriteriaUpdate;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Selection;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.util.StringUtils;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Recommended to change the generic signature for type safety.
 * This ensures that the search DTO 'S' provides the necessary pagination and sorting fields.
 */
public abstract class BaseRepositoryImpl<T, S extends SearchBaseDTO> implements BaseRepositoryCustom<T, S> {
    @PersistenceContext
    protected EntityManager entityManager;

    private final Class<T> domainClass;

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_PAGE_SIZE = 10;

    public BaseRepositoryImpl(Class<T> domainClass) {
        this.domainClass = domainClass;
    }

    /**
     * Xây dựng danh sách các điều kiện lọc (Predicate) dựa trên DTO tìm kiếm.
     * Các lớp con có thể ghi đè (override) phương thức này để cung cấp logic lọc tùy chỉnh.
     * <p>
     * Cài đặt mặc định trả về một danh sách rỗng, nghĩa là không có bộ lọc nào được áp dụng.
     *
     * @param root      Đối tượng Root của Criteria API.
     * @param query     Đối tượng CriteriaQuery của truy vấn hiện tại. Cần thiết để tạo các subquery.
     * @param cb        Đối tượng CriteriaBuilder của Criteria API.
     * @param searchDTO DTO chứa các tham số tìm kiếm.
     * @return Danh sách các Predicate sẽ được áp dụng cho mệnh đề WHERE.
     */
    protected List<Predicate> buildPredicates(Root<T> root, CriteriaQuery<?> query, CriteriaBuilder cb, S searchDTO) {
        // Cung cấp cài đặt mặc định: không có điều kiện lọc nào.
        return new ArrayList<>();
    }

    /**
     * Tìm tất cả các entity với bộ lọc và phân trang.
     * Phương thức này sử dụng entity class làm kết quả trả về.
     *
     * @param searchDTO DTO chứa các điều kiện tìm kiếm, phân trang và sắp xếp
     * @return Trang chứa các entity khớp điều kiện
     */
    @Override
    public Page<T> findAllWithFilters(S searchDTO) {
        return this.findAllWithFilters(searchDTO, this.domainClass);
    }

    /**
     * Tìm tất cả các entity với bộ lọc và phân trang, trả về dạng projection.
     * Phương thức này cho phép ánh xạ kết quả sang một lớp DTO khác để tối ưu hiệu năng.
     *
     * @param searchDTO       DTO chứa các điều kiện tìm kiếm, phân trang và sắp xếp
     * @param projectionClass Lớp DTO để ánh xạ kết quả
     * @return Trang chứa các DTO projection khớp điều kiện
     */
    @Override
    public <P> Page<P> findAllWithFilters(S searchDTO, Class<P> projectionClass) {
        // Sử dụng method reference this::buildPredicates, tự động khớp với chữ ký mới
        return findPageInternal(searchDTO, projectionClass, this::buildPredicates);
    }

    /**
     * Tìm tất cả các entity với bộ lọc và sắp xếp, không phân trang.
     * Phương thức này trả về danh sách đầy đủ các entity khớp điều kiện.
     *
     * @param searchDTO DTO chứa các điều kiện tìm kiếm và sắp xếp
     * @return Danh sách các entity khớp điều kiện
     */
    @Override
    public List<T> findAllWithFiltersAndSort(S searchDTO) {
        return this.findAllWithFiltersAndSort(searchDTO, this.domainClass);
    }

    /**
     * Tìm tất cả các entity với bộ lọc và sắp xếp, không phân trang, trả về dạng projection.
     * Phương thức này cho phép ánh xạ kết quả sang một lớp DTO khác để tối ưu hiệu năng.
     *
     * @param searchDTO       DTO chứa các điều kiện tìm kiếm và sắp xếp
     * @param projectionClass Lớp DTO để ánh xạ kết quả
     * @return Danh sách các DTO projection khớp điều kiện
     */
    @Override
    public <P> List<P> findAllWithFiltersAndSort(S searchDTO, Class<P> projectionClass) {
        return findListInternal(searchDTO, projectionClass, this::buildPredicates);
    }

    /**
     * Tìm một entity đầu tiên khớp với điều kiện tìm kiếm.
     * Phương thức này giới hạn kết quả chỉ trả về tối đa 1 bản ghi.
     *
     * @param searchDTO DTO chứa các điều kiện tìm kiếm
     * @return Optional chứa entity nếu tìm thấy, hoặc Optional.empty() nếu không có
     */
    @Override
    public Optional<T> findOneWithFilters(S searchDTO) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<T> cq = cb.createQuery(this.domainClass);
        Root<T> root = cq.from(this.domainClass);
        cq.select(root);

        // CẬP NHẬT: Truyền `cq` vào buildPredicates
        List<Predicate> predicates = buildPredicates(root, cq, cb, searchDTO);
        cq.where(predicates.toArray(new Predicate[0]));

        List<T> result = entityManager.createQuery(cq).setMaxResults(1).getResultList();
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }

    /**
     * Đếm số lượng entity khớp với điều kiện tìm kiếm.
     * Phương thức này sử dụng COUNT query để tối ưu hiệu năng.
     *
     * @param searchDTO DTO chứa các điều kiện tìm kiếm
     * @return Số lượng bản ghi khớp điều kiện
     */
    @Override
    public long count(S searchDTO) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<T> root = cq.from(this.domainClass);
        cq.select(cb.count(root));

        // CẬP NHẬT: Truyền `cq` vào buildPredicates
        List<Predicate> predicates = buildPredicates(root, cq, cb, searchDTO);
        cq.where(predicates.toArray(new Predicate[0]));

        return entityManager.createQuery(cq).getSingleResult();
    }

    /**
     * Kiểm tra xem có tồn tại entity nào khớp với điều kiện tìm kiếm hay không.
     * Phương thức này tối ưu hơn count() khi chỉ cần biết có tồn tại hay không.
     *
     * @param searchDTO DTO chứa các điều kiện tìm kiếm
     * @return true nếu tồn tại ít nhất một entity khớp điều kiện, false nếu không
     */
    @Override
    public boolean existsWithFilters(S searchDTO) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Integer> cq = cb.createQuery(Integer.class);
        Root<T> root = cq.from(this.domainClass);
        cq.select(cb.literal(1));

        // CẬP NHẬT: Truyền `cq` vào buildPredicates
        List<Predicate> predicates = buildPredicates(root, cq, cb, searchDTO);
        cq.where(predicates.toArray(new Predicate[0]));

        return !entityManager.createQuery(cq)
                .setMaxResults(1)
                .getResultList().isEmpty();
    }

    /**
     * Tìm các con trực tiếp của một nút cha, có hỗ trợ phân trang và sắp xếp.
     * <p>
     * Đây là phương thức nền tảng cho việc triển khai "tải thêm" (lazy loading)
     * trong giao diện cây.
     *
     * @param parentId  ID của nút cha. Nếu là <b>null</b>, sẽ tìm các nút ở cấp gốc
     *                  (những nút có parentId là null hoặc 0).
     * @param searchDTO DTO chứa thông tin phân trang, sắp xếp và các bộ lọc khác.
     * @return Một trang (Page) chứa các entity con trực tiếp.
     */

    @Override
    public Page<T> findChildrenOf(Object parentId, S searchDTO) {
        return findPageInternal(searchDTO, this.domainClass, (root, query, cb, innerSearchDTO) -> {
            // CẬP NHẬT: Chữ ký của lambda đã thay đổi để bao gồm 'query'
            List<Predicate> predicates = buildPredicates(root, query, cb, innerSearchDTO);

            if (parentId == null) {
                predicates.add(cb.isNull(root.get("parentId")));
            } else {
                predicates.add(cb.equal(root.get("parentId"), parentId));
            }
            return predicates;
        });
    }

    /**
     * Lấy dữ liệu cho dropdown, chỉ bao gồm ID và một trường hiển thị (label).
     * <p>
     * Phương thức này được tối ưu để chỉ truy vấn 2 cột cần thiết (id, labelField)
     * và trả về một danh sách các DTO gọn nhẹ, giúp tăng hiệu năng.
     * Nó cũng tự động lọc các bản ghi đã bị xóa mềm (`isDelete = false`).
     *
     * @param valueField Tên của trường trong entity T sẽ được dùng làm giá trị (ví dụ: "id", "code").
     * @param labelField Tên của trường trong entity T sẽ được dùng làm nhãn hiển thị (ví dụ: "name", "title").
     * @param searchDTO  DTO chứa các tùy chọn tìm kiếm và sắp xếp.
     *                   - `searchTerm` được dùng để tìm kiếm LIKE trên `labelField`.
     *                   - `sortBy`, `sortDirection` để sắp xếp. Mặc định sắp xếp theo `labelField` A-Z.
     * @return Danh sách các đối tượng {@link DropdownData}.
     */
    @Override
    public List<DropdownData> findForDropdown(String valueField, String labelField, S searchDTO) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<DropdownData> cq = cb.createQuery(DropdownData.class);
        Root<T> root = cq.from(domainClass);

        cq.select(cb.construct(
                DropdownData.class,
                root.get(valueField),
                root.get(labelField)
        ));

        // Đối với dropdown đơn giản, chúng ta không cần subquery nên có thể không cần gọi buildPredicates phức tạp
        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(root.get("isDelete"), false));

        if (searchDTO != null && StringUtils.hasText(searchDTO.getSearchTerm())) {
            predicates.add(cb.like(cb.lower(root.get(labelField)), "%" + searchDTO.getSearchTerm().toLowerCase() + "%"));
        }
        cq.where(predicates.toArray(new Predicate[0]));

        Sort sort = createSortFromDto(searchDTO);
        if (!sort.isSorted() && StringUtils.hasText(labelField)) {
            sort = Sort.by(Sort.Direction.ASC, labelField);
        }
        applySort(cq, root, sort);

        return entityManager.createQuery(cq).getResultList();
    }

    /**
     * Lấy dữ liệu dạng cây dropdown với cấu trúc phân cấp.
     * Phương thức này kết hợp dữ liệu cây với định dạng dropdown để hiển thị trên giao diện.
     *
     * @param valueField   Tên trường dùng làm giá trị trong dropdown
     * @param labelField   Tên trường dùng làm nhãn hiển thị trong dropdown
     * @param searchDTO    DTO chứa các điều kiện tìm kiếm
     * @param rootParentId ID của nút gốc để bắt đầu xây dựng cây
     * @return Danh sách TreeDropdownData với cấu trúc phân cấp
     */
    @Override
    public List<TreeDropdownData> findForTreeDropdown(String valueField, String labelField, S searchDTO, Object rootParentId) {
        List<TreeData<T>> fullTree = this.findAsTree(searchDTO, rootParentId);
        return mapToTreeDropdown(fullTree, valueField, labelField);
    }

    /**
     * Lấy dữ liệu dạng cây với cấu trúc phân cấp đầy đủ.
     * Phương thức này xây dựng cây hoàn chỉnh trong bộ nhớ từ dữ liệu phẳng.
     *
     * @param searchDTO    DTO chứa các điều kiện tìm kiếm
     * @param rootParentId ID của nút gốc để bắt đầu xây dựng cây
     * @return Danh sách TreeData chứa cấu trúc cây hoàn chỉnh
     */
    @Override
    public List<TreeData<T>> findAsTree(S searchDTO, Object rootParentId) {
        return findAsTreeInternal(searchDTO, rootParentId);
    }

    /**
     * Lấy dữ liệu dạng cây và ánh xạ sang DTO projection.
     * Phương thức này cho phép chuyển đổi entity thành DTO trong cấu trúc cây.
     *
     * @param searchDTO    DTO chứa các điều kiện tìm kiếm
     * @param rootParentId ID của nút gốc để bắt đầu xây dựng cây
     * @param mapper       Function để ánh xạ từ entity T sang projection P
     * @return Danh sách TreeData chứa các DTO projection trong cấu trúc cây
     */
    @Override
    public <P> List<TreeData<P>> findAsTree(S searchDTO, Object rootParentId, java.util.function.Function<T, P> mapper) {
        List<TreeData<T>> entityTree = this.findAsTreeInternal(searchDTO, rootParentId);
        return this.mapTree(entityTree, mapper);
    }

    /**
     * Lấy dữ liệu dạng cây có phân trang các nút gốc.
     * Phương thức này lấy tất cả các node khớp điều kiện, xây dựng cây đầy đủ trong bộ nhớ,
     * sau đó áp dụng phân trang cho danh sách các node gốc.
     *
     * @param searchDTO    DTO chứa các điều kiện tìm kiếm và thông tin phân trang (page, size).
     * @param rootParentId ID của nút cha gốc để bắt đầu xây dựng cây.
     * @return Một đối tượng Page chứa các node TreeData ở cấp gốc.
     */
    @Override
    public Page<TreeData<T>> findAsTreePageable(S searchDTO, Object rootParentId) {
        // 1. Lấy toàn bộ danh sách các node gốc đã được xây dựng thành cây hoàn chỉnh.
        List<TreeData<T>> allRootNodes = findAsTreeInternal(searchDTO, rootParentId);

        // 2. Tạo đối tượng Pageable từ DTO.
        Pageable pageable = createPageableFromDto(searchDTO);

        // 3. Thực hiện phân trang trên danh sách các node gốc.
        long totalElements = allRootNodes.size();
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), allRootNodes.size());

        List<TreeData<T>> paginatedContent;
        if (start > totalElements) {
            // Nếu vị trí bắt đầu vượt quá tổng số phần tử, trả về danh sách rỗng.
            paginatedContent = new ArrayList<>();
        } else {
            paginatedContent = allRootNodes.subList(start, end);
        }

        // 4. Trả về đối tượng PageImpl.
        return new PageImpl<>(paginatedContent, pageable, totalElements);
    }

    /**
     * Lấy dữ liệu dạng cây có phân trang và ánh xạ sang DTO (projection).
     *
     * @param searchDTO    DTO tìm kiếm.
     * @param rootParentId ID của nút cha gốc.
     * @param mapper       Function để ánh xạ từ entity T sang projection P.
     * @return Một đối tượng Page chứa các node TreeData<P> ở cấp gốc.
     */
    @Override
    public <P> Page<TreeData<P>> findAsTreePageable(S searchDTO, Object rootParentId, java.util.function.Function<T, P> mapper) {
        // 1. Gọi phương thức phân trang gốc để lấy Page<TreeData<T>>.
        Page<TreeData<T>> entityPage = findAsTreePageable(searchDTO, rootParentId);

        // 2. Ánh xạ (map) nội dung của trang từ List<TreeData<T>> sang List<TreeData<P>>.
        // Tận dụng lại phương thức mapTree đã có.
        List<TreeData<P>> projectedContent = this.mapTree(entityPage.getContent(), mapper);

        // 3. Tạo một PageImpl mới với nội dung đã được ánh xạ.
        return new PageImpl<>(projectedContent, entityPage.getPageable(), entityPage.getTotalElements());
    }

    /**
     * Phương thức nội bộ để tìm và xây dựng dữ liệu cây.
     * Đây là phương thức core thực hiện logic tìm kiếm và xây dựng cây.
     *
     * @param searchDTO    DTO chứa các điều kiện tìm kiếm
     * @param rootParentId ID của nút gốc
     * @return Danh sách TreeData chứa cấu trúc cây
     */
    private List<TreeData<T>> findAsTreeInternal(S searchDTO, Object rootParentId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<T> cq = cb.createQuery(domainClass);
        Root<T> root = cq.from(domainClass);

        // CẬP NHẬT: Truyền `cq` vào buildPredicates
        List<Predicate> predicates = buildPredicates(root, cq, cb, searchDTO);
        cq.where(predicates.toArray(new Predicate[0]));

        applySort(cq, root, createSortFromDto(searchDTO));

        List<T> allNodes = entityManager.createQuery(cq).getResultList();
        return buildTree(allNodes, rootParentId);
    }

    /**
     * Xây dựng cấu trúc cây từ danh sách phẳng các entity.
     * Phương thức này sử dụng HashMap để tối ưu hiệu năng khi liên kết cha-con.
     *
     * @param flatList     Danh sách phẳng các entity
     * @param rootParentId ID của nút gốc
     * @return Danh sách TreeData chứa cấu trúc cây
     */
    private List<TreeData<T>> buildTree(List<T> flatList, Object rootParentId) {
        List<TreeData<T>> rootNodes = new ArrayList<>();
        java.util.Map<Object, TreeData<T>> nodeMap = new java.util.HashMap<>();

        try {
            // 1. Đưa tất cả các nút vào một map để truy cập nhanh
            for (T item : flatList) {
                Object id = getFieldValue(item, "id");
                nodeMap.put(id, new TreeData<>(item));
            }

            // 2. Liên kết các nút con với cha của chúng và xác định các nút gốc
            for (T item : flatList) {
                Object id = getFieldValue(item, "id");
                Object parentId = getFieldValue(item, "parentId");
                TreeData<T> currentNode = nodeMap.get(id);

                // Kiểm tra xem có phải là nút gốc được yêu cầu hay không
                if ((rootParentId == null && (parentId == null || isZero(parentId))) || Objects.equals(parentId, rootParentId)) {
                    rootNodes.add(currentNode);
                } else if (parentId != null && nodeMap.containsKey(parentId)) {
                    // Nếu không phải nút gốc, tìm cha và thêm vào danh sách con của cha
                    nodeMap.get(parentId).getChildren().add(currentNode);
                }
            }
        } catch (RuntimeException e) {
            // Ném ra một ngoại lệ runtime rõ ràng nếu entity không tuân thủ quy ước
            throw new IllegalStateException("Entity " + domainClass.getSimpleName() + " must have 'id' and 'parentId' fields for tree construction.", e);
        }
        return rootNodes;
    }



    // ========= PRIVATE HELPER METHODS ============

    // Helper functional interface để truyền 4 tham số vào predicate builder
    @FunctionalInterface
    protected interface QuadFunction<A, B, C, D, R> {
        R apply(A a, B b, C c, D d);
    }

    /**
     * Phương thức nội bộ để tìm danh sách entity có phân trang.
     * Đây là phương thức helper chung cho việc tìm kiếm có phân trang.
     *
     * @param searchDTO        DTO chứa điều kiện tìm kiếm và phân trang
     * @param resultClass      Lớp kết quả (entity hoặc DTO)
     * @param predicateBuilder Function để xây dựng các điều kiện WHERE
     * @return Danh sách entity/DTO khớp điều kiện
     */
    protected <P> List<P> findListInternal(S searchDTO, Class<P> resultClass, QuadFunction<Root<T>, CriteriaQuery<?>, CriteriaBuilder, S, List<Predicate>> predicateBuilder) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<P> cq = cb.createQuery(resultClass);
        Root<T> root = cq.from(domainClass);

        cq.select(createProjection(resultClass, root, cb));

        // CẬP NHẬT: Gọi predicateBuilder với 4 tham số
        List<Predicate> predicates = predicateBuilder.apply(root, cq, cb, searchDTO);
        cq.where(predicates.toArray(new Predicate[0]));

        applySort(cq, root, createSortFromDto(searchDTO));

        return entityManager.createQuery(cq).getResultList();
    }

    /**
     * Phương thức nội bộ để tìm danh sách entity có phân trang.
     * Đây là phương thức helper chung cho việc tìm kiếm có phân trang.
     *
     * @param searchDTO        DTO chứa điều kiện tìm kiếm và phân trang
     * @param resultClass      Lớp kết quả (entity hoặc DTO)
     * @param predicateBuilder Function để xây dựng các điều kiện WHERE
     * @return Trang chứa entity/DTO khớp điều kiện
     */
    protected <P> Page<P> findPageInternal(S searchDTO, Class<P> resultClass, QuadFunction<Root<T>, CriteriaQuery<?>, CriteriaBuilder, S, List<Predicate>> predicateBuilder) {
        Pageable pageable = createPageableFromDto(searchDTO);
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        // ---- Query để lấy dữ liệu ----
        CriteriaQuery<P> dataQuery = cb.createQuery(resultClass);
        Root<T> dataRoot = dataQuery.from(domainClass);
        dataQuery.select(createProjection(resultClass, dataRoot, cb));

        // CẬP NHẬT: Gọi predicateBuilder với 4 tham số
        List<Predicate> predicates = predicateBuilder.apply(dataRoot, dataQuery, cb, searchDTO);
        dataQuery.where(predicates.toArray(new Predicate[0]));

        applySort(dataQuery, dataRoot, pageable.getSort());

        List<P> resultList = entityManager.createQuery(dataQuery)
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize())
                .getResultList();

        // ---- Query để đếm tổng số bản ghi ----
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<T> countRoot = countQuery.from(domainClass);
        countQuery.select(cb.count(countRoot));

        // CẬP NHẬT: Gọi predicateBuilder với 4 tham số
        List<Predicate> countPredicates = predicateBuilder.apply(countRoot, countQuery, cb, searchDTO);
        countQuery.where(countPredicates.toArray(new Predicate[0]));
        Long total = entityManager.createQuery(countQuery).getSingleResult();

        return new PageImpl<>(resultList, pageable, total);
    }


    /**
     * Creates a selection for a CriteriaQuery, either the full entity root or a constructor projection.
     *
     * @param projectionClass The class to project to. If it's the domain class, the root is returned.
     * @param root            The root of the query.
     * @param cb              The CriteriaBuilder.
     * @param <P>             The type of the projection.
     * @return A selection object for the query.
     */
    @SuppressWarnings("unchecked")
    protected <P> Selection<P> createProjection(Class<P> projectionClass, Root<T> root, CriteriaBuilder cb) {
        // Nếu lớp yêu cầu là lớp entity, trả về root (SELECT *)
        if (projectionClass == this.domainClass) {
            // This cast is safe. The 'if' condition ensures that type P is the same as type T.
            // Root<T> is a subtype of Selection<T>, so casting it to Selection<P>
            // (which is effectively Selection<T> in this branch) is a valid upcast.
            // The compiler warns because it cannot link the Class object equality
            // to the generic type parameters P and T.
            return (Selection<P>) root;
        }

        // Nếu là DTO/VO, xây dựng cb.construct
        List<Selection<?>> selections = new ArrayList<>();
        try {
            // Lấy constructor khớp với các trường của DTO
            Field[] fields = projectionClass.getDeclaredFields();
            Class<?>[] constructorArgTypes = new Class<?>[fields.length];
            for (int i = 0; i < fields.length; i++) {
                Field field = fields[i];
                selections.add(root.get(field.getName()));
                constructorArgTypes[i] = field.getType();
            }
            // Kiểm tra sự tồn tại của constructor để báo lỗi sớm
            projectionClass.getConstructor(constructorArgTypes);
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException("Projection class " + projectionClass.getSimpleName() +
                    " must have an all-args constructor matching its declared fields.", e);
        } catch (IllegalArgumentException e) {
            // Lỗi này xảy ra khi root.get(fieldName) không tìm thấy trường trong entity
            throw new IllegalStateException("A field in projection class " + projectionClass.getSimpleName() +
                    " does not exist in the entity " + domainClass.getSimpleName() + ". " + e.getMessage(), e);
        }

        return cb.construct(projectionClass, selections.toArray(new Selection[0]));
    }

    /**
     * Ánh xạ cây entity sang cây DTO sử dụng mapper function.
     * Phương thức này đệ quy để xử lý toàn bộ cấu trúc cây.
     *
     * @param entityTree Cây entity gốc
     * @param mapper     Function để ánh xạ từ entity sang DTO
     * @return Cây DTO đã được ánh xạ
     */
    private <P> List<TreeData<P>> mapTree(List<TreeData<T>> entityTree, java.util.function.Function<T, P> mapper) {
        if (entityTree == null || entityTree.isEmpty()) {
            return new ArrayList<>();
        }
        return entityTree.stream()
                .map(node -> {
                    // Map the item data from T to P using the provided mapper
                    P projectedItem = mapper.apply(node.getItem());

                    // Create a new node with the projected data
                    TreeData<P> projectedNode = new TreeData<>(projectedItem);

                    // Recursively map the children
                    projectedNode.setChildren(mapTree(node.getChildren(), mapper));

                    return projectedNode;
                })
                .collect(Collectors.toList());
    }

    /**
     * Ánh xạ cây entity sang TreeDropdownData cho dropdown có cấu trúc phân cấp.
     * Phương thức này chuyển đổi cấu trúc cây thành định dạng phù hợp cho dropdown.
     *
     * @param nodes      Danh sách node cây
     * @param valueField Tên trường dùng làm giá trị
     * @param labelField Tên trường dùng làm nhãn hiển thị
     * @return Danh sách TreeDropdownData
     */
    private List<TreeDropdownData> mapToTreeDropdown(List<TreeData<T>> nodes, String valueField, String labelField) {
        if (nodes == null || nodes.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            return nodes.stream().map(node -> {
                TreeDropdownData dropdownNode = new TreeDropdownData();
                dropdownNode.setId(getFieldValue(node.getItem(), valueField));
                dropdownNode.setLabel((String) getFieldValue(node.getItem(), labelField));
                dropdownNode.setChildren(mapToTreeDropdown(node.getChildren(), valueField, labelField));
                return dropdownNode;
            }).collect(Collectors.toList());
        } catch (RuntimeException e) {
            throw new IllegalStateException("Error mapping to TreeDropdownData. Ensure valueField '" + valueField + "' and labelField '" + labelField + "' exist and are accessible in " + domainClass.getSimpleName(), e);
        }
    }

    /**
     * Lấy giá trị của một trường trong object bằng reflection.
     * Phương thức này hỗ trợ truy cập các trường private/protected.
     *
     * @param obj       Object chứa trường
     * @param fieldName Tên trường
     * @return Giá trị của trường
     */
    private Object getFieldValue(Object obj, String fieldName) {
        try {
            Field field = findField(obj.getClass(), fieldName);
            if (field == null) {
                throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + obj.getClass().getSimpleName());
            }
            field.setAccessible(true);
            return field.get(obj);
        } catch (NoSuchFieldException e) {
            throw new IllegalArgumentException("Field '" + fieldName + "' not found in class " + obj.getClass().getSimpleName(), e);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Cannot access field '" + fieldName + "' in class " + obj.getClass().getSimpleName(), e);
        }
    }

    /**
     * Tìm kiếm trường trong class hierarchy một cách đệ quy.
     * Phương thức này tìm trường trong lớp hiện tại và tất cả các lớp cha.
     *
     * @param clazz     Lớp để tìm kiếm
     * @param fieldName Tên trường cần tìm
     * @return Field object nếu tìm thấy, null nếu không tìm thấy
     */
    private Field findField(Class<?> clazz, String fieldName) {
        while (clazz != null) {
            try {
                return clazz.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                // Field not found in current class, try parent class
                clazz = clazz.getSuperclass();
            }
        }
        return null;
    }

    /**
     * Tạo đối tượng Pageable từ DTO tìm kiếm.
     * Phương thức này xử lý chuyển đổi từ 1-based page number sang 0-based cho Spring.
     *
     * @param searchDTO DTO chứa thông tin phân trang
     * @return Đối tượng Pageable
     */
    protected Pageable createPageableFromDto(S searchDTO) {
        if (searchDTO == null) {
            return PageRequest.of(DEFAULT_PAGE, DEFAULT_PAGE_SIZE);
        }

        // Spring Pageable is 0-indexed, but frontend APIs often use 1-indexed pages.
        // We assume the DTO receives a 1-based page number.
        int page = searchDTO.getPage() != null && searchDTO.getPage() > 0 ? searchDTO.getPage() - 1 : DEFAULT_PAGE;
        int size = searchDTO.getSize() != null && searchDTO.getSize() > 0 ? searchDTO.getSize() : DEFAULT_PAGE_SIZE;

        Sort sort = createSortFromDto(searchDTO);
        return PageRequest.of(page, size, sort);
    }

    /**
     * Tạo đối tượng Sort từ DTO tìm kiếm.
     * Phương thức này xử lý thông tin sắp xếp từ DTO.
     *
     * @param searchDTO DTO chứa thông tin sắp xếp
     * @return Đối tượng Sort
     */
    protected Sort createSortFromDto(S searchDTO) {
        if (searchDTO != null && StringUtils.hasText(searchDTO.getSortBy())) {
            Sort.Direction direction = "DESC".equalsIgnoreCase(searchDTO.getSortDirection()) ? Sort.Direction.DESC : Sort.Direction.ASC;
            return Sort.by(direction, searchDTO.getSortBy());
        }
        return Sort.unsorted();
    }

    /**
     * Áp dụng sắp xếp cho CriteriaQuery.
     * Phương thức này chuyển đổi Spring Sort thành JPA Order.
     *
     * @param cq   CriteriaQuery để áp dụng sắp xếp
     * @param root Root của query
     * @param sort Đối tượng Sort
     */
    protected void applySort(CriteriaQuery<?> cq, Root<T> root, Sort sort) {
        if (sort.isSorted()) {
            List<jakarta.persistence.criteria.Order> orders = sort.stream()
                    .map(order -> order.isAscending() ?
                            entityManager.getCriteriaBuilder().asc(root.get(order.getProperty())) :
                            entityManager.getCriteriaBuilder().desc(root.get(order.getProperty())))
                    .collect(Collectors.toList());
            cq.orderBy(orders);
        }
    }

    /**
     * Kiểm tra xem một object có phải là số 0 hay không.
     * Phương thức này hỗ trợ kiểm tra các loại Number khác nhau.
     *
     * @param obj Object cần kiểm tra
     * @return true nếu là số 0, false nếu không
     */
    private boolean isZero(Object obj) {
        if (obj instanceof Number) {
            return ((Number) obj).longValue() == 0;
        }
        return false;
    }

    /**
     * Xóa mềm một entity theo ID.
     * <p>
     * Sử dụng CriteriaUpdate để cập nhật trực tiếp trong DB, hiệu quả hơn việc đọc và ghi lại entity.
     *
     * @param id UUID của entity cần xóa mềm.
     * @return Số lượng bản ghi đã được cập nhật (0 hoặc 1).
     */
    @Override
    public int softDeleteById(UUID id) {
        if (id == null) {
            return 0;
        }
        return this.softDeleteByIds(List.of(id));
    }

    /**
     * Xóa mềm hàng loạt entity theo danh sách ID.
     * <p>
     * Phương thức này sử dụng CriteriaUpdate để thực hiện một câu lệnh UPDATE duy nhất,
     * giúp tối ưu hiệu năng. Nó sẽ cập nhật các trường auditing isDelete, deleteTime, và updateTime.
     * <p>
     * LƯU Ý QUAN TRỌNG: Do sử dụng CriteriaUpdate, các callback của JPA EntityListener (ví dụ: AuditingEntityListener)
     * sẽ không được tự động kích hoạt. Do đó, các trường audit như `deleteBy` và `updateBy`
     * cần được thiết lập một cách thủ công nếu cần.
     *
     * @param ids Danh sách UUID của các entity cần xóa mềm.
     * @return Số lượng bản ghi đã được cập nhật.
     */
    @Override
    public int softDeleteByIds(List<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaUpdate<T> updateQuery = cb.createCriteriaUpdate(domainClass);
        Root<T> root = updateQuery.from(domainClass);

        updateQuery.set(root.get("isDelete"), DelFlag.DELETED.getValue());
        updateQuery.set(root.get("deleteTime"), Instant.now());
        updateQuery.set(root.get("updateTime"), Instant.now());
        updateQuery.where(root.get("id").in(ids));

        return entityManager.createQuery(updateQuery).executeUpdate();
    }

    /**
     * Phục hồi (undelete) một entity theo ID.
     * <p>
     * Phương thức này đặt isDelete = false và deleteTime = null.
     *
     * @param id UUID của entity cần phục hồi.
     * @return Số lượng bản ghi đã được cập nhật (0 hoặc 1).
     */
    @Override
    public int restoreById(UUID id) {
        if (id == null) {
            return 0;
        }
        return this.restoreByIds(List.of(id));
    }

    /**
     * Phục hồi (undelete) hàng loạt entity theo danh sách ID.
     * <p>
     * Phương thức này sử dụng CriteriaUpdate để thực hiện một câu lệnh UPDATE duy nhất,
     * giúp tối ưu hiệu năng. Nó sẽ đặt lại isDelete = false, deleteTime = null,
     * và cập nhật updateTime.
     * <p>
     * LƯU Ý: Phương thức này chỉ phục hồi các bản ghi đang được đánh dấu là đã xóa (isDelete = true).
     *
     * @param ids Danh sách UUID của các entity cần phục hồi.
     * @return Số lượng bản ghi đã được cập nhật.
     */
    @Override
    public int restoreByIds(List<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaUpdate<T> updateQuery = cb.createCriteriaUpdate(domainClass);
        Root<T> root = updateQuery.from(domainClass);

        updateQuery.set(root.get("isDelete"), DelFlag.NORMAL.getValue());
        updateQuery.set(root.get("deleteTime"), (Object) null);
        updateQuery.set(root.get("updateTime"), Instant.now());

        // Chỉ phục hồi các bản ghi đang bị xóa
        Predicate idIn = root.get("id").in(ids);
        Predicate isDeleted = cb.equal(root.get("isDelete"), DelFlag.DELETED.getValue());
        updateQuery.where(cb.and(idIn, isDeleted));

        return entityManager.createQuery(updateQuery).executeUpdate();
    }


    /**
     * Di chuyển hoặc đổi chỗ một item trong cùng scope
     * - Nếu có id2: đổi chỗ 2 items
     * - Nếu có direction: di chuyển 1 bước lên/xuống
     * - Nếu có cả direction và steps: di chuyển nhiều bước
     *
     * @param sourceId         ID của item cần di chuyển
     * @param targetId        ID của item thứ hai để đổi chỗ (nullable)
     * @param direction  Hướng di chuyển UP/DOWN (nullable)
     * @param steps      Số bước di chuyển (mặc định 1)
     * @param sortField  Tên trường sort order
     * @param scopeField Tên trường scope
     */
    @Transactional
    @Override
    public void moveOnePosition(UUID sourceId, UUID targetId, Direction direction, Integer steps, String sortField, String scopeField) {
        if (sourceId == null) {
            throw new IllegalArgumentException("ID không được null");
        }

        // Trường hợp 1: Đổi chỗ hai items
        if (targetId != null) {
            swapTwoItems(sourceId, targetId, sortField, scopeField);
            return;
        }

        // Trường hợp 2: Di chuyển theo hướng
        if (direction != null) {
            int moveSteps = (steps != null && steps > 0) ? steps : 1;
            moveByDirection(sourceId, direction, moveSteps, sortField, scopeField);
            return;
        }

        throw new IllegalArgumentException("Phải cung cấp targetId để đổi chỗ hoặc direction để di chuyển");
    }

    /**
     * Đổi chỗ hai items với nhau trong cùng scope
     */
    private void swapTwoItems(UUID sourceId, UUID targetId, String sortField, String scopeField) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        // 1. Lấy thông tin sort order và scope của cả hai items
        CriteriaQuery<jakarta.persistence.Tuple> cq = cb.createTupleQuery();
        Root<T> root = cq.from(domainClass);
        cq.multiselect(
                root.get("id").alias("id"),
                root.get(sortField).alias("sortOrder"),
                root.get(scopeField).alias("scope")
        );
        cq.where(root.get("id").in(List.of(sourceId, targetId)));

        List<jakarta.persistence.Tuple> results = entityManager.createQuery(cq).getResultList();

        if (results.size() != 2) {
            throw new IllegalArgumentException("Không tìm thấy đủ 2 items để đổi chỗ");
        }

        // Phân tích kết quả
        jakarta.persistence.Tuple item1 = results.stream()
                .filter(t -> t.get("id").equals(sourceId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy item với id: " + sourceId));

        jakarta.persistence.Tuple item2 = results.stream()
                .filter(t -> t.get("id").equals(targetId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy item với id: " + targetId));

        Object scope1 = item1.get("scope");
        Object scope2 = item2.get("scope");

        // Kiểm tra xem có cùng scope không
        if (!Objects.equals(scope1, scope2)) {
            throw new IllegalArgumentException("Hai items phải cùng scope để có thể đổi chỗ");
        }

        int sortOrder1 = ((Number) item1.get("sortOrder")).intValue();
        int sortOrder2 = ((Number) item2.get("sortOrder")).intValue();

        if (sortOrder1 == sortOrder2) {
            return; // Không cần đổi chỗ
        }

        // 2. Đổi chỗ sort order
        // Cập nhật item1 với sort order của item2
        CriteriaUpdate<T> update1 = cb.createCriteriaUpdate(domainClass);
        Root<T> root1 = update1.from(domainClass);
        update1.set(root1.get(sortField), sortOrder2);
        update1.where(cb.equal(root1.get("id"), sourceId));
        entityManager.createQuery(update1).executeUpdate();

        // Cập nhật item2 với sort order của item1
        CriteriaUpdate<T> update2 = cb.createCriteriaUpdate(domainClass);
        Root<T> root2 = update2.from(domainClass);
        update2.set(root2.get(sortField), sortOrder1);
        update2.where(cb.equal(root2.get("id"), targetId));
        entityManager.createQuery(update2).executeUpdate();
    }

    /**
     * Di chuyển item theo hướng UP/DOWN
     */
    private void moveByDirection(UUID id, Direction direction, int steps, String sortField, String scopeField) {
        for (int i = 0; i < steps; i++) {
            if (!moveOneStep(id, direction, sortField, scopeField)) {
                // Không thể di chuyển thêm (đã đến đầu/cuối danh sách), dừng lại
                break;
            }
        }
    }

    /**
     * Di chuyển một bước lên hoặc xuống
     *
     * @return true nếu di chuyển thành công, false nếu đã đến giới hạn
     */
    private boolean moveOneStep(UUID id, Direction direction, String sortField, String scopeField) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        // 1. Lấy thông tin hiện tại của item
        CriteriaQuery<jakarta.persistence.Tuple> cq = cb.createTupleQuery();
        Root<T> root = cq.from(domainClass);
        cq.multiselect(
                root.get(sortField).alias("sortOrder"),
                root.get(scopeField).alias("scope")
        );
        cq.where(cb.equal(root.get("id"), id));

        jakarta.persistence.Tuple currentItem;
        try {
            currentItem = entityManager.createQuery(cq).getSingleResult();
        } catch (jakarta.persistence.NoResultException e) {
            throw new IllegalArgumentException("Không tìm thấy item với id: " + id);
        }

        int currentSortOrder = ((Number) currentItem.get("sortOrder")).intValue();
        Object scopeValue = currentItem.get("scope");

        // 2. Tìm item kế tiếp hoặc trước đó trong cùng scope
        CriteriaQuery<jakarta.persistence.Tuple> neighborQuery = cb.createTupleQuery();
        Root<T> neighborRoot = neighborQuery.from(domainClass);
        neighborQuery.multiselect(
                neighborRoot.get("id").alias("id"),
                neighborRoot.get(sortField).alias("sortOrder")
        );

        List<Predicate> predicates = new ArrayList<>();
        // Xác định scope
        if (scopeValue == null) {
            predicates.add(cb.isNull(neighborRoot.get(scopeField)));
        } else {
            predicates.add(cb.equal(neighborRoot.get(scopeField), scopeValue));
        }

        // Tìm item kế tiếp hoặc trước đó
        if (direction == Direction.UP) {
            // Tìm item có sortOrder nhỏ hơn ngay trước đó
            predicates.add(cb.lessThan(neighborRoot.get(sortField), currentSortOrder));
            neighborQuery.orderBy(cb.desc(neighborRoot.get(sortField)));
        } else { // DOWN
            // Tìm item có sortOrder lớn hơn ngay sau đó
            predicates.add(cb.greaterThan(neighborRoot.get(sortField), currentSortOrder));
            neighborQuery.orderBy(cb.asc(neighborRoot.get(sortField)));
        }

        neighborQuery.where(predicates.toArray(new Predicate[0]));

        List<jakarta.persistence.Tuple> neighbors = entityManager.createQuery(neighborQuery)
                .setMaxResults(1)
                .getResultList();

        if (neighbors.isEmpty()) {
            // Không có item để đổi chỗ (đã ở vị trí đầu/cuối)
            return false;
        }

        jakarta.persistence.Tuple neighbor = neighbors.get(0);
        UUID neighborId = (UUID) neighbor.get("id");
        int neighborSortOrder = ((Number) neighbor.get("sortOrder")).intValue();

        // 3. Đổi chỗ với item kế tiếp/trước đó
        // Cập nhật item hiện tại với sort order của neighbor
        CriteriaUpdate<T> update1 = cb.createCriteriaUpdate(domainClass);
        Root<T> root1 = update1.from(domainClass);
        update1.set(root1.get(sortField), neighborSortOrder);
        update1.where(cb.equal(root1.get("id"), id));
        entityManager.createQuery(update1).executeUpdate();

        // Cập nhật neighbor với sort order của item hiện tại
        CriteriaUpdate<T> update2 = cb.createCriteriaUpdate(domainClass);
        Root<T> root2 = update2.from(domainClass);
        update2.set(root2.get(sortField), currentSortOrder);
        update2.where(cb.equal(root2.get("id"), neighborId));
        entityManager.createQuery(update2).executeUpdate();

        return true;
    }

    // Trong BaseRepositoryCustom<T, S>
    /**
     * Cập nhật một trường cho tất cả các entity khớp với bộ lọc.
     * <p>
     * <b>CẢNH BÁO</b>: Phương thức này gọi {@code buildPredicates(root, null, cb, searchDTO)} —
     * tham số {@code query} bị truyền {@code null} vì {@link CriteriaUpdate} không có
     * {@code CriteriaQuery} đi kèm. Nếu lớp con override {@code buildPredicates} và sử dụng
     * {@code query.subquery(...)}, code sẽ ném {@link NullPointerException} khi vào nhánh này.
     * Khi viết predicate có subquery, hãy {@code if (query != null)} trước khi dùng.
     *
     * @param searchDTO DTO chứa các điều kiện lọc.
     * @param fieldName Tên trường cần cập nhật.
     * @param value     Giá trị mới cho trường.
     * @return Số lượng bản ghi đã được cập nhật.
     */
    @Override
    @Transactional
    public int updateFieldByFilter(S searchDTO, String fieldName, Object value) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaUpdate<T> updateQuery = cb.createCriteriaUpdate(domainClass);
        Root<T> root = updateQuery.from(domainClass);

        // Thiết lập giá trị cập nhật
        updateQuery.set(root.get(fieldName), value);
        // Có thể thêm cả updateTime nếu cần
        // updateQuery.set(root.get("updateTime"), Instant.now());

        // Áp dụng các điều kiện lọc
        List<Predicate> predicates = buildPredicates(root, null, cb, searchDTO); // null vì CriteriaUpdate không có query riêng
        if (predicates.isEmpty()) {
            // Tránh cập nhật toàn bộ bảng nếu không có bộ lọc nào được chỉ định
            throw new IllegalArgumentException("Cần có ít nhất một điều kiện lọc để cập nhật hàng loạt.");
        }
        updateQuery.where(predicates.toArray(new Predicate[0]));

        return entityManager.createQuery(updateQuery).executeUpdate();
    }

    // Trong BaseRepositoryCustom<T, S>
    /**
     * Xóa vĩnh viễn các entity khớp với bộ lọc.
     * Cẩn thận khi sử dụng phương thức này!
     * <p>
     * <b>CẢNH BÁO</b>: Tương tự {@link #updateFieldByFilter}, phương thức này truyền
     * {@code query=null} vào {@code buildPredicates}. Override không được dùng subquery
     * mà không kiểm tra null.
     *
     * @param searchDTO DTO chứa các điều kiện lọc.
     * @return Số lượng bản ghi đã bị xóa.
     */
    @Override
    @Transactional
    public int hardDeleteByFilter(S searchDTO) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaDelete<T> deleteQuery = cb.createCriteriaDelete(domainClass);
        Root<T> root = deleteQuery.from(domainClass);

        // Áp dụng các điều kiện lọc
        List<Predicate> predicates = buildPredicates(root, null, cb, searchDTO);
        if (predicates.isEmpty()) {
            // Tránh xóa toàn bộ bảng
            throw new IllegalArgumentException("Cần có ít nhất một điều kiện lọc để xóa hàng loạt.");
        }
        deleteQuery.where(predicates.toArray(new Predicate[0]));

        return entityManager.createQuery(deleteQuery).executeUpdate();
    }

    // Trong BaseRepositoryCustom<T, S>
    /**
     * Tìm một entity theo ID và ánh xạ sang lớp projection.
     *
     * @param id              ID của entity.
     * @param projectionClass Lớp DTO để ánh xạ kết quả.
     * @param <P>             Kiểu của lớp projection.
     * @return Optional chứa DTO nếu tìm thấy, ngược lại Optional.empty().
     */
    @Override
    public <P> Optional<P> findById(Object id, Class<P> projectionClass) {
        if (id == null) {
            return Optional.empty();
        }
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<P> cq = cb.createQuery(projectionClass);
        Root<T> root = cq.from(domainClass);

        cq.select(createProjection(projectionClass, root, cb));
        cq.where(cb.equal(root.get("id"), id));

        try {
            P result = entityManager.createQuery(cq).getSingleResult();
            return Optional.of(result);
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    // Tạo một enum để định nghĩa các loại tổng hợp
    public enum AggregationType {
        SUM, AVG, MAX, MIN
    }

// Trong BaseRepositoryCustom<T, S>
    /**
     * Thực hiện một hàm tổng hợp trên một trường.
     *
     * @param searchDTO  DTO chứa các điều kiện lọc.
     * @param field      Tên trường để thực hiện tổng hợp (phải là kiểu số).
     * @param type       Loại tổng hợp (SUM, AVG, MAX, MIN).
     * @param resultType Kiểu dữ liệu trả về (Long, Double, etc.).
     * @param <N>        Kiểu số.
     * @return Optional chứa kết quả tổng hợp.
     */
    @Override
    public <N extends Number> Optional<N> aggregate(S searchDTO, String field, AggregationType type, Class<N> resultType) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<N> cq = cb.createQuery(resultType);
        Root<T> root = cq.from(domainClass);

        Expression<N> expression = switch (type) {
            case SUM -> cb.sum(root.get(field).as(resultType));
            case AVG -> cb.avg(root.get(field)).as(resultType);
            case MAX -> cb.max(root.get(field));
            case MIN -> cb.min(root.get(field));
        };
        cq.select(expression);

        List<Predicate> predicates = buildPredicates(root, cq, cb, searchDTO);
        cq.where(predicates.toArray(new Predicate[0]));

        N result = entityManager.createQuery(cq).getSingleResult();
        return Optional.ofNullable(result);
    }

    // ============================================================
    // TREE HELPERS — cho mọi entity có (id, parentId)
    // ============================================================

    /**
     * BFS lấy tất cả descendant IDs (không bao gồm rootId).
     * <p>
     * Mỗi vòng query 1 phát {@code SELECT id FROM ... WHERE parentId IN (:frontier) AND isDelete=false}.
     * Dùng {@link LinkedHashSet} cho {@code visited} để chống vòng lặp dữ liệu xấu (parent trỏ ngược về cháu)
     * và giữ thứ tự BFS để dễ debug.
     */
    @Override
    public List<UUID> findDescendantIds(UUID rootId) {
        if (rootId == null) {
            return Collections.emptyList();
        }
        Set<UUID> visited = new LinkedHashSet<>();
        Set<UUID> frontier = new HashSet<>();
        frontier.add(rootId);

        while (!frontier.isEmpty()) {
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<UUID> cq = cb.createQuery(UUID.class);
            Root<T> root = cq.from(domainClass);

            cq.select(root.get("id"));
            cq.where(cb.and(
                    root.get("parentId").in(frontier),
                    cb.equal(root.get("isDelete"), false)
            ));

            List<UUID> children = entityManager.createQuery(cq).getResultList();
            Set<UUID> nextFrontier = new HashSet<>();
            for (UUID childId : children) {
                if (visited.add(childId)) {
                    nextFrontier.add(childId);
                }
            }
            frontier = nextFrontier;
        }
        return new ArrayList<>(visited);
    }

    /**
     * Truy ngược chuỗi cha từ một node lên gốc.
     * Dừng khi parentId null, hoặc gặp ID đã thấy (chống cycle), hoặc node không tồn tại.
     */
    @Override
    public List<UUID> findAncestorIds(UUID nodeId) {
        if (nodeId == null) {
            return Collections.emptyList();
        }
        List<UUID> ancestors = new ArrayList<>();
        Set<UUID> visited = new HashSet<>();
        UUID current = nodeId;

        while (current != null && visited.add(current)) {
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<UUID> cq = cb.createQuery(UUID.class);
            Root<T> root = cq.from(domainClass);

            cq.select(root.get("parentId"));
            cq.where(cb.equal(root.get("id"), current));

            List<UUID> parents = entityManager.createQuery(cq).setMaxResults(1).getResultList();
            if (parents.isEmpty() || parents.get(0) == null) {
                break;
            }
            UUID parentId = parents.get(0);
            ancestors.add(parentId);
            current = parentId;
        }
        return ancestors;
    }

    /**
     * Cycle xảy ra khi {@code newParentId == nodeId} hoặc {@code newParentId} nằm trong subtree của node.
     * Trả {@code false} khi {@code newParentId == null} (chuyển sang root luôn an toàn).
     */
    @Override
    public boolean wouldCreateCycle(UUID nodeId, UUID newParentId) {
        if (nodeId == null || newParentId == null) {
            return false;
        }
        if (Objects.equals(nodeId, newParentId)) {
            return true;
        }
        List<UUID> descendants = findDescendantIds(nodeId);
        return descendants.contains(newParentId);
    }
}
