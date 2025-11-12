package com.example.ecommerce.service;

import com.example.ecommerce.dto.AuthRequest;
import com.example.ecommerce.dto.AuthResponse;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.repository.UserRepository;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration-ms}")
    private Long jwtExpirationMs;

    public AuthResponse signup(AuthRequest r){
        if(userRepository.findByEmail(r.getEmail()).isPresent()){
            throw new IllegalArgumentException("Email already registered");
        }
        User u = User.builder()
                .email(r.getEmail())
                .fullName(r.getFullName())
                .passwordHash(passwordEncoder.encode(r.getPassword()))
                .build();
        userRepository.save(u);
        String token = generateToken(u);
        return new AuthResponse(token);
    }

    public AuthResponse signin(AuthRequest r){
        User u = userRepository.findByEmail(r.getEmail()).orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if(!passwordEncoder.matches(r.getPassword(), u.getPasswordHash()))
            throw new IllegalArgumentException("Invalid credentials");
        String token = generateToken(u);
        return new AuthResponse(token);
    }

    private String generateToken(User user){
        Key key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
        Date now = new Date();
        Date exp = new Date(now.getTime() + jwtExpirationMs);
        return Jwts.builder()
                .setSubject(String.valueOf(user.getId()))
                .setIssuedAt(now)
                .setExpiration(exp)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }
}
