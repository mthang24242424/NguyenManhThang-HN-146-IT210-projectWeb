package com.example.smart_healthcare.dto.response;

import com.example.smart_healthcare.enums.Role;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {

    private Long userId;
    private String username;
    private Role role;
    private LocalDateTime createdAt;

    // Từ UserProfile
    private String fullName;
    private String email;
    private String phone;
    private LocalDate dob;
    private String gender;
    private String address;
}