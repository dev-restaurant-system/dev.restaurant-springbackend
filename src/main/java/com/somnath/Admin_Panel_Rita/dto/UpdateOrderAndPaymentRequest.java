package com.somnath.Admin_Panel_Rita.dto;

import com.somnath.Admin_Panel_Rita.model.OrderStatus;
import com.somnath.Admin_Panel_Rita.model.PaymentStatus;

public class UpdateOrderAndPaymentRequest {

    private OrderStatus orderStatus;
    private PaymentStatus paymentStatus;

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
}
