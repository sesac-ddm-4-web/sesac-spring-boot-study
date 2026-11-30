package com.kdongd.witudy.config;

import com.kdongd.witudy.security.JwtAccessDeniedHandler;
import com.kdongd.witudy.security.JwtAuthenticationEntryPoint;
import com.kdongd.witudy.security.JwtAuthenticationFilter;
import com.kdongd.witudy.security.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtProvider jwtProvider;
    private final JwtAuthenticationEntryPoint authenticationEntryPoint;
    private final JwtAccessDeniedHandler accessDeniedHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // REST API + 토큰 방식이라 CSRF, 기본 로그인 폼, HTTP Basic을 쓰지 않는다.
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)

                // 서버에 세션을 만들지 않는다. 매 요청을 토큰으로만 인증한다.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                        // 에러 응답 경로가 막히면 실제 에러 대신 401이 나가므로 열어둔다.
                        .requestMatchers("/error").permitAll()

                        // 프론트 페이지(static/index.html)는 누구나 열 수 있다.
                        .requestMatchers(HttpMethod.GET, "/", "/index.html").permitAll()

                        // 가입·로그인·재발급은 로그인 없이 호출
                        .requestMatchers(HttpMethod.POST, "/auth/signup", "/auth/login", "/auth/reissue").permitAll()

                        // 스터디·참여자·일정 조회는 모집 글처럼 누구나 볼 수 있다.
                        .requestMatchers(HttpMethod.GET,
                                "/studies",
                                "/studies/*",
                                "/studies/*/members",
                                "/studies/*/schedules"
                        ).permitAll()

                        // 그 외(개설, 참여, 탈퇴, 수정, 로그아웃 등)는 로그인 필요
                        .anyRequest().authenticated()
                )

                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )

                .addFilterBefore(new JwtAuthenticationFilter(jwtProvider), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
