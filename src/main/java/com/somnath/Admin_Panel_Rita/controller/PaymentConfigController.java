package com.somnath.Admin_Panel_Rita.controller;

import com.somnath.Admin_Panel_Rita.model.PaymentConfig;
import com.somnath.Admin_Panel_Rita.repository.PaymentConfigRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/payment-config")
@PreAuthorize("hasRole('ADMIN')") // Secures the endpoint for admins only
public class PaymentConfigController {

    @Autowired
    private PaymentConfigRepository paymentConfigRepository;

    @GetMapping
    public ResponseEntity<PaymentConfig> getPaymentConfig() {
        // Fetches the current settings to display in the admin form
        return paymentConfigRepository.findById(1L)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.ok(new PaymentConfig()));
    }

    @PostMapping
    public ResponseEntity<PaymentConfig> savePaymentConfig(@RequestBody PaymentConfig config) {
        // Saves the keys submitted from the admin form
        config.setId(1L); // Ensure we always update the single record
        PaymentConfig savedConfig = paymentConfigRepository.save(config);
        return ResponseEntity.ok(savedConfig);
    }
}
