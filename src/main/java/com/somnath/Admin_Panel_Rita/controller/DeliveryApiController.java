package com.somnath.Admin_Panel_Rita.controller;

import com.somnath.Admin_Panel_Rita.dto.OrderDto;
import com.somnath.Admin_Panel_Rita.dto.UpdateOrderStatusRequest;
import com.somnath.Admin_Panel_Rita.dto.delivery.AvailabilityUpdateRequest;
import com.somnath.Admin_Panel_Rita.dto.delivery.DeliveryPersonDto;
import com.somnath.Admin_Panel_Rita.model.DeliveryPerson;
import com.somnath.Admin_Panel_Rita.model.Order;
import com.somnath.Admin_Panel_Rita.repository.OrderRepository; // Import the repository
import com.somnath.Admin_Panel_Rita.service.DeliveryPersonService;
import com.somnath.Admin_Panel_Rita.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication; // Import security classes
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import com.somnath.Admin_Panel_Rita.dto.UpdateOrderAndPaymentRequest;

import java.util.List;
import java.util.stream.Collectors; // Import collectors

/**
 * Controller for handling all API requests from an authenticated delivery person.
 * All endpoints under "/api/delivery" are secured and require the 'ROLE_DELIVERY'.
 */
@RestController
@RequestMapping("/api/delivery")
public class DeliveryApiController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private DeliveryPersonService deliveryPersonService;

    @Autowired
    private OrderRepository orderRepository;

    @GetMapping("/profile")
    public ResponseEntity<DeliveryPersonDto> getProfile() {
        DeliveryPersonDto profile = deliveryPersonService.getAuthenticatedDeliveryPersonProfile();
        return ResponseEntity.ok(profile);
    }

    @GetMapping("/orders/assigned")
    public ResponseEntity<List<OrderDto>> getAssignedOrders() {
        // 1. Get the authenticated delivery person's principal
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication.getPrincipal() instanceof DeliveryPerson)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        DeliveryPerson deliveryPerson = (DeliveryPerson) authentication.getPrincipal();
        Long deliveryPersonId = deliveryPerson.getId();

        // 2. Fetch orders using the new repository method that includes all details
        List<Order> assignedOrders = orderRepository.findByDeliveryPersonIdWithDetails(deliveryPersonId);

        // 3. Convert the fully-loaded Order entities into DTOs for the response
        List<OrderDto> orderDtos = assignedOrders.stream()
                .map(orderService::convertToDto) // Re-use the service's DTO converter
                .collect(Collectors.toList());

        return ResponseEntity.ok(orderDtos);
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<OrderDto> getOrderDetails(@PathVariable Long id) {
        // Use the new repository method to guarantee customer location is loaded
        return orderRepository.findByIdWithDetails(id)
                .map(orderService::convertToDto) // Convert the full Order entity to a DTO
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/orders/{id}/status")
    public ResponseEntity<OrderDto> updateOrderStatus(@PathVariable Long id, @RequestBody UpdateOrderStatusRequest request) {
        return orderService.updateOrderStatus(id, request.getStatus())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/profile/availability")
    public ResponseEntity<DeliveryPersonDto> updateAvailability(@RequestBody AvailabilityUpdateRequest request) {
        DeliveryPersonDto updatedProfile = deliveryPersonService.updateAvailability(request.isAvailable());
        return ResponseEntity.ok(updatedProfile);
    }

    @PutMapping("/orders/{id}/complete-delivery")
    public ResponseEntity<OrderDto> completeDelivery(@PathVariable Long id, @RequestBody UpdateOrderAndPaymentRequest request) {
        return orderService.updateOrderAndPaymentStatus(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}