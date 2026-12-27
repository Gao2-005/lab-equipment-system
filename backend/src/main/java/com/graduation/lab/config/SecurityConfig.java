package com.graduation.lab.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.Collections;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .antMatchers("/api/auth/login", "/api/auth/register").permitAll()
                        .antMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .antMatchers(HttpMethod.POST, "/api/devices").hasRole("ADMIN")
                        .antMatchers(HttpMethod.PUT, "/api/devices/**").hasRole("ADMIN")
                        .antMatchers(HttpMethod.DELETE, "/api/devices/**").hasRole("ADMIN")
                        .antMatchers(HttpMethod.GET, "/api/reservations/pending").hasRole("ADMIN")
                        .antMatchers(HttpMethod.GET, "/api/reservations").hasRole("ADMIN")
                        .antMatchers(HttpMethod.PUT, "/api/reservations/*/approve").hasRole("ADMIN")
                        .antMatchers(HttpMethod.PUT, "/api/reservations/*/reject").hasRole("ADMIN")
                        .antMatchers("/api/usages/**").hasRole("ADMIN")
                        .antMatchers(HttpMethod.GET, "/api/repairs").hasRole("ADMIN")
                        .antMatchers(HttpMethod.PUT, "/api/repairs/*/accept").hasRole("ADMIN")
                        .antMatchers(HttpMethod.PUT, "/api/repairs/*/finish").hasRole("ADMIN")
                        .antMatchers(HttpMethod.PUT, "/api/repairs/*/reject").hasRole("ADMIN")
                        .antMatchers(HttpMethod.GET, "/api/stats/overview").hasRole("ADMIN")
                        .antMatchers(HttpMethod.GET, "/api/stats/device-usage").hasRole("ADMIN")
                        .antMatchers(HttpMethod.GET, "/api/stats/reservation-trend").hasRole("ADMIN")
                        .antMatchers(HttpMethod.GET, "/api/stats/repair-summary").hasRole("ADMIN")
                        .antMatchers("/api/simulator/**").hasRole("ADMIN")
                        .antMatchers("/api/realtime/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(Collections.singletonList("*"));
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(Collections.singletonList("*"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}

