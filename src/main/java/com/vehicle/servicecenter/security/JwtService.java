package com.vehicle.servicecenter.security;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtService {
 @Value("${app.jwt.secret}") private String secret;
 @Value("${app.jwt.expiration-ms}") public long expirationMs;
 private SecretKey key;
 @PostConstruct void initialize(){
  if(secret==null||secret.getBytes(StandardCharsets.UTF_8).length<32)throw new IllegalStateException("JWT_SECRET must contain at least 32 characters");
  if(expirationMs<60000)throw new IllegalStateException("JWT_EXPIRATION_MS must be at least 60000");
  key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
 }
 public String issue(String username,String role){long now=System.currentTimeMillis();return Jwts.builder().subject(username).claim("role",role).issuedAt(new Date(now)).expiration(new Date(now+expirationMs)).signWith(key).compact();}
 public String username(String token){return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject();}
}
