package com.example.ortho.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.Map;

/**
 * 安全配置：无状态会话 + JWT 鉴权 + 按角色授权（URL 级）。
 * 任务书要求：密码加盐哈希（BCrypt）、接口鉴权、防止越权。
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final ObjectMapper objectMapper;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/login", "/api/auth/register", "/error").permitAll()
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // 医生专属
                .requestMatchers(HttpMethod.GET, "/api/patient/list").hasRole("DOCTOR")
                .requestMatchers(HttpMethod.POST, "/api/patient").hasRole("DOCTOR")
                .requestMatchers(HttpMethod.POST, "/api/plan").hasRole("DOCTOR")
                .requestMatchers(HttpMethod.PUT, "/api/plan/**").hasRole("DOCTOR")
                .requestMatchers(HttpMethod.GET, "/api/stats/**", "/api/warning/**").hasRole("DOCTOR")
                .requestMatchers(HttpMethod.POST, "/api/warning/*/handle").hasRole("DOCTOR")
                .requestMatchers(HttpMethod.POST, "/api/message/*/reply").hasRole("DOCTOR")
                // 患者专属
                .requestMatchers(HttpMethod.POST, "/api/record").hasRole("PATIENT")
                .requestMatchers(HttpMethod.POST, "/api/message").hasRole("PATIENT")
                // 管理员专属
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .exceptionHandling(e -> e
                .authenticationEntryPoint((req, res, ex) ->
                        writeJson(res, 401, "未登录或Token无效"))
                .accessDeniedHandler((req, res, ex) ->
                        writeJson(res, 403, "无权限访问")))
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private void writeJson(HttpServletResponse res, int code, String message) throws java.io.IOException {
        res.setStatus(code);
        res.setContentType("application/json;charset=UTF-8");
        res.getWriter().write(objectMapper.writeValueAsString(
                Map.of("code", code, "message", message, "data", "")));
    }
}
