package com.base.cms.dto.user;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Setter
@Getter
public class UserIdRequest {
    @NotEmpty(message = "{USER_ID_LIST_REQUIRED}")
    private List<UUID> ids;

}
