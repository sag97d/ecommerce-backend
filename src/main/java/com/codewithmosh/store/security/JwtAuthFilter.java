package com.codewithmosh.store.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@AllArgsConstructor
// OncePerRequestFilter → guaranteed to run exactly once per HTTP request
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain     // the rest of the filter chain
    ) throws ServletException, IOException {

        // 1. Read the Authorization header
        // It looks like: "Bearer eyJhbGci..."
        String authHeader = request.getHeader("Authorization");

        // 2. If no token, skip this filter and continue
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Extract just the token part (remove "Bearer ")
        String token = authHeader.substring(7);

        // 4. Check if token is valid
        if (!jwtService.isTokenValid(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        // 5. Extract email from token
        String email = jwtService.extractEmail(token);

        // 6. Load user from DB
        var userDetails = userDetailsService.loadUserByUsername(email);

        // 7. Tell Spring Security "this user is authenticated"
        var authToken = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities()
        );
        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authToken);

        // 8. Continue to the next filter / controller
        filterChain.doFilter(request, response);
    }

}
