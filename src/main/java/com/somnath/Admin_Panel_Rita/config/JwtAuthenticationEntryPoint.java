package com.somnath.Admin_Panel_Rita.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;


@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationEntryPoint.class);

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {

        // Log the unauthorized access attempt for debugging
        String requestURI = request.getRequestURI();
        String authHeader = request.getHeader("Authorization");
        String method = request.getMethod();

        logger.warn("Unauthorized access attempt: {} {} - Auth header present: {} - Reason: {}",
                method, requestURI,
                (authHeader != null ? "Yes" : "No"),
                authException.getMessage());

        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
    }
}
