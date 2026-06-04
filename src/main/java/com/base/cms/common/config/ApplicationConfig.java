package com.base.cms.common.config;

import com.base.cms.repository.irepository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Lớp cấu hình chứa các bean chung cho ứng dụng.
 */
@Configuration
@RequiredArgsConstructor
@EnableJpaRepositories(basePackages = "com.base.cms.repository.irepository")
public class ApplicationConfig {

    private final SysUserRepository userRepository;

    /**
     * Cung cấp bean UserDetailsService để Spring Security có thể tải thông tin người dùng.
     * @return một implementation của UserDetailsService.
     */
    @Bean
    public UserDetailsService userDetailsService() {
        // Để có mã nguồn rõ ràng và tuân thủ các phương pháp hay nhất,
        // phương thức findByUsername trong repository của bạn nên trả về Optional<SysUser>.
        return username -> userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
    }

    /**
     * Cung cấp bean AuthenticationProvider để Spring Security sử dụng.
     * Bean này sẽ sử dụng UserDetailsService và PasswordEncoder để xác thực người dùng.
     */
    @Bean
    public AuthenticationProvider authenticationProvider(UserDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder);
        return authProvider;
    }

    /**
     * Cung cấp bean PasswordEncoder để mã hóa mật khẩu.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
