package com.base.cms.dto.user;

import com.base.cms.common.constant.ValidationConstants;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.Instant;

@Data
public class UserCreateRequest {
    @NotBlank(message = "{USER_USERNAME_REQUIRED}")
    @Size(min = ValidationConstants.USERNAME_MIN_LENGTH, max = ValidationConstants.USERNAME_MAX_LENGTH, message = "{USER_USERNAME_SIZE}")
    private String username;

    @NotBlank(message = "{USER_PASSWORD_REQUIRED}")
    @Size(min = ValidationConstants.PASSWORD_MIN_LENGTH, max = ValidationConstants.PASSWORD_MAX_LENGTH, message = "{USER_PASSWORD_MIN_LENGTH}")
    private String password;

    @NotBlank(message = "{USER_NAME_REQUIRED}")
    @Size(max = ValidationConstants.NAME_MAX_LENGTH, message = "{USER_NAME_MAX_SIZE}")
    private String name;

    @NotBlank(message = "{USER_EMAIL_REQUIRED}")
    @Email(message = "{USER_EMAIL_INVALID}")
    @Size(max = ValidationConstants.EMAIL_MAX_LENGTH, message = "{USER_EMAIL_MAX_SIZE}")
    private String email;

    @NotBlank(message = "{USER_PHONE_REQUIRED}")
    @Pattern(regexp = ValidationConstants.PHONE_PATTERN, message = "{USER_PHONE_INVALID}")
    private String phone;
    private String avatar;
    private String gender;
    private String province;
    private String ward;
    private String address;
    private Instant birthday;
}
