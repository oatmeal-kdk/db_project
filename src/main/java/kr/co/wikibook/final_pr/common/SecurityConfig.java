package kr.co.wikibook.final_pr.common;

import kr.co.wikibook.final_pr.common.auth.DevHeaderAuthenticationFilter;
import kr.co.wikibook.final_pr.common.auth.JwtAuthenticationFilter;
import kr.co.wikibook.final_pr.common.auth.RequestAuthorizationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
