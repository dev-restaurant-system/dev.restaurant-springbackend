package com.somnath.Admin_Panel_Rita.dto.customer;

import com.somnath.Admin_Panel_Rita.dto.CustomerDto;

public class CustomerRegisterResponse {
    private boolean success;
    private String message;
    private CustomerDto user;
    private String authToken;

    public CustomerRegisterResponse(boolean success, String message, CustomerDto user, String authToken) {
        this.success = success;
        this.message = message;
        this.user = user;
        this.authToken = authToken;
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public CustomerDto getUser() { return user; }
    public String getAuthToken() { return authToken; }

    public void setSuccess(boolean success) { this.success = success; }
    public void setMessage(String message) { this.message = message; }
    public void setUser(CustomerDto user) { this.user = user; }
    public void setAuthToken(String authToken) { this.authToken = authToken; }
}