package com.zixishi.server.config;

import com.zixishi.server.common.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.annotation.Resource;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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

    @Resource
    private JwtUtils jwtUtils;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // 从请求头中获取 JWT 令牌
        String token = request.getHeader("Authorization");
        
        // 允许所有请求通过，不进行JWT验证（临时测试用）
        filterChain.doFilter(request, response);
        return;
        
        /*
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            try {
                // 解析 JWT 令牌
                Claims claims = jwtUtils.parseToken(token);
                
                // 从令牌中获取用户信息
                Long userId = claims.get("userId", Long.class);
                String userType = claims.get("userType", String.class);
                String role = claims.get("role", String.class);
                
                // 创建权限列表
                List<SimpleGrantedAuthority> authorities = new ArrayList<>();
                authorities.add(new SimpleGrantedAuthority(role));
                
                // 创建认证对象
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userId, null, authorities);
                
                // 将认证对象存储到 SecurityContext 中
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (Exception e) {
                // JWT 令牌无效，不设置认证信息
                SecurityContextHolder.clearContext();
            }
        }
        
        // 继续执行过滤器链
        filterChain.doFilter(request, response);
        */
    }
}