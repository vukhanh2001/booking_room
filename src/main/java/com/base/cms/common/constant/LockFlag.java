package com.base.cms.common.constant;

/**
 * Định nghĩa trạng thái khóa của đối tượng.
 * Sử dụng để xác định đối tượng có bị khóa hay không.
 */
public enum LockFlag {
    /**
     * Đối tượng ở trạng thái bình thường (không bị khóa).
     */
    NORMAL("0"),
    /**
     * Đối tượng đã bị khóa.
     */
    LOCK("9");

    /**
     * Giá trị trạng thái khóa.
     */
    private final String value;

    /**
     * Constructor để gán giá trị cho trạng thái khóa.
     * @param value Giá trị trạng thái.
     */
    LockFlag(String value) {
        this.value = value;
    }

    /**
     * Lấy giá trị trạng thái khóa.
     * @return Giá trị trạng thái.
     */
    public String getValue() {
        return value;
    }
} 
