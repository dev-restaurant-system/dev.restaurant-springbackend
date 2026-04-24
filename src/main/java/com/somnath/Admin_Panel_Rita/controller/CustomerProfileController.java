// --- main\java\com\somnath\Admin_Panel_Rita\controller\CustomerProfileController.java ---
package com.somnath.Admin_Panel_Rita.controller;

import com.somnath.Admin_Panel_Rita.dto.CustomerDto;
import com.somnath.Admin_Panel_Rita.dto.customer.CustomerProfileUpdateRequest;
import com.somnath.Admin_Panel_Rita.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;


@RestController
@RequestMapping("/api/customer/profile") // Specific path for customer's own profile
public class CustomerProfileController {

    private static final Logger logger = LoggerFactory.getLogger(CustomerProfileController.class);

    @Autowired
    private CustomerService customerService;

    @GetMapping
    public ResponseEntity<CustomerDto> getCustomerProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String phoneNumber;
        if (authentication.getPrincipal() instanceof UserDetails) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            // Assuming the username in UserDetails for a customer is their phone number
            phoneNumber = userDetails.getUsername();
            logger.debug("Authenticated UserDetails: {}", userDetails.getUsername());
        } else if (authentication.getPrincipal() instanceof String) {
            phoneNumber = (String) authentication.getPrincipal();
            logger.debug("Authenticated Principal (String): {}", phoneNumber);
        } else {
            phoneNumber = null;
        }

        if (phoneNumber == null) {
            logger.warn("Could not extract phone number from authenticated principal.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
        }

        return customerService.getCustomerByPhone(phoneNumber)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    logger.warn("Customer profile not found for phone number: {}", phoneNumber);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
                });
    }


    @PutMapping
    public ResponseEntity<CustomerDto> updateCustomerProfile(@RequestBody CustomerProfileUpdateRequest updateRequest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String phoneNumber = null;
        if (authentication.getPrincipal() instanceof UserDetails) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            phoneNumber = userDetails.getUsername();
        } else if (authentication.getPrincipal() instanceof String) {
            phoneNumber = (String) authentication.getPrincipal();
        }

        if (phoneNumber == null) {
            logger.warn("Could not extract phone number from authenticated principal for update.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
        }

        Optional<CustomerDto> existingCustomerDto = customerService.getCustomerByPhone(phoneNumber);
        if (existingCustomerDto.isEmpty()) {
            logger.warn("Customer not found for phone number during update: {}", phoneNumber);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Long customerId = existingCustomerDto.get().getId();

        return customerService.updateCustomerProfile(customerId, updateRequest)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    logger.error("Failed to update customer profile for ID: {}", customerId);
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
                });
    }
}