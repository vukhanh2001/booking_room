package com.base.cms.common.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final TokenAuthenticationService tokenAuthenticationService;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final com.base.cms.service.ITokenBlacklistService tokenBlacklistService;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    protected boolean shouldNotFilter(@NonNull HttpServletRequest request) {
        String servletPath = request.getServletPath();
        if (servletPath == null)
            return false;

        for (String path : SecurityConfig.WHITE_LIST_URLS) {
            if (path != null && pathMatcher.match(path, servletPath)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        try {
            String jwt = getJwtFromRequest(request);

            if (StringUtils.hasText(jwt) && SecurityContextHolder.getContext().getAuthentication() == null) {
                if (tokenBlacklistService.isBlacklisted(jwt)) {
                    logger.warn("Accessing with blacklisted token: {}", jwt);
                    throw new BadCredentialsException("Token has been revoked/logged out");
                }
                Authentication authentication = tokenAuthenticationService.resolveAuthentication(jwt);

                if (authentication != null) {
                    if (authentication instanceof UsernamePasswordAuthenticationToken authToken) {
                        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    }
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
            filterChain.doFilter(request, response);
        } catch (JwtException | BadCredentialsException ex) {
            // Token không hợp lệ — trả 401, không rethrow
            logger.warn("JWT authentication failed: {}", ex.getMessage());
            jwtAuthenticationEntryPoint.commence(request, response,
                    new BadCredentialsException("Invalid or expired token", ex));
        } catch (ServletException | IOException ex) {
            // Lỗi I/O hoặc Servlet — rethrow để không che giấu lỗi hệ thống
            throw ex;
        } catch (Exception ex) {
            // Lỗi không mong muốn — log FULL stack trace để debug (ví dụ lỗi Redis, DB)
            logger.error("Unexpected error in JWT filter: {}", ex.getMessage(), ex);
            jwtAuthenticationEntryPoint.commence(request, response,
                    new BadCredentialsException("Authentication processing error: " + ex.getMessage(), ex));
        }
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
