package com.base.cms.dto.sysMenu;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * DTO trả về thông tin menu cho client.
 * <p>
 * Node tự chứa {@link #children} để hình thành cấu trúc cây phân cấp. Khi là node lá hoặc
 * khi không build tree, {@code children} luôn là list rỗng (không null) để FE iterate an toàn.
 */
@Data
public class MenuResponse implements Serializable {
    private static final long serialVersionUID = 2L;

    private UUID id;
    private String name;
    private String enName;
    private String description;
    private UUID parentId;
    private String menuType;
    private String path;
    private String componentKey;
    private String icon;
    private Integer sortOrder;
    private Integer visible;
    private String lockFlag;
    private String systemFlag;

    private List<MenuButtonDto> buttons = new ArrayList<>();
    private List<MenuResponse> children = new ArrayList<>();
}
