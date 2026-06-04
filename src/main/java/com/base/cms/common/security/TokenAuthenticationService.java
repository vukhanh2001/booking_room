package com.base.cms.common.security;

import com.base.cms.service.SessionManagerService;
import com.base.cms.service.UserAuthCacheService;
import com.base.cms.repository.irepository.SysPermissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Service xử lý logic xác thực từ token (JWT), kiểm tra Redis session và load authorities.
 * Parse JWT chỉ 1 lần duy nhất per request để tránh verify HMAC signature nhiều lần.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenAuthenticationService {

    private final JwtTokenProvider tokenProvider;
    private final RedisTemplate<String, Object> redisTemplate;
    private final SysPermissionRepository permissionRepository;
    private final UserAuthCacheService userAuthCacheService;

    /**
     * Xác thực thông tin người dùng từ JWT string.
     * Parse token 1 lần duy nhất — nếu invalid, trả null ngay.
     *
     * @param jwt Token JWT
     * @return Authentication object nếu hợp lệ, ngược lại return null.
     */
    public Authentication resolveAuthentication(String jwt) {
        // Parse 1 lần — validate + extract tất cả claims cùng lúc
        Optional<TokenClaims> claimsOpt = tokenProvider.parseToken(jwt);
        if (claimsOpt.isEmpty()) {
            return null;
        }

        TokenClaims claims = claimsOpt.get();

        // Kiểm tra session tồn tại trong Redis (dùng key tập trung)
        if (!Boolean.TRUE.equals(redisTemplate.hasKey(SessionManagerService.sessionKey(claims.sessionId())))) {
            log.debug("Session not found in Redis for sessionId: {}", claims.sessionId());
            return null;
        }

        UUID userId = UUID.fromString(claims.userId());

        // Thử cache trước (Optional API — không null check thủ công)
        List<SimpleGrantedAuthority> authorities = userAuthCacheService.getAuthorities(userId)
                .orElseGet(() -> loadAndCacheFromDb(userId));

        // Principal là userId String (consistent với SecurityUtils.getCurrentUserLogin)
        return new UsernamePasswordAuthenticationToken(claims.userId(), null, authorities);
    }

    /** Load authorities từ DB khi cache miss, rồi cache lại. */
    private List<SimpleGrantedAuthority> loadAndCacheFromDb(UUID userId) {
        List<String> perms = permissionRepository.getPermissionInfoByUserId(userId);
        List<String> roles = permissionRepository.getRoleCodesByUserId(userId);

        List<SimpleGrantedAuthority> authorities = Stream.concat(
                perms.stream().map(SimpleGrantedAuthority::new),
                roles.stream().map(r -> new SimpleGrantedAuthority("ROLE_" + r))
        ).toList();

        userAuthCacheService.cacheAuthorities(userId, authorities);
        return authorities;
    }
}
