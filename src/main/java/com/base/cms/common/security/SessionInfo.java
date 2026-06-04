package com.base.cms.common.security;

import java.io.Serializable;
import java.util.UUID;

public record SessionInfo(UUID userId, String typeAccount, String refreshToken) implements Serializable {

}
