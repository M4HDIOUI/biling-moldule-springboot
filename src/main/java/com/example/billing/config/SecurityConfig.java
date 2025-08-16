package com.example.billing.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers(
                            "/v3/api-docs/**",
                            "/swagger-ui.html",
                            "/swagger-ui/**",
                            "/h2-console/**"
                    ).permitAll()
                    .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults());
        // Allow H2 console frames
        http.headers(headers -> headers.frameOptions(frame -> frame.disable()));
        return http.build();
    }

    @Bean
    public UserDetailsService users(
            @Value("${app.security.users[0].username}") String u1,
            @Value("${app.security.users[0].password}") String p1,
            @Value("${app.security.users[0].roles}") String r1,
            @Value("${app.security.users[1].username}") String u2,
            @Value("${app.security.users[1].password}") String p2,
            @Value("${app.security.users[1].roles}") String r2
    ) {
        UserDetails user1 = User.withUsername(u1).password("{noop}" + p1).roles(r1).build();
        UserDetails user2 = User.withUsername(u2).password("{noop}" + p2).roles(r2).build();
        return new InMemoryUserDetailsManager(List.of(user1, user2));
    }
}
