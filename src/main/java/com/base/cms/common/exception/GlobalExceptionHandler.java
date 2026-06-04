package com.base.cms.common.exception;

import com.base.cms.common.response.ApiResponse;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Bắt lỗi sai username/password.
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Object>> handleBadCredentialsException(BadCredentialsException ex) {
        log.warn("Authentication failed: {}", ex.getMessage());
        ApiResponse<Object> response = ApiResponse.fail(MessageCode.LOGIN_FAIL, HttpStatus.UNAUTHORIZED.value());
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }

    /**
     * Bắt các lỗi về trạng thái tài khoản (bị khóa, hết hạn,...).
     */
    @ExceptionHandler(AccountStatusException.class)
    public ResponseEntity<ApiResponse<Object>> handleAccountStatusException(AccountStatusException ex) {
        log.warn("Login attempt on account with bad status: {}", ex.getMessage());
        ApiResponse<Object> response = ApiResponse.fail(MessageCode.ACCOUNT_LOCKED, HttpStatus.FORBIDDEN.value());
        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }

    /**
     * Xử lý các lỗi từ chối truy cập chung của Spring Security.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Object>> handleAccessDeniedException(AccessDeniedException ex) {
        log.warn("Access Denied: {}", ex.getMessage());
        ApiResponse<Object> response = ApiResponse.fail(MessageCode.FORBIDDEN, HttpStatus.FORBIDDEN.value());
        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }

    /**
     * Xử lý các lỗi nghiệp vụ tùy chỉnh trong ứng dụng.
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Object>> handleBusinessException(BusinessException ex) {
        MessageCode messageCode = ex.getMessageCode();
        log.warn("Business Exception: {} - {}", messageCode.name(), messageCode.getMessage());
        
        HttpStatus status = switch (messageCode) {
            case SYS_ROLE_NOT_FOUND, USER_NOT_FOUND, MENU_NOT_FOUND, DICTIONARY_NOT_FOUND, DICTIONARY_ITEM_NOT_FOUND, SYS_PERMISSION_NOT_FOUND, ENTITY_NOT_FOUND, DATA_NOT_FOUND -> HttpStatus.NOT_FOUND;
            case SYS_ROLE_CODE_ALREADY_EXISTS, EMAIL_ALREADY_EXISTS, USERNAME_ALREADY_EXISTS, SYS_PERMISSION_ALREADY_EXISTS, DICTIONARY_ALREADY_EXISTS, DICTIONARY_ITEM_ALREADY_EXISTS, DUPLICATE_ENTRY -> HttpStatus.CONFLICT;
            case SYS_ROLE_CANNOT_DELETE_SYSTEM_ROLE, SYS_ROLE_CANNOT_MODIFY_SYSTEM_ROLE_PERMISSIONS, SYS_PERMISSION_CANNOT_DELETE_SYSTEM_PERMISSION, SYS_PERMISSION_CANNOT_MODIFY_SYSTEM_PERMISSION, DICTIONARY_CANNOT_DELETE_SYSTEM_ITEM, DICTIONARY_CANNOT_MODIFY_SYSTEM_ITEM, ACCOUNT_LOCKED, FORBIDDEN -> HttpStatus.FORBIDDEN;
            default -> HttpStatus.BAD_REQUEST;
        };
        
        return new ResponseEntity<>(ApiResponse.fail(messageCode, status.value()), status);
    }

    /**
     * Xử lý lỗi validation dữ liệu (@Valid).
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidationException(MethodArgumentNotValidException ex) {
        log.warn("Validation error: {} object(s) failed validation", ex.getBindingResult().getErrorCount());
        
        List<Object> errors = ex.getBindingResult().getFieldErrors().stream()
            .map(fieldError -> new ValidationError(fieldError.getField(), fieldError.getDefaultMessage()))
            .collect(Collectors.toList());

        ApiResponse<Object> response = ApiResponse.fail(
            MessageCode.VALIDATION_FAILED,
            null,
            HttpStatus.BAD_REQUEST.value(),
            errors
        );
        
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Xử lý lỗi vi phạm ràng buộc (@Validated trên Service/Controller level).
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleConstraintViolationException(ConstraintViolationException ex) {
        log.warn("Constraint violation: {}", ex.getMessage());
        
        List<Object> errors = ex.getConstraintViolations().stream()
            .map(violation -> new ValidationError(violation.getPropertyPath().toString(), violation.getMessage()))
            .collect(Collectors.toList());

        ApiResponse<Object> response = ApiResponse.fail(
            MessageCode.CONSTRAINT_VIOLATION,
            null,
            HttpStatus.BAD_REQUEST.value(),
            errors
        );
        
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Xử lý lỗi trùng lặp dữ liệu hoặc vi phạm ràng buộc DB.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
        log.error("Data integrity violation: ", ex);
        MessageCode messageCode = MessageCode.DUPLICATE_ENTRY; // Thường là lỗi unique constraint
        ApiResponse<Object> response = ApiResponse.fail(messageCode, HttpStatus.CONFLICT.value());
        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

    /**
     * Xử lý lỗi JSON không hợp lệ.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Object>> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex) {
        log.warn("JSON parse error: {}", ex.getMessage());
        ApiResponse<Object> response = ApiResponse.fail(MessageCode.INVALID_JSON_FORMAT, HttpStatus.BAD_REQUEST.value());
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Bắt các lỗi không xác định khác để đảm bảo luôn trả về JSON.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGlobalException(Exception ex) {
        log.error("An unexpected error occurred: ", ex);
        MessageCode messageCode = MessageCode.INTERNAL_SERVER_ERROR;
        ApiResponse<Object> response = ApiResponse.fail(messageCode, HttpStatus.INTERNAL_SERVER_ERROR.value());
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Record đại diện cho một lỗi validate field.
     */
    public record ValidationError(String field, String message) {
    }
    
    // ApiResponse.fail helper methods used above (assumed existing or slight overloads needed)
}
