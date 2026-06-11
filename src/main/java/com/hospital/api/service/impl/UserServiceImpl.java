package com.hospital.api.service.impl;

import com.hospital.api.exception.ConflictException;
import com.hospital.api.exception.NotFoundException;
import com.hospital.api.model.dto.request.UserCreateRequest;
import com.hospital.api.model.dto.request.UserUpdateRequest;
import com.hospital.api.model.dto.response.UserResponse;
import com.hospital.api.model.entity.User;
import com.hospital.api.repository.UserRepository;
import com.hospital.api.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) { this.userRepository = userRepository; this.passwordEncoder = passwordEncoder; }

    @Override
    public Page<UserResponse> findAll(String keyword, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size);
        Page<User> users = (keyword == null || keyword.isBlank())
                ? userRepository.findAll(pageable)
                : userRepository.findByFullNameContainingIgnoreCaseOrUsernameContainingIgnoreCase(keyword, keyword, pageable);
        List<UserResponse> responses = users.getContent().stream().map(UserResponse::from).toList();
        return new PageImpl<>(responses, pageable, users.getTotalElements());
    }

    @Override
    public UserResponse findById(Long id) { return UserResponse.from(getUser(id)); }

    @Override
    public UserResponse create(UserCreateRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) throw new ConflictException("Username đã tồn tại");
        if (userRepository.existsByEmail(request.getEmail())) throw new ConflictException("Email đã tồn tại");
        User user = new User(request.getUsername(), passwordEncoder.encode(request.getPassword()), request.getEmail(), request.getFullName(), request.getRole());
        user.setPhone(request.getPhone()); user.setAddress(request.getAddress());
        return UserResponse.from(userRepository.save(user));
    }

    @Override
    public UserResponse update(Long id, UserUpdateRequest request) {
        User user = getUser(id);
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail()) && userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email đã tồn tại");
        }
        user.setFullName(request.getFullName());
        if (request.getEmail() != null) user.setEmail(request.getEmail());
        user.setPhone(request.getPhone()); user.setAddress(request.getAddress());
        if (request.getActive() != null) user.setActive(request.getActive());
        if (request.getRole() != null) user.setRole(request.getRole());
        return UserResponse.from(userRepository.save(user));
    }

    @Override
    public void deactivate(Long id) {
        User user = getUser(id);
        user.setActive(false);
        userRepository.save(user);
    }

    private User getUser(Long id) { return userRepository.findById(id).orElseThrow(() -> new NotFoundException("Không tìm thấy người dùng")); }
}
