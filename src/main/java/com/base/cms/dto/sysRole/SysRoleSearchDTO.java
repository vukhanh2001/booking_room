package com.base.cms.dto.sysRole;

import com.base.cms.common.dto.request.SearchBaseDTO;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO for searching system roles with filtering and pagination.
 */
@Getter
@Setter
public class SysRoleSearchDTO extends SearchBaseDTO {
    private String name;
    private String code;
}
