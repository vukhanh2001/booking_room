package com.base.cms.dto.sysPermission;

import com.base.cms.common.dto.request.SearchBaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Data
public class SysPermissionSearchDTO extends SearchBaseDTO {
    private String permission;
    private UUID roleId;
}
