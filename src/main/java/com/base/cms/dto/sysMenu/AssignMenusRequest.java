package com.base.cms.dto.sysMenu;

import lombok.Data;
import java.util.List;
import java.util.UUID;

@Data
public class AssignMenusRequest {
    private UUID roleId;
    private List<UUID> menuIds;
}
