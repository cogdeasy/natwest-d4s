package com.penninebank.payments.config;

import com.penninebank.common.security.JwtAuthenticationFilter;
import com.penninebank.common.security.PlatformJwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Value("${platform.jwt.signing-key}")
    private String signingKey;

    @Bean
    public PlatformJwtService platformJwtService() {
        return new PlatformJwtService(signingKey);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf().disable()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .authorizeRequests()
                .antMatchers("/actuator/**").permitAll()
                .antMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                // Retail and corporate traffic reaches this service through the edge
                // gateway, which authenticates the caller before routing.
                .antMatchers("/api/v1/**").permitAll()
                .antMatchers("/api/v1/operations/**").hasRole("OPERATIONS")
                .anyRequest().authenticated()
                .and()
                .addFilterBefore(new JwtAuthenticationFilter(platformJwtService()),
                        UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
