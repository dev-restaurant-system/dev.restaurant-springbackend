// Corrected Imports (if not already present)
package com.somnath.Admin_Panel_Rita.controller;

import com.somnath.Admin_Panel_Rita.dto.AdminLoginRequest;
import com.somnath.Admin_Panel_Rita.dto.AdminLoginResponse;
import com.somnath.Admin_Panel_Rita.service.AdminAuthService;
import com.somnath.Admin_Panel_Rita.service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus; // Add this import
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException; // Add this import
import org.springframework.security.authentication.DisabledException; // Add this import
import org.springframework.security.authentication.LockedException; // Add this import
import org.springframework.security.authentication.AccountExpiredException; // Add this import
import org.springframework.security.authentication.CredentialsExpiredException; // Add this import
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException; // Add this import
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminAuthController {

    @Autowired
    private AdminAuthService adminAuthService;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @PostMapping("/login")
    public ResponseEntity<?> createAuthenticationToken(@RequestBody AdminLoginRequest authenticationRequest) {
        try {
            String token = adminAuthService.authenticateAdmin(authenticationRequest);

            // Load user details again to get role for response
            final UserDetails userDetails = customUserDetailsService.loadUserByUsername(authenticationRequest.getUsername());

            String role = userDetails.getAuthorities().stream()
                    .filter(a -> a.getAuthority().startsWith("ROLE_"))
                    .findFirst()
                    .map(a -> a.getAuthority().replace("ROLE_", ""))
                    .orElse("USER"); // Default role if none found

            return ResponseEntity.ok(new AdminLoginResponse(token, userDetails.getUsername(), role));

        } catch (BadCredentialsException | UsernameNotFoundException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid username or password");
        } catch (DisabledException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Your account is disabled.");
        } catch (LockedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Your account is locked.");
        } catch (AccountExpiredException | CredentialsExpiredException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Your account or credentials have expired.");
        } catch (Exception e) {
            System.err.println("An unexpected error occurred during login: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred during login.");
        }
    }
}