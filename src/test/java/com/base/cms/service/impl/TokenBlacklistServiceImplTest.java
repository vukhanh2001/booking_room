package com.base.cms.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TokenBlacklistServiceImplTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    private TokenBlacklistServiceImpl tokenBlacklistService;

    @BeforeEach
    void setUp() {
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        tokenBlacklistService = new TokenBlacklistServiceImpl(redisTemplate);
    }

    @Test
    void blacklistToken_ShouldSaveToRedisWithTTL() {
        String token = "test-token";
        long ttl = 3600000L; // 1 hour
        String expectedKey = "token:blacklist:" + token;

        tokenBlacklistService.blacklistToken(token, ttl);

        verify(valueOperations).set(eq(expectedKey), eq("revoked"), eq(ttl), eq(TimeUnit.MILLISECONDS));
    }

    @Test
    void isBlacklisted_ShouldReturnTrue_WhenTokenExists() {
        String token = "blacklisted-token";
        String expectedKey = "token:blacklist:" + token;
        when(redisTemplate.hasKey(expectedKey)).thenReturn(true);

        boolean result = tokenBlacklistService.isBlacklisted(token);

        assertTrue(result);
    }

    @Test
    void isBlacklisted_ShouldReturnFalse_WhenTokenDoesNotExist() {
        String token = "valid-token";
        String expectedKey = "token:blacklist:" + token;
        when(redisTemplate.hasKey(expectedKey)).thenReturn(false);

        boolean result = tokenBlacklistService.isBlacklisted(token);

        assertFalse(result);
    }
}
