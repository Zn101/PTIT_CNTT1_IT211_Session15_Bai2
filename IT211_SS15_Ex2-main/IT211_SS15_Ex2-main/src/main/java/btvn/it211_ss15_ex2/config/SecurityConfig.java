package btvn.it211_ss15_ex2.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                // REST API dùng token/stateless nên không dùng CSRF theo kiểu form truyền thống
                .csrf(csrf -> csrf.disable())

                // Không tạo session phía server
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // Cấu hình phân quyền endpoint
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/register", "/api/auth/login").permitAll()
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().permitAll()
                )

                // Tắt form login mặc định để API không bị redirect sang trang login
                .formLogin(form -> form.disable())

                // Tắt HTTP Basic nếu API dùng token
                .httpBasic(basic -> basic.disable());

        return http.build();
    }
}