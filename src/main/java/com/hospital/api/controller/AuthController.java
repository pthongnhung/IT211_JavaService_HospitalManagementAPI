package com.hospital.api.controller;

import com.hospital.api.model.dto.request.*;
import com.hospital.api.model.dto.response.*;
import com.hospital.api.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping({"/api/auth", "/api/v1/auth"})
public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService) { this.authService = authService; }

    @PostMapping("/login")
    public ResponseEntity<ApiDataResponse<JwtResponse>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(ApiDataResponse.ok("Đăng nhập thành công", authService.login(request)));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiDataResponse<JwtResponse>> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(ApiDataResponse.ok("Xoay vòng RefreshToken và cấp lại AccessToken thành công", authService.refresh(request)));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiDataResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiDataResponse.ok("Đăng ký bệnh nhân thành công", authService.registerPatient(request)));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiDataResponse<Void>> logout(HttpServletRequest request) {
        authService.logout(extractBearerToken(request));
        return ResponseEntity.ok(ApiDataResponse.ok("Đăng xuất thành công, token đã được đưa vào blacklist", null));
    }

    @PutMapping("/change-password")
    public ResponseEntity<ApiDataResponse<MessageResponse>> changePassword(@Valid @RequestBody ChangePasswordRequest request,
                                                                           Authentication authentication) {
        return ResponseEntity.ok(ApiDataResponse.ok("Đổi mật khẩu thành công", authService.changePassword(request, authentication.getName())));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiDataResponse<ForgotPasswordResponse>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return ResponseEntity.ok(ApiDataResponse.ok("Tạo token quên mật khẩu thành công", authService.forgotPassword(request)));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiDataResponse<MessageResponse>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        return ResponseEntity.ok(ApiDataResponse.ok("Reset mật khẩu thành công", authService.resetPassword(request)));
    }

    private String extractBearerToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        return header != null && header.startsWith("Bearer ") ? header.substring(7) : null;
    }
}
