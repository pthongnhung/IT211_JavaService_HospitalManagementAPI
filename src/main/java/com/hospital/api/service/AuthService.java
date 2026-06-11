package com.hospital.api.service;

import com.hospital.api.model.dto.request.*;
import com.hospital.api.model.dto.response.ForgotPasswordResponse;
import com.hospital.api.model.dto.response.JwtResponse;
import com.hospital.api.model.dto.response.MessageResponse;
import com.hospital.api.model.dto.response.UserResponse;

public interface AuthService {
    JwtResponse login(LoginRequest request);
    JwtResponse refresh(RefreshTokenRequest request);
    UserResponse registerPatient(RegisterRequest request);
    void logout(String accessToken);
    MessageResponse changePassword(ChangePasswordRequest request, String username);
    ForgotPasswordResponse forgotPassword(ForgotPasswordRequest request);
    MessageResponse resetPassword(ResetPasswordRequest request);
}
