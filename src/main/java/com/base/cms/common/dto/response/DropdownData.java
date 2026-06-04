package com.base.cms.common.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO chung để chứa dữ liệu cho các thành phần UI như dropdown, select box.
 * Chứa một giá trị (ID) và một nhãn hiển thị (label).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DropdownData {
    /**
     * Giá trị duy nhất, thường là ID của entity.
     */
    private Object id;
    /**
     * Nhãn hiển thị cho người dùng.
     */
    private String label;
}
