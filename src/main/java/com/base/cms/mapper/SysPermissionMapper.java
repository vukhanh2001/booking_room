package com.base.cms.mapper;

import com.base.cms.dto.sysPermission.SysPermissionRequest;
import com.base.cms.dto.sysPermission.SysPermissionResponse;
import com.base.cms.model.SysPermission;
import org.mapstruct.BeanMapping;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface SysPermissionMapper extends BaseMapper<SysPermissionRequest, SysPermission> {
    SysPermission map(SysPermissionRequest request, @Context Map<String, Object> context);
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void update(SysPermissionRequest request, @MappingTarget SysPermission entity, @Context Map<String, Object> context);
    SysPermissionResponse toResponse(SysPermission entity, @Context Map<String, Object> context);
    List<SysPermissionResponse> toResponseList(List<SysPermission> entityList, @Context Map<String, Object> context);

    default Page<SysPermissionResponse> mapPage(Page<SysPermission> entityPage, Map<String, Object> context) {
        return entityPage.map(entity -> toResponse(entity, context));
    }
}
