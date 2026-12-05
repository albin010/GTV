package com.vehicle.servicecenter.security;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpMethod;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.Map;

@Configuration @EnableMethodSecurity
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder(12);}
 @Bean SecurityFilterChain filterChain(HttpSecurity http,JwtFilter jwtFilter,ObjectMapper objectMapper)throws Exception{
  return http.csrf(csrf->csrf.disable()).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .authorizeHttpRequests(a->a.requestMatchers("/api/v1/auth/login","/api/v1/auth/register","/swagger-ui/**","/v3/api-docs/**","/actuator/health").permitAll()
     .requestMatchers(HttpMethod.OPTIONS,"/**").permitAll().anyRequest().authenticated())
   .exceptionHandling(e->e.authenticationEntryPoint((request,response,exception)->{
    response.setStatus(401);response.setContentType("application/json");response.setCharacterEncoding("UTF-8");
    objectMapper.writeValue(response.getOutputStream(),Map.of("timestamp",Instant.now(),"status",401,"error","Unauthorized","message","Authentication is required or the bearer token is invalid"));
   }).accessDeniedHandler((request,response,exception)->{
    response.setStatus(403);response.setContentType("application/json");response.setCharacterEncoding("UTF-8");
    objectMapper.writeValue(response.getOutputStream(),Map.of("timestamp",Instant.now(),"status",403,"error","Forbidden","message","Access to this resource is forbidden"));
   }))
   .addFilterBefore(jwtFilter,UsernamePasswordAuthenticationFilter.class).build();
 }
}
