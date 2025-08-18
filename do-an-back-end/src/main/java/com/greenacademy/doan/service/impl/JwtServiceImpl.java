package com.greenacademy.doan.service.impl;

import com.greenacademy.doan.service.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtServiceImpl implements JwtService {

    @Value("${green.jwt.secretKey}")
    private String secretKey;

    @Value("${green.jwt.expiration}")
    private long jwtExpiration;

    @Value("${green.jwt.expirationRefresh}")
    private long refreshExpiration;

    @Override
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    @Override
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    @Override
    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return buildToken(extraClaims, userDetails, jwtExpiration);
    }

    @Override
    public String generateRefreshToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return buildToken(extraClaims, userDetails, refreshExpiration);
    }

    @Override
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    private String buildToken(Map<String, Object> extraClaims, UserDetails userDetails, long expiration) {
        return Jwts.builder()
                .claims(extraClaims) // thay vì setClaims
                .subject(userDetails.getUsername()) // thay vì setSubject
                .issuedAt(new Date(System.currentTimeMillis())) // thay vì setIssuedAt
                .expiration(new Date(System.currentTimeMillis() + expiration)) // thay vì setExpiration
                .signWith(getSignInKey()) // thay vì signWith(key, algorithm)
                .compact();
    }

    private boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    private Claims extractAllClaims(String token) {
        // SỬA LỖI: Sử dụng cú pháp parserBuilder() hiện đại và an toàn hơn
        return Jwts.parser()
                .verifyWith(getSignInKey()) // thay vì setSigningKey
                .build()
                .parseSignedClaims(token) // thay vì parseClaimsJws
                .getPayload(); // thay vì getBody
    }

    private SecretKey getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}