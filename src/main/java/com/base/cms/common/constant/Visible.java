package com.base.cms.common.constant;

import lombok.Getter;

/**
 * Định nghĩa trạng thái hiển thị của đối tượng.
 * Sử dụng để xác định đối tượng có được hiển thị ra ngoài giao diện hay không.
 */
@Getter
public enum Visible {
    /**
     * Ẩn đối tượng.
     */
    HIDDEN("0"),
    /**
     * Hiển thị đối tượng.
     */
    DISPLAY("1");

    /**
     * Giá trị trạng thái hiển thị.
     */
    private final String value;

    /**
     * Constructor để gán giá trị cho trạng thái hiển thị.
     * @param value Giá trị trạng thái.
     */
    Visible(String value) {
        this.value = value;
    }
}
