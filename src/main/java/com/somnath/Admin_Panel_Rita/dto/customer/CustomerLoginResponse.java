package com.somnath.Admin_Panel_Rita.dto.customer;

import com.somnath.Admin_Panel_Rita.dto.CustomerDto;

public class CustomerLoginResponse {
    private boolean success;
    private String message;
    private CustomerDto user;
    private String authToken;
    private boolean isNewUser;

    public CustomerLoginResponse(boolean success, String message, CustomerDto user, String authToken, boolean isNewUser) {
        this.success = success;
        this.message = message;
        this.user = user;
        this.authToken = authToken;
        this.isNewUser = isNewUser;
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public CustomerDto getUser() { return user; }
    public String getAuthToken() { return authToken; }
    public boolean isNewUser() { return isNewUser; }

    public void setSuccess(boolean success) { this.success = success; }
    public void setMessage(String message) { this.message = message; }
    public void setUser(CustomerDto user) { this.user = user; }
    public void setAuthToken(String authToken) { this.authToken = authToken; }
    public void setNewUser(boolean newUser) { isNewUser = newUser; }
}