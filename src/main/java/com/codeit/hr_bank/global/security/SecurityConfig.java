package com.codeit.hr_bank.global.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * 보안(Spring Security) 설정
 * - 요구사항에 로그인 기능이 없으므로, 모든 요청을 로그인 없이 허용한다.
 * - 이 파일이 없으면 Security가 기본으로 모든 요청을 막아서 401이 난다.
 */
@Configuration          // 이 클래스는 설정 파일이라는 표시
@EnableWebSecurity      // 보안 설정을 직접 하겠다는 표시
public class SecurityConfig {

    @Bean   // 이 메서드가 돌려주는 객체를 스프링이 보관하고 사용함
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // ① CSRF 끄기
                //    CSRF = 다른 사이트에서 몰래 보낸 POST 요청을 막는 기능
                //    켜져 있으면 POST/PATCH/DELETE가 403으로 막히므로, API 서버에서는 보통 끈다
                .csrf(csrf -> csrf.disable())

                // ② 요청 허용 규칙
                //    anyRequest() = 모든 주소의 요청
                //    permitAll()  = 로그인 없이 누구나 허용
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                );

        return http.build();   // 설정을 완성해서 돌려줌
    }
}