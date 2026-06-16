package com.example.AuthSystem.jwt;

import java.util.Date;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.example.AuthSystem.user.entity.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

  public final long accessToken = 1000 * 60 * 15;
  public final long refreshToken = 1000 * 60 * 60 * 24;

  private final String SECRET_KEY = 
      "djajfarfeohfhfjhasifhdkjhfihudefkahedfhuih";

  private final SecretKey key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes());

  public String generateAccessToken(User user){
    return buildMethod(user, accessToken);
  }

  public String generateRefreshToken(User user){
    return buildMethod(user, refreshToken);
  }

  public String buildMethod(User user, long expiration){
    return Jwts.builder()
            .subject(user.getUsername())
            .claim("userId", user.getId())
            .claim("roles", user.getAuthorities()
                .stream()
                .map(a -> a.getAuthority())
                .toList()
            )
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + expiration))
            .signWith(key)
            .compact();
  }

  public Claims extractAllClaims(String token){
    return Jwts.parser()
              .verifyWith(key)
              .build()
              .parseSignedClaims(token)
              .getPayload();         
  }

  public <T> T extractClaims(String token, Function<Claims, T> resolver){
    Claims claim = extractAllClaims(token);
    return resolver.apply(claim);
  }

  public String  extractUsername(String token){
    return extractClaims(token, Claims::getSubject);
  }

  public Date extractExpiration(String token) {
    return extractClaims(token, Claims::getExpiration);
  } 
  
  public boolean isTokenExpired(String token) {
    return extractExpiration(token).before(new Date());
  }

  public boolean isTokenValid(String token, UserDetails userDetails) {
    String username = extractUsername(token);

    return username.equals(userDetails.getUsername())
            && !isTokenExpired(token);
  }
}
