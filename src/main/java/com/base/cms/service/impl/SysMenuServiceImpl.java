package com.base.cms.service.impl;

import com.base.cms.common.constant.Visible;
import com.base.cms.common.dto.request.SwapOrderRequest;
import com.base.cms.common.exception.BusinessException;
import com.base.cms.common.exception.MessageCode;
import com.base.cms.common.service.UserAffectedService;
import com.base.cms.common.service.UserCacheEvictEvent;
import com.base.cms.dto.sysMenu.MenuButtonDto;
import com.base.cms.dto.sysMenu.MenuCreateRequest;
import com.base.cms.dto.sysMenu.MenuResponse;
import com.base.cms.dto.sysMenu.MenuUpdateRequest;
import com.base.cms.dto.sysMenu.SysMenuSearchDTO;
import com.base.cms.mapper.SysMenuMapper;
import com.base.cms.model.SysMenu;
import com.base.cms.model.SysMenuButton;
import com.base.cms.repository.irepository.SysMenuButtonRepository;
import com.base.cms.repository.irepository.SysMenuRepository;
import com.base.cms.service.ISysMenuService;
import com.base.cms.service.MenuTreeBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class SysMenuServiceImpl implements ISysMenuService {

    private final SysMenuRepository sysMenuRepository;
    private final SysMenuMapper sysMenuMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final UserAffectedService userAffectedService;
    private final SysMenuButtonRepository menuButtonRepository;

    @Autowired
    public SysMenuServiceImpl(SysMenuRepository sysMenuRepository,
                              SysMenuMapper sysMenuMapper,
                              ApplicationEventPublisher eventPublisher,
                              UserAffectedService userAffectedService,
                              SysMenuButtonRepository menuButtonRepository) {
        this.sysMenuRepository = sysMenuRepository;
        this.sysMenuMapper = sysMenuMapper;
        this.eventPublisher = eventPublisher;
        this.userAffectedService = userAffectedService;
        this.menuButtonRepository = menuButtonRepository;
    }

    // =====================================================================
    // Tree GET — sidebar & admin
    // =====================================================================

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "menus", key = "#userId")
    public List<MenuResponse> getMenuInfoByUserId(UUID userId) {
        List<MenuResponse> flat = sysMenuRepository.getMenuInfoByUserId(userId);
        attachButtons(flat);
        return MenuTreeBuilder.build(flat, null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuResponse> getMenuByParentId(UUID parentId) {
        List<SysMenu> all = sysMenuRepository.findAll();
        List<MenuResponse> flat = toFlatActiveDtos(all);
        return MenuTreeBuilder.build(flat, parentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuResponse> getRootMenus() {
        List<SysMenu> all = sysMenuRepository.findAll();
        List<MenuResponse> flat = toFlatActiveDtos(all);
        return MenuTreeBuilder.build(flat, null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuResponse> getMenuTreeFlat(SysMenuSearchDTO searchDTO) {
        List<SysMenu> all = sysMenuRepository.findAllWithFiltersAndSort(searchDTO);
        List<MenuResponse> flat = toFlatActiveDtos(all);
        return MenuTreeBuilder.build(flat, null);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MenuResponse> getMenuTree(SysMenuSearchDTO searchDTO) {
        // 1. Lấy toàn bộ menu active để có context build con
        List<SysMenu> all = sysMenuRepository.findAll();
        List<MenuResponse> allFlat = toFlatActiveDtos(all);
        List<MenuResponse> fullTree = MenuTreeBuilder.build(allFlat, null);

        // 2. Phân trang trên danh sách root
        int page = searchDTO != null && searchDTO.getPage() != null && searchDTO.getPage() > 0
                ? searchDTO.getPage() - 1 : 0;
        int size = searchDTO != null && searchDTO.getSize() != null && searchDTO.getSize() > 0
                ? searchDTO.getSize() : 10;

        long total = fullTree.size();
        int start = page * size;
        int end = Math.min(start + size, fullTree.size());
        List<MenuResponse> content = start >= fullTree.size()
                ? new ArrayList<>() : fullTree.subList(start, end);

        return new PageImpl<>(content, org.springframework.data.domain.PageRequest.of(page, size), total);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasMenuAccess(UUID userId, UUID menuId) {
        List<MenuResponse> userMenus = getMenuInfoByUserId(userId);
        return containsMenuId(userMenus, menuId);
    }

    // =====================================================================
    // CRUD nghiệp vụ mới
    // =====================================================================

    @Override
    @CacheEvict(value = "menus", allEntries = true)
    public MenuResponse createMenu(MenuCreateRequest req) {
        // 1. Validate parent
        if (req.getParentId() != null) {
            sysMenuRepository.findById(req.getParentId())
                    .orElseThrow(() -> new BusinessException(MessageCode.MENU_PARENT_NOT_FOUND));
        }
        // 2. Check unique name
        Optional<SysMenu> existing = sysMenuRepository.findByName(req.getName());
        if (existing.isPresent() && Boolean.FALSE.equals(existing.get().getIsDelete())) {
            throw new BusinessException(MessageCode.MENU_NAME_DUPLICATED);
        }
        // 3. Save
        SysMenu entity = sysMenuMapper.toEntity(req);
        SysMenu saved = sysMenuRepository.save(entity);

        publishCacheEvict(saved.getId());
        return sysMenuMapper.toResponse(saved);
    }

    @Override
    @CacheEvict(value = "menus", allEntries = true)
    public MenuResponse updateMenu(UUID id, MenuUpdateRequest req) {
        if (id == null) {
            throw new BusinessException(MessageCode.MENU_ID_CANNOT_BE_NULL);
        }
        SysMenu entity = sysMenuRepository.findById(id)
                .orElseThrow(() -> new BusinessException(MessageCode.MENU_NOT_FOUND));

        // Re-parent: chỉ check cycle khi request có parentId và khác parent hiện tại
        if (req.getParentId() != null && !Objects.equals(req.getParentId(), entity.getParentId())) {
            if (Objects.equals(req.getParentId(), id)) {
                throw new BusinessException(MessageCode.MENU_CYCLE_DETECTED);
            }
            // Validate parent tồn tại
            sysMenuRepository.findById(req.getParentId())
                    .orElseThrow(() -> new BusinessException(MessageCode.MENU_PARENT_NOT_FOUND));
            // Check cycle (parent mới không được nằm trong subtree của node)
            if (sysMenuRepository.wouldCreateCycle(id, req.getParentId())) {
                throw new BusinessException(MessageCode.MENU_CYCLE_DETECTED);
            }
        }

        sysMenuMapper.updateEntity(entity, req);
        SysMenu saved = sysMenuRepository.save(entity);

        publishCacheEvict(saved.getId());
        return sysMenuMapper.toResponse(saved);
    }

    @Override
    @CacheEvict(value = "menus", allEntries = true)
    public void deleteMenu(UUID id) {
        if (id == null) {
            throw new BusinessException(MessageCode.MENU_ID_CANNOT_BE_NULL);
        }
        SysMenu entity = sysMenuRepository.findById(id)
                .orElseThrow(() -> new BusinessException(MessageCode.MENU_NOT_FOUND));

        long children = sysMenuRepository.countByParentIdAndIsDeleteFalse(id);
        if (children > 0) {
            throw new BusinessException(MessageCode.MENU_HAS_CHILDREN);
        }

        sysMenuRepository.softDeleteById(id);
        publishCacheEvict(entity.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public MenuResponse getMenuById(UUID id) {
        if (id == null) {
            throw new BusinessException(MessageCode.MENU_ID_CANNOT_BE_NULL);
        }
        SysMenu entity = sysMenuRepository.findById(id)
                .orElseThrow(() -> new BusinessException(MessageCode.MENU_NOT_FOUND));
        return sysMenuMapper.toResponse(entity);
    }

    // =====================================================================
    // Legacy methods — giữ signature, refactor body
    // =====================================================================

    @Override
    @CacheEvict(value = "menus", allEntries = true)
    public SysMenu save(SysMenu menu) {
        SysMenu savedMenu = sysMenuRepository.save(menu);
        publishCacheEvict(savedMenu.getId());
        return savedMenu;
    }

    @Override
    @CacheEvict(value = "menus", allEntries = true)
    public void delete(UUID menuId) {
        publishCacheEvict(menuId);
        sysMenuRepository.deleteById(menuId);
    }

    @Override
    @CacheEvict(value = "menus", allEntries = true)
    public SysMenu toggleMenuVisibility(UUID menuId) {
        SysMenu menu = sysMenuRepository.findById(menuId)
                .orElseThrow(() -> new BusinessException(MessageCode.MENU_NOT_FOUND));

        String currentVisible = menu.getVisible();
        menu.setVisible(Visible.DISPLAY.getValue().equals(currentVisible)
                ? Visible.HIDDEN.getValue()
                : Visible.DISPLAY.getValue());

        publishCacheEvict(menuId);
        return sysMenuRepository.save(menu);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SysMenu> getMenusByType(String menuType) {
        return sysMenuRepository.findByMenuTypeOrderBySortOrderAsc(menuType);
    }

    @Override
    @CacheEvict(value = "menus", allEntries = true)
    public SysMenu updateSortOrder(SwapOrderRequest request) {
        Optional<SysMenu> menuOptional = sysMenuRepository.findById(request.getSourceId());
        if (menuOptional.isEmpty()) {
            throw new BusinessException(MessageCode.MENU_NOT_FOUND);
        }
        sysMenuRepository.moveOnePosition(
                request.getSourceId(), request.getTargetId(),
                request.getDirection(), 1, "sortOrder", "parentId");
        publishCacheEvict(request.getSourceId());
        return sysMenuRepository.findById(request.getSourceId())
                .orElseThrow(() -> new BusinessException(MessageCode.MENU_NOT_FOUND_AFTER_UPDATE));
    }

    // =====================================================================
    // Helpers
    // =====================================================================

    /**
     * Batch-fetch buttons cho danh sách menu phẳng và gắn vào từng MenuResponse.
     * Dùng 1 query IN để tránh N+1.
     */
    private void attachButtons(List<MenuResponse> flatMenus) {
        if (flatMenus.isEmpty()) return;
        List<UUID> menuIds = flatMenus.stream().map(MenuResponse::getId).collect(Collectors.toList());
        List<SysMenuButton> allButtons = menuButtonRepository.findByMenuIdIn(menuIds);
        Map<UUID, List<MenuButtonDto>> byMenuId = allButtons.stream().collect(
                Collectors.groupingBy(
                        SysMenuButton::getMenuId,
                        Collectors.mapping(
                                b -> new MenuButtonDto(b.getButtonKey(), b.getPermissionCode(), b.getLabel()),
                                Collectors.toList()
                        )
                )
        );
        flatMenus.forEach(m -> m.setButtons(byMenuId.getOrDefault(m.getId(), new ArrayList<>())));
    }

    /**
     * Chuyển danh sách entity → DTO phẳng, lọc bỏ các bản ghi đã xóa mềm.
     */
    private List<MenuResponse> toFlatActiveDtos(List<SysMenu> entities) {
        List<MenuResponse> result = new ArrayList<>(entities.size());
        for (SysMenu m : entities) {
            if (Boolean.TRUE.equals(m.getIsDelete())) {
                continue;
            }
            result.add(sysMenuMapper.toResponse(m));
        }
        return result;
    }

    /**
     * Tìm xem trong cây có chứa menuId hay không (DFS).
     */
    private boolean containsMenuId(List<MenuResponse> nodes, UUID menuId) {
        if (nodes == null || menuId == null) {
            return false;
        }
        for (MenuResponse node : nodes) {
            if (menuId.equals(node.getId())) {
                return true;
            }
            if (containsMenuId(node.getChildren(), menuId)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Phát event evict cache cho user bị ảnh hưởng bởi menu.
     */
    private void publishCacheEvict(UUID menuId) {
        if (menuId == null) {
            return;
        }
        List<UUID> affectedUserIds = userAffectedService.getUserIdsByMenu(menuId);
        eventPublisher.publishEvent(new UserCacheEvictEvent(this, affectedUserIds));
    }
}
