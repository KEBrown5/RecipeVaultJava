package com.kbrown.RecipeVault.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.kbrown.RecipeVault.repositories.UserRepository;
import com.kbrown.RecipeVault.security.JwtAuthenticationFilter;
import com.kbrown.RecipeVault.security.RecipeUserDetailsService;
import com.kbrown.RecipeVault.services.AuthService;

@Configuration 
@EnableWebSecurity 
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {
        http.authorizeHttpRequests(auth -> auth
            .requestMatchers(HttpMethod.POST, "/api/v1/auth/login").permitAll()
            .requestMatchers(HttpMethod.POST, "/api/v1/users/createUser").permitAll()
            .requestMatchers(HttpMethod.GET, "/api/v1/ingredients").permitAll()
            .requestMatchers(HttpMethod.GET, "/api/v1/images/**").permitAll()
            
            .requestMatchers(HttpMethod.GET, "/api/v1/public/recipes/{id}").permitAll()
            .requestMatchers(HttpMethod.GET, "/api/v1/public/recipes").permitAll()
            // Spring forwards failed requests (e.g. validation errors) here; without this they turn into a 403
            .requestMatchers("/error").permitAll()
            .anyRequest().authenticated()
        )
        // Uses the corsConfigurationSource bean from CorsConfig
        .cors(Customizer.withDefaults())
        .csrf(csrf -> csrf.disable())
        .sessionManagement(session ->
            session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        )
        .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean 
    public UserDetailsService userDetailsService(UserRepository userRepository) {
        RecipeUserDetailsService recipeUserDetailsService = new RecipeUserDetailsService(userRepository);

        return recipeUserDetailsService;
    }

    @Bean 
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    
    @Bean 
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // Creates jwt filter for use in main security filter (gets injected by spring)
    // Needed: filterChain above takes it as a parameter. Spring Boot also registers any Filter
    // bean as a regular servlet filter, but OncePerRequestFilter makes sure it only runs once per request
    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(AuthService authService) {
        return new JwtAuthenticationFilter(authService);
    }
}
