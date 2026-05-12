package com.example.smart_healthcare.service;

import com.example.smart_healthcare.dto.request.LoginRequest;
import com.example.smart_healthcare.dto.request.RegisterRequest;
import com.example.smart_healthcare.dto.request.UpdateProfileRequest;
import com.example.smart_healthcare.dto.response.UserResponse;
import com.example.smart_healthcare.model.User;
import com.example.smart_healthcare.model.UserProfile;
import com.example.smart_healthcare.repository.UserProfileRepository;
import com.example.smart_healthcare.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    // CORE-01: Đăng ký tài khoản
    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Tên đăng nhập đã tồn tại");
        }

        User user = User.builder()
                .username(request.getUsername())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .active(true)
                .build();
        user = userRepository.save(user);

        UserProfile profile = UserProfile.builder()
                .user(user)
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .dob(request.getDob())
                .gender(request.getGender())
                .address(request.getAddress())
                .build();
        userProfileRepository.save(profile);

        return mapToUserResponse(user, profile);
    }

    // CORE-01: Đăng nhập
    public User login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Tài khoản không tồn tại"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Mật khẩu không đúng");
        }

        if (!user.isActive()) {
            throw new RuntimeException("Tài khoản đã bị khóa");
        }

        return user;
    }

    // CORE-03: Cập nhật profile
    @Transactional
    public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Người dùng không tồn tại"));

        UserProfile profile = userProfileRepository.findByUserUserId(userId)
                .orElse(UserProfile.builder().user(user).build());

        profile.setFullName(request.getFullName());
        profile.setEmail(request.getEmail());
        profile.setPhone(request.getPhone());
        profile.setDob(request.getDob());
        profile.setGender(request.getGender());
        profile.setAddress(request.getAddress());
        userProfileRepository.save(profile);

        return mapToUserResponse(user, profile);
    }

    // Helper map sang DTO
    public UserResponse mapToUserResponse(User user, UserProfile profile) {
        return UserResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .fullName(profile != null ? profile.getFullName() : null)
                .email(profile != null ? profile.getEmail() : null)
                .phone(profile != null ? profile.getPhone() : null)
                .dob(profile != null ? profile.getDob() : null)
                .gender(profile != null ? profile.getGender() : null)
                .address(profile != null ? profile.getAddress() : null)
                .build();
    }
}