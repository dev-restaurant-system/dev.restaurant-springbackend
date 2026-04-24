package com.somnath.Admin_Panel_Rita.controller;

import com.somnath.Admin_Panel_Rita.dto.AdminLoginRequest;
import com.somnath.Admin_Panel_Rita.dto.LoginResponseDto;
import com.somnath.Admin_Panel_Rita.dto.delivery.AvailabilityUpdateRequest;
import com.somnath.Admin_Panel_Rita.dto.delivery.DeliveryPersonDto;
import com.somnath.Admin_Panel_Rita.dto.delivery.DeliveryPersonRegistrationRequest;
import com.somnath.Admin_Panel_Rita.model.DeliveryPerson;
import com.somnath.Admin_Panel_Rita.service.DeliveryPersonService;
import com.somnath.Admin_Panel_Rita.service.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class DeliveryPersonController {

    @Autowired private DeliveryPersonService deliveryPersonService;
    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private UserDetailsService userDetailsService;
    @Autowired private JwtUtil jwtUtil;
    @PostMapping("/api/public/delivery-person/register")
    public ResponseEntity<LoginResponseDto> register(@RequestBody DeliveryPersonRegistrationRequest request) {
        // The service returns the DTO of the newly created user
        DeliveryPersonDto newUser = deliveryPersonService.register(request);
        // We wrap it in the standard LoginResponseDto but with a null token
        return ResponseEntity.ok(new LoginResponseDto(null, newUser));
    }

    @PostMapping("/api/public/delivery-person/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody AdminLoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        final UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
        final String token = jwtUtil.generateToken(userDetails);

        DeliveryPerson person = (DeliveryPerson) userDetails;
        DeliveryPersonDto userDto = deliveryPersonService.convertToDto(person);

        return ResponseEntity.ok(new LoginResponseDto(token, userDto));
    }

    @GetMapping("/api/admin/delivery-people")
    public ResponseEntity<List<DeliveryPersonDto>> getAll() {
        return ResponseEntity.ok(deliveryPersonService.getAllDeliveryPeople());
    }

    @GetMapping("/api/admin/delivery-people/available")
    public ResponseEntity<List<DeliveryPersonDto>> getAvailable() {
        return ResponseEntity.ok(deliveryPersonService.getAvailableDeliveryPeople());
    }

    @PutMapping("/api/admin/delivery-people/{id}/approve")
    public ResponseEntity<DeliveryPersonDto> approve(@PathVariable Long id) {
        return ResponseEntity.ok(deliveryPersonService.approveDeliveryPerson(id));
    }
    @DeleteMapping("/api/admin/delivery-people/{id}")
    public ResponseEntity<Void> remove(@PathVariable Long id) {
        try {
            deliveryPersonService.deleteDeliveryPerson(id);
            return ResponseEntity.noContent().build(); // HTTP 204 No Content
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build(); // HTTP 404 Not Found
        }
    }


}