package com.base.cms.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.validation.constraints.NotBlank;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Login request", example = "{\"username\": \"admin\", \"password\": \"admin123\"}")
public class LoginRequest {
    @NotBlank(message = "{USERNAME_REQUIRED}")
    @Schema(example = "admin")
    private String username;
    @NotBlank(message = "{PASSWORD_REQUIRED}")
    @Schema(example = "admin123")
    private String password;

}
