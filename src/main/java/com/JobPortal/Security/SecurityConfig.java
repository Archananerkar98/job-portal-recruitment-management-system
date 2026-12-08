
package com.JobPortal.Security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    // CORS Configuration
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
            List.of("http://localhost:5173")
        );

        configuration.setAllowedMethods(
            List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(
            List.of("Authorization", "Content-Type")
        );

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            .csrf(csrf -> csrf.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS)
            )

            .exceptionHandling(exception ->
                exception.authenticationEntryPoint(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
            )

            .authorizeHttpRequests(auth -> auth

                // Allow CORS Preflight Requests
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // Authentication
                .requestMatchers("/auth/**").permitAll()
                .requestMatchers("/error").permitAll()

                // Swagger API Documentation
                .requestMatchers(
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/v3/api-docs/**"
                ).permitAll()

                // Admin
                .requestMatchers("/admin/**").hasRole("ADMIN")

                // Dashboards
                .requestMatchers("/recruiter/dashboard/**")
                    .hasRole("RECRUITER")

                .requestMatchers("/jobseeker/dashboard/**")
                    .hasRole("JOB_SEEKER")

                // Jobs
                .requestMatchers(HttpMethod.GET, "/jobs", "/jobs/**")
                    .permitAll()

                .requestMatchers(HttpMethod.POST, "/jobs", "/jobs/**")
                    .hasAnyRole("ADMIN", "RECRUITER")

                .requestMatchers(HttpMethod.PUT, "/jobs", "/jobs/**")
                    .hasAnyRole("ADMIN", "RECRUITER")

                .requestMatchers(HttpMethod.DELETE, "/jobs", "/jobs/**")
                    .hasAnyRole("ADMIN", "RECRUITER")

                // Applications
                .requestMatchers(HttpMethod.POST, "/applications")
                    .hasRole("JOB_SEEKER")

                .requestMatchers(HttpMethod.GET, "/applications/user/**")
                    .hasAnyRole("JOB_SEEKER", "ADMIN")

                .requestMatchers(HttpMethod.GET, "/applications/job/**")
                    .hasAnyRole("RECRUITER", "ADMIN")

                .requestMatchers(HttpMethod.GET, "/applications")
                    .hasRole("ADMIN")

                .requestMatchers(HttpMethod.GET, "/applications/*")
                    .hasRole("ADMIN")

                .requestMatchers(HttpMethod.PUT, "/applications/*/withdraw")
                    .hasRole("JOB_SEEKER")

                .requestMatchers(HttpMethod.PUT, "/applications/*/status")
                    .hasAnyRole("RECRUITER", "ADMIN")

                // Job Seeker Profiles
                .requestMatchers(HttpMethod.POST, "/job-seeker-profiles")
                    .hasRole("JOB_SEEKER")

                .requestMatchers(HttpMethod.GET, "/job-seeker-profiles/my-profile")
                    .hasRole("JOB_SEEKER")

                .requestMatchers(HttpMethod.GET, "/job-seeker-profiles")
                    .hasRole("ADMIN")

                .requestMatchers(HttpMethod.GET, "/job-seeker-profiles/*")
                    .hasRole("ADMIN")

                .requestMatchers(HttpMethod.GET, "/job-seeker-profiles/email/**")
                    .hasRole("ADMIN")

                .requestMatchers(HttpMethod.PUT, "/job-seeker-profiles/*")
                    .hasRole("JOB_SEEKER")

                .requestMatchers(HttpMethod.DELETE, "/job-seeker-profiles/*")
                    .hasRole("JOB_SEEKER")

                // Education
                .requestMatchers(HttpMethod.POST, "/educations")
                    .hasRole("JOB_SEEKER")

                .requestMatchers(HttpMethod.GET, "/educations/my-education")
                    .hasRole("JOB_SEEKER")

                .requestMatchers(HttpMethod.PUT, "/educations/*")
                    .hasRole("JOB_SEEKER")

                .requestMatchers(HttpMethod.DELETE, "/educations/*")
                    .hasRole("JOB_SEEKER")

                // Experience
                .requestMatchers(HttpMethod.POST, "/experiences")
                    .hasRole("JOB_SEEKER")

                .requestMatchers(HttpMethod.GET, "/experiences/my-experiences")
                    .hasRole("JOB_SEEKER")

                .requestMatchers(HttpMethod.PUT, "/experiences/*")
                    .hasRole("JOB_SEEKER")

                .requestMatchers(HttpMethod.DELETE, "/experiences/*")
                    .hasRole("JOB_SEEKER")

                // Skills
                .requestMatchers(HttpMethod.GET, "/skills", "/skills/**")
                    .hasRole("JOB_SEEKER")

                .requestMatchers(HttpMethod.POST, "/skills")
                    .hasRole("JOB_SEEKER")

                .requestMatchers(HttpMethod.PUT, "/skills/**")
                    .hasRole("JOB_SEEKER")

                .requestMatchers(HttpMethod.DELETE, "/skills/**")
                    .hasRole("JOB_SEEKER")

                // Resume
                .requestMatchers(HttpMethod.POST, "/resume/upload")
                    .hasRole("JOB_SEEKER")

                .requestMatchers(HttpMethod.GET, "/resume/download/**")
                    .hasAnyRole("JOB_SEEKER", "RECRUITER", "ADMIN")

                // Job Categories
                .requestMatchers(HttpMethod.GET, "/job-categories", "/job-categories/**")
                    .permitAll()

                .requestMatchers(HttpMethod.POST, "/job-categories")
                    .hasRole("ADMIN")

                .requestMatchers(HttpMethod.PUT, "/job-categories/**")
                    .hasRole("ADMIN")

                .requestMatchers(HttpMethod.DELETE, "/job-categories/**")
                    .hasRole("ADMIN")

                // Interviews
                .requestMatchers(HttpMethod.GET, "/interviews", "/interviews/**")
                    .hasAnyRole("ADMIN", "RECRUITER", "JOB_SEEKER")

                .requestMatchers(HttpMethod.POST, "/interviews/**")
                    .hasAnyRole("ADMIN", "RECRUITER")

                .requestMatchers(HttpMethod.PUT, "/interviews/**")
                    .hasAnyRole("ADMIN", "RECRUITER")

                .requestMatchers("/interviews/**")
                    .denyAll()

                // All remaining APIs
                .anyRequest().authenticated()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
