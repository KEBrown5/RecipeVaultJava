package com.kbrown.RecipeVault.services.impl;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.kbrown.RecipeVault.domain.UserLoginRequest;
import com.kbrown.RecipeVault.domain.entities.User;
import com.kbrown.RecipeVault.exceptions.AuthException;
import com.kbrown.RecipeVault.repositories.UserRepository;
import com.kbrown.RecipeVault.services.AuthService;
import com.kbrown.RecipeVault.util.JwtUtil;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.security.Key;

@Service 
public class AuthServiceImpl implements AuthService {
    
    public AuthServiceImpl(UserRepository userRepository, AuthenticationManager authenticationManager,
            UserDetailsService userDetailsService) {
        this.userRepository = userRepository;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
    }

    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    
    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private int jwtExpirationMs;

    // Validates credentials and returns a cookie with a jwt on success
    // @Override
    // public String login(UserLoginRequest userLoginRequest) {
    //     User user = userRepository.findByEmail(userLoginRequest.getEmail()).orElseThrow(() -> new RuntimeException("Invalid credentials"));

    //     if (!passwordEncoder.matches(userLoginRequest.getPassword(), user.getPassword())) {
    //         throw new AuthException("Invalid password");
    //     }

    //     String token = jwtUtil.generateToken(user);

    //     // ResponseCookie cookie = ResponseCookie
    //     //     .from("access_token", token)
    //     //     // .httpOnly(true)
    //     //     .httpOnly(false) // httpOnly for now during testing. CHANGE TO TRUE WHEN HOSTED WITH HTTPS
    //     //     .secure(true)
    //     //     .sameSite("Lax")
    //     //     .path("/")
    //     //     .maxAge(Duration.ofHours(1))
    //     //     .build();

    //     // return cookie;

    //     return token;
    // }

    // Delegates authentication to auth manager with provided email and password
    // If auth fails, it will throw an exception. Otherwise, returns a userDetailsService obj
    // @Override 
    // public UserDetails authenticate(String email, String password) {
    //     authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));

    //     return userDetailsService.loadUserByUsername(email);
    // }

    // Delegates authentication to auth manager with provided email and password
    // If auth fails, it will throw an exception. Otherwise, returns a userDetailsService obj
    @Override 
    public UserDetails authenticate(String email, String password) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));

            return userDetailsService.loadUserByUsername(email);
        } catch (BadCredentialsException ex) {
            throw new AuthException("Invalid email or password");
        }
        
        // return userDetailsService.loadUserByUsername(email);
    }

    // Generates a jwt that includes user details
    @Override 
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();

        return Jwts.builder()
        .setClaims(claims)
        .subject(userDetails.getUsername())
        .issuedAt(new Date())
        .expiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
        .signWith(getSigningKey())
        .compact();
    }

    // private String extractUsername(String token) {
    //     Claims claims = Jwts.parserBuilder().
    //             .setSigningKey(getSigningKey())
    //             .build()
    //             .parseClaimsJws(token)
    //             .getBody();

    //     return claims.getSubject();
    // }

    // Extracts username (which should be an email) from jwt subject
    private String extractUsername(String token) {
        Claims claims = Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();

        return claims.getSubject();
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = jwtSecret.getBytes();

        return Keys.hmacShaKeyFor(keyBytes);
    }

    // Validates token by extracting username (email) and finding the associated user
    // Throws exception if it fails
    @Override 
    public UserDetails validateToken(String token) {
        String username = extractUsername(token);
        return userDetailsService.loadUserByUsername(username);
    }
}
