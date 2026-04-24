package com.somnath.Admin_Panel_Rita.config;
import com.somnath.Admin_Panel_Rita.service.CustomUserDetailsService;
import com.somnath.Admin_Panel_Rita.service.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import org.slf4j.Logger; // Import the logger
import org.slf4j.LoggerFactory; // Import the logger factory

@Component
public class JwtRequestFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtRequestFilter.class); // Initialize logger

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        final String authorizationHeader = request.getHeader("Authorization");

        String username = null;
        String jwt = null;

        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            jwt = authorizationHeader.substring(7);
            try {
                username = jwtUtil.extractUsername(jwt);
                logger.debug("JWT Filter: Extracted username '{}' for request to {}", username, request.getRequestURI());
            } catch (Exception e) {
                // Log specific JWT parsing errors (e.g., ExpiredJwtException, SignatureException, MalformedJwtException)
                logger.warn("JWT Filter: Exception during username extraction for request to {}: {}", request.getRequestURI(), e.getMessage());
                username = null; // Ensure username is null if extraction fails
            }
        } else {
            logger.debug("JWT Filter: No Bearer token found in Authorization header for request to {}", request.getRequestURI());
        }

        // If username is found and there is no existing authentication in the context
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            UserDetails userDetails = null;
            try {
                userDetails = this.customUserDetailsService.loadUserByUsername(username);
                logger.debug("JWT Filter: Loaded UserDetails for username: {}", username);
            } catch (Exception e) {
                logger.warn("JWT Filter: UserDetails not found for username '{}' in token for request to {}: {}", username, request.getRequestURI(), e.getMessage());
                userDetails = null;
            }

            if (userDetails != null) {
                try {
                    if (jwtUtil.validateToken(jwt, userDetails)) {
                        logger.info("JWT Filter: Token validated SUCCESSFULLY for user: {}", username); // CRITICAL SUCCESS LOG

                        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities());
                        usernamePasswordAuthenticationToken
                                .setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
                    } else {
                        logger.warn("JWT Filter: Token validation FAILED (jwtUtil.validateToken returned false) for user: {}", username); // CRITICAL FAILURE LOG
                    }
                } catch (Exception e) { logger.error("JWT Filter: UNEXPECTED EXCEPTION during token validation for user '{}' for request to {}: {}", username, request.getRequestURI(), e.getMessage(), e); // CRITICAL EXCEPTION LOG
                }
            } else {
                logger.warn("JWT Filter: UserDetails was null after lookup for username '{}'. Cannot validate token.", username);
            }
        }
        chain.doFilter(request, response);
    }
}