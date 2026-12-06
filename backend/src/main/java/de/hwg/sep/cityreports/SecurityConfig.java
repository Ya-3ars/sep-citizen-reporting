package de.hwg.sep.cityreports;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Local demonstration configuration. The server binds to loopback and clients
 * use the local web proxy or adb reverse. Staff login is outside the selected
 * iteration. The remaining auth scaffold is scheduled for removal in task T01.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Local API without cookie-based authentication.
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Scaffold endpoints, superseded by docs/implementation-plan.md.
                        .requestMatchers(HttpMethod.POST, "/api/reports").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/reports/*/photo").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/reports/*/photo").permitAll()
                        .requestMatchers("/api/auth/**").permitAll()
                        .anyRequest().permitAll()
                );
        return http.build();
    }

    /** BCrypt is how we hash staff passwords (matches User.passwordHash). */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
