package com.example.quizapp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF for admin APIs so Postman works
            .csrf(csrf -> csrf.ignoringRequestMatchers("/admin/**"))

            // Authorization rules
            .authorizeHttpRequests(auth -> auth
                // Public pages
                .requestMatchers("/login", "/signup", "/register", "/css/**", "/js/**", "/images/**").permitAll()

                // Admin REST controllers require ADMIN role
                .requestMatchers("/admin/**").hasRole("ADMIN")

                // Everything else is public for now (you can restrict later)
                .anyRequest().permitAll()
            )

            // Enable Basic Auth for admin APIs (for Postman)
            .httpBasic(basic -> {})

            // Disable default login form
            .formLogin(form -> form.disable())

            // Allow logout
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .permitAll()
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
