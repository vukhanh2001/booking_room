package com.base.cms.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@RedisHash(value = "token_firebase")
public class TokenFirebase implements Serializable {
    @Id
    private String id;

    @Indexed
    private String userId;

    @Indexed
    private String token;

    private String deviceName;

    private String type;

    private String clientId;

    private String os;

    private String bundleId;

    private String nativeVer;

    private String osVer;

    private LocalDateTime createdAt = LocalDateTime.now();
}
