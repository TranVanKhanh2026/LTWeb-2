package com.example.shop.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class JWTUtil {

    @Value("${jwt_secret}")
    private String secret;

    // ✅ TẠO TOKEN CÓ ROLE
    public String generateToken(UserDetails userDetails) throws JWTCreationException {

        List<String> roles = userDetails.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority) // ADMIN / ROLE_ADMIN
                .collect(Collectors.toList());

        return JWT.create()
                .withSubject("User Details")
                .withClaim("email", userDetails.getUsername())
                .withClaim("roles", roles) // 🔥 QUAN TRỌNG
                .withIssuer("MyApp")
                .withIssuedAt(new Date())
                .sign(Algorithm.HMAC256(secret));
    }

    // ===== VALIDATE TOKEN =====
    public DecodedJWT validateToken(String token) throws JWTVerificationException {
        JWTVerifier verifier = JWT.require(Algorithm.HMAC256(secret))
                .withSubject("User Details")
                .withIssuer("MyApp")
                .build();
        return verifier.verify(token);
    }

    public String getEmailFromToken(String token) {
        return validateToken(token).getClaim("email").asString();
    }

    public List<String> getRolesFromToken(String token) {
        return validateToken(token).getClaim("roles").asList(String.class);
    }
}
