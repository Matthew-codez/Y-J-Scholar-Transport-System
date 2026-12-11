package com.ywshuttle.transport.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Value("${spring.h2.console.enabled:false}")
    private boolean h2ConsoleEnabled;

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final UserDetailsService userDetailsService;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter, UserDetailsService userDetailsService) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.userDetailsService = userDetailsService;
    }

    // Reference data drivers need to read (to pick a vehicle / route / see their passengers).
    private static final String[] DRIVER_READ = {
            "/api/vehicles/**", "/api/routes/**", "/api/schools/**", "/api/scholars/**",
            "/api/scholar-route-assignments/**", "/api/driver-route-assignments/**"
    };

    // Daily operational records drivers may read, create and update (never delete).
    private static final String[] DRIVER_OPERATIONS = {
            "/api/vehicle-log-entries/**", "/api/fuel-expenses/**", "/api/attendances/**", "/api/trip-scholars/**"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .authorizeHttpRequests(auth -> {
                    if (h2ConsoleEnabled) {
                        auth.requestMatchers("/h2-console/**").permitAll();
                    }
                    auth
                            .requestMatchers("/api/auth/**", "/error").permitAll()
                            .requestMatchers(HttpMethod.GET, DRIVER_READ).hasAnyRole("ADMIN", "DRIVER")
                            .requestMatchers(HttpMethod.GET, DRIVER_OPERATIONS).hasAnyRole("ADMIN", "DRIVER")
                            .requestMatchers(HttpMethod.POST, DRIVER_OPERATIONS).hasAnyRole("ADMIN", "DRIVER")
                            .requestMatchers(HttpMethod.PUT, DRIVER_OPERATIONS).hasAnyRole("ADMIN", "DRIVER")
                            // Everything else under /api (deletes, payments, parents, users, ...) is ADMIN only.
                            .requestMatchers("/api/**").hasRole("ADMIN")
                            .anyRequest().denyAll();
                })
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return new ProviderManager(provider);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
