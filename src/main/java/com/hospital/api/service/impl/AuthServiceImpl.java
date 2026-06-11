package com.hospital.api.service.impl;

import com.hospital.api.exception.ConflictException;
import com.hospital.api.exception.ForbiddenException;
import com.hospital.api.exception.NotFoundException;
import com.hospital.api.model.dto.request.*;
import com.hospital.api.model.dto.response.ForgotPasswordResponse;
import com.hospital.api.model.dto.response.JwtResponse;
import com.hospital.api.model.dto.response.MessageResponse;
import com.hospital.api.model.dto.response.UserResponse;
import com.hospital.api.model.entity.PasswordResetToken;
import com.hospital.api.model.entity.RefreshToken;
import com.hospital.api.model.entity.TokenBlacklist;
import com.hospital.api.model.entity.User;
import com.hospital.api.model.enums.RoleName;
import com.hospital.api.repository.PasswordResetTokenRepository;
import com.hospital.api.repository.RefreshTokenRepository;
import com.hospital.api.repository.TokenBlacklistRepository;
import com.hospital.api.repository.UserRepository;
import com.hospital.api.security.JwtProvider;
import com.hospital.api.service.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenBlacklistRepository tokenBlacklistRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final JwtProvider jwtProvider;
    private final PasswordEncoder passwordEncoder;
    private final long refreshExpirationMs;
    private final long passwordResetExpirationMinutes;

    public AuthServiceImpl(AuthenticationManager authenticationManager,
                           UserRepository userRepository,
                           RefreshTokenRepository refreshTokenRepository,
                           TokenBlacklistRepository tokenBlacklistRepository,
                           PasswordResetTokenRepository passwordResetTokenRepository,
                           JwtProvider jwtProvider,
                           PasswordEncoder passwordEncoder,
                           @Value("${jwt.refresh-expiration-ms}") long refreshExpirationMs,
                           @Value("${app.password-reset-expiration-minutes:15}") long passwordResetExpirationMinutes) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.tokenBlacklistRepository = tokenBlacklistRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.jwtProvider = jwtProvider;
        this.passwordEncoder = passwordEncoder;
        this.refreshExpirationMs = refreshExpirationMs;
        this.passwordResetExpirationMinutes = passwordResetExpirationMinutes;
    }

    @Override
    public JwtResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new NotFoundException("Không tìm thấy tài khoản"));
        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new ForbiddenException("Tài khoản đã bị khóa hoặc chưa kích hoạt");
        }
        String accessToken = jwtProvider.generateAccessToken(user);
        String refreshToken = createRefreshToken(user);
        return new JwtResponse(accessToken, refreshToken, user.getId(), user.getUsername(), user.getRole().name());
    }

    @Override
    public JwtResponse refresh(RefreshTokenRequest request) {
        RefreshToken oldRefreshToken = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new NotFoundException("Refresh token không tồn tại hoặc đã bị xoay vòng"));
        if (oldRefreshToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(oldRefreshToken);
            throw new NotFoundException("Refresh token đã hết hạn");
        }
        User user = oldRefreshToken.getUser();
        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new ForbiddenException("Tài khoản đã bị khóa");
        }

        // FR-02: refresh token rotation. Old refresh token is revoked and a new one is issued.
        refreshTokenRepository.delete(oldRefreshToken);
        String newRefreshToken = createRefreshToken(user);
        String newAccessToken = jwtProvider.generateAccessToken(user);
        return new JwtResponse(newAccessToken, newRefreshToken, user.getId(), user.getUsername(), user.getRole().name());
    }

    @Override
    public UserResponse registerPatient(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) throw new ConflictException("Username đã tồn tại");
        if (userRepository.existsByEmail(request.getEmail())) throw new ConflictException("Email đã tồn tại");
        User user = new User(request.getUsername(), passwordEncoder.encode(request.getPassword()), request.getEmail(), request.getFullName(), RoleName.ROLE_PATIENT);
        user.setPhone(request.getPhone());
        user.setAddress(request.getAddress());
        return UserResponse.from(userRepository.save(user));
    }

    @Override
    public void logout(String accessToken) {
        if (!StringUtils.hasText(accessToken)) {
            throw new NotFoundException("Thiếu AccessToken trong Header Authorization");
        }
        if (!tokenBlacklistRepository.existsByToken(accessToken)) {
            tokenBlacklistRepository.save(new TokenBlacklist(accessToken, jwtProvider.getExpiration(accessToken)));
        }
    }

    @Override
    public MessageResponse changePassword(ChangePasswordRequest request, String username) {
        User user = userRepository.findByUsername(username).orElseThrow(() -> new NotFoundException("Không tìm thấy tài khoản"));
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new ForbiddenException("Mật khẩu cũ không đúng");
        }
        validatePasswordConfirmation(request.getNewPassword(), request.getConfirmPassword());
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        refreshTokenRepository.deleteByUser(user);
        return new MessageResponse("Đổi mật khẩu thành công. Vui lòng đăng nhập lại để lấy token mới");
    }

    @Override
    public ForgotPasswordResponse forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new NotFoundException("Không tìm thấy tài khoản với email này"));
        String token = UUID.randomUUID().toString();
        LocalDateTime expiryDate = LocalDateTime.now().plusMinutes(passwordResetExpirationMinutes);
        passwordResetTokenRepository.save(new PasswordResetToken(token, user, expiryDate));
        return new ForgotPasswordResponse(token, expiryDate, "Demo cho Postman: dùng resetToken này để gọi /api/auth/reset-password");
    }

    @Override
    public MessageResponse resetPassword(ResetPasswordRequest request) {
        validatePasswordConfirmation(request.getNewPassword(), request.getConfirmPassword());
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(request.getToken())
                .orElseThrow(() -> new NotFoundException("Reset token không tồn tại"));
        if (resetToken.isUsed()) throw new ConflictException("Reset token đã được sử dụng");
        if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) throw new ForbiddenException("Reset token đã hết hạn");
        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        resetToken.setUsed(true);
        userRepository.save(user);
        passwordResetTokenRepository.save(resetToken);
        refreshTokenRepository.deleteByUser(user);
        return new MessageResponse("Reset mật khẩu thành công");
    }

    private String createRefreshToken(User user) {
        String token = UUID.randomUUID().toString();
        LocalDateTime expiryDate = LocalDateTime.now().plusNanos(refreshExpirationMs * 1_000_000);
        refreshTokenRepository.save(new RefreshToken(token, user, expiryDate));
        return token;
    }

    private void validatePasswordConfirmation(String newPassword, String confirmPassword) {
        if (!newPassword.equals(confirmPassword)) throw new ConflictException("Mật khẩu xác nhận không khớp");
    }
}
