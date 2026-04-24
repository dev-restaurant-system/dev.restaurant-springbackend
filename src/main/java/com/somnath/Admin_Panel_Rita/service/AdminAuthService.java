package com.somnath.Admin_Panel_Rita.service;

import com.somnath.Admin_Panel_Rita.dto.AdminLoginRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.AccountExpiredException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;


@Service
public class AdminAuthService {

    private static final Logger logger = LoggerFactory.getLogger(AdminAuthService.class);

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private CustomUserDetailsService customUserDetailsService; // CHANGED: Autowire CustomUserDetailsService

    @Autowired
    private JwtUtil jwtUtil;

    public String authenticateAdmin(AdminLoginRequest loginRequest) throws Exception {
        String username = loginRequest.getUsername();
        String password = loginRequest.getPassword();

        try {
            logger.info("Attempting to authenticate user: {}", username);
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );
            logger.info("Authentication provider successfully authenticated user: {}", username);

            final UserDetails userDetails = customUserDetailsService.loadUserByUsername(username); // CHANGED: Use customUserDetailsService
            if (userDetails == null) {
                logger.error("Failed to load UserDetails for authenticated user: {}", username);
                throw new Exception("Authentication process failed after initial check.");
            }
            final String jwt = jwtUtil.generateToken(userDetails);
            logger.info("JWT token generated successfully for user: {}", username);
            return jwt;

        } catch (UsernameNotFoundException e) {
            logger.warn("Authentication failed: User not found for username: {}", username);
            throw new Exception("Invalid username or password", e);
        } catch (BadCredentialsException e) {
            logger.warn("Authentication failed: Bad credentials for user: {}", username);
            throw new Exception("Invalid username or password", e);
        } catch (DisabledException e) {
            logger.warn("Authentication failed: User account disabled for username: {}", username);
            throw new Exception("Account is disabled", e);
        } catch (LockedException e) {
            logger.warn("Authentication failed: User account locked for username: {}", username);
            throw new Exception("Account is locked", e);
        } catch (AccountExpiredException e) {
            logger.warn("Authentication failed: User account expired for username: {}", username);
            throw new Exception("Account has expired", e);
        } catch (CredentialsExpiredException e) {
            logger.warn("Authentication failed: User credentials expired for username: {}", username);
            throw new Exception("Credentials have expired", e);
        } catch (AuthenticationException e) {
            logger.warn("Authentication failed with AuthenticationException for user: {}. Error: {}", username, e.getMessage(), e);
            throw new Exception("Invalid username or password", e);
        } catch (Exception e) {
            logger.error("An unexpected error occurred during authentication for user: {}. Error: {}", username, e.getMessage(), e);
            throw new Exception("Authentication failed due to an unexpected error.", e);
        }
    }

    public com.somnath.Admin_Panel_Rita.model.AdminUser getAuthenticatedAdminUser() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || !(authentication.getPrincipal() instanceof UserDetails)) {
            logger.warn("SecurityContextHolder does not contain valid authenticated UserDetails.");
            return null;
        }

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        if (userDetails instanceof com.somnath.Admin_Panel_Rita.model.AdminUser) {
            return (com.somnath.Admin_Panel_Rita.model.AdminUser) userDetails;
        } else {
            logger.debug("UserDetails is not AdminUser type, attempting to fetch from CustomUserDetailsService by username: {}", userDetails.getUsername());
            try {
                UserDetails fetchedUserDetails = customUserDetailsService.loadUserByUsername(userDetails.getUsername());
                if (fetchedUserDetails instanceof com.somnath.Admin_Panel_Rita.model.AdminUser) {
                    return (com.somnath.Admin_Panel_Rita.model.AdminUser) fetchedUserDetails;
                } else {
                    logger.warn("Authenticated principal is UserDetails but not AdminUser, and fetched UserDetails from service is also not AdminUser for username: {}", userDetails.getUsername());
                    return null;
                }
            } catch (UsernameNotFoundException e) {
                logger.error("Could not find AdminUser in repository for username: {}", userDetails.getUsername(), e);
                return null;
            }
        }
    }
}