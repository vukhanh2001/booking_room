package com.base.cms.common.exception;

import lombok.Getter;

/**
 * Exception tùy chỉnh cho các lỗi nghiệp vụ trong ứng dụng.
 * <p>
 * Nó chứa một {@link MessageCode} để cung cấp thông tin chi tiết về lỗi,
 * cho phép xử lý tập trung tại {@link GlobalExceptionHandler}.
 */
@Getter
public class BusinessException extends RuntimeException {
    private final MessageCode messageCode;

    public BusinessException(MessageCode messageCode) {
        super(messageCode.getMessage());
        this.messageCode = messageCode;
    }
}
