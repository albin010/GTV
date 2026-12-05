package com.vehicle.servicecenter.security;
import com.vehicle.servicecenter.entity.User;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;

@Component
public class JwtFilter extends OncePerRequestFilter {
 private final JwtService jwt; private final UserRepository users;
 public JwtFilter(JwtService jwt,UserRepository users){this.jwt=jwt;this.users=users;}
 @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain)throws ServletException,IOException{
  String header=request.getHeader("Authorization");
  if(header!=null&&header.startsWith("Bearer ")){
   try{String username=jwt.username(header.substring(7));User user=users.findByUsername(username).orElse(null);
    if(user!=null&&SecurityContextHolder.getContext().getAuthentication()==null){
     var auth=new UsernamePasswordAuthenticationToken(user.username,null,List.of(new SimpleGrantedAuthority("ROLE_FRONT_DESK")));
     SecurityContextHolder.getContext().setAuthentication(auth);
    }
   }catch(JwtException|IllegalArgumentException ignored){SecurityContextHolder.clearContext();}
  }
  chain.doFilter(request,response);
 }
}
