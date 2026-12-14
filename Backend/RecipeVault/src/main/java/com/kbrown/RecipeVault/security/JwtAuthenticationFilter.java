package com.kbrown.RecipeVault.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.filter.OncePerRequestFilter;

import com.kbrown.RecipeVault.services.AuthService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JwtAuthenticationFilter extends OncePerRequestFilter{
    
    public JwtAuthenticationFilter(AuthService authService) {
        this.authService = authService;
    }

    private final AuthService authService;

    @Override 
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
        FilterChain filterChain) throws ServletException, IOException {
        try {
            String token = extractToken(request);

            if (token != null) {
                UserDetails userDetails = authService.validateToken(token);

                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

                SecurityContextHolder.getContext().setAuthentication(authentication);

                if (userDetails instanceof RecipeUserDetails recipeUserDetails) {
                    request.setAttribute("userId", recipeUserDetails.getId());
                }
            }
        } catch (Exception ex) {
            // Do not throw exceptions, just won't authenticate user
            
            //TODO - Add logging here
            System.out.println("JwtAuthFilter Error: " + ex);
        }

        filterChain.doFilter(request, response);

    }

    // Gets the bearer token from the servlet request
    // Returns null if not found
    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");

        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }

        return null;
    }
}
