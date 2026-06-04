package com.base.cms.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Cache quyền hạn người dùng trong Redis để tránh query DB mỗi request.
 * Key: "auth_cache:{userId}", TTL: 1 giờ.
 */
@Service
@RequiredArgsConstructor
public class UserAuthCacheService {

    private final RedisTemplate<String, Object> redisTemplate;
    private static final String AUTH_CACHE_PREFIX = "auth_cache:";
    private static final long CACHE_TTL_SECONDS = 3600; // 1 hour

    public void cacheAuthorities(UUID userId, List<SimpleGrantedAuthority> authorities) {
        List<String> authorityStrings = authorities.stream()
                .map(SimpleGrantedAuthority::getAuthority)
                .collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new));
        redisTemplate.opsForValue().set(
                AUTH_CACHE_PREFIX + userId,
                authorityStrings,
                Duration.ofSeconds(CACHE_TTL_SECONDS)
        );
    }

    /**
     * Lấy authorities từ cache.
     * @return Optional.empty() nếu cache miss (thay vì trả null — tránh NPE ở caller).
     */
    @SuppressWarnings("unchecked")
    public Optional<List<SimpleGrantedAuthority>> getAuthorities(UUID userId) {
        List<String> authorityStrings = (List<String>) redisTemplate.opsForValue()
                .get(AUTH_CACHE_PREFIX + userId);
        if (authorityStrings == null) {
            return Optional.empty();
        }
        return Optional.of(
                authorityStrings.stream()
                        .map(SimpleGrantedAuthority::new)
                        .toList()
        );
    }

    public void clearCache(UUID userId) {
        redisTemplate.delete(AUTH_CACHE_PREFIX + userId);
    }
}
