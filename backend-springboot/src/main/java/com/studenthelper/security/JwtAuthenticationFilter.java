package com.studenthelper.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String jwt = getJwtFromRequest(request);
            String requestPath = request.getRequestURI();
            
            log.debug("Processing request: {} - JWT present: {}", requestPath, StringUtils.hasText(jwt));

            if (StringUtils.hasText(jwt)) {
                if (tokenProvider.validateToken(jwt)) {
                    try {
                        String email = tokenProvider.getEmailFromToken(jwt);
                        Long userId = tokenProvider.getUserIdFromToken(jwt);

                        UserDetails userDetails = customUserDetailsService.loadUserByUsername(email);
                        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities());
                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                        // Store userId in request attribute for controllers to access
                        request.setAttribute("userId", userId);
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                        
                        log.info("JWT authentication successful for user: {} (ID: {}) on path: {}", email, userId, requestPath);
                    } catch (Exception e) {
                        log.error("Error processing JWT token: {}", e.getMessage(), e);
                    }
                } else {
                    log.warn("Invalid JWT token for path: {}", requestPath);
                }
            } else {
                log.debug("No JWT token found for path: {}", requestPath);
            }
        } catch (Exception ex) {
            log.error("Could not set user authentication in security context", ex);
        }

        filterChain.doFilter(request, response);
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            String token = bearerToken.substring(7).trim();
            log.debug("Extracted JWT token: {}...", token.length() > 20 ? token.substring(0, 20) : token);
            return token;
        }
        log.debug("No Authorization header found or invalid format");
        return null;
    }
}
