package com.parth.Skyshare.Config;

import com.parth.Skyshare.Security.ClerkJwtAuthFilter;
import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final ClerkJwtAuthFilter clerkJwtAuthFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults()) // Enable CORS
                .csrf(AbstractHttpConfigurer::disable) // Disable CSRF (stateless API)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/webhooks/**").permitAll() // Allow public webhook endpoint
                        .anyRequest().authenticated() // All other endpoints require auth
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS) // No HTTP sessions
                )
                .addFilterBefore(clerkJwtAuthFilter, UsernamePasswordAuthenticationFilter.class); // Add JWT filter before username/password

        return http.build();
    }

    @Bean
    public CorsFilter corsFilter() {
        return new CorsFilter(corsConfigurationSource()); // Use actual CORS config
    }

    private UrlBasedCorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration corsConfig = new CorsConfiguration();

        // Allow requests from any origin — change "*" to specific domains in production
        corsConfig.setAllowedOrigins(List.of("*"));

        // Allowed HTTP methods
        corsConfig.setAllowedMethods(List.of("GET", "PUT", "POST", "PATCH", "DELETE", "OPTIONS"));

        // Allowed headers for requests
        corsConfig.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        // Allow credentials (Authorization header, cookies, etc.)
        corsConfig.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfig);
        return source;
    }
}


//@Configuration
//@EnableWebSecurity
//@RequiredArgsConstructor
//public class SecurityConfig {
//
//    private final ClerkJwtAuthFilter clerkJwtAuthFilter;
//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
//        httpSecurity.cors(Customizer.withDefaults())
//                .csrf(AbstractHttpConfigurer::disable)
//                .authorizeHttpRequests(auth -> auth.requestMatchers("/webhooks/**").permitAll().anyRequest())
//                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//                .addFilterBefore( clerkJwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
//        return httpSecurity.build();
//
//    }
//
//    @Bean
//    public CorsFilter corsFilter(){
////        return new CorsFilter(corsConfigurationSource());
//        return new CorsFilter();
//    }
//
//    private UrlBasedCorsConfigurationSource corsConfigurationSource(){
//        CorsConfiguration corsConfig = new CorsConfiguration();
//
//        corsConfig.setAllowedOrigins(List.of("*"));
//        corsConfig.setAllowedMethods(List.of("GET","PUT","POST","PATCH","DELETE","OPTIONS"));
//        corsConfig.setAllowedHeaders(List.of("Authorization","Content-type"));
//        corsConfig.setAllowCredentials(true);
//
//        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
//        source.registerCorsConfiguration("/**",corsConfig);
//        return source;
//    }
//}
