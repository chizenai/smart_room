package com.zixishi.server.config;

import com.zixishi.server.common.JwtUtils;
import com.zixishi.server.context.UserContext;
import io.jsonwebtoken.Claims;
import jakarta.annotation.Resource;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Resource
    private JwtUtils jwtUtils;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        try {
            String token = request.getHeader("Authorization");
            
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                try {
                    Claims claims = jwtUtils.parseToken(token);
                    
                    Long userId = claims.get("userId", Long.class);
                    String userType = claims.get("userType", String.class);
                    String role = claims.get("role", String.class);
                    
                    UserContext.setUserId(userId);
                    UserContext.setUserType(userType);
                    UserContext.setRole(role);
                    
                    List<SimpleGrantedAuthority> authorities = new ArrayList<>();
                    authorities.add(new SimpleGrantedAuthority(role));
                    
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userId, null, authorities);
                    
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    
                    logger.debug("JWT token validated successfully for user: {}, type: {}, role: {}", userId, userType, role);
                } catch (Exception e) {
                    logger.warn("JWT token validation failed: {}", e.getMessage());
                    SecurityContextHolder.clearContext();
                    UserContext.clear();
                }
            }
            
            filterChain.doFilter(request, response);
        } finally {
            UserContext.clear();
        }
    }
}