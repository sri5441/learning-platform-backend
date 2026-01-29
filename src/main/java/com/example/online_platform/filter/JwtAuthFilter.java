package com.example.online_platform.filter;

import com.example.online_platform.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtAuthFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String jwt = authHeader.substring(7);

            try {
                if (jwtUtil.validateToken(jwt)) {
                    Long userId = jwtUtil.getUserIdFromToken(jwt);
                    String role = jwtUtil.getRoleFromToken(jwt);

                    // ✅ DEBUG LOGS
                    System.out.println("JWT Filter - User ID: " + userId);
                    System.out.println("JWT Filter - Role from token: " + role);

                    // ✅ FIXED: Don't add ROLE_ prefix here since JwtUtil already adds it
                    SimpleGrantedAuthority authority = new SimpleGrantedAuthority(role);

                    System.out.println("JWT Filter - Authority created: " + authority.getAuthority());

                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userId.toString(),
                                    null,
                                    List.of(authority)  // ✅ Use role as-is from token
                            );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    SecurityContextHolder.getContext().setAuthentication(authToken);

                    System.out.println("JWT Filter - Authentication set successfully");
                    System.out.println("JWT Filter - Authorities: " + authToken.getAuthorities());
                }
            } catch (Exception e) {
                System.out.println("JWT Filter - Token validation failed: " + e.getMessage());
            }
        } else {
            System.out.println("JWT Filter - No Authorization header found");
        }

        filterChain.doFilter(request, response);
    }
}
