package com.somnath.Admin_Panel_Rita.model;


public enum PaymentStatus {
    PENDING, // Payment has not been made yet (e.g., for COD or before online payment)
    PAID,    // Payment has been successfully completed
    FAILED,  // The payment attempt failed
    REFUNDED // The payment was refunded to the customer
}
