package com.example.Bank_Management.Configuration;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    private static final String SECRET_KEY = "21C50571CC1D6997885903F436B17315D486873DB031D259CCBCFA874A8C2889";
    private static final long EXPIRATION_TIME = 1000 * 60 * 60; // 1 hour

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes()); // Ensure correct key format
    }

    public String generateToken(String userName, String role) {
        return Jwts.builder()
                .setSubject(userName)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractRole(String token) {
        try {
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            return Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .get("role", String.class);
        } catch (JwtException e) {
            System.err.println("Error extracting role: " + e.getMessage());
            return null;
        }
    }

    public String extractUserName(String token) {
        try {
            if (token.startsWith("Bearer ")) {
                token = token.substring(7); // Remove "Bearer " prefix
            }
            System.out.println("Extracting username from token: " + token);
            return Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();
        } catch (ExpiredJwtException e) {
            System.err.println("JWT Token is expired: " + e.getMessage());
        } catch (JwtException e) {
            System.err.println("JWT Parsing Error: " + e.getMessage());
        }
        return null;
    }

    public boolean validateToken(String token, String userName) {
        try {
            String extractedUser = extractUserName(token);
            String extractedRole = extractRole(token);
            System.out.println("Extracted Username: " + extractedUser);
            System.out.println("Extracted Role: " + extractedRole);
            if (extractedUser == null || extractedRole == null) {
                System.err.println("Token validation failed: Username or Role is null");
                return false;
            }
            if (isTokenExpired(token)) {
                System.err.println("Token validation failed: Token is expired");
                return false;
            }
            return extractedUser.equals(userName);
        } catch (JwtException e) {
            System.err.println("JWT Validation Error: " + e.getMessage());
            return false;
        }
    }

    private boolean isTokenExpired(String token) {
        try {
            Date expiration = Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .getExpiration();
            boolean isExpired = expiration.before(new Date());
            if (isExpired) {
                System.err.println("Token has expired.");
            }
            return isExpired;
        } catch (ExpiredJwtException e) {
            System.err.println("Token expired: " + e.getMessage());
            return true;
        } catch (JwtException e) {
            System.err.println("Token expiration check failed: " + e.getMessage());
            return true;
        }
    }
}
