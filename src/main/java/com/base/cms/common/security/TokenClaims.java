package com.base.cms.common.security;

import org.springframework.lang.NonNull;

import java.time.Instant;
import java.util.UUID;

/**
 * Immutable claims được parse từ JWT — dùng để tránh parse nhiều lần trên cùng một request.
 *
 * @param userId    Subject của JWT (userId dạng String) — không bao giờ null khi parse thành công
 * @param sessionId Session UUID gắn với token
 * @param expiration Thời điểm token hết hạn
 */
public record TokenClaims(@NonNull String userId, @NonNull UUID sessionId, @NonNull Instant expiration) {}
