package com.somnath.Admin_Panel_Rita.dto.customer;

public class CustomerLoginRequest {
    private String phoneNumber;
    private String firebaseUid;

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getFirebaseUid() { return firebaseUid; }
    public void setFirebaseUid(String firebaseUid) { this.firebaseUid = firebaseUid; }
}