package com.base.cms.dto.user;

import com.base.cms.common.constant.ValidationConstants;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class UserUpdateRequest {
    private UUID id;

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
    private String typeAccount;
    private String systemFlag;
    private String address;
    private Instant birthday;
    private String language;
} 
