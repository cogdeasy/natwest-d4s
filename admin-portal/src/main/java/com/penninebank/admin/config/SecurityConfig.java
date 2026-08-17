package com.penninebank.admin.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Portal security. The portal is only reachable from the corporate network and
 * from the servicing VDI estate, and sign-in is delegated to the operator
 * account table.
 */
@Configuration
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // The portal is embedded in the servicing desktop shell, which posts
                // forms across frames; the shell supplies its own request token.
                .csrf().disable()
                .headers().frameOptions().disable()
                .and()
                .authorizeRequests()
                .antMatchers("/css/**", "/js/**", "/login").permitAll()
                .antMatchers("/actuator/**").permitAll()
                .antMatchers("/portal/**").authenticated()
                .anyRequest().authenticated()
                .and()
                .formLogin()
                .loginPage("/login")
                .defaultSuccessUrl("/portal", true)
                .permitAll()
                .and()
                .rememberMe()
                .key("penninebank-servicing-portal")
                .tokenValiditySeconds(60 * 60 * 24 * 30)
                .and()
                .logout()
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login");
        return http.build();
    }
}
