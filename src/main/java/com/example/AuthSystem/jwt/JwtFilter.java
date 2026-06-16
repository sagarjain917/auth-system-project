package com.example.AuthSystem.jwt;

import java.io.IOException;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.AuthSystem.userdetails.CustomUserDetailsServices;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {

  private final JwtService jwtService;
  private final CustomUserDetailsServices userDetailsServices;

  public JwtFilter(JwtService jwtService, CustomUserDetailsServices userDetailsServices){
    this.jwtService = jwtService;
    this.userDetailsServices = userDetailsServices;
  }                                           

  @Override
  protected void doFilterInternal(HttpServletRequest request, 
                                  HttpServletResponse response, 
                                  FilterChain filterChain)
      throws ServletException, IOException {

      String header = request.getHeader(HttpHeaders.AUTHORIZATION);

      if(header == null || !header.startsWith("Bearer ")){
        filterChain.doFilter(request, response);
        return;
      }

      String token = header.substring(7);
      String username = jwtService.extractUsername(token);

      if(username != null && SecurityContextHolder.getContext().getAuthentication() == null){
          UserDetails user = userDetailsServices.loadUserByUsername(username);
          
          if(jwtService.isTokenValid(token, user)){
             UsernamePasswordAuthenticationToken auth = 
                new UsernamePasswordAuthenticationToken(
                      user,
                      null, 
                      user.getAuthorities()
                  );
                  
              SecurityContextHolder.getContext().setAuthentication(auth);
        }
      }
      filterChain.doFilter(request, response);
    }
  
}
