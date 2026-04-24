package com.somnath.Admin_Panel_Rita.controller;

import com.somnath.Admin_Panel_Rita.dto.CustomerDto;
import com.somnath.Admin_Panel_Rita.dto.customer.CustomerLoginRequest;
import com.somnath.Admin_Panel_Rita.dto.customer.CustomerLoginResponse;
import com.somnath.Admin_Panel_Rita.dto.customer.CustomerRegisterRequest;
import com.somnath.Admin_Panel_Rita.dto.customer.CustomerRegisterResponse;
import com.somnath.Admin_Panel_Rita.service.CustomerService;
import com.somnath.Admin_Panel_Rita.service.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.somnath.Admin_Panel_Rita.model.CustomerStatus; // This import is correct and needed

import java.util.Optional;

@RestController
@RequestMapping("/api/customer") // Base path for customer-specific API
public class CustomerAuthController {

    @Autowired
    private CustomerService customerService;
    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<CustomerLoginResponse> customerLogin(@RequestBody CustomerLoginRequest loginRequest) {
        String phoneNumber = loginRequest.getPhoneNumber();
        String firebaseUid = loginRequest.getFirebaseUid();

        Optional<CustomerDto> existingCustomerOpt = customerService.getCustomerByFirebaseUid(firebaseUid);
        if (!existingCustomerOpt.isPresent()) {
            existingCustomerOpt = customerService.getCustomerByPhone(phoneNumber);
        }

        CustomerDto customer = null;
        boolean isNewUser = false;

        if (existingCustomerOpt.isPresent()) {
            customer = existingCustomerOpt.get();
            // Update Firebase UID if it was missing or changed (e.g., user re-installed app)
            if (customer.getFirebaseUid() == null || !customer.getFirebaseUid().equals(firebaseUid)) {
                customer.setFirebaseUid(firebaseUid);
            }
        } else {
            isNewUser = true;
        }

        if (isNewUser) {
            return ResponseEntity.ok(new CustomerLoginResponse(true, "New user. Please complete registration.", null, null, true));
        } else if (customer != null && customer.getStatus() == CustomerStatus.BLOCKED) { // FIX: Changed from CustomerDto.CustomerStatus.BLOCKED
            // Blocked user
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new CustomerLoginResponse(false, "Your account is blocked. Please contact support.", null, null, false));
        }
        else {
            String token = jwtUtil.generateToken(customer.getPhone(), customer.getRole());
            return ResponseEntity.ok(new CustomerLoginResponse(true, "Login successful.", customer, token, false));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<CustomerRegisterResponse> customerRegister(@RequestBody CustomerRegisterRequest registerRequest) {
        try {
            customerService.getCustomerByPhone(registerRequest.getPhoneNumber()).ifPresent(c -> {
                throw new RuntimeException("Customer with this phone number already registered.");
            });
            customerService.getCustomerByFirebaseUid(registerRequest.getFirebaseUid()).ifPresent(c -> {
                throw new RuntimeException("Customer with this Firebase UID already exists.");
            });

            CustomerDto newCustomer = customerService.registerCustomer(registerRequest);

            String token = jwtUtil.generateToken(newCustomer.getPhone(), newCustomer.getRole());
            return ResponseEntity.status(HttpStatus.CREATED).body(new CustomerRegisterResponse(true, "Registration successful.", newCustomer, token));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CustomerRegisterResponse(false, e.getMessage(), null, null));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new CustomerRegisterResponse(false, "An unexpected error occurred during registration.", null, null));
        }
    }
}