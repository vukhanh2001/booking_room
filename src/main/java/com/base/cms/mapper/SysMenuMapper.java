package com.base.cms.mapper;

import com.base.cms.dto.sysMenu.MenuCreateRequest;
import com.base.cms.dto.sysMenu.MenuResponse;
import com.base.cms.dto.sysMenu.MenuUpdateRequest;
import com.base.cms.model.SysMenu;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Mapper giữa {@link SysMenu} entity và các DTO menu.
 * <p>
 * <b>Lưu ý</b>: {@code children} luôn {@code ignore} khi map từ entity vì entity không có field
 * children; service sẽ build cây sau bằng cách populate field này từ parentId.
 * <p>
 * {@code visible} của entity là String ("0"/"1"); DTO trả Integer cho FE tiện so sánh.
 */
@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface SysMenuMapper {

    @Mapping(target = "children", ignore = true)
    @Mapping(target = "visible", expression = "java(entity.getVisible() != null ? Integer.valueOf(entity.getVisible()) : null)")
    MenuResponse toResponse(SysMenu entity);

    List<MenuResponse> toResponseList(List<SysMenu> entityList);

    /**
     * Map từ Create request sang entity mới. AuditingEntity field (id, createTime...) để JPA tự set.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "createBy", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "updateBy", ignore = true)
    @Mapping(target = "isDelete", ignore = true)
    @Mapping(target = "deleteTime", ignore = true)
    @Mapping(target = "deleteBy", ignore = true)
    SysMenu toEntity(MenuCreateRequest req);

    /**
     * Partial update: null fields trong request được IGNORE (giữ giá trị cũ).
     * {@code @BeanMapping} đặt cùng strategy ở method-level cho rõ ràng.
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "createBy", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "updateBy", ignore = true)
    @Mapping(target = "isDelete", ignore = true)
    @Mapping(target = "deleteTime", ignore = true)
    @Mapping(target = "deleteBy", ignore = true)
    void updateEntity(@MappingTarget SysMenu entity, MenuUpdateRequest req);
}
