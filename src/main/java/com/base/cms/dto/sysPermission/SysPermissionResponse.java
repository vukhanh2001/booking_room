package com.base.cms.dto.sysPermission;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SysPermissionResponse implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    
    private UUID id;
    private String permission;
    private String description;
}
