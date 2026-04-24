package com.somnath.Admin_Panel_Rita.controller;

import com.somnath.Admin_Panel_Rita.dto.OrderDto;
import com.somnath.Admin_Panel_Rita.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderHistoryController {

    @Autowired
    private OrderService orderService;

    @GetMapping("/history")
    public ResponseEntity<List<OrderDto>> getOrderHistory() {
        List<OrderDto> orderHistory = orderService.getOrderHistoryForCurrentUser();
        return ResponseEntity.ok(orderHistory);
    }
}
