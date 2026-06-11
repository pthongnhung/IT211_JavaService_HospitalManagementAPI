package com.hospital.api.service;

import com.hospital.api.model.dto.request.UserCreateRequest;
import com.hospital.api.model.dto.request.UserUpdateRequest;
import com.hospital.api.model.dto.response.UserResponse;
import org.springframework.data.domain.Page;

public interface UserService {
    Page<UserResponse> findAll(String keyword, int page, int size);
    UserResponse findById(Long id);
    UserResponse create(UserCreateRequest request);
    UserResponse update(Long id, UserUpdateRequest request);
    void deactivate(Long id);
}
