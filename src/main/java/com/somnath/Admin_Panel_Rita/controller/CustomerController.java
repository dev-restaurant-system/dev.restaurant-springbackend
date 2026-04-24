package com.somnath.Admin_Panel_Rita.controller;


import com.somnath.Admin_Panel_Rita.dto.CustomerDto;
import com.somnath.Admin_Panel_Rita.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @GetMapping
    public ResponseEntity<List<CustomerDto>> getAllCustomers() {
        List<CustomerDto> customers = customerService.getAllCustomers();
        return ResponseEntity.ok(customers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerDto> getCustomerById(@PathVariable Long id) {
        return customerService.getCustomerById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/block")
    public ResponseEntity<CustomerDto> blockCustomer(@PathVariable Long id) {
        try {
            CustomerDto blockedCustomer = customerService.blockCustomer(id);
            return ResponseEntity.ok(blockedCustomer);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/unblock")
    public ResponseEntity<CustomerDto> unblockCustomer(@PathVariable Long id) {
        try {
            CustomerDto unblockedCustomer = customerService.unblockCustomer(id);
            return ResponseEntity.ok(unblockedCustomer);
        } catch (RuntimeException e) {
            // Handle customer not found specifically
            return ResponseEntity.notFound().build();
        }
    }
}