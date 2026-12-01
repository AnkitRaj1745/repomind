package com.example.repomind;




import Service.auth.CustomOAuth2UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

    @Configuration
    @EnableWebSecurity
    public class SecurityConfig {

        @Bean
        SecurityFilterChain securityFilterChain(HttpSecurity http, CustomOAuth2UserService customOAuth2UserService,
                                                @Value("${app.frontend-url}") String frontendUrl) throws Exception {

            http
                    .oauth2Login(oauth -> oauth
                            .userInfoEndpoint(info -> info.userService(customOAuth2UserService))
                            .defaultSuccessUrl(frontendUrl + "/repos", true))
                    .authorizeHttpRequests(auth -> auth
                            .requestMatchers("/error", "/actuator/health").permitAll()
                            .anyRequest().authenticated())
                    .logout(logout -> logout
                            .logoutSuccessUrl(frontendUrl))
                    // API calls par login page redirect ki jagah 401 do
                    .exceptionHandling(ex -> ex
                            .defaultAuthenticationEntryPointFor(
                                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                                    request -> request.getRequestURI().startsWith("/api/")))
                    .csrf(csrf -> csrf
                            .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()));

            return http.build();
        }

}
