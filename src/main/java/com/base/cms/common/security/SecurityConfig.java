package com.base.cms.common.security;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;



@Configuration
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

        private final JwtAuthenticationFilter jwtAuthenticationFilter;
        private final AuthenticationProvider authenticationProvider;
        private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
        private final CustomAccessDeniedHandler customAccessDeniedHandler;

        @Value("${app.cors.allowed-origins:*}")
        private String allowedOrigins;

        // Danh sách các URL công khai không yêu cầu xác thực
        public static final String[] WHITE_LIST_URLS = {
                        "/auth/login",
                        "/auth/register",
                        "/auth/refresh-token",
                        // -- Swagger UI v3
                        "/v3/api-docs/**",
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        // -- Common static resources and error handling
                        "/favicon.ico",
                        "/error"
        };

        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
                http
                                .csrf(AbstractHttpConfigurer::disable)
                                // Cấu hình xử lý exception, đặc biệt là lỗi 401 Unauthorized và 403 Forbidden
                                .exceptionHandling(exception -> exception
                                                .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                                                .accessDeniedHandler(customAccessDeniedHandler))
                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                                .authorizeHttpRequests(auth -> auth
                                                // Cho phép tất cả các request trong danh sách WHITE_LIST_URLS
                                                .requestMatchers(WHITE_LIST_URLS).permitAll()
                                                // Tất cả các request khác cần được xác thực
                                                .anyRequest().authenticated())
                                // Cấu hình AuthenticationProvider để Spring Security sử dụng
                                .authenticationProvider(authenticationProvider)
                                // Thêm JWT filter vào trước filter UsernamePasswordAuthentication
                                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                                // Cấu hình CORS
                                .cors(cors -> cors.configurationSource(corsConfigurationSource()));

                return http.build();
        }

        @Bean
        public CorsConfigurationSource corsConfigurationSource() {
                CorsConfiguration configuration = new CorsConfiguration();
                if ("*".equals(allowedOrigins)) {
                        // Wildcard — không cho phép credentials (CORS spec)
                        configuration.setAllowedOriginPatterns(java.util.List.of("*"));
                } else {
                        // Origin cụ thể — có thể gửi credentials
                        configuration.setAllowedOrigins(java.util.Arrays.asList(allowedOrigins.split(",")));
                        configuration.setAllowCredentials(true);
                }
                configuration.setAllowedMethods(java.util.List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
                configuration.setAllowedHeaders(java.util.List.of("Authorization", "Content-Type", "X-Auth-Token"));
                configuration.setExposedHeaders(java.util.List.of("X-Auth-Token"));
                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                source.registerCorsConfiguration("/**", configuration);
                return source;
        }

        @Bean
        public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
                return authConfig.getAuthenticationManager();
        }
}
