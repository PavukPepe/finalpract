package ru.p4vuk.finalpract.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import ru.p4vuk.finalpract.security.CustomUserDetailsService;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints
                        .requestMatchers("/", "/home", "/register", "/login", "/error").permitAll()
                        .requestMatchers("/api/auth/register").permitAll()

                        // Swagger endpoints
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()

                        // Static resources
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()

                        // API endpoints - authenticated users, detailed permissions in @PreAuthorize
                        .requestMatchers("/api/**").authenticated()

                        // Admin only MVC pages
                        .requestMatchers("/categories/**", "/materials/**", "/manufacturers/**").hasRole("ADMIN")

                        // Manager and Admin MVC pages
                        .requestMatchers("/products/create", "/products/edit/**", "/products/delete/**").hasAnyRole("ADMIN", "MANAGER")
                        .requestMatchers("/orders/all/**").hasAnyRole("ADMIN", "MANAGER")

                        // Authenticated users
                        .requestMatchers("/products/**").permitAll()
                        .requestMatchers("/orders/**", "/reviews/**").authenticated()

                        // All other requests require authentication
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/api/**") // Disable CSRF for API endpoints
                )
                .userDetailsService(userDetailsService);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
