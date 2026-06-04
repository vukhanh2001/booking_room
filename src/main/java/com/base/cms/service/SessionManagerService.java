package com.base.cms.service;

import com.base.cms.common.security.SessionInfo;
import com.base.cms.model.TokenFirebase;
import com.base.cms.repository.redis.TokenFirebaseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class SessionManagerService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final TokenFirebaseRepository tokenFirebaseRepository;

    @Value("${session.redis.ttl:86400}")
    private long sessionTtlSeconds;

    /** Tập trung format Redis key cho session — tránh magic string phân tán. */
    @org.springframework.lang.NonNull
    public static String sessionKey(UUID sessionId) {
        return "session:" + sessionId;
    }

    public void saveSession(UUID sessionId, UUID userId, String typeAccount, String refreshToken) {
        SessionInfo sessionInfo = new SessionInfo(userId, typeAccount, refreshToken);
        redisTemplate.opsForValue().set(sessionKey(sessionId), sessionInfo, sessionTtlSeconds, TimeUnit.SECONDS);

        TokenFirebase tokenEntity = new TokenFirebase();
        tokenEntity.setUserId(userId.toString());
        tokenEntity.setToken(refreshToken);
        tokenFirebaseRepository.save(tokenEntity);
    }

    public void updateSessionToken(UUID sessionId, UUID userId, String typeAccount, String newRefreshToken, String oldRefreshToken) {
        // Delete old refresh token
        tokenFirebaseRepository.deleteByToken(oldRefreshToken);

        // Save new refresh token
        TokenFirebase tokenEntity = new TokenFirebase();
        tokenEntity.setUserId(userId.toString());
        tokenEntity.setToken(newRefreshToken);
        tokenFirebaseRepository.save(tokenEntity);

        // Update session in Redis
        SessionInfo sessionInfo = new SessionInfo(userId, typeAccount, newRefreshToken);
        redisTemplate.opsForValue().set(sessionKey(sessionId), sessionInfo, sessionTtlSeconds, TimeUnit.SECONDS);
    }

    public void deleteSession(UUID sessionId) {
        redisTemplate.delete(sessionKey(sessionId));
    }

    public boolean validateRefreshToken(String refreshToken) {
        return tokenFirebaseRepository.existsByToken(refreshToken);
    }

    public void deleteRefreshToken(String refreshToken) {
        tokenFirebaseRepository.deleteByToken(refreshToken);
    }
}
