package com.progect.ordering.food_ordering.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.Customizer;

@Configuration
public class SecurityConfig {
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
        http.authorizeHttpRequests(authorize->authorize
            .requestMatchers("/","/about","/signup","/login","/who","/styles.css", "/images/**", "/js/**","/process_signup").permitAll()
            .anyRequest().authenticated()
        ).formLogin(
            form -> form
            .loginPage("/login")
            .defaultSuccessUrl("/marketplace")
            .permitAll()
        ).logout(Customizer.withDefaults());;
        return http.build();
    }
}
