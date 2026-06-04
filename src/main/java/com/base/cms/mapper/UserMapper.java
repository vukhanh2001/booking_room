package com.base.cms.mapper;

import com.base.cms.common.constant.LockFlag;
import com.base.cms.dto.sysRole.RoleInfo;
import com.base.cms.dto.user.UserCreateRequest;
import com.base.cms.dto.user.UserInfoResponse;
import com.base.cms.dto.user.UserUpdateRequest;
import com.base.cms.model.SysUser;
import org.mapstruct.AfterMapping;
import org.mapstruct.BeanMapping;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;
import org.springframework.data.domain.Page;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface UserMapper {
    @Mapping(source = "lockFlag", target = "lockFlag", qualifiedByName = "dbValueToLockFlagName")
    UserInfoResponse toResponse(SysUser user);

    @Mapping(source = "lockFlag", target = "lockFlag", qualifiedByName = "dbValueToLockFlagName")
    UserInfoResponse toResponse(SysUser user, @Context Map<UUID, List<RoleInfo>> rolesMap);

    List<UserInfoResponse> toResponseList(List<SysUser> users);
    SysUser toEntity(UserCreateRequest request);
    SysUser toEntity(UserUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void update(UserUpdateRequest source, @MappingTarget SysUser target);

    @Named("dbValueToLockFlagName")
    default String dbValueToLockFlagName(String dbValue) {
        if (dbValue == null) return null;
        for (LockFlag f : LockFlag.values()) {
            if (f.getValue().equals(dbValue)) return f.name();
        }
        return dbValue;
    }

    @AfterMapping
    default void enrichResponseWithRoles(@MappingTarget UserInfoResponse response, SysUser user, @Context Map<UUID, List<RoleInfo>> rolesMap) {
        if (rolesMap != null && user != null && user.getId() != null) {
            response.setRoles(rolesMap.getOrDefault(user.getId(), Collections.emptyList()));
        }
    }

    default Page<UserInfoResponse> mapPageWithRoles(Page<SysUser> userPage, Map<UUID, List<RoleInfo>> rolesMap) {
        return userPage.map(user -> toResponse(user, rolesMap));
    }
} 
