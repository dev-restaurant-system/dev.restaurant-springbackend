package com.somnath.Admin_Panel_Rita.dto.delivery;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.somnath.Admin_Panel_Rita.model.DeliveryPersonStatus;

public class DeliveryPersonDto {
    private Long id;
    private String name;
    private String phone;
    private DeliveryPersonStatus status;

    @JsonProperty("available")
    private boolean isAvailable;

    private String role;

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public DeliveryPersonStatus getStatus() {
        return status;
    }

    public void setStatus(DeliveryPersonStatus status) {
        this.status = status;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }
}
