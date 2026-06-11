package com.hospital.api.controller;

import com.hospital.api.model.dto.request.UserCreateRequest;
import com.hospital.api.model.dto.request.UserUpdateRequest;
import com.hospital.api.model.dto.response.ApiDataResponse;
import com.hospital.api.model.dto.response.UserResponse;
import com.hospital.api.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/users")
public class AdminUserController {
    private final UserService userService;
    public AdminUserController(UserService userService) { this.userService = userService; }

    @GetMapping
    public ResponseEntity<ApiDataResponse<Page<UserResponse>>> findAll(@RequestParam(defaultValue = "") String keyword,
                                                                       @RequestParam(defaultValue = "0") int page,
                                                                       @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiDataResponse.ok("Lấy danh sách người dùng thành công", userService.findAll(keyword, page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiDataResponse<UserResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiDataResponse.ok("Lấy người dùng thành công", userService.findById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiDataResponse<UserResponse>> create(@Valid @RequestBody UserCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiDataResponse.ok("Tạo người dùng thành công", userService.create(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiDataResponse<UserResponse>> update(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
        return ResponseEntity.ok(ApiDataResponse.ok("Cập nhật người dùng thành công", userService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        userService.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
