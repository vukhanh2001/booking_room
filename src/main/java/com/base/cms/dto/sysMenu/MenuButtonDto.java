package com.base.cms.dto.sysMenu;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuButtonDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private String buttonKey;
    private String permissionCode;
    private String label;
}
