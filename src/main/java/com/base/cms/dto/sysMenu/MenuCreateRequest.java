package com.base.cms.dto.sysMenu;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;
import java.util.UUID;

/**
 * Yêu cầu tạo menu mới.
 * <p>
 * {@code parentId} có thể null nếu menu được tạo ở cấp gốc.
 */
@Data
public class MenuCreateRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "Tên menu là bắt buộc")
    private String name;

    private String enName;
    private String description;

    /** ID của menu cha. Null = menu gốc (root). */
    private UUID parentId;

    private String icon;
    private String path;
    private String componentKey;

    /** "0" = ẩn, "1" = hiển thị. */
    private String visible;

    private Integer sortOrder;

    @NotBlank(message = "Loại menu là bắt buộc")
    private String menuType;

    private String lockFlag;
    private String systemFlag;
}
