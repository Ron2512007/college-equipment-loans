package com.college.loans.config;

import com.college.loans.entity.Role;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Who may call what (N3). The browser logs in once and gets a session cookie.
 * Postman sends the e-mail and password with every request (HTTP Basic).
 */
@Configuration
public class SecurityConfig {

    private static final String STUDENT = Role.STUDENT.name();
    private static final String[] MANAGERS = {Role.WAREHOUSE_MANAGER.name(), Role.ADMIN.name()};

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        AuthenticationEntryPoint notLoggedIn =
                (request, response, e) -> writeError(response, HttpStatus.UNAUTHORIZED, "צריך להתחבר כדי להמשיך");

        http
            .authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                // Everyone, also before login
                .requestMatchers(HttpMethod.GET, "/api/auth/me").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/register").permitAll()

                // Every logged-in user
                .requestMatchers(HttpMethod.GET, "/api/categories", "/api/items/available", "/api/loans").authenticated()

                // Students, always for themselves
                .requestMatchers(HttpMethod.POST, "/api/loans").hasRole(STUDENT)
                .requestMatchers(HttpMethod.GET, "/api/notifications/mine").hasRole(STUDENT)

                // Only the system admin
                .requestMatchers("/api/audit-log").hasRole(Role.ADMIN.name())

                // Everything else is warehouse work: catalog, pickup, return, students, reminders
                .requestMatchers("/api/**").hasAnyRole(MANAGERS)
                .anyRequest().denyAll())

            .formLogin(form -> form
                .loginProcessingUrl("/api/auth/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .successHandler((request, response, user) -> response.setStatus(HttpStatus.NO_CONTENT.value()))
                .failureHandler((request, response, e) ->
                        writeError(response, HttpStatus.UNAUTHORIZED, "הדוא\"ל או הסיסמה לא נכונים")))
            .logout(logout -> logout
                .logoutUrl("/api/auth/logout")
                .logoutSuccessHandler((request, response, user) -> response.setStatus(HttpStatus.NO_CONTENT.value())))
            .httpBasic(basic -> basic.authenticationEntryPoint(notLoggedIn))

            // CSRF protects the session cookie. A request that carries its own password does not use the cookie.
            .csrf(csrf -> csrf.spa().ignoringRequestMatchers(SecurityConfig::usesBasicAuth))

            .exceptionHandling(errors -> errors
                .authenticationEntryPoint(notLoggedIn)
                .accessDeniedHandler((request, response, e) ->
                        writeError(response, HttpStatus.FORBIDDEN, "אין לך הרשאה לפעולה הזו")));
        return http.build();
    }

    private static boolean usesBasicAuth(HttpServletRequest request) {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        return header != null && header.regionMatches(true, 0, "Basic ", 0, 6);
    }

    private static void writeError(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"error\":\"" + message.replace("\"", "\\\"") + "\"}");
    }
}
