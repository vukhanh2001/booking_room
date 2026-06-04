package com.base.cms.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;
import com.base.cms.common.util.UuidUtils;





@Component
public class JwtTokenProvider {

    private static final Logger log = LoggerFactory.getLogger(JwtTokenProvider.class);

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expirationMs:86400000}")
    private long jwtExpirationMs;

    @Value("${jwt.refreshExpirationMs:2592000000}")
    private long jwtRefreshExpirationMs;

    private SecretKey key;

    @PostConstruct
    public void init() {
        byte[] keyBytes = Decoders.BASE64.decode(this.jwtSecret);
        this.key = Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Parse JWT một lần duy nhất — trả Optional.empty() nếu token không hợp lệ.
     * Dùng method này ở caller để tránh verify signature nhiều lần.
     */
    public Optional<TokenClaims> parseToken(String token) {
        try {
            Claims claims = parseClaimsInternal(token);
            String subject = claims.getSubject();
            String sessIdStr = claims.get("sessionId", String.class);
            Date expiration = claims.getExpiration();

            if (subject == null || sessIdStr == null || expiration == null) {
                return Optional.empty();
            }

            // Dùng local variable để thỏa mãn null checker nếu cần
            Instant expInstant = expiration.toInstant();

            return Optional.of(new TokenClaims(
                subject,
                UuidUtils.fromString(sessIdStr),
                expInstant
            ));
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Invalid JWT token: {}", e.getMessage());
            return Optional.empty();
        }
    }

    /** Parse claims nội bộ — verify signature một lần. */
    private Claims parseClaimsInternal(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String generateAccessToken(String userId, UUID sessionId) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        return Jwts.builder()
                .subject(userId)
                .claim("sessionId", sessionId.toString())
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key)
                .compact();
    }

    public String generateRefreshToken(String userId, UUID sessionId) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtRefreshExpirationMs);
        return Jwts.builder()
                .subject(userId)
                .claim("sessionId", sessionId.toString())
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key)
                .compact();
    }

}

