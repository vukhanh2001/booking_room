package com.base.cms.dto.sysMenu;

import lombok.Data;

import java.io.Serializable;
import java.util.UUID;

/**
 * Yêu cầu cập nhật menu — partial update.
 * <p>
 * <b>Semantics</b>: mỗi field {@code null} = giữ nguyên giá trị cũ.
 * MapStruct với {@code NullValuePropertyMappingStrategy.IGNORE} ở mapper sẽ bỏ qua null fields.
 * <p>
 * <b>Lưu ý parentId</b>: gửi {@code parentId != null} sẽ thay đổi cha → service sẽ check cycle.
 * Để di chuyển menu lên root, dùng endpoint move riêng (chưa hỗ trợ qua API này).
 */
@Data
public class MenuUpdateRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private String enName;
    private String description;
    private UUID parentId;
    private String icon;
    private String path;
    private String componentKey;
    private String visible;
    private Integer sortOrder;
    private String menuType;
    private String lockFlag;
    private String systemFlag;
}
