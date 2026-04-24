package com.somnath.Admin_Panel_Rita.controller;
import com.somnath.Admin_Panel_Rita.dto.UpdateOrderAndPaymentRequest;


import com.somnath.Admin_Panel_Rita.dto.OrderDto;
import com.somnath.Admin_Panel_Rita.dto.UpdateOrderStatusRequest;
import com.somnath.Admin_Panel_Rita.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

        import java.util.List;

@RestController
@RequestMapping("/api/admin/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping
    public ResponseEntity<List<OrderDto>> getAllOrders() {
        List<OrderDto> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDto> getOrderById(@PathVariable Long id) {
        return orderService.getOrderById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<OrderDto> updateOrderStatus(@PathVariable Long id, @RequestBody UpdateOrderStatusRequest request) {
        try {
            com.somnath.Admin_Panel_Rita.model.OrderStatus.valueOf(request.getStatus().name()); // Validate enum value
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null); // Invalid status provided
        }

        return orderService.updateOrderStatus(id, request.getStatus())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{orderId}/assign-delivery/{personId}")
    public ResponseEntity<OrderDto> assignDeliveryPerson(@PathVariable Long orderId, @PathVariable Long personId) {
        return orderService.assignDeliveryPerson(orderId, personId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/history")
    public ResponseEntity<Void> deleteOrderHistory(@RequestParam("days") int days) {
        try {
            orderService.deleteOrderHistoryOlderThan(days);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}/complete-delivery") // Note: The path is relative to /api/admin/orders
    public ResponseEntity<OrderDto> completeDelivery(@PathVariable Long id, @RequestBody UpdateOrderAndPaymentRequest request) {
        return orderService.updateOrderAndPaymentStatus(id, request)
                .map(ResponseEntity::ok) // CORRECTED: No asterisks
                .orElse(ResponseEntity.notFound().build()); // CORRECTED: No asterisks
    }

    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<?> cancelOrder(@PathVariable Long orderId) {
        try {
            return orderService.cancelOrder(orderId)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}