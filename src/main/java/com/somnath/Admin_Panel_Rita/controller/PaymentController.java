package com.somnath.Admin_Panel_Rita.controller;

import com.somnath.Admin_Panel_Rita.model.PaymentConfig;
import com.somnath.Admin_Panel_Rita.repository.PaymentConfigRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/customer/payment")
public class PaymentController {

    @Autowired
    private PaymentConfigRepository paymentConfigRepository;

    // This DTO represents the request from the customer app
    public static class CreateOrderRequest {
        private BigDecimal amount;
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
    }

    @PostMapping("/create-order")
    public ResponseEntity<?> createRazorpayOrder(@RequestBody CreateOrderRequest request) {
        // 1. Fetch the saved Razorpay keys from the database
        PaymentConfig config = paymentConfigRepository.findById(1L)
                .orElseThrow(() -> new RuntimeException("Payment configuration not found."));

        if (!config.isEnabled() || config.getKeyId() == null || config.getKeySecret() == null) {
            return ResponseEntity.status(500).body(Map.of("error", "Online payment is not enabled."));
        }

        try {
            // 2. Initialize the Razorpay client with your saved keys
            RazorpayClient razorpayClient = new RazorpayClient(config.getKeyId(), config.getKeySecret());

            // 3. Prepare the order details
            JSONObject orderRequest = new JSONObject();
            // Amount must be in the smallest currency unit (e.g., paisa for INR)
            // So, multiply the rupee amount by 100
            orderRequest.put("amount", request.getAmount().multiply(new BigDecimal(100)).intValue());
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", "order_receipt_" + System.currentTimeMillis());

            // 4. Create the order on Razorpay's servers
            Order razorpayOrder = razorpayClient.orders.create(orderRequest);

            // 5. Send the Razorpay order_id back to the customer app
            String razorpayOrderId = razorpayOrder.get("id");
            return ResponseEntity.ok(Map.of("razorpayOrderId", razorpayOrderId, "keyId", config.getKeyId()));

        } catch (RazorpayException e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", "Failed to create Razorpay order."));
        }
    }
}
