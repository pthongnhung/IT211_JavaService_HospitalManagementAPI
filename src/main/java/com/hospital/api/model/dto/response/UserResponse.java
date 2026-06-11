package com.hospital.api.model.dto.response;

import com.hospital.api.model.entity.User;
import java.time.LocalDateTime;

public class UserResponse {
    private Long id;
    private String username;
    private String email;
    private String fullName;
    private String phone;
    private String address;
    private String role;
    private Boolean active;
    private LocalDateTime createdAt;

    public static UserResponse from(User user) {
        UserResponse dto = new UserResponse();
        dto.id = user.getId(); dto.username = user.getUsername(); dto.email = user.getEmail(); dto.fullName = user.getFullName();
        dto.phone = user.getPhone(); dto.address = user.getAddress(); dto.role = user.getRole().name(); dto.active = user.getActive(); dto.createdAt = user.getCreatedAt();
        return dto;
    }
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public String getRole() { return role; }
    public Boolean getActive() { return active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
