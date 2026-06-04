package com.base.cms.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SelfChangePasswordRequest {

    @NotBlank(message = "{CHANGE_PASSWORD_OLD_REQUIRED}")
    private String oldPassword;

    @NotBlank(message = "{CHANGE_PASSWORD_NEW_REQUIRED}")
    @Size(min = 6, max = 50, message = "{CHANGE_PASSWORD_NEW_SIZE}")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{6,}$",
        message = "{CHANGE_PASSWORD_NEW_PATTERN}"
    )
    private String newPassword;
}
