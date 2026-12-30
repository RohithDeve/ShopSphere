package com.shopsphere.product.service;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

 private final SecretKey signingKey;
 private final long expiration;

 public JwtService(
         @Value("${app.jwt.secret}") String secret,
         @Value("${app.jwt.expiration}") long expiration) {

  this.signingKey = Keys.hmacShaKeyFor(
          Decoders.BASE64.decode(secret));

  this.expiration = expiration;
 }


 public String generateToken(UserDetails userDetails, Long userId) {

  return Jwts.builder()
          .subject(userDetails.getUsername())
          .claim("userId", userId)
          .claim("roles", userDetails.getAuthorities()
                  .stream()
                  .map(authority -> authority.getAuthority())
                  .toList())
          .issuedAt(new Date())
          .expiration(new Date(
                  System.currentTimeMillis() + expiration))
          .signWith(signingKey)
          .compact();
 }


 public String extractUsername(String token) {

  return extractAllClaims(token).getSubject();
 }

 public boolean isTokenValid(
         String token,
         UserDetails userDetails) {

  try {
   String username = extractUsername(token);

   return username.equalsIgnoreCase(
           userDetails.getUsername());

  } catch (JwtException | IllegalArgumentException exception) {
   return false;
  }
 }

 private Claims extractAllClaims(String token) {

  return Jwts.parser()
          .verifyWith(signingKey)
          .build()
          .parseSignedClaims(token)
          .getPayload();
 }

 public long getExpirationSeconds() {
  return expiration / 1000;
 }
}
